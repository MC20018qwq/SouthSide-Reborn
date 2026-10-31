package dev.southside.module;

import dev.southside.config.Configurable;

public enum Category {
   Combat(Category.ModuleCategory.COMBAT),
   Movement(Category.ModuleCategory.MOVEMENT),
   World(Category.ModuleCategory.WORLD),
   Player(Category.ModuleCategory.PLAYER),
   Misc(Category.ModuleCategory.MISC),
   Render(Category.ModuleCategory.RENDER),
   Client(Category.ModuleCategory.CLIENT);

   public final Category.ModuleCategory moduleCategory;
   public static final Category[] CATEGORY_ARRAY = getCategoryValues();
   public static Configurable[] configurableArray;

   private Category(Category.ModuleCategory moduleCategory) {
      this.moduleCategory = moduleCategory;
   }

   public Category.ModuleCategory[] getModuleCategories() {
      return Category.ModuleCategory.values();
   }

   public static Category[] getCategoryValues() {
      return new Category[]{Combat, Movement, World, Player, Misc, Render, Client};
   }

   public static Category fromName(String str) {
      return Enum.valueOf(Category.class, str);
   }

   public static void setConfigurables(Configurable[] configurables) {
      configurableArray = configurables;
   }

   public static Configurable[] getConfigurables() {
      return configurableArray;
   }

   public static enum ModuleCategory {
      COMBAT(true, false),
      MOVEMENT(true, false),
      RENDER(true, false),
      WORLD(true, false),
      PLAYER(true, false),
      MISC(true, false),
      HUD(true, true),
      CONFIGS(false, true),
      LUA(true, true),
      CLIENT(true, true);

      public final boolean showInSidebar;
      public final boolean isHudCategory;
      public static final Category.ModuleCategory[] values = getValues();

      public static Category.ModuleCategory fromName(String str) {
         return Enum.valueOf(Category.ModuleCategory.class, str);
      }

      public static Category.ModuleCategory[] getValues() {
         return new Category.ModuleCategory[]{COMBAT, MOVEMENT, RENDER, WORLD, PLAYER, MISC, HUD, CONFIGS, LUA, CLIENT};
      }

      private ModuleCategory(boolean flag, boolean flag2) {
         this.showInSidebar = flag;
         this.isHudCategory = flag2;
      }
   }
}
