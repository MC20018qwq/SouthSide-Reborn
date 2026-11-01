package dev.southside.module.impl.misc;

import cc.polyfrost.oneconfig.gui.animations.EaseInOutQuad;
import cc.polyfrost.oneconfig.utils.Notifications;
import dev.southside.Southside;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.client.Notification;
import dev.southside.orbit.EventHandler;
import dev.southside.player.FakePlayerEntity;
import dev.southside.utils.combat.TargetFilter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;

public class MurderFinder extends Module {
    private static final Set<Entity> murdererEntities = new HashSet<>();
    private final Set<UUID> detectedUuids = new HashSet<>();
    private final Map<UUID, String> lastHeldItems = new HashMap<>();

    public MurderFinder() {
        super(Category.Misc, "MurderFinder", "Finds players who are murdering you.");
    }

    public static boolean isMurderer(Entity entity) {
        return Southside.INSTANCE.getModuleManager().getModuleByClass(MurderFinder.class).isEnabled()
                && murdererEntities.contains(entity);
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
            checkMurderItem(living, mainHand);
            checkMurderItem(living, offHand);
        }
    }

    private static String itemSignature(ItemStack stack) {
        return stack.isEmpty() ? "" : stack.getItem().toString() + stack.getComponents();
    }

    private void checkMurderItem(LivingEntity entity, ItemStack stack) {
        if (stack.isEmpty() || detectedUuids.contains(entity.getUuid()) || !(stack.getItem() instanceof SwordItem)) {
            return;
        }
        murdererEntities.add(entity);
        detectedUuids.add(entity.getUuid());
        String name = entity instanceof PlayerEntity player && player.getGameProfile() != null
                ? player.getGameProfile().getName() : entity.getDisplayName().getString();
        EaseInOutQuad animation = new EaseInOutQuad(4000, 0.0F, 1.0F, false);
        Notifications.INSTANCE.send("Murder Finder!", name + " is Murder", Notification.iconWarn,
                4000.0F, () -> Notification.getAnimationProgress(animation));
    }

    private void clearState() {
        murdererEntities.clear();
        detectedUuids.clear();
        lastHeldItems.clear();
    }

    @Override
    public void onDisable() {
        clearState();
        super.onDisable();
    }

    @EventHandler
    public void onSetWorld(SetWorldEvent event) {
        clearState();
    }
}
