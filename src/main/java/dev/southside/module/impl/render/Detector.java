package dev.southside.module.impl.render;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.gui.render.Font;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.misc.GodItemDetector;
import dev.southside.module.impl.misc.HackerDetector;
import dev.southside.player.FakePlayerEntity;
import dev.southside.render.nanovg.NanoVgPainter;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.EnchantmentUtil;
import dev.southside.util.render.WorldToScreen;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class Detector extends Module {
   public static final EquipmentSlot[] EQUIPMENT_SLOT_ARRAY = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };
   public static final Font font = FontRegistry.interRegular;
   public final BooleanSetting distanceScale = new BooleanSetting("Distance Scale", false);
   public final BooleanSetting customScale = new BooleanSetting("Custom Scale", false);
   public final NumberSetting scale = new NumberSetting("Scale", 1.0F, 0.1F, 20288, 6821, 10986, 10.0F, 0.1F);
   public final BooleanSetting respectTargets = new BooleanSetting("Respect Targets", true);
   public final BooleanSetting showDistance = new BooleanSetting("Show Distance", true);
   public final BooleanSetting showProtection = new BooleanSetting("Show Protection", true);
   public final BooleanSetting showPotions = new BooleanSetting("Show Potions", true);
   public final NumberSetting range = new NumberSetting("Range", 40.0, 5.0, 20288, 6821, 10986, 120.0, 1.0);
   public final NumberSetting offsetY = new NumberSetting("Offset Y", 0.0, -60.0, 20288, 6821, 10986, 120.0, 1.0);
   public static final Map<RegistryEntry<StatusEffect>, String> effectAbbreviations;
   public static final String[] STRING_ARRAY = new String[]{
      "Show Distance",
      "Range",
      "Detector",
      "[Crystal]",
      "Spd",
      "Prot ",
      "Inv",
      "Weak",
      "Jump",
      "Reg",
      "Custom Scale",
      "FRes",
      "Str",
      "Show Potions",
      "Sharp ",
      "%.1fm",
      "[Mace]",
      "Distance Scale",
      "None",
      "Scale",
      "Offset Y",
      "[Hacker]",
      "Res",
      "在玩家脚底显示状态监控",
      "[GodAxe]",
      "[GApple]",
      "Dist ",
      "Abs",
      "Show Protection",
      "Prot ",
      "Slow",
      "Respect Targets"
   };

   public List getThreatTags(PlayerEntity playerEntity) {
      NoRender.getConfigurables();
      ArrayList arrayList = new ArrayList();
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<HackerDetector> clazz = HackerDetector.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      HackerDetector hackerDetector = (HackerDetector)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      if (hackerDetector.isEnabled() && hackerDetector.isFlaggedHacker(playerEntity)) {
         arrayList.add(Formatting.DARK_RED + "[Hacker]" + Formatting.RESET);
      }

      GodItemDetector.DetectionSource detectionSource = GodItemDetector.DetectionSource.DETECTOR;
      GodItemDetector.DetectionSource detectionSource2 = detectionSource;
      GodItemDetector godItemDetector = GodItemDetector.getInstance();
      boolean flag;
      if (godItemDetector != null && godItemDetector.isEnabled()) {
         GodItemDetector.GodItemTagMode godItemTagMode = GodItemDetector.GodItemTagMode.values()[godItemDetector.godItemTags.getValue()];
         if (godItemTagMode != GodItemDetector.GodItemTagMode.BOTH
            && (godItemTagMode != GodItemDetector.GodItemTagMode.NAMETAG || detectionSource2 != GodItemDetector.DetectionSource.NAMETAG)
            && (godItemTagMode != GodItemDetector.GodItemTagMode.DETECTOR || detectionSource2 != GodItemDetector.DetectionSource.DETECTOR)) {
            flag = false;
         } else {
            flag = true;
         }
      } else {
         flag = false;
      }

      if (!flag) {
         return arrayList;
      } else {
         Entity entity = playerEntity;
         godItemDetector = GodItemDetector.getInstance();
         boolean flag2;
         if (godItemDetector != null && godItemDetector.isEnabled() && GodItemDetector.godAxeEntities.contains(entity)) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         if (flag2) {
            arrayList.add(Formatting.GOLD + "[GodAxe]" + Formatting.RESET);
         }

         Entity entity2 = playerEntity;
         godItemDetector = GodItemDetector.getInstance();
         boolean flag3;
         if (godItemDetector != null && godItemDetector.isEnabled() && GodItemDetector.maceEntities.contains(entity2)) {
            flag3 = true;
         } else {
            flag3 = false;
         }

         if (flag3) {
            arrayList.add(Formatting.YELLOW + "[Mace]" + Formatting.RESET);
         }

         entity2 = playerEntity;
         godItemDetector = GodItemDetector.getInstance();
         boolean flag4;
         if (godItemDetector != null && godItemDetector.isEnabled() && GodItemDetector.endCrystalEntities.contains(entity2)) {
            flag4 = true;
         } else {
            flag4 = false;
         }

         if (flag4) {
            arrayList.add(Formatting.DARK_PURPLE + "[Crystal]" + Formatting.RESET);
         }

         entity2 = playerEntity;
         godItemDetector = GodItemDetector.getInstance();
         boolean flag5;
         if (godItemDetector != null && godItemDetector.isEnabled() && GodItemDetector.godAppleEntities.contains(entity2)) {
            flag5 = true;
         } else {
            flag5 = false;
         }

         if (flag5) {
            arrayList.add(Formatting.LIGHT_PURPLE + "[GApple]" + Formatting.RESET);
         }

         return arrayList;
      }
   }

   public Detector() {
      super(Category.Render, "Detector", "在玩家脚底显示状态监控");
   }

   public String formatStatusEffects(PlayerEntity playerEntity) {
      NoRender.getConfigurables();
      Collection<StatusEffectInstance> statusEffectInstances = playerEntity.getStatusEffects();
      if (statusEffectInstances.isEmpty()) {
         return null;
      } else {
         ArrayList arrayList = new ArrayList();

         for (StatusEffectInstance statusEffectInstance : statusEffectInstances) {
            String str = effectAbbreviations.getOrDefault(statusEffectInstance.getEffectType(), null);
            if (str == null) {
               String string = statusEffectInstance.getEffectType().value().getName().getString();
               String str2;
               if (string.length() > 4) {
                  str2 = string.substring(0, 3);
               } else {
                  str2 = string;
               }

               str = str2;
            }

            int n = statusEffectInstance.getAmplifier() + 1;
            String str3;
            if (n > 1) {
               str3 = str + n;
            } else {
               str3 = str;
            }

            arrayList.add(str3);
         }

         return Formatting.AQUA + String.join(" ", arrayList);
      }
   }

   static {
      String[] strs = STRING_ARRAY;
      effectAbbreviations = Map.of(
         StatusEffects.SPEED,
         strs[4],
         StatusEffects.STRENGTH,
         strs[12],
         StatusEffects.RESISTANCE,
         strs[22],
         StatusEffects.REGENERATION,
         strs[9],
         StatusEffects.FIRE_RESISTANCE,
         strs[11],
         StatusEffects.ABSORPTION,
         strs[27],
         StatusEffects.INVISIBILITY,
         strs[6],
         StatusEffects.JUMP_BOOST,
         strs[8],
         StatusEffects.SLOWNESS,
         strs[30],
         StatusEffects.WEAKNESS,
         strs[7]
      );
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.customScale.getName(), this.distanceScale::getValue);
      this.addOptionVisibilitySupplier(24850799458744L, this.scale.getName(), this::isScaleSettingEnabled);
   }

   public String formatSharpness(PlayerEntity playerEntity) {
      ItemStack mainHandStack = playerEntity.getMainHandStack();
      if (mainHandStack.isEmpty()) {
         return null;
      } else {
         int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, mainHandStack);
         if (level <= 0) {
            return null;
         } else {
            Formatting formatting;
            if (level >= 5) {
               formatting = Formatting.RED;
            } else if (level >= 3) {
               formatting = Formatting.YELLOW;
            } else {
               formatting = Formatting.WHITE;
            }

            String str = String.valueOf(Formatting.GRAY);
            String str2 = String.valueOf(formatting);
            return str + "Sharp " + str2 + level;
         }
      }
   }

   public float measureMaxTextWidth(NanoVGRenderer nanoVGRenderer, long l, List<String> strings, float f) {
      float f2 = 0.0F;

      for (String str : strings) {
         f2 = Math.max(f2, nanoVGRenderer.getTextWidth(l, str, f, font));
      }

      return f2;
   }

   public Vec2f projectFeetToScreen(PlayerEntity playerEntity, float f) {
      Vec3d vec3d = playerEntity.getLerpedPos(f).add(0.0, 0.05, 0.0);
      double d = vec3d.x;
      double d2 = vec3d.y;
      double d3 = vec3d.z;
      return WorldToScreen.getBoxScreenCenter(d, d2, d3, 0.0, 0.0);
   }

   public void drawInfoBackground(NanoVGRenderer nanoVGRenderer, long l, float f, float f2, float f3, float f4) {
      nanoVGRenderer.drawRoundedRect(l, f, f2, f3, 51467338689617L, f4, new Color(0, 0, 0, 76).getRGB(), 7.5F);
   }

   public boolean shouldDisplayPlayer(PlayerEntity playerEntity) {
      if (playerEntity == null || playerEntity == Module.minecraftClient.player) {
         return false;
      } else if (playerEntity.isAlive() && !playerEntity.isSpectator()) {
         if (this.respectTargets.getValue()) {
            LivingEntity livingEntity = playerEntity;
            boolean flag;
            if (livingEntity != null && !(livingEntity instanceof FakePlayerEntity)) {
               Targets targets = Targets.targets;
               if (livingEntity instanceof PlayerEntity) {
                  flag = targets.players.getValue();
               } else if (livingEntity instanceof MobEntity && !(livingEntity instanceof VillagerEntity) && !(livingEntity instanceof AnimalEntity)) {
                  flag = targets.mobs.getValue();
               } else if (livingEntity instanceof VillagerEntity) {
                  flag = targets.villagers.getValue();
               } else if (livingEntity instanceof AnimalEntity) {
                  flag = targets.animals.getValue();
               } else {
                  flag = false;
               }
            } else {
               flag = false;
            }

            if (!flag) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public String getSlotAbbreviation(EquipmentSlot equipmentSlot) {
      return switch (equipmentSlot) {
         case HEAD -> "H";
         case CHEST -> "C";
         case LEGS -> "L";
         case FEET -> "B";
         default -> "?";
      };
   }

   public String formatProtection(PlayerEntity playerEntity) {
      int n = 0;
      boolean flag = false;

      for (EquipmentSlot equipmentSlot : EQUIPMENT_SLOT_ARRAY) {
         ItemStack equippedStack = playerEntity.getEquippedStack(equipmentSlot);
         if (!equippedStack.isEmpty()) {
            flag = true;
            int level = EnchantmentUtil.getLevel(Enchantments.PROTECTION, equippedStack);
            if (level > n) {
               n = level;
            }
         }
      }

      if (!flag) {
         return Formatting.GRAY + "Prot " + Formatting.RED + "None";
      } else {
         Formatting formatting;
         if (n >= 4) {
            formatting = Formatting.RED;
         } else if (n >= 2) {
            formatting = Formatting.YELLOW;
         } else {
            formatting = Formatting.GREEN;
         }

         String str = String.valueOf(Formatting.GRAY);
         String str2 = String.valueOf(formatting);
         return str + "Prot " + str2 + n;
      }
   }

   public Boolean isScaleSettingEnabled() {
      boolean flag;
      if (this.customScale.getValue() && !this.distanceScale.getValue()) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public double computeDistanceScale(PlayerEntity playerEntity, float f) {
      double d = Module.minecraftClient.gameRenderer.getCamera().getPos().distanceTo(playerEntity.getLerpedPos(f));
      return MathHelper.clamp(1.0 - d * 0.01, 0.5, 2.147483647E9);
   }

   public List<String> buildInfoLines(PlayerEntity playerEntity) {
      ArrayList<String> strings = new ArrayList<>();
      List threatTags = this.getThreatTags(playerEntity);
      if (!threatTags.isEmpty()) {
         strings.add(String.join(" ", threatTags));
      }

      if (this.showDistance.getValue()) {
         String str = String.valueOf(Formatting.GRAY);
         String str2 = String.valueOf(Formatting.WHITE);
         String str3 = String.format("%.1fm", Module.minecraftClient.player.distanceTo(playerEntity));
         String str4 = str2;
         strings.add(str + "Dist " + str4 + str3);
      }

      if (this.showProtection.getValue()) {
         strings.add(this.formatProtection(playerEntity));
      }

      if (this.showProtection.getValue()) {
         String str5 = this.formatSharpness(playerEntity);
         if (str5 != null) {
            strings.add(str5);
         }
      }

      if (this.showPotions.getValue()) {
         String str6 = this.formatStatusEffects(playerEntity);
         if (str6 != null) {
            strings.add(str6);
         }
      }

      return strings;
   }

   public void renderPlayerInfoHud(GameRendererRenderEvent gameRendererRenderEvent, NanoVGRenderer nanoVGRenderer, long l) {
      for (PlayerEntity playerEntity : Module.minecraftClient.world.getPlayers()) {
         if (this.shouldDisplayPlayer(playerEntity) && !(Module.minecraftClient.player.distanceTo(playerEntity) > this.range.getValue().floatValue())) {
            Vec2f vec2f = this.projectFeetToScreen(playerEntity, gameRendererRenderEvent.getTickDelta());
            if (vec2f != null) {
               List<String> strings = this.buildInfoLines(playerEntity);
               if (!strings.isEmpty()) {
                  float f = 11.0F;
                  float lineHeight = nanoVGRenderer.getLineHeight(l, f, font);
                  float f2 = lineHeight + 2.0F;
                  float f3 = this.measureMaxTextWidth(nanoVGRenderer, l, strings, f);
                  float f4 = f3 + 18.0F;
                  float f5 = f2 * (float)strings.size() + 12.0F;
                  float f6 = this.offsetY.getValue().floatValue();
                  float f7 = vec2f.x - f4 / 2.0F;
                  float f8 = vec2f.y + f6 - f5;
                  double d;
                  if (this.customScale.getValue()) {
                     d = this.scale.asDouble();
                  } else if (this.distanceScale.getValue()) {
                     d = this.computeDistanceScale(playerEntity, gameRendererRenderEvent.getTickDelta());
                  } else {
                     d = 1.0;
                  }

                  float f9 = (float)d;
                  NanoVgPainter.scale(vec2f.x, vec2f.y, f9);
                  this.drawInfoBackground(nanoVGRenderer, l, f7, f8, f4, f5);
                  float f10 = f8 + 8.0F;

                  for (String str : strings) {
                     float f11 = f7 + 9.0F;
                     long l2 = 133512027638211L;
                     int rgb = Color.WHITE.getRGB();
                     Font font2 = font;
                     int n = rgb;
                     float f12 = f11;
                     nanoVGRenderer.drawColorCodedText(l, str, f12, f10, n, f, font2);
                     f10 += f2;
                  }

                  NanoVgPainter.restore();
               }
            }
         }
      }
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         instance.beginFrame(74081765030516L, true, var3 -> this.renderPlayerInfoHud(gameRendererRenderEvent, instance, var3));
      }
   }
}
