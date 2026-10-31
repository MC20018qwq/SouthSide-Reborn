package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.gui.animation.EasedValue;
import dev.southside.gui.animation.Easing;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.HUD;
import dev.southside.module.impl.render.NoRender;
import dev.southside.module.impl.render.ScoreBoard;
import dev.southside.util.MinecraftInstance;
import java.awt.Color;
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
public abstract class InGameHudMixin {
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
   private EasedValue H;

   @Shadow
   private LivingEntity getRiddenEntity() {
      return null;
   }

   @Shadow
   protected abstract void renderHotbarItem(DrawContext drawContext, int n, int n2, RenderTickCounter renderTickCounter, PlayerEntity playerEntity, ItemStack itemStack, int n3);

   @Shadow
   private void renderHealthBar(
      DrawContext drawContext, PlayerEntity playerEntity, int n, int n2, int n3, int n4, float f, int n5, int n6, int n7, boolean flag
   ) {
   }

   @Inject(
      method = {"Lnet/minecraft/client/gui/hud/InGameHud;renderStatusEffectOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onRenderStatusEffectOverlayHead(DrawContext drawContext, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<NoRender> clazz = NoRender.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      NoRender noRender = (NoRender)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      if (noRender.isEnabled() && noRender.vanillaEffects.getValue()) {
         callbackInfo.cancel();
      }
   }

