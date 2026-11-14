package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Button;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.config.core.ConfigUtils;
import com.google.gson.JsonObject;
import dev.southside.Southside;
import dev.southside.event.Stage;
import dev.southside.event.events.MotionEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.manager.PacketOrderManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.misc.BlinkUtils;
import dev.southside.utils.notebot.*;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.utils.types.Rotation;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.NoteBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.network.packet.s2c.play.*;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** NyaClient/packageClient NoteBot port, adapted to Yarn 1.21.4. */
public final class NoteBot extends Module {
    private static final int MAX_NOTE_RECORDS_PER_TICK = 32768;
    private static final int MAX_LOOKAHEAD_NOTES = 256;
    private static final long SONG_CHANGE_DEBOUNCE_NANOS = 500_000_000L;
    private static final long RESPONSE_TIMEOUT = 5_000_000_000L;
    private static final int ROTATION_PRIORITY = -100;
    private static final String FIRST_SONG = "First available";
    public final Switch autoRefresh = new Switch("Auto Refresh", true);
    public Dropdown songFile = new Dropdown("Song", new String[]{FIRST_SONG}, "Choose a song from Southside-nextgen/notebot", 2, 0);
    public final Button refreshSongs = new Button("Refresh Songs", "Refresh", "Refresh the NBS playlist", 2, this::refreshSongs);
    public final Slider radius = new Slider("Radius", 5, 3, 10, 1);
    public final Switch autoTune = new Switch("Auto Tune", true);
    public final Switch autoNext = new Switch("Auto Next", false);
    public final Switch lookAt = new Switch("Look At Note Blocks", true);
    public final Switch wallCheck = new Switch("Wall Check", "Skip note blocks obstructed by other blocks", true);
    public final Switch keepTempo = new Switch("Keep Tempo", true);
    public final Switch swing = new Switch("Swing", true);
    public final Slider rotationSpeed = new Slider("Rotation Speed", 120, 10, 365, 5);
    public final Slider maxNotesPerTick = new Slider("Max Notes Per Tick", 1, 1, 1024, 1);

    private final NbsSongLoader loader = new NbsSongLoader();
    private final Set<Packet<?>> pendingWrites = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<Integer> unavailableKeys = new HashSet<>();
    private List<String> playlist = List.of();
    private String playlistError = "";
    private long nextPlaylistRefresh;
    private NbsSongLoader.LoadedSong current;
    private Phase phase = Phase.IDLE;
    private String observedSongName = "";
    private long songNameChangedAt;
    private boolean selectionPending;
    private ClientWorld sessionWorld;
    private ClientPlayerEntity sessionPlayer;
    private NoteBlockMapping mapping;
    private NoteBlockMapping.Layout layout;
    private int tuneIndex;
    private int noteCursor;
    private double songPosition;
    private Rotation requestedRotation;
    private long writeDeadline;
    private long nextPrime;
    private boolean synchronizePose;
    private BlockPos tuningPos;
    private int tuningPitch;
    private int tuningSequence = -1;
    private boolean tuningStateReceived;
    private boolean tuningAcknowledged;
    private boolean observedWallCheck;

    public NoteBot() {
        super(Category.Player, "NoteBot", "Play NBS songs with nearby note blocks");
        // Playlist controls work while the module is disabled; no world interaction here.
        Southside.INSTANCE.getEventBus().subscribe(new Object() {
            @EventHandler public void tick(TickEvent event) {
                if (event.getState() == Stage.PRE) refreshPlaylist();
            }
        });
    }

    public void refreshSongs() { loader.refreshPlaylist(songDirectory()); }

    @Override public void initPostRunnable() {
        super.initPostRunnable();
        addDependency(keepTempo.getLabel(), lookAt.getLabel());
        addDependency(rotationSpeed.getLabel(), lookAt.getLabel());
    }

    private String selectedSong() {
        String selected = songFile.getCurrentValue();
        return FIRST_SONG.equals(selected) ? "" : selected;
    }

