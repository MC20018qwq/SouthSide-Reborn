package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.module.Category;
import dev.southside.module.Module;
import java.awt.Color;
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

public class Glow extends Module {
   private static final Color CRYSTAL_COLOR = new Color(170, 60, 255);
   private static final Color GOD_AXE_COLOR = new Color(255, 215, 0);
   private static final Color TOTEM_COLOR = new Color(255, 150, 60);
   private static final Color SLIME_COLOR = new Color(90, 255, 120);
   private static final Color DIAMOND_COLOR = new Color(120, 220, 255);
   private static final Color EMERALD_COLOR = new Color(0, 210, 80);
   public final Dropdown mode = new Dropdown("Mode", "Teams", "Teams", "Bedwars", "Custom");
   public final cc.polyfrost.oneconfig.config.options.impl.Color teammateColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Teammate Color", new OneColor(0, 255, 140));
   public final cc.polyfrost.oneconfig.config.options.impl.Color enemyColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Enemy Color", new OneColor(255, 70, 70));
   public final Switch useArmorColor = new Switch("Use Armor Color", true);
   public final cc.polyfrost.oneconfig.config.options.impl.Color fallbackColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Fallback Color", new OneColor(255, 255, 255));
   public final cc.polyfrost.oneconfig.config.options.impl.Color playerColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Player Color", new OneColor(255, 255, 255));
   public final cc.polyfrost.oneconfig.config.options.impl.Color animalColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Animal Color", new OneColor(0, 255, 0));
   public final cc.polyfrost.oneconfig.config.options.impl.Color monsterColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Monster Color", new OneColor(255, 0, 0));
   public final cc.polyfrost.oneconfig.config.options.impl.Color itemColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Item Color", new OneColor(255, 215, 0));
   public final Switch itemsGlow = new Switch("Items Glow", false);
   public final Switch godItems = new Switch("God Items", true);
   public final Switch bedwarsItems = new Switch("Bedwars Items", false);

   public Glow() {
      super(Category.Render, "Glow", "实体描边发光");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      addOptionChangeListener(mode.getLabel(), () -> setSuffix(mode.getCurrentValue()));
      hideIf(teammateColor.getLabel(), () -> !isColorMode("Teams"));
      hideIf(enemyColor.getLabel(), () -> !isColorMode("Teams"));
      hideIf(useArmorColor.getLabel(), () -> !isColorMode("Bedwars"));
      hideIf(fallbackColor.getLabel(), () -> !isColorMode("Bedwars"));
      hideIf(playerColor.getLabel(), () -> !isColorMode("Custom"));
      hideIf(animalColor.getLabel(), () -> !isColorMode("Custom"));
      hideIf(monsterColor.getLabel(), () -> !isColorMode("Custom"));
      hideIf(itemColor.getLabel(), () -> !isColorMode("Custom"));
      hideIf(godItems.getLabel(), () -> !itemsGlow.getValue());
      hideIf(bedwarsItems.getLabel(), () -> !itemsGlow.getValue());
      setSuffix(mode.getCurrentValue());
   }

   private boolean isColorMode(String name) {
      return isEnabled() && mode.isMode(name);
   }

   public boolean shouldGlow(Entity entity) {
      if (!isEnabled() || entity == null || mc.player == null || entity == mc.player) {
         return false;
      }
      if (entity instanceof PlayerEntity player) {
         return player.isAlive();
      }
      if (itemsGlow.getValue() && entity instanceof ItemEntity item) {
         return getItemColor(item.getStack()) != null;
      }
      return isColorMode("Custom") && entity instanceof LivingEntity living && living.isAlive()
         && (entity instanceof AnimalEntity || entity instanceof Monster);
   }

