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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.option.AttackIndicator;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.profiler.Profilers;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({InGameHud.class})
public abstract class MixinInGameHud {
   @Shadow
   @Final
   private static Identifier HOTBAR_ATTACK_INDICATOR_BACKGROUND_TEXTURE;
   @Shadow
   @Final
   private static Identifier HOTBAR_ATTACK_INDICATOR_PROGRESS_TEXTURE;
   @Shadow
   @Final
   private static Identifier EXPERIENCE_BAR_BACKGROUND_TEXTURE;
   @Shadow
   @Final
   private static Identifier EXPERIENCE_BAR_PROGRESS_TEXTURE;
   @Shadow
   @Final
   private static Identifier FOOD_EMPTY_HUNGER_TEXTURE;
   @Shadow
   @Final
   private static Identifier FOOD_HALF_HUNGER_TEXTURE;
   @Shadow
   @Final
   private static Identifier FOOD_FULL_HUNGER_TEXTURE;
   @Shadow
   @Final
   private static Identifier AIR_BURSTING_TEXTURE;
   @Shadow
   @Final
   private static Identifier ARMOR_EMPTY_TEXTURE;
   @Shadow
   @Final
   private static Identifier FOOD_EMPTY_TEXTURE;
   @Shadow
   @Final
   private static Identifier ARMOR_FULL_TEXTURE;
   @Shadow
   @Final
   private static Identifier ARMOR_HALF_TEXTURE;
   @Shadow
   @Final
   private static Identifier FOOD_HALF_TEXTURE;
   @Shadow
   @Final
   private static Identifier FOOD_FULL_TEXTURE;
   @Shadow
   @Final
   private static Identifier AIR_TEXTURE;
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   @Final
   private Random random;
   @Shadow
   private long heartJumpEndTick;
   @Shadow
   private int ticks;
   @Shadow
   private int lastHealthValue;
   @Shadow
   private long lastHealthCheckTime;
   @Shadow
   private int renderHealthValue;
   @Unique
   private EasedValue hotbarSelectionAnimation;

   @Shadow
   private LivingEntity getRiddenEntity() {
      return null;
   }

   @Shadow
   protected abstract void renderHotbarItem(
      DrawContext drawContext, int x, int y, RenderTickCounter renderTickCounter, PlayerEntity player, ItemStack stack, int seed
   );

   @Shadow
   private void renderHealthBar(
      DrawContext drawContext, PlayerEntity player, int x, int y, int rowSpacing, int regeneratingHeart,
      float maxHealth, int health, int displayedHealth, int absorption, boolean flashing
   ) {
   }

