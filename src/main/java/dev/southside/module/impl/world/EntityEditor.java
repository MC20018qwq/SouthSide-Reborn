package dev.southside.module.impl.world;

import dev.southside.Southside;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;

public class EntityEditor extends Module {
   public final ModeSetting model = new ModeSetting(
      "Model", "Pig", "Pig", "Sheep", "Wolf", "Camel", "Donkey", "Creeper", "Skeleton", "Zombie", "Blaze", "Iron Golem"
   );
   public final BooleanSetting allEntities = new BooleanSetting("All Entities", false);
   public final BooleanSetting players = new BooleanSetting("Players", true);
   public final BooleanSetting mobsSetting = new BooleanSetting("Mobs", false);

   public Boolean isPlayersSettingVisible() {
      return this.allEntities.getValue();
   }

   public EntityEditor() {
      super(Category.World, "EntityEditor", "Replace entity models");
   }

   public static EntityType getModelEntityType() {
      EntityEditor instance = getInstance();
      if (instance == null) {
         return EntityType.PIG;
      } else {
         return switch (instance.model.getValue()) {
            case 1 -> EntityType.SHEEP;
            case 2 -> EntityType.WOLF;
            case 3 -> EntityType.CAMEL;
            case 4 -> EntityType.DONKEY;
            case 5 -> EntityType.CREEPER;
            case 6 -> EntityType.SKELETON;
            case 7 -> EntityType.ZOMBIE;
            case 8 -> EntityType.BLAZE;
            case 9 -> EntityType.IRON_GOLEM;
            default -> EntityType.PIG;
         };
      }
   }

   public static int getModelModeIndex() {
      EntityEditor instance = getInstance();
      return instance == null ? 0 : instance.model.getValue();
   }

   public static boolean shouldReplaceEntity(Entity entity) {
      if (Module.minecraftClient.player == null) {
         return false;
      } else if (entity == Module.minecraftClient.player) {
         return false;
      } else {
         EntityEditor instance = getInstance();
         if (instance == null || !instance.isEnabled()) {
            return false;
         } else if (instance.allEntities.getValue()) {
            return entity instanceof LivingEntity;
         } else {
            return instance.players.getValue() && entity instanceof PlayerEntity ? true : instance.mobsSetting.getValue() && entity instanceof MobEntity;
         }
      }
   }

   public void applyModelMode() {
      this.setInfoText(this.model.getCurrentValue());
   }

   public static EntityEditor getInstance() {
      try {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<EntityEditor> clazz = EntityEditor.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         return (EntityEditor)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      } catch (Exception exception) {
         return null;
      }
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionChangeListener(this.model.getName(), this::applyModelMode);
      this.addOptionVisibilitySupplier(24850799458744L, this.players.getName(), this::isPlayersSettingVisible);
      this.addOptionVisibilitySupplier(24850799458744L, this.mobsSetting.getName(), this::isMobsSettingVisible);
      this.setInfoText(this.model.getCurrentValue());
   }

   public Boolean isMobsSettingVisible() {
      return this.allEntities.getValue();
   }
}
