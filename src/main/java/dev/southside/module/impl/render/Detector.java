package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Font;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import dev.southside.Southside;
import dev.southside.event.events.Render2DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.misc.GodItemDetector;
import dev.southside.module.impl.misc.HackerDetector;
import dev.southside.orbit.EventHandler;
import dev.southside.player.FakePlayerEntity;
import dev.southside.render.nanovg.NanoVgPainter;
import dev.southside.utils.EnchantmentUtil;
import dev.southside.utils.render.WorldToScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class Detector extends Module {
   private static final List<EquipmentSlot> ARMOR_SLOTS = List.of(
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
   private static final Font FONT = Fonts.REGULAR;
   private static final Map<RegistryEntry<StatusEffect>, String> EFFECT_NAMES = Map.of(
      StatusEffects.SPEED, "Spd", StatusEffects.STRENGTH, "Str", StatusEffects.RESISTANCE, "Res",
      StatusEffects.REGENERATION, "Reg", StatusEffects.FIRE_RESISTANCE, "FRes",
      StatusEffects.ABSORPTION, "Abs", StatusEffects.INVISIBILITY, "Inv",
      StatusEffects.JUMP_BOOST, "Jump", StatusEffects.SLOWNESS, "Slow", StatusEffects.WEAKNESS, "Weak");
   public final Switch distanceScale = new Switch("Distance Scale", false);
   public final Switch customScale = new Switch("Custom Scale", false);
   public final Slider scale = new Slider("Scale", 1.0F, 0.1F, 10.0F, 0.1F);
   public final Switch respectTargets = new Switch("Respect Targets", true);
   public final Switch showDistance = new Switch("Show Distance", true);
   public final Switch showProtection = new Switch("Show Protection", true);
   public final Switch showPotions = new Switch("Show Potions", true);
   public final Slider range = new Slider("Range", 40.0, 5.0, 120.0, 1.0);
   public final Slider offsetY = new Slider("Offset Y", 0.0, -60.0, 120.0, 1.0);

   public Detector() {
      super(Category.Render, "Detector", "在玩家脚底显示状态监控");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      hideIf(customScale.getLabel(), distanceScale::getValue);
      hideIf(scale.getLabel(), () -> !customScale.getValue() || distanceScale.getValue());
   }

   @EventHandler
   public void onRender(Render2DEvent event) {
      if (mc.player == null || mc.world == null) {
         return;
      }
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      renderer.setupAndDraw(true, context -> {
         for (PlayerEntity player : mc.world.getPlayers()) {
            if (shouldDisplay(player) && mc.player.distanceTo(player) <= range.getValue().floatValue()) {
               drawPlayerInfo(renderer, context, player, event.getTickDelta());
            }
         }
      });
   }

   private boolean shouldDisplay(PlayerEntity player) {
      return player != mc.player && player.isAlive() && !player.isSpectator()
         && (!respectTargets.getValue() || !(player instanceof FakePlayerEntity) && Targets.targets.players.getValue());
   }

   private void drawPlayerInfo(NanoVGHelper renderer, long context, PlayerEntity player, float tickDelta) {
      Vec3d feet = player.getLerpedPos(tickDelta).add(0.0, 0.05, 0.0);
      Vec2f screen = WorldToScreen.getBoxScreenCenter(feet.x, feet.y, feet.z, 0.0, 0.0);
      if (screen == null) {
         return;
      }
      List<String> lines = buildInfoLines(player);
      if (lines.isEmpty()) {
         return;
      }
      float fontSize = 11.0F;
      float lineSpacing = renderer.getTextHeight(context, fontSize, FONT) + 2.0F;
      float textWidth = 0.0F;
      for (String line : lines) {
         textWidth = Math.max(textWidth, renderer.getTextWidth(context, line, fontSize, FONT));
      }
      float width = textWidth + 18.0F;
      float height = lineSpacing * lines.size() + 12.0F;
      float left = screen.x - width / 2.0F;
      float top = screen.y + offsetY.getValue().floatValue() - height;
      double distance = mc.gameRenderer.getCamera().getPos().distanceTo(player.getLerpedPos(tickDelta));
      float renderScale = customScale.getValue() ? (float)scale.asDouble()
         : distanceScale.getValue() ? (float)Math.max(0.5, 1.0 - distance * 0.01) : 1.0F;
      NanoVgPainter.scale(screen.x, screen.y, renderScale);
      try {
         renderer.drawRoundedRect(context, left, top, width, height, 0x4C000000, 7.5F);
         float y = top + 8.0F;
         for (String line : lines) {
            renderer.drawRawTextWithFormatting(context, line, left + 9.0F, y, -1, fontSize, FONT);
            y += lineSpacing;
         }
      } finally {
         NanoVgPainter.restore();
      }
   }

   private List<String> buildInfoLines(PlayerEntity player) {
      List<String> lines = new ArrayList<>();
      List<String> threats = getThreatTags(player);
      if (!threats.isEmpty()) {
         lines.add(String.join(" ", threats));
      }
      if (showDistance.getValue()) {
         lines.add(Formatting.GRAY + "Dist " + Formatting.WHITE + String.format("%.1fm", mc.player.distanceTo(player)));
      }
      if (showProtection.getValue()) {
         lines.add(formatProtection(player));
         int sharpness = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, player.getMainHandStack());
         if (!player.getMainHandStack().isEmpty() && sharpness > 0) {
            Formatting color = sharpness >= 5 ? Formatting.RED : sharpness >= 3 ? Formatting.YELLOW : Formatting.WHITE;
            lines.add(Formatting.GRAY + "Sharp " + color + sharpness);
         }
      }
      if (showPotions.getValue() && !player.getStatusEffects().isEmpty()) {
         List<String> effects = new ArrayList<>();
         for (StatusEffectInstance effect : player.getStatusEffects()) {
            String name = EFFECT_NAMES.get(effect.getEffectType());
            if (name == null) {
               String fullName = effect.getEffectType().value().getName().getString();
               name = fullName.length() > 4 ? fullName.substring(0, 3) : fullName;
            }
            int level = effect.getAmplifier() + 1;
            effects.add(level > 1 ? name + level : name);
         }
         lines.add(Formatting.AQUA + String.join(" ", effects));
      }
      return lines;
   }

   private String formatProtection(PlayerEntity player) {
      boolean hasArmor = false;
      int maximumLevel = 0;
      for (EquipmentSlot slot : ARMOR_SLOTS) {
         ItemStack armor = player.getEquippedStack(slot);
         if (!armor.isEmpty()) {
            hasArmor = true;
            maximumLevel = Math.max(maximumLevel, EnchantmentUtil.getLevel(Enchantments.PROTECTION, armor));
         }
      }
      if (!hasArmor) {
         return Formatting.GRAY + "Prot " + Formatting.RED + "None";
      }
      Formatting color = maximumLevel >= 4 ? Formatting.RED : maximumLevel >= 2 ? Formatting.YELLOW : Formatting.GREEN;
      return Formatting.GRAY + "Prot " + color + maximumLevel;
   }

   private List<String> getThreatTags(PlayerEntity player) {
      List<String> tags = new ArrayList<>();
      HackerDetector hackerDetector = Southside.INSTANCE.getModuleManager().getModuleByClass(HackerDetector.class);
      if (hackerDetector.isEnabled() && hackerDetector.isFlaggedHacker(player)) {
         tags.add(Formatting.DARK_RED + "[Hacker]" + Formatting.RESET);
      }
      GodItemDetector detector = GodItemDetector.getInstance();
      if (detector == null || !detector.isEnabled()) {
         return tags;
      }
      GodItemDetector.GodItemTagMode mode = GodItemDetector.GodItemTagMode.values()[detector.godItemTags.getValue()];
      if (mode != GodItemDetector.GodItemTagMode.BOTH && mode != GodItemDetector.GodItemTagMode.DETECTOR) {
         return tags;
      }
      if (GodItemDetector.godAxeEntities.contains(player)) {
         tags.add(Formatting.GOLD + "[GodAxe]" + Formatting.RESET);
      }
      if (GodItemDetector.maceEntities.contains(player)) {
         tags.add(Formatting.YELLOW + "[Mace]" + Formatting.RESET);
      }
      if (GodItemDetector.endCrystalEntities.contains(player)) {
         tags.add(Formatting.DARK_PURPLE + "[Crystal]" + Formatting.RESET);
      }
      if (GodItemDetector.godAppleEntities.contains(player)) {
         tags.add(Formatting.LIGHT_PURPLE + "[GApple]" + Formatting.RESET);
      }
      return tags;
   }
}
