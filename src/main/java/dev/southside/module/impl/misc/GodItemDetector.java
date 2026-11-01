package dev.southside.module.impl.misc;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.gui.animations.EaseInOutQuad;
import cc.polyfrost.oneconfig.renderer.asset.Icon;
import cc.polyfrost.oneconfig.utils.Notifications;
import dev.southside.Southside;
import dev.southside.event.PacketDirection;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.TickEvent;
import cc.polyfrost.oneconfig.utils.gui.OneUIScreen;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.client.Notification;
import dev.southside.orbit.EventHandler;
import dev.southside.player.FakePlayerEntity;
import dev.southside.utils.combat.TargetFilter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;

public class GodItemDetector extends Module {
    public static final Set<Entity> godAxeEntities = new HashSet<>();
    public static final Set<Entity> maceEntities = new HashSet<>();
    public static final Set<Entity> endCrystalEntities = new HashSet<>();
    public static final Set<Entity> godAppleEntities = new HashSet<>();
    public static final Set<Entity> knockbackBallEntities = new HashSet<>();

    public final Dropdown godItemTags = new Dropdown("God Item Tags",
            new String[]{"Disabled", "NameTag", "Detector", "Both"},
            "Select which module renders God item tags", 4, 1);

    private final Set<UUID> detectedUuids = new HashSet<>();
    private final Map<UUID, String> lastHeldItems = new HashMap<>();

    public GodItemDetector() {
        super(Category.Misc, "GodItemDetector", "防止被黑客偷袭，，，");
    }

    public static GodItemDetector getInstance() {
        if (Southside.INSTANCE == null || Southside.INSTANCE.getModuleManager() == null) {
            return null;
        }
        try {
            return Southside.INSTANCE.getModuleManager().getModuleByClass(GodItemDetector.class);
        } catch (NoSuchElementException ignored) {
            return null;
        }
    }

    public static boolean hasKnockbackBall(Entity entity) {
        GodItemDetector detector = getInstance();
        return detector != null && detector.isEnabled() && knockbackBallEntities.contains(entity);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.world == null || mc.player == null) {
            return;
        }
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || living == mc.player
                    || entity instanceof FakePlayerEntity || !TargetFilter.isTargetTypeEnabled(entity)) {
                continue;
            }
            UUID uuid = living.getUuid();
            ItemStack mainHand = living.getMainHandStack();
            ItemStack offHand = living.getOffHandStack();
            String heldItems = itemSignature(mainHand) + "|" + itemSignature(offHand);
            if (!heldItems.equals(lastHeldItems.get(uuid))) {
                detectedUuids.remove(uuid);
                lastHeldItems.put(uuid, heldItems);
            }
            checkGodItem(living, mainHand, false);
            checkGodItem(living, offHand, true);
        }
    }

    private static String itemSignature(ItemStack stack) {
        return stack.isEmpty() ? "" : stack.getItem().toString() + stack.getComponents();
    }

    private static String displayName(Entity entity) {
        return entity instanceof PlayerEntity player && player.getGameProfile() != null
                ? player.getGameProfile().getName() : entity.getDisplayName().getString();
    }

    private void checkGodItem(LivingEntity entity, ItemStack stack, boolean offhand) {
        if (stack.isEmpty() || detectedUuids.contains(entity.getUuid())) {
            return;
        }
        Set<Entity> holders;
        String title;
        if (stack.isOf(Items.GOLDEN_AXE) && stack.getComponents().toString().contains("一刀999!")) {
            holders = godAxeEntities;
            title = "GodAxe Detected!";
        } else if (stack.isOf(Items.MACE)) {
            holders = maceEntities;
            title = "Mace Detected!";
        } else if (stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
            holders = godAppleEntities;
            title = "AppleCare+ Detected!";
        } else if (stack.isOf(Items.END_CRYSTAL)) {
            holders = endCrystalEntities;
            title = "EndCrystal Detected!";
        } else if (stack.isOf(Items.SLIME_BALL) && !stack.contains(DataComponentTypes.CUSTOM_NAME)) {
            holders = knockbackBallEntities;
            title = "KBBall Detected!";
        } else {
            return;
        }
        holders.add(entity);
        detectedUuids.add(entity.getUuid());
        showNotification(title, displayName(entity) + " has " + stack.getName().getString()
                + (offhand ? " on offhand" : ""), Notification.iconWarn);
    }

    private static void showNotification(String title, String message, Icon icon) {
        if (mc.world == null && !(mc.currentScreen instanceof OneUIScreen)) {
            return;
        }
        EaseInOutQuad animation = new EaseInOutQuad(4000, 0.0F, 1.0F, false);
        Notifications.INSTANCE.send(title, message, icon, 4000.0F, () -> Notification.getAnimationProgress(animation));
    }

    @EventHandler
    public void onPacket(PacketEvent event) {
        if (event.getDirection() != PacketDirection.RECEIVE || mc.world == null
                || !(event.getPacket() instanceof EntityAnimationS2CPacket animation)
                || animation.getAnimationId() != 0) {
            return;
        }
        Entity entity = mc.world.getEntityById(animation.getEntityId());
        if (entity == null || !godAxeEntities.remove(entity)) {
            return;
        }
        detectedUuids.remove(entity.getUuid());
        lastHeldItems.remove(entity.getUuid());
        showNotification("GodAxe Consumed!", displayName(entity) + "'s GodAxe has been used up!", Notification.iconInfo);
    }

    private void clearState() {
        godAxeEntities.clear();
        maceEntities.clear();
        endCrystalEntities.clear();
        godAppleEntities.clear();
        knockbackBallEntities.clear();
        detectedUuids.clear();
        lastHeldItems.clear();
    }

    @EventHandler
    public void onSetWorld(SetWorldEvent event) {
        clearState();
    }

    @Override
    public void onDisable() {
        clearState();
        super.onDisable();
    }

    public enum DetectionSource {
        NAMETAG, DETECTOR
    }

    public enum GodItemTagMode {
        DISABLED, NAMETAG, DETECTOR, BOTH
    }
}
