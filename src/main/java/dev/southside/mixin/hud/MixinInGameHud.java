package dev.southside.mixin.hud;

import dev.southside.Southside;
import dev.southside.gui.animation.EasedValue;
import dev.southside.gui.animation.Easing;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.module.impl.render.HUD;
import dev.southside.module.impl.render.NoRender;
import dev.southside.module.impl.render.ScoreBoard;
import dev.southside.utils.MinecraftInstance;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.Objective;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Gui.class})
public abstract class MixinInGameHud {
   @Shadow
   @Final
   private static Identifier HOTBAR_ATTACK_INDICATOR_BACKGROUND_SPRITE;
   @Shadow
   @Final
   private static Identifier HOTBAR_ATTACK_INDICATOR_PROGRESS_SPRITE;
   @Shadow
   @Final
   private static Identifier FOOD_EMPTY_HUNGER_SPRITE;
   @Shadow
   @Final
   private static Identifier FOOD_HALF_HUNGER_SPRITE;
   @Shadow
   @Final
   private static Identifier FOOD_FULL_HUNGER_SPRITE;
   @Shadow
   @Final
   private static Identifier AIR_POPPING_SPRITE;
   @Shadow
   @Final
   private static Identifier ARMOR_EMPTY_SPRITE;
   @Shadow
   @Final
   private static Identifier FOOD_EMPTY_SPRITE;
   @Shadow
   @Final
   private static Identifier ARMOR_FULL_SPRITE;
   @Shadow
   @Final
   private static Identifier ARMOR_HALF_SPRITE;
   @Shadow
   @Final
   private static Identifier FOOD_HALF_SPRITE;
   @Shadow
   @Final
   private static Identifier FOOD_FULL_SPRITE;
   @Shadow
   @Final
   private static Identifier AIR_SPRITE;
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   @Final
   private RandomSource random;
   @Shadow
   private long healthBlinkTime;
   @Shadow
   private int tickCount;
   @Shadow
   private int lastHealth;
   @Shadow
   private long lastHealthTime;
   @Shadow
   private int displayHealth;
   @Unique
   private EasedValue hotbarSelectionAnimation;

   @Shadow
   private LivingEntity getPlayerVehicleWithHealth() {
      return null;
   }

   @Shadow
   protected abstract void renderSlot(
      GuiGraphics drawContext, int x, int y, DeltaTracker renderTickCounter, Player player, ItemStack stack, int seed
   );

   @Shadow
   private void renderHearts(
      GuiGraphics drawContext, Player player, int x, int y, int rowSpacing, int regeneratingHeart,
      float maxHealth, int health, int displayedHealth, int absorption, boolean flashing
   ) {
   }

