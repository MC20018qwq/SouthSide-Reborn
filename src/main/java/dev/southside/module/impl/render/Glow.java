package dev.southside.module.impl.render;

import dev.southside.data.OneColor;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.ModeSetting;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.scoreboard.Team;
import org.jetbrains.annotations.Nullable;

public class Glow extends Module {
   public static final int INT_VALUE = -1;
   public final ModeSetting mode = new ModeSetting("Mode", "Teams", "Teams", "Bedwars", "Custom");
   public final ColorSetting teammateColor = new ColorSetting("Teammate Color", new OneColor(0, 255, 140));
   public final ColorSetting enemyColor = new ColorSetting("Enemy Color", new OneColor(255, 70, 70));
   public final BooleanSetting useArmorColor = new BooleanSetting("Use Armor Color", true);
   public final ColorSetting fallbackColor = new ColorSetting("Fallback Color", new OneColor(255, 255, 255));
   public final ColorSetting playerColor = new ColorSetting("Player Color", new OneColor(255, 255, 255));
   public final ColorSetting animalColor = new ColorSetting("Animal Color", new OneColor(0, 255, 0));
   public final ColorSetting monsterColor = new ColorSetting("Monster Color", new OneColor(255, 0, 0));
   public final ColorSetting itemColor = new ColorSetting("Item Color", new OneColor(255, 215, 0));
   public final BooleanSetting itemsGlow = new BooleanSetting("Items Glow", false);
   public final BooleanSetting godItems = new BooleanSetting("God Items", true);
   public final BooleanSetting bedwarsItems = new BooleanSetting("Bedwars Items", false);
   public static Map TEAM_COMPARE_MODES;

   @Nullable
   public Color getSpecialItemColor(ItemStack itemStack) {
      NoRender.getConfigurables();
      if (itemStack.isEmpty()) {
         return null;
      } else if (itemStack.isOf(Items.END_CRYSTAL)) {
         return new Color(170, 60, 255);
      } else if (itemStack.isOf(Items.GOLDEN_AXE) && itemStack.getComponents().isEmpty() && itemStack.getComponents().toString().contains("一刀999!")) {
         return new Color(255, 215, 0);
      } else if (itemStack.isOf(Items.TOTEM_OF_UNDYING)) {
         return new Color(255, 150, 60);
      } else {
         return itemStack.isOf(Items.SLIME_BALL) ? new Color(90, 255, 120) : null;
      }
   }