    private void selectSong(String name) {
        String selected = NbsSongLoader.normalizeName(name);
        var choices = new ArrayList<String>();
        choices.add(FIRST_SONG);
        choices.addAll(playlist);
        // A deleted selection remains explicit and reports a load error instead of playing a different song.
        if (!selected.isEmpty() && !choices.contains(selected)) choices.add(selected);
        String[] options = choices.toArray(String[]::new);
        int index = selected.isEmpty() ? 0 : choices.indexOf(selected);
        if (Arrays.equals(songFile.getOptions(), options)) {
            songFile.setValue(index);
            return;
        }
        // Rebuild only NoteBot's Song control through OneConfig's existing factory.
        // The shared Dropdown and ConfigDropdown implementations stay unchanged.
        var previousControl = songFile.basicOption;
        Dropdown replacement = new Dropdown("Song", options, songFile.getDescription(), 2, index);
        if (previousControl != null) {
            previousControl.finishUpAndClose();
            var control = ConfigUtils.getOption2(replacement, songFile.category(), songFile.subcategory());
            for (var category : mod.defaultPage.categories.values()) {
                for (var subcategory : category.subcategories) {
                    int oldIndex = subcategory.options.indexOf(previousControl);
                    if (oldIndex >= 0) subcategory.options.set(oldIndex, control);
                }
            }
            optionNames.put("Song", control);
        }
        songFile = replacement;
    }

    @Override public JsonObject save() {
        JsonObject result = super.save();
        result.addProperty("Song File", selectedSong());
        return result;
    }

    @Override public void load(JsonObject root) {
        JsonObject copy = root.deepCopy();
        JsonObject settings = copy.getAsJsonObject(mod.name);
        if (settings == null) return;
        String selected = settings.has("Song File") ? settings.get("Song File").getAsString() : "";
        if (!settings.has("Song File") && settings.has("Song") && settings.get("Song").isJsonPrimitive()
                && settings.getAsJsonPrimitive("Song").isString()) selected = settings.get("Song").getAsString();
        selectSong(selected);
        settings.addProperty("Song", songFile.getValue());
        super.load(copy);
    }

    private void refreshPlaylist() {
        try {
            List<String> result = loader.pollPlaylist();
            if (result != null) {
                String selected = selectedSong();
                playlist = result;
                selectSong(selected);
                playlistError = "";
            }
        } catch (IOException error) {
            if (!error.toString().equals(playlistError)) sendChatError("NoteBot playlist: " + error.getMessage());
            playlistError = error.toString();
        }
        if (!autoRefresh.getValue() || !(mc.currentScreen instanceof cc.polyfrost.oneconfig.gui.OneConfigGui)) return;
        if (System.nanoTime() >= nextPlaylistRefresh) {
            refreshSongs();
            nextPlaylistRefresh = System.nanoTime() + 1_000_000_000L;
        }
    }

    @Override public void onEnable() {
        NoteBotTransport.setTracking(true);
        observedWallCheck = wallCheck.getValue();
        observedSongName = NbsSongLoader.normalizeName(selectedSong());
        selectionPending = false;
        sessionWorld = mc.world;
        sessionPlayer = mc.player;
        requestLoad(false);
    }

    @Override public void onDisable() {
        NoteBotTransport.setTracking(false);
        loader.cancel();
        selectionPending = false;
        resetSong();
    }