   public int getEntityGlowColor(Entity entity) {
      if (entity == null) {
         return -1;
      }
      if (entity instanceof PlayerEntity player && player.isAlive()) {
         Color special = getHeldSpecialItemColor(player);
         if (special != null) {
            return special.getRGB();
         }
         if (mode.isMode("Bedwars")) {
            return (useArmorColor.getValue() ? getArmorColor(player) : fallbackColor.getValue().toAwtColor()).getRGB();
         }
         if (mode.isMode("Custom")) {
            return playerColor.getValue().toAwtColor().getRGB();
         }
         return (areTeammates(player) ? teammateColor : enemyColor).getValue().toAwtColor().getRGB();
      }
      if (itemsGlow.getValue() && entity instanceof ItemEntity item) {
         Color color = getItemColor(item.getStack());
         if (color != null) {
            return color.getRGB();
         }
      }
      if (isColorMode("Custom")) {
         if (entity instanceof AnimalEntity) {
            return animalColor.getValue().toAwtColor().getRGB();
         }
         if (entity instanceof Monster) {
            return monsterColor.getValue().toAwtColor().getRGB();
         }
      }
      Team team = entity.getScoreboardTeam();
      Integer color = team == null ? null : team.getColor().getColorValue();
      return color == null ? -1 : 0xFF000000 | color;
   }

   private Color getArmorColor(PlayerEntity player) {
      for (int slot = 3; slot >= 2; slot--) {
         ItemStack armor = player.getInventory().getArmorStack(slot);
         if (!armor.isEmpty() && armor.getItem() instanceof ArmorItem && armor.isIn(ItemTags.DYEABLE)) {
            int color = DyedColorComponent.getColor(armor, 0);
            if (color != 0) {
               return new Color(color | 0xFF000000, true);
            }
         }
      }
      return fallbackColor.getValue().toAwtColor();
   }

   private boolean areTeammates(PlayerEntity player) {
      if (mc.player == null) {
         return false;
      }
      Team localTeam = getScoreboardTeam(mc.player);
      Team otherTeam = getScoreboardTeam(player);
      if (localTeam == null || otherTeam == null) {
         return false;
      }
      if (localTeam.getName().equals(otherTeam.getName())) {
         return true;
      }
      Integer color = localTeam.getColor() == null ? null : localTeam.getColor().getColorValue();
      Integer otherColor = otherTeam.getColor() == null ? null : otherTeam.getColor().getColorValue();
      return color != null && color.equals(otherColor);
   }

   private Team getScoreboardTeam(PlayerEntity player) {
      if (mc.getNetworkHandler() == null) {
         return null;
      }
      PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
      return entry == null ? null : entry.getScoreboardTeam();
   }

   private Color getItemColor(ItemStack stack) {
      if (stack.isEmpty()) {
         return null;
      }
      if (godItems.getValue()) {
         Color special = getSpecialItemColor(stack);
         if (special != null) {
            return special;
         }
      }
      if (bedwarsItems.getValue()) {
         if (stack.isOf(Items.DIAMOND)) {
            return DIAMOND_COLOR;
         }
         if (stack.isOf(Items.EMERALD)) {
            return EMERALD_COLOR;
         }
      }
      return isColorMode("Custom") ? itemColor.getValue().toAwtColor() : null;
   }

   private Color getHeldSpecialItemColor(LivingEntity entity) {
      if (!itemsGlow.getValue() || !godItems.getValue()) {
         return null;
      }
      Color mainHand = getSpecialItemColor(entity.getMainHandStack());
      return mainHand != null ? mainHand : getSpecialItemColor(entity.getOffHandStack());
   }

   private Color getSpecialItemColor(ItemStack stack) {
      if (stack.isEmpty()) {
         return null;
      }
      if (stack.isOf(Items.END_CRYSTAL)) {
         return CRYSTAL_COLOR;
      }
      if (stack.isOf(Items.GOLDEN_AXE) && stack.getComponents().toString().contains("一刀999!")) {
         return GOD_AXE_COLOR;
      }
      if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
         return TOTEM_COLOR;
      }
      return stack.isOf(Items.SLIME_BALL) ? SLIME_COLOR : null;
   }
}