   public Boolean isPlayerColorInactive() {
      boolean flag;
      if (!this.isCustomMode()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isAnimalColorInactive() {
      boolean flag;
      if (!this.isCustomMode()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Nullable
   public Color getPlayerGlowColor(PlayerEntity playerEntity) {
      if (!playerEntity.isAlive()) {
         return null;
      } else {
         Color heldSpecialItemColor = this.getHeldSpecialItemColor(playerEntity);
         if (heldSpecialItemColor != null) {
            return heldSpecialItemColor;
         } else {
            return switch (this.getColorMode()) {
               case TEAMS -> {
                  if (this.areTeammates(playerEntity)) {
                     yield this.teammateColor.getValue().toAwtColor();
                  } else {
                     yield this.enemyColor.getValue().toAwtColor();
                  }
               }
               case BEDWARS -> {
                  if (this.useArmorColor.getValue()) {
                     yield this.getArmorColor(playerEntity);
                  } else {
                     yield this.fallbackColor.getValue().toAwtColor();
                  }
               }
               case CUSTOM -> this.playerColor.getValue().toAwtColor();
            };
         }
      }
   }

   public int getEntityGlowColor(Entity entity) {
      if (entity == null) {
         return -1;
      } else {
         if (entity instanceof PlayerEntity playerEntity) {
            Color playerGlowColor = this.getPlayerGlowColor(playerEntity);
            if (playerGlowColor != null) {
               return playerGlowColor.getRGB();
            }
         }

         if (this.itemsGlow.getValue() && entity instanceof ItemEntity itemEntity) {
            Color itemEntityGlowColor = this.getItemEntityGlowColor(itemEntity);
            if (itemEntityGlowColor != null) {
               return itemEntityGlowColor.getRGB();
            }
         }

         if (this.isCustomMode()) {
            if (entity instanceof AnimalEntity) {
               return this.animalColor.getValue().toAwtColor().getRGB();
            }

            if (entity instanceof Monster) {
               return this.monsterColor.getValue().toAwtColor().getRGB();
            }
         }

         return this.getTeamColorValue(entity);
      }
   }

   @Nullable
   public Color getArmorColor(PlayerEntity playerEntity) {
      for (int i = 3; i >= 2; i--) {
         ItemStack armorStack = playerEntity.getInventory().getArmorStack(i);
         if (!armorStack.isEmpty() && armorStack.getItem() instanceof ArmorItem) {
            int n;
            if (armorStack.isIn(ItemTags.DYEABLE)) {
               n = DyedColorComponent.getColor(armorStack, 0);
            } else {
               n = 0;
            }

            if (n != 0) {
               return new Color(n | 0xFF000000, true);
            }
         }
      }

      return this.fallbackColor.getValue().toAwtColor();
   }

   public Boolean isBedwarsItemsInactive() {
      boolean flag;
      if (!this.itemsGlow.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isGodItemsInactive() {
      boolean flag;
      if (!this.itemsGlow.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   static {
      clinit$body();
   }

   public int getTeamColorValue(Entity entity) {
      Team scoreboardTeam = entity.getScoreboardTeam();
      return scoreboardTeam != null && scoreboardTeam.getColor().getColorValue() != null ? 0xFF000000 | scoreboardTeam.getColor().getColorValue() : -1;
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionChangeListener(this.mode.getName(), this::applyModeSetting);
      this.addOptionVisibilitySupplier(24850799458744L, this.teammateColor.getName(), this::isTeammateColorInactive);
      this.addOptionVisibilitySupplier(24850799458744L, this.enemyColor.getName(), this::isEnemyColorInactive);
      this.addOptionVisibilitySupplier(24850799458744L, this.useArmorColor.getName(), this::isUseArmorColorInactive);
      this.addOptionVisibilitySupplier(24850799458744L, this.fallbackColor.getName(), this::isFallbackColorInactive);
      this.addOptionVisibilitySupplier(24850799458744L, this.playerColor.getName(), this::isPlayerColorInactive);
      this.addOptionVisibilitySupplier(24850799458744L, this.animalColor.getName(), this::isAnimalColorInactive);
      this.addOptionVisibilitySupplier(24850799458744L, this.monsterColor.getName(), this::isMonsterColorInactive);
      this.addOptionVisibilitySupplier(24850799458744L, this.itemColor.getName(), this::isItemColorInactive);
      this.addOptionVisibilitySupplier(24850799458744L, this.godItems.getName(), this::isGodItemsInactive);
      this.addOptionVisibilitySupplier(24850799458744L, this.bedwarsItems.getName(), this::isBedwarsItemsInactive);
      this.setInfoText(this.mode.getCurrentValue());
   }

   @Nullable
   public Team getScoreboardTeam(PlayerEntity playerEntity) {
      if (Module.minecraftClient.getNetworkHandler() == null) {
         return null;
      } else {
         PlayerListEntry playerListEntry = Module.minecraftClient.getNetworkHandler().getPlayerListEntry(playerEntity.getUuid());
         Team team;
         if (playerListEntry != null) {
            team = playerListEntry.getScoreboardTeam();
         } else {
            team = null;
         }

         return team;
      }
   }

   public boolean areTeammates(PlayerEntity playerEntity) {
      NoRender.getConfigurables();
      if (Module.minecraftClient.player == null) {
         return false;
      } else {
         Team scoreboardTeam = this.getScoreboardTeam(Module.minecraftClient.player);
         Team scoreboardTeam2 = this.getScoreboardTeam(playerEntity);
         if (scoreboardTeam != null && scoreboardTeam2 != null) {
            if (scoreboardTeam.getName().equals(scoreboardTeam2.getName())) {
               return true;
            }

            Integer integer;
            if (scoreboardTeam.getColor() != null) {
               integer = scoreboardTeam.getColor().getColorValue();
            } else {
               integer = null;
            }

            Integer integer2;
            if (scoreboardTeam2.getColor() != null) {
               integer2 = scoreboardTeam2.getColor().getColorValue();
            } else {
               integer2 = null;
            }

            if (integer != null && integer.equals(integer2)) {
               return true;
            }
         }

         return false;
      }
   }

   public Glow() {
      super(Category.Render, "Glow", "实体描边发光");
   }

   public Boolean isMonsterColorInactive() {
      boolean flag;
      if (!this.isCustomMode()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Nullable
   public Color getItemEntityGlowColor(ItemEntity itemEntity) {
      if (!this.itemsGlow.getValue()) {
         return null;
      } else {
         ItemStack stack = itemEntity.getStack();
         if (stack.isEmpty()) {
            return null;
         } else {
            if (this.godItems.getValue()) {
               Color specialItemColor = this.getSpecialItemColor(stack);
               if (specialItemColor != null) {
                  return specialItemColor;
               }
            }

            if (this.bedwarsItems.getValue()) {
               if (stack.isOf(Items.DIAMOND)) {
                  return new Color(120, 220, 255);
               }

               if (stack.isOf(Items.EMERALD)) {
                  return new Color(0, 210, 80);
               }
            }

            return this.isCustomMode() ? this.itemColor.getValue().toAwtColor() : null;
         }
      }
   }

   public boolean isCustomMode() {
      boolean flag;
      if (this.isEnabled() && this.getColorMode() == Glow.GlowColorMode.CUSTOM) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean isTeamsMode() {
      boolean flag;
      if (this.isEnabled() && this.getColorMode() == Glow.GlowColorMode.TEAMS) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean shouldGlow(Entity entity) {
      if (!this.isEnabled() || entity == null) {
         return false;
      } else if (Module.minecraftClient.player == null || entity == Module.minecraftClient.player) {
         return false;
      } else if (entity instanceof PlayerEntity playerEntity) {
         return playerEntity.isAlive();
      } else if (this.itemsGlow.getValue() && entity instanceof ItemEntity itemEntity) {
         boolean flag;
         if (this.getItemEntityGlowColor(itemEntity) != null) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      } else {
         return !this.isCustomMode() || !(entity instanceof AnimalEntity) && !(entity instanceof Monster) ? false : ((LivingEntity)entity).isAlive();
      }
   }

   public boolean isBedwarsMode() {
      boolean flag;
      if (this.isEnabled() && this.getColorMode() == Glow.GlowColorMode.BEDWARS) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isEnemyColorInactive() {
      boolean flag;
      if (!this.isTeamsMode()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Glow.GlowColorMode getColorMode() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Bedwars";
      ModeSetting modeSetting = mode;
      String str = "Bedwars";
      if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         return Glow.GlowColorMode.BEDWARS;
      } else {
         mode = this.mode;
         (new Object[1])[0] = "Custom";
         modeSetting = mode;
         str = "Custom";
         return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str) ? Glow.GlowColorMode.CUSTOM : Glow.GlowColorMode.TEAMS;
      }
   }

   @Nullable
   public Color getHeldSpecialItemColor(LivingEntity livingEntity) {
      if (this.itemsGlow.getValue() && this.godItems.getValue()) {
         Color color = this.getSpecialItemColor(livingEntity.getMainHandStack());
         return color != null ? color : this.getSpecialItemColor(livingEntity.getOffHandStack());
      } else {
         return null;
      }
   }

   public void applyModeSetting() {
      this.setInfoText(this.mode.getCurrentValue());
   }

   public Boolean isFallbackColorInactive() {
      boolean flag;
      if (!this.isBedwarsMode()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isTeammateColorInactive() {
      boolean flag;
      if (!this.isTeamsMode()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isUseArmorColorInactive() {
      boolean flag;
      if (!this.isBedwarsMode()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isItemColorInactive() {
      boolean flag;
      if (!this.isCustomMode()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   private static void clinit$body() {
      TEAM_COMPARE_MODES = new HashMap(13);
   }

   public static enum GlowColorMode {
      TEAMS,
      BEDWARS,
      CUSTOM;

      public static final Glow.GlowColorMode[] bbj = bbj();

      public static Glow.GlowColorMode bbj(String str) {
         return Enum.valueOf(Glow.GlowColorMode.class, str);
      }

      public static Glow.GlowColorMode[] bbj() {
         return new Glow.GlowColorMode[]{TEAMS, BEDWARS, CUSTOM};
      }
   }
}