   @Unique
   private void k(float f, DrawContext drawContext, RenderTickCounter renderTickCounter) {
      if (this.H == null) {
         this.H = new EasedValue(Easing.EASE_IN_SINE, 150L);
      }

      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<HUD> clazz = HUD.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      HUD hud = (HUD)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      PlayerEntity cameraPlayer = this.getCameraPlayer();
      if (cameraPlayer != null) {
         int n = drawContext.getScaledWindowWidth() / 2;
         int n2 = drawContext.getScaledWindowHeight() - 25;
         float f2 = 6.0F;
         int n3 = new Color(34, 35, 38, 140).getRGB();
         NanoVGRenderer.instance
            .beginFrame(
               74081765030516L,
               true,
               var4 -> NanoVGRenderer.instance
                     .drawRoundedRect(var4, (float)(n - 198 / 2 - 1), (float)(n2 - 1), (float)(198 + 2), 51467338689617L, (float)(22 + 2), n3, f2)
            );
         int n4 = cameraPlayer.getInventory().selectedSlot;
         int n5 = n - 198 / 2 + n4 * 22;
         this.H.getValueAnimated((double)n5);
         int n6 = new Color(255, 255, 255, 255).getRGB();
         NanoVGRenderer.instance.beginFrame(74081765030516L, true, var6 -> {
            NanoVGRenderer instance = NanoVGRenderer.instance;
            NanoVGRenderer nanoVGRenderer;
            long l;
            float f3;
            if (!hud.hotbarAnimation.getValue()) {
               NanoVGRenderer nanoVGRenderer2 = instance;
               f3 = (float)n5;
               l = var6;
               nanoVGRenderer = nanoVGRenderer2;
            } else {
               f3 = (float)this.H.getValue();
               l = var6;
               nanoVGRenderer = instance;
            }

            nanoVGRenderer.drawRoundedOutline(l, f3, (float)n2, (float)22, 82259409755868L, (float)22, n6, f2 - 2.0F, 0.6F);
         });

         for (int i = 0; i < 9; i++) {
            int n7 = n - 198 / 2 + i * 22 + 3;
            int n8 = n2 + 3;
            ItemStack itemStack = cameraPlayer.getInventory().main.get(i);
            this.renderHotbarItem(drawContext, n7, n8, renderTickCounter, cameraPlayer, itemStack, i + 1);
         }

         ItemStack offHandStack = cameraPlayer.getOffHandStack();
         if (!offHandStack.isEmpty()) {
            Arm opposite = cameraPlayer.getMainArm().getOpposite();
            int n9;
            if (opposite == Arm.LEFT) {
               n9 = n - 198 / 2 - 24;
            } else {
               n9 = n + 198 / 2 + 4;
            }

            this.renderHotbarItem(drawContext, n9, n2 + 3, renderTickCounter, cameraPlayer, offHandStack, 10);
         }

         if (this.client.options.getAttackIndicator().getValue() == AttackIndicator.HOTBAR) {
            float attackCooldownProgress = cameraPlayer.getAttackCooldownProgress(0.0F);
            if (attackCooldownProgress < 1.0F) {
               int n10 = n2 + 2;
               int n11;
               if (cameraPlayer.getMainArm() == Arm.RIGHT) {
                  n11 = n - 198 / 2 - 22;
               } else {
                  n11 = n + 198 / 2 + 6;
               }

               int n12 = (int)(attackCooldownProgress * 19.0F);
               drawContext.drawGuiTexture(RenderLayer::getGuiTextured, HOTBAR_ATTACK_INDICATOR_BACKGROUND_TEXTURE, n11, n10, 18, 18);
               drawContext.drawGuiTexture(
                  RenderLayer::getGuiTextured, HOTBAR_ATTACK_INDICATOR_PROGRESS_TEXTURE, 18, 18, 0, 18 - n12, n11, n10 + 18 - n12, 18, n12
               );
            }
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/gui/hud/InGameHud;renderHotbar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onRenderHotbarHead(DrawContext drawContext, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<HUD> clazz = HUD.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      HUD hud = (HUD)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      if (hud.isEnabled() && hud.hotbar.getValue()) {
         this.k(renderTickCounter.getTickDelta(false), drawContext, renderTickCounter);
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
   private int getHeartRows(int n) {
      return 0;
   }

   @Overwrite
   private void renderStatusBars(DrawContext drawContext) {
      PlayerEntity cameraPlayer = this.getCameraPlayer();
      if (cameraPlayer != null) {
         int n = MathHelper.ceil(cameraPlayer.getHealth());
         boolean flag;
         if (this.heartJumpEndTick > (long)this.ticks && (this.heartJumpEndTick - (long)this.ticks) / 3L % 2L == 1L) {
            flag = true;
         } else {
            flag = false;
         }

         long measuringTimeMs = Util.getMeasuringTimeMs();
         if (n < this.lastHealthValue && cameraPlayer.timeUntilRegen > 0) {
            this.lastHealthCheckTime = measuringTimeMs;
            this.heartJumpEndTick = (long)(this.ticks + 20);
         } else if (n > this.lastHealthValue && cameraPlayer.timeUntilRegen > 0) {
            this.lastHealthCheckTime = measuringTimeMs;
            this.heartJumpEndTick = (long)(this.ticks + 10);
         }

         if (measuringTimeMs - this.lastHealthCheckTime > 1000L) {
            this.lastHealthValue = n;
            this.renderHealthValue = n;
            this.lastHealthCheckTime = measuringTimeMs;
         }

         this.lastHealthValue = n;
         int renderHealthValue = this.renderHealthValue;
         this.random.setSeed((long)(this.ticks * 312871));
         HungerManager hungerManager = cameraPlayer.getHungerManager();
         int foodLevel = hungerManager.getFoodLevel();
         int n2 = drawContext.getScaledWindowWidth() / 2 - 91;
         int n3 = drawContext.getScaledWindowWidth() / 2 + 91;
         int n4 = drawContext.getScaledWindowHeight() - 39;
         float f = Math.max((float)cameraPlayer.getAttributeValue(EntityAttributes.MAX_HEALTH), (float)Math.max(renderHealthValue, n));
         int n5 = MathHelper.ceil(cameraPlayer.getAbsorptionAmount());
         int n6 = MathHelper.ceil((f + (float)n5) / 2.0F / 10.0F);
         int n7 = Math.max(10 - (n6 - 2), 3);
         int n8 = n4 - (n6 - 1) * n7 - 10;
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<HUD> clazz = HUD.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         if (((HUD)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).hotbar.getValue()) {
            n8 -= 4;
         }

         int n9 = n4 - 10;
         int armor2 = cameraPlayer.getArmor();
         int n10 = -1;
         if (cameraPlayer.hasStatusEffect(StatusEffects.REGENERATION)) {
            n10 = this.ticks % MathHelper.ceil(f + 5.0F);
         }

         Profilers.get().push("armor");

         for (int i = 0; i < 10; i++) {
            if (armor2 > 0) {
               int n11 = n2 + i * 8;
               if (i * 2 + 1 < armor2) {
                  drawContext.drawGuiTexture(RenderLayer::getGuiTextured, ARMOR_FULL_TEXTURE, n11, n8, 9, 9);
               }

               if (i * 2 + 1 == armor2) {
                  drawContext.drawGuiTexture(RenderLayer::getGuiTextured, ARMOR_HALF_TEXTURE, n11, n8, 9, 9);
               }

               if (i * 2 + 1 > armor2) {
                  drawContext.drawGuiTexture(RenderLayer::getGuiTextured, ARMOR_EMPTY_TEXTURE, n11, n8, 9, 9);
               }
            }
         }

         Profilers.get().swap("health");
         moduleManager = Southside.INSTANCE.getModuleManager();
         Class<HUD> clazz3 = HUD.class;
         moduleManager2 = moduleManager;
         Class clazz4 = clazz3;
         if (((HUD)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow()).hotbar.getValue()) {
            n4 -= 4;
         }

         this.renderHealthBar(drawContext, cameraPlayer, n2, n4, n7, n10, f, n, renderHealthValue, n5, flag);
         LivingEntity riddenEntity = this.getRiddenEntity();
         int heartCount = this.getHeartCount(riddenEntity);
         if (heartCount == 0) {
            Profilers.get().swap("food");

            for (int j = 0; j < 10; j++) {
               int n12 = n4;
               Identifier identifier;
               Identifier identifier2;
               Identifier identifier3;
               if (cameraPlayer.hasStatusEffect(StatusEffects.HUNGER)) {
                  identifier = FOOD_EMPTY_HUNGER_TEXTURE;
                  identifier2 = FOOD_HALF_HUNGER_TEXTURE;
                  identifier3 = FOOD_FULL_HUNGER_TEXTURE;
               } else {
                  identifier = FOOD_EMPTY_TEXTURE;
                  identifier2 = FOOD_HALF_TEXTURE;
                  identifier3 = FOOD_FULL_TEXTURE;
               }

               if (cameraPlayer.getHungerManager().getSaturationLevel() <= 0.0F && this.ticks % (foodLevel * 3 + 1) == 0) {
                  n12 = n4 + (this.random.nextInt(3) - 1);
               }

               int n13 = n3 - j * 8 - 9;
               drawContext.drawGuiTexture(RenderLayer::getGuiTextured, identifier, n13, n12, 9, 9);
               if (j * 2 + 1 < foodLevel) {
                  drawContext.drawGuiTexture(RenderLayer::getGuiTextured, identifier3, n13, n12, 9, 9);
               }

               if (j * 2 + 1 == foodLevel) {
                  drawContext.drawGuiTexture(RenderLayer::getGuiTextured, identifier2, n13, n12, 9, 9);
               }
            }

            n9 -= 10;
         }

         Profilers.get().swap("air");
         int maxAir = cameraPlayer.getMaxAir();
         int n14 = Math.min(cameraPlayer.getAir(), maxAir);
         if (cameraPlayer.isSubmergedIn(FluidTags.WATER) || n14 < maxAir) {
            int n15 = this.getHeartRows(heartCount) - 1;
            n9 -= n15 * 10;
            moduleManager = Southside.INSTANCE.getModuleManager();
            Class<HUD> clazz5 = HUD.class;
            moduleManager2 = moduleManager;
            Class clazz6 = clazz5;
            if (((HUD)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x)).findFirst().orElseThrow()).hotbar.getValue()) {
               n9 -= 4;
            }

            int n16 = MathHelper.ceil((double)(n14 - 2) * 10.0 / (double)maxAir);
            int n17 = MathHelper.ceil((double)n14 * 10.0 / (double)maxAir) - n16;

            for (int k = 0; k < n16 + n17; k++) {
               if (k < n16) {
                  drawContext.drawGuiTexture(RenderLayer::getGuiTextured, AIR_TEXTURE, n3 - k * 8 - 9, n9, 9, 9);
               } else {
                  drawContext.drawGuiTexture(RenderLayer::getGuiTextured, AIR_BURSTING_TEXTURE, n3 - k * 8 - 9, n9, 9, 9);
               }
            }
         }

         Profilers.get().pop();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/gui/hud/InGameHud;renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderScoreboardSidebarHead(DrawContext drawContext, ScoreboardObjective scoreboardObjective, CallbackInfo callbackInfo) {
      if (MinecraftInstance.client.world != null) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<ScoreBoard> clazz = ScoreBoard.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         if (((ScoreBoard)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
            callbackInfo.cancel();
         }
      }
   }

   @Overwrite
   private void renderExperienceBar(DrawContext drawContext, int n) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<HUD> clazz = HUD.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      boolean hotbar = ((HUD)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).hotbar.getValue();
      int nextLevelExperience = this.client.player.getNextLevelExperience();
      if (nextLevelExperience > 0) {
         Profilers.get().push("expBar");
         int n2 = (int)(this.client.player.experienceProgress * 183.0F);
         int n3 = drawContext.getScaledWindowHeight() - 32;
         if (!hotbar) {
            n3 += 3;
         }

         if (hotbar) {
            int n4 = n3;
            int experienceLevel = this.client.player.experienceLevel;
            NanoVGRenderer.instance.beginFrame(74081765030516L, true, var4 -> {
               NanoVGRenderer.instance.drawRoundedRect(var4, (float)n, (float)n4, 182.0F, 51467338689617L, 4.0F, -13421773, 1.0F);
               if (n2 > 0) {
                  NanoVGRenderer.instance.drawRoundedRect(var4, (float)n, (float)n4, (float)n2, 51467338689617L, 3.0F, -11154347, 1.0F);
               }

               if (experienceLevel > 0) {
                  Profilers.get().push("expLevel");
                  String str = String.valueOf(experienceLevel);
                  float textWidth = NanoVGRenderer.instance.getTextWidth(var4, str, 9.0F, FontRegistry.interBold);
                  float f = (float)n + (182.0F - textWidth) / 2.0F;
                  float f2 = (float)(n4 - 5);
                  NanoVGRenderer.instance.drawTextLeftTop(var4, str, f - 1.0F, f2, -16777216, 9.0F, FontRegistry.interBold);
                  NanoVGRenderer.instance.drawTextLeftTop(var4, str, f + 1.0F, f2, -16777216, 9.0F, FontRegistry.interBold);
                  NanoVGRenderer.instance.drawTextLeftTop(var4, str, f, f2 - 1.0F, -16777216, 9.0F, FontRegistry.interBold);
                  NanoVGRenderer.instance.drawTextLeftTop(var4, str, f, f2 + 1.0F, -16777216, 9.0F, FontRegistry.interBold);
                  NanoVGRenderer.instance.drawTextLeftTop(var4, str, f, f2, -11154347, 9.0F, FontRegistry.interBold);
                  Profilers.get().pop();
               }
            });
         } else {
            drawContext.drawGuiTexture(RenderLayer::getGuiTextured, EXPERIENCE_BAR_BACKGROUND_TEXTURE, n, n3, 182, 5);
            if (n2 > 0) {
               drawContext.drawGuiTexture(RenderLayer::getGuiTextured, EXPERIENCE_BAR_PROGRESS_TEXTURE, 182, 5, 0, 0, n, n3, n2, 5);
            }

            if (this.client.player.experienceLevel > 0) {
               Profilers.get().push("expLevel");
               String str2 = String.valueOf(this.client.player.experienceLevel);
               int n5 = (drawContext.getScaledWindowWidth() - this.getTextRenderer().getWidth(str2)) / 2;
               int n6 = drawContext.getScaledWindowHeight() - 31 - 4;
               drawContext.drawText(this.getTextRenderer(), str2, n5 + 1, n6, 0, false);
               drawContext.drawText(this.getTextRenderer(), str2, n5 - 1, n6, 0, false);
               drawContext.drawText(this.getTextRenderer(), str2, n5, n6 + 1, 0, false);
               drawContext.drawText(this.getTextRenderer(), str2, n5, n6 - 1, 0, false);
               drawContext.drawText(this.getTextRenderer(), str2, n5, n6, 8453920, false);
               Profilers.get().pop();
            }
         }

         Profilers.get().pop();
      }
   }

   @Shadow
   public TextRenderer getTextRenderer() {
      return null;
   }
}