    @EventHandler public void onTick(TickEvent event) {
        if (event.getState() != Stage.PRE) return;
        if (sessionWorld != mc.world || sessionPlayer != mc.player) {
            sessionWorld = mc.world;
            sessionPlayer = mc.player;
            NoteBotTransport.invalidate();
            resetWorld();
            if (phase != Phase.LOADING && phase != Phase.ERROR) phase = Phase.IDLE;
        }
        if ((!pendingWrites.isEmpty() || tuningPos != null) && System.nanoTime() > writeDeadline) {
            fail("interaction was cancelled, replaced, delayed or not confirmed; rescan");
            return;
        }
        // 等待正在发送的调音完成，再按新的墙检设置重新扫描当前歌曲。
        if (current != null && observedWallCheck != wallCheck.getValue() && pendingWrites.isEmpty()
                && (tuningPos == null || tuningStateReceived && tuningAcknowledged)) {
            observedWallCheck = wallCheck.getValue();
            resetWorld();
            phase = Phase.IDLE;
        }
        String selected = NbsSongLoader.normalizeName(selectedSong());
        long now = System.nanoTime();
        if (!selected.equalsIgnoreCase(observedSongName)) {
            observedSongName = selected;
            songNameChangedAt = now;
            selectionPending = true;
            loader.cancel();
            resetSong();
        }
        if (selectionPending) {
            if (now - songNameChangedAt < SONG_CHANGE_DEBOUNCE_NANOS) return;
            selectionPending = false;
            requestLoad(false);
        }
        if (phase != Phase.LOADING) return;
        try {
            var loaded = loader.poll();
            if (loaded == null) return;
            current = loaded;
            selectSong(loaded.name());
            observedSongName = loaded.name();
            phase = Phase.IDLE;
            setSuffix(loaded.name());
            sendChat("NoteBot loaded " + loaded.name() + " (" + loaded.song().notes().size() + " notes)");
        } catch (IOException error) { fail(error.getMessage()); }
    }

    private void requestLoad(boolean next) {
        String previous = next && current != null ? current.name() : null;
        resetSong();
        loader.load(songDirectory(), NbsSongLoader.normalizeName(selectedSong()), previous);
        phase = Phase.LOADING;
    }

    @EventHandler(priority = -1000000)
    public void onRotation(RotationEvent event) {
        synchronizePose = false;
        if (current == null || phase == Phase.ERROR || mc.player == null || mc.world == null
                || mc.interactionManager == null || mc.getNetworkHandler() == null) return;
        var player = mc.player;
        if (player.getAbilities().creativeMode || player.isSpectator()) {
            fail("NoteBot requires survival or an adventure map that permits these interactions");
            return;
        }
        if (mc.currentScreen != null || player.currentScreenHandler != player.playerScreenHandler
                || mc.interactionManager.isBreakingBlock() || player.isUsingItem() || player.hasVehicle()
                || player.isDead() || mc.options.attackKey.isPressed() || mc.options.useKey.isPressed()
                || PacketOrderManager.rightClicking || PacketOrderManager.swap || BlinkUtils.blinking
                || lookAt.getValue() && (event.isDisableRotation() || !RotationUtils.accepted(ROTATION_PRIORITY))) return;
        if (!player.getMainHandStack().isEmpty()) { fail("NoteBot requires an empty main hand"); return; }
        if (!lookAt.getValue()) requestedRotation = null;
        updatePlayback(player);
        if (lookAt.getValue() && requestedRotation != null) {
            RotationUtils.setRotation(requestedRotation, ROTATION_PRIORITY);
        }
    }

    private void updatePlayback(ClientPlayerEntity player) {
        // Waiting for a write or tuning response must keep the last requested rotation.
        if (!pendingWrites.isEmpty()) return;
        if (lookAt.getValue()) {
            if (NoteBotTransport.position() == null || NoteBotTransport.rotation() == null) {
                synchronizePose = System.nanoTime() >= nextPrime;
                return;
            }
            // The previous written pose must still describe this eye position.
            if (NoteBotTransport.position().squaredDistanceTo(player.getPos()) > 1.0E-6) return;
        }
        if (phase == Phase.IDLE) {
            mapping = new NoteBlockMapping(player.getBlockPos(), radius.getValue().intValue(),
                    current.neededKeys(), autoTune.getValue(), wallCheck.getValue());
            phase = Phase.PREPARING;
        }
        switch (phase) {
            case PREPARING -> prepareLayout(player);
            case TUNING -> tune(player);
            case PLAYING -> play(player);
            default -> { }
        }
    }

    @EventHandler
    public void onMotion(MotionEvent event) {
        if (event.getPhase() != Stage.PRE || !synchronizePose) return;
        // Upgrade this tick's normal movement packet instead of sending a second movement.
        event.setForceFullPacket(true);
        synchronizePose = false;
        nextPrime = System.nanoTime() + 1_000_000_000L;
    }