   @Inject(
      method = {"Lnet/minecraft/client/gui/Gui;renderEffects(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onRenderStatusEffectOverlayHead(GuiGraphics drawContext, DeltaTracker renderTickCounter, CallbackInfo callbackInfo) {
      NoRender noRender = Southside.INSTANCE.getModuleManager().getModuleByClass(NoRender.class);
      if (noRender.isEnabled() && noRender.vanillaEffects.getValue()) {
         callbackInfo.cancel();
      }
   }

   @Unique
   private void renderCustomHotbar(GuiGraphics drawContext, DeltaTracker renderTickCounter) {
      if (this.hotbarSelectionAnimation == null) {
         this.hotbarSelectionAnimation = new EasedValue(Easing.EASE_IN_SINE, 150L);
      }

      HUD hud = Southside.INSTANCE.getModuleManager().getModuleByClass(HUD.class);
      Player player = this.getCameraPlayer();
      if (player == null) {
         return;
      }

      int centerX = drawContext.guiWidth() / 2;
      int leftX = centerX - 99;
      int hotbarY = drawContext.guiHeight() - 25;
      NanoVGHelper.INSTANCE.setupAndDraw(true, context -> NanoVGHelper.INSTANCE.drawRoundedRect(
         context, leftX - 1, hotbarY - 1, 200.0F, 24.0F, 0x8C222326, 6.0F
      ));

      int selectedX = leftX + player.getInventory().getSelectedSlot() * 22;
      this.hotbarSelectionAnimation.getValueAnimated(selectedX);
      NanoVGHelper.INSTANCE.setupAndDraw(true, context -> {
         NanoVGHelper renderer = NanoVGHelper.INSTANCE;
         float outlineX = hud.hotbarAnimation.getValue() ? (float)this.hotbarSelectionAnimation.getValue() : selectedX;
         renderer.drawHollowRoundRect(context, outlineX, hotbarY, 22.0F, 22.0F, 0xFFFFFFFF, 4.0F, 0.6F);
      });

      for (int slot = 0; slot < 9; slot++) {
         int itemX = leftX + slot * 22 + 3;
         ItemStack stack = player.getInventory().getNonEquipmentItems().get(slot);
         this.renderSlot(drawContext, itemX, hotbarY + 3, renderTickCounter, player, stack, slot + 1);
      }

      ItemStack offHandStack = player.getOffhandItem();
      if (!offHandStack.isEmpty()) {
         HumanoidArm offHandArm = player.getMainArm().getOpposite();
         int offHandX = offHandArm == HumanoidArm.LEFT ? leftX - 24 : centerX + 99 + 4;
         this.renderSlot(drawContext, offHandX, hotbarY + 3, renderTickCounter, player, offHandStack, 10);
      }

      if (this.minecraft.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR) {
         float cooldownProgress = player.getAttackStrengthScale(0.0F);
         if (cooldownProgress < 1.0F) {
            int indicatorY = hotbarY + 2;
            int indicatorX = player.getMainArm() == HumanoidArm.RIGHT ? leftX - 22 : centerX + 99 + 6;
            int filledHeight = (int)(cooldownProgress * 19.0F);
            drawContext.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, HOTBAR_ATTACK_INDICATOR_BACKGROUND_SPRITE, indicatorX, indicatorY, 18, 18);
            drawContext.blitSprite(
               net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, HOTBAR_ATTACK_INDICATOR_PROGRESS_SPRITE,
               18, 18, 0, 18 - filledHeight, indicatorX, indicatorY + 18 - filledHeight, 18, filledHeight
            );
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/gui/Gui;renderItemHotbar(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onRenderHotbarHead(GuiGraphics drawContext, DeltaTracker renderTickCounter, CallbackInfo callbackInfo) {
      HUD hud = Southside.INSTANCE.getModuleManager().getModuleByClass(HUD.class);
      if (hud.isEnabled() && hud.hotbar.getValue()) {
         this.renderCustomHotbar(drawContext, renderTickCounter);
         callbackInfo.cancel();
      }
   }

   @Shadow
   private int getVehicleMaxHearts(@Nullable LivingEntity livingEntity) {
      return 0;
   }

   @Shadow
   private Player getCameraPlayer() {
      return null;
   }

   @Shadow
   private int getVisibleVehicleHeartRows(int heartCount) {
      return 0;
   }

   @Shadow public int leftHeight;
   @Shadow public int rightHeight;

   // NeoForge calls these layers directly; its legacy renderPlayerHealth wrapper is not used.
   @Inject(method = "renderHealthLevel", at = @At("HEAD"), cancellable = true)
   private void southside$renderStatusBars(GuiGraphics graphics, CallbackInfo ci) {
      renderSouthsideStatusBars(graphics);
      ci.cancel();
   }

   @Inject(method = {"renderArmorLevel", "renderFoodLevel", "renderAirLevel"}, at = @At("HEAD"), cancellable = true)
   private void southside$skipDuplicatedStatusBars(GuiGraphics graphics, CallbackInfo ci) {
      ci.cancel();
   }

   @Unique
   private void renderSouthsideStatusBars(GuiGraphics drawContext) {
      Player player = this.getCameraPlayer();
      if (player == null) {
         return;
      }

      int health = Mth.ceil(player.getHealth());
      boolean flashing = this.healthBlinkTime > this.tickCount && (this.healthBlinkTime - this.tickCount) / 3L % 2L == 1L;
      long currentTime = Util.getMillis();
      if (health < this.lastHealth && player.invulnerableTime > 0) {
         this.lastHealthTime = currentTime;
         this.healthBlinkTime = (long)(this.tickCount + 20);
      } else if (health > this.lastHealth && player.invulnerableTime > 0) {
         this.lastHealthTime = currentTime;
         this.healthBlinkTime = (long)(this.tickCount + 10);
      }

      if (currentTime - this.lastHealthTime > 1000L) {
         this.lastHealth = health;
         this.displayHealth = health;
         this.lastHealthTime = currentTime;
      }

      this.lastHealth = health;
      int displayedHealth = this.displayHealth;
      this.random.setSeed((long)(this.tickCount * 312871));
      FoodData hungerManager = player.getFoodData();
      int foodLevel = hungerManager.getFoodLevel();
      int leftX = drawContext.guiWidth() / 2 - 91;
      int rightX = drawContext.guiWidth() / 2 + 91;
      int healthY = drawContext.guiHeight() - 39;
      float maxHealth = Math.max((float)player.getAttributeValue(Attributes.MAX_HEALTH), (float)Math.max(displayedHealth, health));
      int absorption = Mth.ceil(player.getAbsorptionAmount());
      int heartRows = Mth.ceil((maxHealth + absorption) / 2.0F / 10.0F);
      int rowSpacing = Math.max(10 - (heartRows - 2), 3);
      int armorY = healthY - (heartRows - 1) * rowSpacing - 10;
      HUD hud = Southside.INSTANCE.getModuleManager().getModuleByClass(HUD.class);
      if (hud.hotbar.getValue()) {
         armorY -= 4;
      }

      int airY = healthY - 10;
      int armor = player.getArmorValue();
      this.leftHeight = Math.max(this.leftHeight, 39 + (heartRows - 1) * rowSpacing
         + 10 + (armor > 0 ? 10 : 0) + (hud.hotbar.getValue() ? 4 : 0));
      int regeneratingHeart = -1;
      if (player.hasEffect(MobEffects.REGENERATION)) {
         regeneratingHeart = this.tickCount % Mth.ceil(maxHealth + 5.0F);
      }

      Profiler.get().push("armor");
      if (armor > 0) {
         for (int icon = 0; icon < 10; icon++) {
            int iconX = leftX + icon * 8;
            int halfArmor = icon * 2 + 1;
            Identifier texture = halfArmor < armor ? ARMOR_FULL_SPRITE : halfArmor == armor ? ARMOR_HALF_SPRITE : ARMOR_EMPTY_SPRITE;
            drawContext.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture, iconX, armorY, 9, 9);
         }
      }

      Profiler.get().popPush("health");
      if (hud.hotbar.getValue()) {
         healthY -= 4;
      }
      this.renderHearts(drawContext, player, leftX, healthY, rowSpacing, regeneratingHeart, maxHealth, health, displayedHealth, absorption, flashing);

      LivingEntity riddenEntity = this.getPlayerVehicleWithHealth();
      int mountHeartCount = this.getVehicleMaxHearts(riddenEntity);
      if (mountHeartCount == 0) {
         Profiler.get().popPush("food");
         for (int icon = 0; icon < 10; icon++) {
            int foodY = healthY;
            Identifier emptyTexture;
            Identifier halfTexture;
            Identifier fullTexture;
            if (player.hasEffect(MobEffects.HUNGER)) {
               emptyTexture = FOOD_EMPTY_HUNGER_SPRITE;
               halfTexture = FOOD_HALF_HUNGER_SPRITE;
               fullTexture = FOOD_FULL_HUNGER_SPRITE;
            } else {
               emptyTexture = FOOD_EMPTY_SPRITE;
               halfTexture = FOOD_HALF_SPRITE;
               fullTexture = FOOD_FULL_SPRITE;
            }

            if (player.getFoodData().getSaturationLevel() <= 0.0F && this.tickCount % (foodLevel * 3 + 1) == 0) {
               foodY = healthY + (this.random.nextInt(3) - 1);
            }

            int foodX = rightX - icon * 8 - 9;
            drawContext.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, emptyTexture, foodX, foodY, 9, 9);
            if (icon * 2 + 1 < foodLevel) {
               drawContext.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, fullTexture, foodX, foodY, 9, 9);
            } else if (icon * 2 + 1 == foodLevel) {
               drawContext.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, halfTexture, foodX, foodY, 9, 9);
            }
         }
         airY -= 10;
         this.rightHeight = Math.max(this.rightHeight, drawContext.guiHeight() - healthY + 10);
      }

      Profiler.get().popPush("air");
      int maxAir = player.getMaxAirSupply();
      int air = Math.min(player.getAirSupply(), maxAir);
      if (player.isEyeInFluid(FluidTags.WATER) || air < maxAir) {
         airY -= (this.getVisibleVehicleHeartRows(mountHeartCount) - 1) * 10;
         if (hud.hotbar.getValue()) {
            airY -= 4;
         }

         int fullBubbles = Mth.ceil((double)(air - 2) * 10.0 / maxAir);
         int burstingBubbles = Mth.ceil((double)air * 10.0 / maxAir) - fullBubbles;
         for (int bubble = 0; bubble < fullBubbles + burstingBubbles; bubble++) {
            Identifier texture = bubble < fullBubbles ? AIR_SPRITE : AIR_POPPING_SPRITE;
            drawContext.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture, rightX - bubble * 8 - 9, airY, 9, 9);
         }
      }
      Profiler.get().pop();
   }

   @Inject(
      method = {"Lnet/minecraft/client/gui/Gui;renderScoreboardSidebar(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderScoreboardSidebarHead(GuiGraphics drawContext, DeltaTracker delta, CallbackInfo callbackInfo) {
      if (MinecraftInstance.client.level != null) {
         ScoreBoard scoreBoard = Southside.INSTANCE.getModuleManager().getModuleByClass(ScoreBoard.class);
         if (scoreBoard.isEnabled()) {
            callbackInfo.cancel();
         }
      }
   }

   @Inject(method = "renderExperienceLevel", at = @At("HEAD"), cancellable = true)
   private void southside$customExperienceLabel(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
      if (Southside.INSTANCE.getModuleManager().getModuleByClass(HUD.class).hotbar.getValue()) ci.cancel();
   }

   @Shadow
   public Font getFont() {
      return null;
   }
}
