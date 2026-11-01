package dev.southside.module.impl.misc;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.utils.ChatUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public class BundleDupe extends Module {
    public final Slider actionDelay = new Slider("AP Delay", 30, 10, 100, 1);
    public final Slider batchDelay = new Slider("APB Delay", 20, 10, 100, 1);
    public final Slider packetCount = new Slider("Packet Count", 20, 5, 50, 1);
    public final Switch enableSounds = new Switch("Enable Sounds", false);

    private volatile DupeSession activeSession;

    public BundleDupe() {
        super(Category.Misc, "Bundle Dupe", "Duplicates items using bundles");
    }

    @Override
    public void onEnable() {
        if (activeSession != null) {
            ChatUtils.info("Bundle dupe already started");
            setEnabled(false);
            return;
        }
        String error = startupError();
        if (error != null) {
            ChatUtils.sendError(Text.literal(error));
            setEnabled(false);
            return;
        }
        DupeSession session = new DupeSession(mc.player, mc.player.currentScreenHandler, mc.getNetworkHandler());
        activeSession = session;
        session.start();
    }

    private String startupError() {
        if (mc.player == null) {
            return "Player is null";
        }
        if (mc.player.currentScreenHandler == null) {
            return "Screen handler is null";
        }
        if (mc.getNetworkHandler() == null) {
            return "Player or screen handler is null";
        }
        return mc.player.getInventory().getStack(0).isOf(Items.BUNDLE) ? null : "First item must be a bundle";
    }

    @Override
    public void onDisable() {
        DupeSession session = activeSession;
        activeSession = null;
        if (session != null) {
            session.interrupt();
        }
    }

    private final class DupeSession extends Thread {
        private final ClientPlayerEntity player;
        private final ScreenHandler screenHandler;
        private final ClientPlayNetworkHandler network;
        private final Int2ObjectOpenHashMap<ItemStack> changedStacks = new Int2ObjectOpenHashMap<>();

        private DupeSession(ClientPlayerEntity player, ScreenHandler screenHandler, ClientPlayNetworkHandler network) {
            super("Southside-BundleDupe");
            this.player = player;
            this.screenHandler = screenHandler;
            this.network = network;
            setDaemon(true);
        }

        private boolean isCurrentSession() {
            return activeSession == this && !isInterrupted()
                    && mc.player == player && mc.getNetworkHandler() == network;
        }

        private void sendClick(int revision, int slot, int button, ItemStack stack) {
            network.sendPacket(new ClickSlotC2SPacket(
                    screenHandler.syncId, revision, slot, button, SlotActionType.PICKUP, stack, changedStacks));
        }

        private ItemStack firstHotbarStack() {
            return player.getInventory().getStack(0);
        }

        @Override
        public void run() {
            mc.execute(() -> ChatUtils.info("Bundle dupe started"));
            try {
                while (isCurrentSession()) {
                    sendClick(0, 36, 1, firstHotbarStack().copy());
                    for (int index = 0; index < packetCount.getValue().intValue() && isCurrentSession(); index++) {
                        sendClick(screenHandler.getRevision(), 36, -1, ItemStack.EMPTY);
                    }
                    Thread.sleep(actionDelay.getValue().intValue());
                    if (!isCurrentSession()) {
                        break;
                    }
                    sendClick(0, 36, 0, firstHotbarStack().copy());
                    Thread.sleep(batchDelay.getValue().intValue());
                    if (!isCurrentSession()) {
                        break;
                    }
                    ItemStack stack = firstHotbarStack();
                    if (!stack.isOf(Items.BUNDLE) && !stack.isEmpty()) {
                        if (enableSounds.getValue()) {
                            mc.execute(() -> {
                                if (mc.player == player) {
                                    player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
                                }
                            });
                        }
                        mc.execute(() -> ChatUtils.info("Duping items..."));
                        sendClick(0, 36, 1, firstHotbarStack().copy());
                        Thread.sleep(50L);
                        if (!isCurrentSession()) {
                            break;
                        }
                        sendClick(0, -999, 0, firstHotbarStack().copy());
                        Thread.sleep(50L);
                    }
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } catch (Exception exception) {
                mc.execute(() -> ChatUtils.sendError(Text.literal("Bundle dupe error: " + exception.getMessage())));
            } finally {
                mc.execute(() -> {
                    if (activeSession == this) {
                        activeSession = null;
                    }
                    ChatUtils.info("Bundle dupe stopped");
                });
            }
        }
    }
}