    private void prepareLayout(ClientPlayerEntity player) {
        var prepared = mapping.step(player, mc.world);
        if (prepared == null) return;
        mapping = null;
        if (prepared.blocks().isEmpty()) { fail("no reachable note blocks match this song"); return; }
        layout = prepared;
        sendChat("NoteBot mapped " + layout.blocks().size() + "/" + current.neededKeys().size() + " notes");
        if (layout.tuning().isEmpty()) startPlayback(player);
        else { tuneIndex = 0; phase = Phase.TUNING; }
    }

    private void tune(ClientPlayerEntity player) {
        if (tuningPos != null) {
            if (!tuningStateReceived || !tuningAcknowledged) return;
            if (!mc.world.getBlockState(tuningPos).isOf(Blocks.NOTE_BLOCK)
                    || mc.world.getBlockState(tuningPos).get(NoteBlock.NOTE) != tuningPitch) {
                fail("server note pitch differs from the requested pitch; rescan"); return;
            }
            tuningPos = null;
            tuningSequence = -1;
        }
        var task = layout.tuning().get(tuneIndex);
        if (!validBlock(task.pos()) || !matchesInstrument(task.pos())) {
            fail("note block layout changed during tuning; rescan"); return;
        }
        int pitch = mc.world.getBlockState(task.pos()).get(NoteBlock.NOTE);
        if (pitch == task.targetPitch()) {
            if (++tuneIndex == layout.tuning().size()) startPlayback(player);
            return;
        }
        BlockHitResult hit = prepareHit(player, task.pos());
        if (hit == null) {
            if (!lookAt.getValue() || !aimAt(player, task.pos())) {
                fail("note block is obstructed or out of reach; rescan");
            }
            return;
        }
        mc.interactionManager.syncSelectedSlot();
        tuningPos = task.pos();
        tuningPitch = (pitch + 1) % 25;
        tuningStateReceived = false;
        tuningAcknowledged = false;
        writeDeadline = System.nanoTime() + RESPONSE_TIMEOUT;
        mc.interactionManager.sendSequencedPacket(mc.world, sequence -> {
            tuningSequence = sequence;
            var packet = new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, sequence);
            pendingWrites.add(packet);
            return packet;
        });
        swingHand();
    }

    @EventHandler public void onWritten(NoteBotTransport.Written event) {
        if (pendingWrites.remove(event.packet()) && !event.success()) fail("packet write failed; rescan");
    }

    @EventHandler public void onApplied(NoteBotTransport.Applied event) {
        if (event.packet() instanceof PlayerPositionLookS2CPacket) {
            resetWorld();
            if (phase != Phase.LOADING && phase != Phase.ERROR) phase = Phase.IDLE;
            return;
        }
        if (tuningPos == null) return;
        if (event.packet() instanceof BlockUpdateS2CPacket update) observeTuningState(update.getPos(), update.getState());
        if (event.packet() instanceof ChunkDeltaUpdateS2CPacket updates) updates.visitUpdates(this::observeTuningState);
        if (event.packet() instanceof PlayerActionResponseS2CPacket response && tuningSequence >= 0
                && response.sequence() >= tuningSequence) tuningAcknowledged = true;
    }

    private void observeTuningState(BlockPos pos, BlockState state) {
        if (pos.equals(tuningPos)) tuningStateReceived = state.isOf(Blocks.NOTE_BLOCK) && state.get(NoteBlock.NOTE) == tuningPitch;
    }

    private Rotation sentRotation() { return NoteBotTransport.rotation(); }

    private void play(ClientPlayerEntity player) {
        NbsSong song = current.song();
        boolean keepTime = lookAt.getValue() && keepTempo.getValue();
        // 保节拍只处理本次跨过的时间段，启用时也直接丢弃之前积压的音符。
        if (keepTime) skipNotesThrough(song, songPosition);
        songPosition += song.tempo() / 20.0;
        int targetTick = (int) Math.floor(songPosition);
        int inspected = 0;
        int played = 0;
        int playLimit = maxNotesPerTick.getValue().intValue();
        BlockPos playedBlock = null;
        while (noteCursor < song.notes().size() && inspected++ < MAX_NOTE_RECORDS_PER_TICK && played < playLimit) {
            NbsSong.Note note = song.notes().get(noteCursor);
            if (note.tick() > targetTick) break;
            BlockPos pos = layout.blocks().get(note.key());
            if (pos != null) {
                // 转头模式一 tick 只同步一个朝向；关闭后可按数量上限连续演奏多个盒子。
                if (lookAt.getValue() && playedBlock != null && !playedBlock.equals(pos)) {
                    if (!keepTime) break;
                    noteCursor++;
                    continue;
                }
                // 保节拍时检查同一时间段内其余音符，不被首个尚未瞄准的目标阻塞。
                if (!matchesKey(pos, note.key())) {
                    unavailableKeys.add(note.key());
                    noteCursor++;
                    continue;
                }
                BlockHitResult hit = prepareHit(player, pos);
                if (hit == null) {
                    // 朝向还没同步时按原节拍策略等待或跳过；实际不可用的盒子留到循环结束再重扫。
                    if (lookAt.getValue() && !keepTime && aimAt(player, pos)) return;
                    if (!keepTime || NoteBlockRaycast.target(player, mc.world, pos, wallCheck.getValue()) == null) {
                        unavailableKeys.add(note.key());
                    }
                } else {
                    if (!attackNoteBlock(hit)) {
                        fail("block interaction failed; rescan the note blocks");
                        return;
                    }
                    unavailableKeys.remove(note.key());
                    played++;
                    playedBlock = pos;
                }
            }
            noteCursor++;
        }
        // 达到数量或扫描预算后，本时间段剩余音符也过期，不留到后续 tick 补奏。
        if (keepTime) skipNotesThrough(song, songPosition);
        // 点击使用本 tick 开始时已同步的朝向，后续正常移动包提前瞄准下一音符。
        aimAtNextNote(player);
        // 最后一个音符发出后仍保留本 tick 朝向，下一 tick 再切歌清理旋转。
        if (played == 0 && noteCursor == song.notes().size() && targetTick > song.notes().getLast().tick()) {
            if (autoNext.getValue() && current.playlistSize() > 1) requestLoad(true);
            else if (shouldRescanLayout(player)) {
                resetWorld();
                phase = Phase.IDLE;
            } else startPlayback(player);
        }
    }

    private boolean shouldRescanLayout(ClientPlayerEntity player) {
        for (int key : unavailableKeys) {
            BlockPos pos = layout.blocks().get(key);
            if (!matchesKey(pos, key) || NoteBlockRaycast.target(player, mc.world, pos, wallCheck.getValue()) == null) {
                return true;
            }
        }
        return false;
    }

    private void skipNotesThrough(NbsSong song, double position) {
        // NBS 音符按时间排序，二分跳过积压，避免长和弦或运行中切换选项拖慢热路径。
        int low = noteCursor;
        int high = song.notes().size();
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (song.notes().get(middle).tick() <= position) low = middle + 1;
            else high = middle;
        }
        noteCursor = low;
    }

    // 仅转头模式要求已写入通道的朝向命中；两种模式都使用独立的墙检设置。
    private BlockHitResult prepareHit(ClientPlayerEntity player, BlockPos pos) {
        if (!lookAt.getValue()) return NoteBlockRaycast.target(player, mc.world, pos, wallCheck.getValue());
        Rotation sent = sentRotation();
        BlockHitResult hit = NoteBlockRaycast.hit(player, mc.world, pos, sent, wallCheck.getValue());
        if (hit != null) requestedRotation = sent;
        return hit;
    }

    private void aimAtNextNote(ClientPlayerEntity player) {
        if (!lookAt.getValue()) return;
        var notes = current.song().notes();
        int end = Math.min(notes.size(), noteCursor + MAX_LOOKAHEAD_NOTES);
        for (int i = noteCursor; i < end; i++) {
            int key = notes.get(i).key();
            BlockPos pos = layout.blocks().get(key);
            if (pos != null && matchesKey(pos, key) && aimAt(player, pos)) return;
        }
    }

    private boolean aimAt(ClientPlayerEntity player, BlockPos pos) {
        // 无法预瞄时保留当前旋转，由调用方决定跳过或报错。
        if (!mc.world.getBlockState(pos).isOf(Blocks.NOTE_BLOCK)
                || !player.canInteractWithBlockAt(pos, 0.0)) return false;
        Rotation target = RotationUtils.getRotationBetweenPoints(player.getEyePos(), Vec3d.ofCenter(pos));
        if (NoteBlockRaycast.hit(player, mc.world, pos, target, wallCheck.getValue()) == null) return false;
        Rotation sent = sentRotation();
        if (sent == null) sent = new Rotation(player.getYaw(), player.getPitch());
        float yaw = MathHelper.wrapDegrees(target.yaw - sent.yaw);
        float pitch = target.pitch - sent.pitch;
        float step = rotationSpeed.getValue().floatValue();
        requestedRotation = new Rotation(sent.yaw + MathHelper.clamp(yaw, -step, step),
                sent.pitch + MathHelper.clamp(pitch, -step, step));
        return true;
    }

    private boolean attackNoteBlock(BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        if (!validBlock(pos) || mc.player.getAbilities().creativeMode
                || !mc.player.getMainHandStack().isEmpty()
                || mc.player.isBlockBreakingRestricted(mc.world, pos, mc.interactionManager.getCurrentGameMode())
                || mc.world.getBlockState(pos).calcBlockBreakingDelta(mc.player, mc.world, pos) >= 1.0F) return false;
        mc.interactionManager.syncSelectedSlot();
        writeDeadline = System.nanoTime() + RESPONSE_TIMEOUT;
        mc.interactionManager.sendSequencedPacket(mc.world, sequence -> {
            var packet = new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, pos, hit.getSide(), sequence);
            pendingWrites.add(packet);
            return packet;
        });
        swingHand();
        sendTracked(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.ABORT_DESTROY_BLOCK, pos, hit.getSide()));
        return true;
    }

    private void swingHand() {
        // 1.21.4 has HandSwing, not 26.3's ServerboundPunch. Always preserve the protocol action.
        if (swing.getValue()) mc.player.swingHand(Hand.MAIN_HAND);
        else sendTracked(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }

    private void sendTracked(Packet<?> packet) {
        pendingWrites.add(packet);
        mc.getNetworkHandler().sendPacket(packet);
    }

    private boolean validBlock(BlockPos pos) {
        return mc.world.getBlockState(pos).isOf(Blocks.NOTE_BLOCK) && mc.world.getBlockState(pos.up()).isAir()
                && mc.world.getWorldBorder().contains(pos) && mc.player.canInteractWithBlockAt(pos, 0.0);
    }

    private boolean matchesInstrument(BlockPos pos) {
        for (var entry : layout.blocks().entrySet()) {
            if (entry.getValue().equals(pos)) return NoteBlockMapping.instrument(entry.getKey()) == mc.world.getBlockState(pos).get(NoteBlock.INSTRUMENT);
        }
        return false;
    }

    private boolean matchesKey(BlockPos pos, int key) {
        return validBlock(pos) && NoteBlockMapping.instrument(key) == mc.world.getBlockState(pos).get(NoteBlock.INSTRUMENT)
                && mc.world.getBlockState(pos).get(NoteBlock.NOTE) == (key & 255);
    }

    private void startPlayback(ClientPlayerEntity player) {
        unavailableKeys.clear();
        noteCursor = 0;
        songPosition = -1.0;
        phase = Phase.PLAYING;
        aimAtNextNote(player);
    }

    private void fail(String message) {
        loader.cancel();
        resetWorld();
        phase = Phase.ERROR;
        setSuffix("Error");
        sendChatError("NoteBot: " + message);
    }

    private void resetSong() {
        resetWorld();
        current = null;
        phase = Phase.IDLE;
        setSuffix("");
    }

    private void resetWorld() {
        mapping = null;
        layout = null;
        tuneIndex = 0;
        noteCursor = 0;
        songPosition = -1.0;
        requestedRotation = null;
        synchronizePose = false;
        nextPrime = 0;
        pendingWrites.clear();
        unavailableKeys.clear();
        tuningPos = null;
        tuningSequence = -1;
    }

    public static Path songDirectory() { return Southside.DIRECTORY.toPath().resolve("notebot"); }
    private enum Phase { IDLE, LOADING, PREPARING, TUNING, PLAYING, ERROR }
}