   @Inject(
      method = {"Lnet/minecraft/client/gui/hud/InGameHud;renderStatusEffectOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onRenderStatusEffectOverlayHead(DrawContext drawContext, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      NoRender noRender = Southside.INSTANCE.getModuleManager().getModuleByClass(NoRender.class);
      if (noRender.isEnabled() && noRender.vanillaEffects.getValue()) {
         callbackInfo.cancel();
      }
   }

   @Unique
   private void renderCustomHotbar(DrawContext drawContext, RenderTickCounter renderTickCounter) {
      if (this.hotbarSelectionAnimation == null) {
         this.hotbarSelectionAnimation = new EasedValue(Easing.EASE_IN_SINE, 150L);
      }

      HUD hud = Southside.INSTANCE.getModuleManager().getModuleByClass(HUD.class);
      PlayerEntity player = this.getCameraPlayer();
      if (player == null) {
         return;
      }

      int centerX = drawContext.getScaledWindowWidth() / 2;
      int leftX = centerX - 99;
      int hotbarY = drawContext.getScaledWindowHeight() - 25;
      NanoVGHelper.INSTANCE.setupAndDraw(true, context -> NanoVGHelper.INSTANCE.drawRoundedRect(
         context, leftX - 1, hotbarY - 1, 200.0F, 24.0F, 0x8C222326, 6.0F
      ));

      int selectedX = leftX + player.getInventory().selectedSlot * 22;
      this.hotbarSelectionAnimation.getValueAnimated(selectedX);
      NanoVGHelper.INSTANCE.setupAndDraw(true, context -> {
         NanoVGHelper renderer = NanoVGHelper.INSTANCE;
         float outlineX = hud.hotbarAnimation.getValue() ? (float)this.hotbarSelectionAnimation.getValue() : selectedX;
         renderer.drawHollowRoundRect(context, outlineX, hotbarY, 22.0F, 22.0F, 0xFFFFFFFF, 4.0F, 0.6F);
      });

      for (int slot = 0; slot < 9; slot++) {
         int itemX = leftX + slot * 22 + 3;
         ItemStack stack = player.getInventory().main.get(slot);
         this.renderHotbarItem(drawContext, itemX, hotbarY + 3, renderTickCounter, player, stack, slot + 1);
      }

      ItemStack offHandStack = player.getOffHandStack();
      if (!offHandStack.isEmpty()) {
         Arm offHandArm = player.getMainArm().getOpposite();
         int offHandX = offHandArm == Arm.LEFT ? leftX - 24 : centerX + 99 + 4;
         this.renderHotbarItem(drawContext, offHandX, hotbarY + 3, renderTickCounter, player, offHandStack, 10);
      }

      if (this.client.options.getAttackIndicator().getValue() == AttackIndicator.HOTBAR) {
         float cooldownProgress = player.getAttackCooldownProgress(0.0F);
         if (cooldownProgress < 1.0F) {
            int indicatorY = hotbarY + 2;
            int indicatorX = player.getMainArm() == Arm.RIGHT ? leftX - 22 : centerX + 99 + 6;
            int filledHeight = (int)(cooldownProgress * 19.0F);
            drawContext.drawGuiTexture(RenderLayer::getGuiTextured, HOTBAR_ATTACK_INDICATOR_BACKGROUND_TEXTURE, indicatorX, indicatorY, 18, 18);
            drawContext.drawGuiTexture(
               RenderLayer::getGuiTextured, HOTBAR_ATTACK_INDICATOR_PROGRESS_TEXTURE,
               18, 18, 0, 18 - filledHeight, indicatorX, indicatorY + 18 - filledHeight, 18, filledHeight
            );
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/gui/hud/InGameHud;renderHotbar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onRenderHotbarHead(DrawContext drawContext, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      HUD hud = Southside.INSTANCE.getModuleManager().getModuleByClass(HUD.class);
      if (hud.isEnabled() && hud.hotbar.getValue()) {
         this.renderCustomHotbar(drawContext, renderTickCounter);
         callbackInfo.cancel();
      }
   }

   @Shadow
   private int getHeartCount(@Nullable LivingEntity livingEntity) {
      return 0;
   }

   @Shadow
   private PlayerEntity getCameraPlayer() {
      return null;
   }

   @Shadow
   private int getHeartRows(int heartCount) {
      return 0;
   }

   /**
    * @author Southside
    * @reason Reposition the status bars when the HUD module's custom hotbar is enabled.
    */
   @Overwrite
   private void renderStatusBars(DrawContext drawContext) {
      PlayerEntity player = this.getCameraPlayer();
      if (player == null) {
         return;
      }

      int health = MathHelper.ceil(player.getHealth());
      boolean flashing = this.heartJumpEndTick > this.ticks && (this.heartJumpEndTick - this.ticks) / 3L % 2L == 1L;
      long currentTime = Util.getMeasuringTimeMs();
      if (health < this.lastHealthValue && player.timeUntilRegen > 0) {
         this.lastHealthCheckTime = currentTime;
         this.heartJumpEndTick = (long)(this.ticks + 20);
      } else if (health > this.lastHealthValue && player.timeUntilRegen > 0) {
         this.lastHealthCheckTime = currentTime;
         this.heartJumpEndTick = (long)(this.ticks + 10);
      }

      if (currentTime - this.lastHealthCheckTime > 1000L) {
         this.lastHealthValue = health;
         this.renderHealthValue = health;
         this.lastHealthCheckTime = currentTime;
      }

      this.lastHealthValue = health;
      int displayedHealth = this.renderHealthValue;
      this.random.setSeed((long)(this.ticks * 312871));
      HungerManager hungerManager = player.getHungerManager();
      int foodLevel = hungerManager.getFoodLevel();
      int leftX = drawContext.getScaledWindowWidth() / 2 - 91;
      int rightX = drawContext.getScaledWindowWidth() / 2 + 91;
      int healthY = drawContext.getScaledWindowHeight() - 39;
      float maxHealth = Math.max((float)player.getAttributeValue(EntityAttributes.MAX_HEALTH), (float)Math.max(displayedHealth, health));
      int absorption = MathHelper.ceil(player.getAbsorptionAmount());
      int heartRows = MathHelper.ceil((maxHealth + absorption) / 2.0F / 10.0F);
      int rowSpacing = Math.max(10 - (heartRows - 2), 3);
      int armorY = healthY - (heartRows - 1) * rowSpacing - 10;
      HUD hud = Southside.INSTANCE.getModuleManager().getModuleByClass(HUD.class);
      if (hud.hotbar.getValue()) {
         armorY -= 4;
      }

      int airY = healthY - 10;
      int armor = player.getArmor();
      int regeneratingHeart = -1;
      if (player.hasStatusEffect(StatusEffects.REGENERATION)) {
         regeneratingHeart = this.ticks % MathHelper.ceil(maxHealth + 5.0F);
      }

      Profilers.get().push("armor");
      if (armor > 0) {
         for (int icon = 0; icon < 10; icon++) {
            int iconX = leftX + icon * 8;
            int halfArmor = icon * 2 + 1;
            Identifier texture = halfArmor < armor ? ARMOR_FULL_TEXTURE : halfArmor == armor ? ARMOR_HALF_TEXTURE : ARMOR_EMPTY_TEXTURE;
            drawContext.drawGuiTexture(RenderLayer::getGuiTextured, texture, iconX, armorY, 9, 9);
         }
      }

      Profilers.get().swap("health");
      if (hud.hotbar.getValue()) {
         healthY -= 4;
      }
      this.renderHealthBar(drawContext, player, leftX, healthY, rowSpacing, regeneratingHeart, maxHealth, health, displayedHealth, absorption, flashing);

      LivingEntity riddenEntity = this.getRiddenEntity();
      int mountHeartCount = this.getHeartCount(riddenEntity);
      if (mountHeartCount == 0) {
         Profilers.get().swap("food");
         for (int icon = 0; icon < 10; icon++) {
            int foodY = healthY;
            Identifier emptyTexture;
            Identifier halfTexture;
            Identifier fullTexture;
            if (player.hasStatusEffect(StatusEffects.HUNGER)) {
               emptyTexture = FOOD_EMPTY_HUNGER_TEXTURE;
               halfTexture = FOOD_HALF_HUNGER_TEXTURE;
               fullTexture = FOOD_FULL_HUNGER_TEXTURE;
            } else {
               emptyTexture = FOOD_EMPTY_TEXTURE;
               halfTexture = FOOD_HALF_TEXTURE;
               fullTexture = FOOD_FULL_TEXTURE;
            }

            if (player.getHungerManager().getSaturationLevel() <= 0.0F && this.ticks % (foodLevel * 3 + 1) == 0) {
               foodY = healthY + (this.random.nextInt(3) - 1);
            }

            int foodX = rightX - icon * 8 - 9;
            drawContext.drawGuiTexture(RenderLayer::getGuiTextured, emptyTexture, foodX, foodY, 9, 9);
            if (icon * 2 + 1 < foodLevel) {
               drawContext.drawGuiTexture(RenderLayer::getGuiTextured, fullTexture, foodX, foodY, 9, 9);
            } else if (icon * 2 + 1 == foodLevel) {
               drawContext.drawGuiTexture(RenderLayer::getGuiTextured, halfTexture, foodX, foodY, 9, 9);
            }
         }
         airY -= 10;
      }

      Profilers.get().swap("air");
      int maxAir = player.getMaxAir();
      int air = Math.min(player.getAir(), maxAir);
      if (player.isSubmergedIn(FluidTags.WATER) || air < maxAir) {
         airY -= (this.getHeartRows(mountHeartCount) - 1) * 10;
         if (hud.hotbar.getValue()) {
            airY -= 4;
         }

         int fullBubbles = MathHelper.ceil((double)(air - 2) * 10.0 / maxAir);
         int burstingBubbles = MathHelper.ceil((double)air * 10.0 / maxAir) - fullBubbles;
         for (int bubble = 0; bubble < fullBubbles + burstingBubbles; bubble++) {
            Identifier texture = bubble < fullBubbles ? AIR_TEXTURE : AIR_BURSTING_TEXTURE;
            drawContext.drawGuiTexture(RenderLayer::getGuiTextured, texture, rightX - bubble * 8 - 9, airY, 9, 9);
         }
      }
      Profilers.get().pop();
   }

   @Inject(
      method = {"Lnet/minecraft/client/gui/hud/InGameHud;renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderScoreboardSidebarHead(DrawContext drawContext, ScoreboardObjective scoreboardObjective, CallbackInfo callbackInfo) {
      if (MinecraftInstance.client.world != null) {
         ScoreBoard scoreBoard = Southside.INSTANCE.getModuleManager().getModuleByClass(ScoreBoard.class);
         if (scoreBoard.isEnabled()) {
            callbackInfo.cancel();
         }
      }
   }

   /**
    * @author Southside
    * @reason Reposition the experience bar for the custom hotbar.
    */
   @Overwrite
   private void renderExperienceBar(DrawContext drawContext, int x) {
      HUD hud = Southside.INSTANCE.getModuleManager().getModuleByClass(HUD.class);
      boolean customHotbar = hud.hotbar.getValue();
      if (this.client.player.getNextLevelExperience() <= 0) {
         return;
      }

      Profilers.get().push("expBar");
      int filledWidth = (int)(this.client.player.experienceProgress * 183.0F);
      int barY = drawContext.getScaledWindowHeight() - 32;
      if (!customHotbar) {
         barY += 3;
      }

      if (customHotbar) {
         this.renderCustomExperienceBar(x, barY, filledWidth, this.client.player.experienceLevel);
      } else {
         drawContext.drawGuiTexture(RenderLayer::getGuiTextured, EXPERIENCE_BAR_BACKGROUND_TEXTURE, x, barY, 182, 5);
         if (filledWidth > 0) {
            drawContext.drawGuiTexture(RenderLayer::getGuiTextured, EXPERIENCE_BAR_PROGRESS_TEXTURE, 182, 5, 0, 0, x, barY, filledWidth, 5);
         }
         this.renderVanillaExperienceLevel(drawContext);
      }
      Profilers.get().pop();
   }

   @Unique
   private void renderCustomExperienceBar(int x, int y, int filledWidth, int level) {
      NanoVGHelper.INSTANCE.setupAndDraw(true, context -> {
         NanoVGHelper.INSTANCE.drawRoundedRect(context, x, y, 182.0F, 4.0F, 0xFF333333, 1.0F);
         if (filledWidth > 0) {
            NanoVGHelper.INSTANCE.drawRoundedRect(context, x, y, filledWidth, 3.0F, 0xFF55CC55, 1.0F);
         }

         if (level > 0) {
            Profilers.get().push("expLevel");
            String text = String.valueOf(level);
            float textWidth = NanoVGHelper.INSTANCE.getTextWidth(context, text, 9.0F, Fonts.BOLD);
            float textX = x + (182.0F - textWidth) / 2.0F;
            float textY = y - 5;
            NanoVGHelper.INSTANCE.drawText(context, text, textX - 1.0F, textY, 0xFF000000, 9.0F, Fonts.BOLD);
            NanoVGHelper.INSTANCE.drawText(context, text, textX + 1.0F, textY, 0xFF000000, 9.0F, Fonts.BOLD);
            NanoVGHelper.INSTANCE.drawText(context, text, textX, textY - 1.0F, 0xFF000000, 9.0F, Fonts.BOLD);
            NanoVGHelper.INSTANCE.drawText(context, text, textX, textY + 1.0F, 0xFF000000, 9.0F, Fonts.BOLD);
            NanoVGHelper.INSTANCE.drawText(context, text, textX, textY, 0xFF55CC55, 9.0F, Fonts.BOLD);
            Profilers.get().pop();
         }
      });
   }

   @Unique
   private void renderVanillaExperienceLevel(DrawContext drawContext) {
      if (this.client.player.experienceLevel > 0) {
         Profilers.get().push("expLevel");
         String text = String.valueOf(this.client.player.experienceLevel);
         int textX = (drawContext.getScaledWindowWidth() - this.getTextRenderer().getWidth(text)) / 2;
         int textY = drawContext.getScaledWindowHeight() - 31 - 4;
         drawContext.drawText(this.getTextRenderer(), text, textX + 1, textY, 0, false);
         drawContext.drawText(this.getTextRenderer(), text, textX - 1, textY, 0, false);
         drawContext.drawText(this.getTextRenderer(), text, textX, textY + 1, 0, false);
         drawContext.drawText(this.getTextRenderer(), text, textX, textY - 1, 0, false);
         drawContext.drawText(this.getTextRenderer(), text, textX, textY, 0x80FF20, false);
         Profilers.get().pop();
      }
   }

   @Shadow
   public TextRenderer getTextRenderer() {
      return null;
   }
}
