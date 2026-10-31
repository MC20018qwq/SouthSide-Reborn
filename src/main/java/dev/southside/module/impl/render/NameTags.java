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
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.GodItemDetector;
import dev.southside.module.impl.misc.HackerDetector;
import dev.southside.module.impl.misc.MurderFinder;
import dev.southside.module.impl.misc.Teams;
import dev.southside.player.FakePlayerEntity;
import dev.southside.player.FriendManager;
import dev.southside.render.nanovg.NanoVgPainter;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import dev.southside.util.render.WorldToScreen;
import java.awt.Color;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class NameTags extends Module {
   public static NameTags nameTags;
   public final ModeSetting style;
   public final BooleanSetting distanceScale;
   public final BooleanSetting showGodItem;
   public final BooleanSetting showMurder;
   public final BooleanSetting hideVanillaName;
   public final BooleanSetting hideMe;
   public final BooleanSetting customScale;
   public final BooleanSetting backgroundGlow;
   public final BooleanSetting displayIRC;
   public final NumberSetting scale;

   public void drawNameTag(LivingEntity livingEntity, float f, Vec2f vec2f, NanoVGRenderer nanoVGRenderer, ScissorStack scissorStack, String str, long l) {
      double d;
      if (this.customScale.getValue()) {
         d = this.scale.asDouble();
      } else if (this.distanceScale.getValue()) {
         d = this.computeDistanceScale(livingEntity, f);
      } else {
         d = 1.0;
      }

      float f2 = (float)d;
      NanoVgPainter.scale(vec2f.x, vec2f.y, f2);
      nanoVGRenderer.translate(l, vec2f.x, vec2f.y);
      if (this.style.getCurrentValue().equals("Classic")) {
         float f3 = 197.5F;
         float lineHeight = nanoVGRenderer.getLineHeight(l, 12.0F, FontRegistry.interRegular);
         float f4 = f3 / 2.0F;
         float f5 = -f3 / 2.0F;
         float f6 = -62.5F;
         float f7 = -10.0F;
         float f8 = 7.5F;
         float f9 = MathHelper.clamp(livingEntity.getHealth() / livingEntity.getMaxHealth(), 0.0F, 1.0F);
         if (this.backgroundGlow.getValue()) {
            nanoVGRenderer.drawRoundedGlowShadow(l, f5, f6, f4 - f5, f7 - f6, 10.0F, 0.0F, f8, new Color(34, 35, 38, 191));
         }

         nanoVGRenderer.drawRoundedRect(l, f5, f6, f4 - f5, 51467338689617L, f7 - f6, new Color(34, 35, 38, 191).getRGB(), f8);
         Rect rect = scissorStack.pushScissor(l, f5, 123779087867067L, f7 - 4.0F, (f4 - f5) * f9, 4.0F);
         nanoVGRenderer.drawRoundedRectVarying(l, f5, f6, f4 - f5, f7 - f6, Color.WHITE.getRGB(), 0.0F, 0.0F, f8, f8);
         scissorStack.removeScissor(l, rect);
         float f10 = 30.0F;
         float f11 = (52.5F - f10) / 2.0F + lineHeight / 2.0F;
         int n = new Color(255, 255, 255, 255).getRGB();
         nanoVGRenderer.drawTextCenteredTop(l, str, f5 + 9.0F, f6 + f11, n, 13.0F, FontRegistry.interSemiBold);
         nanoVGRenderer.drawTextCenteredTop(
            l,
            String.format("Health: %.1f / %.1f", livingEntity.getHealth(), livingEntity.getMaxHealth()),
            f5 + 9.0F,
            f6 + f11 + lineHeight + 4.5F,
            n,
            8.0F,
            FontRegistry.interRegular
         );
      } else if (this.style.getCurrentValue().equals("Summer")) {
         double d2 = Module.minecraftClient.gameRenderer.getCamera().getPos().distanceTo(livingEntity.getLerpedPos(f));
         short s = 21854;
         String str2 = " " + (int)livingEntity.getHealth() + "HP";
         String str3 = " " + String.format("%.1f", d2) + "m";
         float f12 = 13.0F;
         float lineHeight2 = nanoVGRenderer.getLineHeight(l, f12, FontRegistry.interSemiBold);
         float textWidth = nanoVGRenderer.getTextWidth(l, str, f12, FontRegistry.interSemiBold);
         float textWidth2 = nanoVGRenderer.getTextWidth(l, str2, f12, FontRegistry.interSemiBold);
         float textWidth3 = nanoVGRenderer.getTextWidth(l, str3, f12, FontRegistry.interSemiBold);
         float f13 = textWidth + textWidth2 + textWidth3;
         float f14 = 10.0F;
         float f15 = f13 + f14 * 2.0F;
         float f16 = lineHeight2 + f14 * 2.0F;
         float f17 = -f15 / 2.0F;
         float f18 = -f16 / 2.0F;
         float f19 = 2.0F;
         f19 = 2.0F;
         float f20 = 7.5F;
         if (this.backgroundGlow.getValue()) {
            nanoVGRenderer.drawRoundedGlowShadow(l, f17, f18, f15, f16, 10.0F, 0.0F, f20, new Color(0, 0, 0, 76));
         }

         nanoVGRenderer.drawRoundedRect(l, f17, f18, f15, 51467338689617L, f16, new Color(0, 0, 0, 76).getRGB(), f20);
         float f21 = f18 + f14 + lineHeight2 / 2.0F;
         float f22 = f17 + f14;
         int n2 = new Color(255, 255, 255).getRGB();
         long l2 = 3853538482880L;
         Font interSemiBold = FontRegistry.interSemiBold;
         int n3 = n2;
         nanoVGRenderer.drawTextCenteredTop(l, str, f22, f21, n3, f12, interSemiBold);
         f22 += textWidth;
         n2 = new Color(255, 255, 255).getRGB();
         l2 = 3853538482880L;
         Font interSemiBold2 = FontRegistry.interSemiBold;
         int n4 = n2;
         nanoVGRenderer.drawTextCenteredTop(l, str2, f22, f21, n4, f12, interSemiBold2);
         f22 += textWidth2;
         n2 = new Color(128, 128, 128).getRGB();
         l2 = 3853538482880L;
         Font interSemiBold3 = FontRegistry.interSemiBold;
         int n5 = n2;
         nanoVGRenderer.drawTextCenteredTop(l, str3, f22, f21, n5, f12, interSemiBold3);
      } else if (this.style.getCurrentValue().equals("Retro")) {
         float f23 = Math.max(
               nanoVGRenderer.getTextWidth(l, str, 18.0F, FontRegistry.interSemiBold),
               nanoVGRenderer.getTextWidth(l, String.format("Health: %.1f / %.1f", livingEntity.getHealth(), livingEntity.getMaxHealth()), 12.0F, FontRegistry.interRegular)
            )
            + 18.0F;
         float lineHeight3 = nanoVGRenderer.getLineHeight(l, 12.0F, FontRegistry.interRegular);
         float f24 = f23 / 2.0F;
         float f25 = -f23 / 2.0F;
         float f26 = -62.5F;
         float f27 = -10.0F;
         float f28 = 7.5F;
         float f29 = MathHelper.clamp(livingEntity.getHealth() / livingEntity.getMaxHealth(), 0.0F, 1.0F);
         if (this.backgroundGlow.getValue()) {
            nanoVGRenderer.drawRoundedGlowShadow(l, f25, f26, f24 - f25, f27 - f26, 10.0F, 0.0F, f28, new Color(34, 35, 38, 191));
         }

         float f30 = 30.0F;
         float f31 = (60.0F - f30) / 2.0F + lineHeight3 / 2.0F;
         int n6 = new Color(255, 255, 255, 255).getRGB();
         int n7 = new Color(0, 0, 0, 255).getRGB();
         Rect rect2 = scissorStack.pushScissor(
            l, f25 + (f24 - f25) * f29, 123779087867067L, f26, f24 - f25 - (f24 - f25) * f29, f27 - f26
         );
         nanoVGRenderer.drawRoundedRect(l, f25, f26, f24 - f25, 51467338689617L, f27 - f26, new Color(34, 35, 38, 191).getRGB(), f28);
         nanoVGRenderer.drawTextCenteredTop(l, str, f25 + 9.0F, f26 + f31, n6, 18.0F, FontRegistry.interSemiBold);
         nanoVGRenderer.drawTextCenteredTop(
            l,
            String.format("Health: %.1f / %.1f", livingEntity.getHealth(), livingEntity.getMaxHealth()),
            f25 + 9.0F,
            f26 + f31 + lineHeight3 + 4.5F,
            n6,
            12.0F,
            FontRegistry.interRegular
         );
         scissorStack.removeScissor(l, rect2);
         Rect rect3 = scissorStack.pushScissor(l, f25, 123779087867067L, f26, (f24 - f25) * f29, f27 - f26);
         nanoVGRenderer.drawRoundedRect(l, f25, f26, f24 - f25, 51467338689617L, f27 - f26, new Color(255, 255, 255, 127).getRGB(), f28);
         nanoVGRenderer.drawTextCenteredTop(l, str, f25 + 9.0F, f26 + f31, n7, 18.0F, FontRegistry.interSemiBold);
         nanoVGRenderer.drawTextCenteredTop(
            l,
            String.format("Health: %.1f / %.1f", livingEntity.getHealth(), livingEntity.getMaxHealth()),
            f25 + 9.0F,
            f26 + f31 + lineHeight3 + 4.5F,
            n7,
            12.0F,
            FontRegistry.interRegular
         );
         scissorStack.removeScissor(l, rect3);
      } else if (this.style.getCurrentValue().equals("Simple")) {
         double d3 = Module.minecraftClient.gameRenderer.getCamera().getPos().distanceTo(livingEntity.getLerpedPos(f));
         String str4 = " " + (int)livingEntity.getHealth() + "HP";
         String str5 = " " + String.format("%.1f", d3) + "m";
         float f32 = 13.0F;
         float lineHeight4 = nanoVGRenderer.getLineHeight(l, f32, FontRegistry.interSemiBold);
         float textWidth4 = nanoVGRenderer.getTextWidth(l, str, f32, FontRegistry.interSemiBold);
         float textWidth5 = nanoVGRenderer.getTextWidth(l, str4, f32, FontRegistry.interSemiBold);
         float textWidth6 = nanoVGRenderer.getTextWidth(l, str5, f32, FontRegistry.interSemiBold);
         float f33 = textWidth4 + textWidth5 + textWidth6;
         float f34 = 10.0F;
         float f35 = f33 + f34 * 2.0F;
         float f36 = lineHeight4 + f34 * 2.0F;
         float f37 = -f35 / 2.0F;
         float f38 = -f36 / 2.0F;
         nanoVGRenderer.drawRect(l, f37, 47859392016180L, f38, f35, f36, new Color(0, 0, 0, 180).getRGB());
         float f39 = f38 + f34 + lineHeight4 / 2.0F;
         float f40 = f37 + f34;
         int rgb = Color.WHITE.getRGB();
         long l3 = 3853538482880L;
         Font interSemiBold4 = FontRegistry.interSemiBold;
         int n8 = rgb;
         nanoVGRenderer.drawTextCenteredTop(l, str, f40, f39, n8, f32, interSemiBold4);
         f40 += textWidth4;
         rgb = Color.WHITE.getRGB();
         l3 = 3853538482880L;
         Font interSemiBold5 = FontRegistry.interSemiBold;
         int n9 = rgb;
         nanoVGRenderer.drawTextCenteredTop(l, str4, f40, f39, n9, f32, interSemiBold5);
         f40 += textWidth5;
         rgb = new Color(180, 180, 180).getRGB();
         l3 = 3853538482880L;
         Font interSemiBold6 = FontRegistry.interSemiBold;
         int n10 = rgb;
         nanoVGRenderer.drawTextCenteredTop(l, str5, f40, f39, n10, f32, interSemiBold6);
         float f41 = MathHelper.clamp(livingEntity.getHealth() / livingEntity.getMaxHealth(), 0.0F, 1.0F);
         float f42 = 2.0F;
         nanoVGRenderer.drawRect(l, f37, 47859392016180L, f38 + f36, f35, f42, new Color(255, 255, 255, 30).getRGB());
         nanoVGRenderer.drawRect(l, f37, 47859392016180L, f38 + f36, f35 * f41, f42, new Color(255, 255, 255, 220).getRGB());
      }

      nanoVGRenderer.translate(l, -vec2f.x, -vec2f.y);
      NanoVgPainter.restore();
   }

   public double computeDistanceScale(Entity entity, float f) {
      double d = Module.minecraftClient.gameRenderer.getCamera().getPos().distanceTo(entity.getLerpedPos(f));
      return MathHelper.clamp(1.0 - d * 0.01, 0.5, 2.147483647E9);
   }

   public NameTags() {
      super(Category.Render, "NameTags", "视奸。。。");
      String[] strs = new String[]{"Classic", "Summer", "Retro", "Simple"};
      Integer integer = 0;
      String str = "Choose nametag style";
      String[] strs2 = strs;
      this.style = new ModeSetting("Style", strs2, str, 2, integer);
      this.distanceScale = new BooleanSetting("Distance Scale", false);
      this.showGodItem = new BooleanSetting("Show GodItem", true);
      this.showMurder = new BooleanSetting("Show Murder", true);
      this.hideVanillaName = new BooleanSetting("Hide Vanilla Name", true);
      this.hideMe = new BooleanSetting("Hide Me", true);
      this.customScale = new BooleanSetting("Custom Scale", false);
      this.backgroundGlow = new BooleanSetting("Background Glow", false);
      this.displayIRC = new BooleanSetting("Display IRC", true);
      this.scale = new NumberSetting("Scale", 1.0F, 0.1F, 20288, 6821, 10986, 10.0F, 0.1F);
      nameTags = this;
   }

   public static void checkIrcUser(LivingEntity livingEntity, AtomicBoolean atomicBoolean, AtomicReference atomicReference, OnlineUser onlineUser) {
      if (onlineUser.N().contains(livingEntity.getUuid().toString())) {
         atomicBoolean.set(true);
         atomicReference.set(onlineUser.getUsername());
      }
   }

   public Boolean isScaleSliderHidden() {
      boolean flag;
      if (this.customScale.getValue() && !this.distanceScale.getValue()) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   @EventTarget
   public final void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      for (Entity entity : Module.minecraftClient.world.getEntities()) {
         Entity entity2 = entity;
         boolean flag;
         if (entity2 != null && !(entity2 instanceof FakePlayerEntity)) {
            Targets targets = Targets.targets;
            if (entity2 instanceof PlayerEntity) {
               flag = targets.players.getValue();
            } else if (entity2 instanceof MobEntity && !(entity2 instanceof VillagerEntity) && !(entity2 instanceof AnimalEntity)) {
               flag = targets.mobs.getValue();
            } else if (entity2 instanceof VillagerEntity) {
               flag = targets.villagers.getValue();
            } else if (entity2 instanceof AnimalEntity) {
               flag = targets.animals.getValue();
            } else {
               flag = false;
            }
         } else {
            flag = false;
         }

         if (flag && entity instanceof LivingEntity livingEntity) {
            this.buildAndRenderNameTag(livingEntity, gameRendererRenderEvent.getTickDelta());
         }
      }
   }

   public void buildAndRenderNameTag(LivingEntity livingEntity, float f) {
      if ((livingEntity != Module.minecraftClient.player || !this.hideMe.getValue())
         && (livingEntity != Module.minecraftClient.player || !Module.minecraftClient.options.getPerspective().isFirstPerson())) {
         AtomicBoolean atomicBoolean = new AtomicBoolean(false);
         boolean flag = false;
         String string = livingEntity.getDisplayName().getString();
         AtomicReference atomicReference = new AtomicReference<>("");
         boolean flag2;
         if (livingEntity instanceof PlayerEntity playerEntity) {
            if (this.displayIRC.getValue()) {
               UserUUIDList.copyOnWriteArraySet.forEach(var3 -> checkIrcUser(livingEntity, atomicBoolean, atomicReference, var3));
            }

            if (playerEntity.getGameProfile() != null) {
               string = playerEntity.getGameProfile().getName();
               FriendManager friendManager = Southside.INSTANCE.getFriendManager();
               if (friendManager != null) {
                  String str = string;
                  flag = friendManager.friends.contains(str);
               }
            }

            long l = 107371710439313L;
            LivingEntity livingEntity2 = livingEntity;
            boolean flag3;
            if (livingEntity2 != null && !(livingEntity2 instanceof FakePlayerEntity)) {
               Targets targets = Targets.targets;
               if (livingEntity2 instanceof PlayerEntity) {
                  flag3 = targets.players.getValue();
               } else if (livingEntity2 instanceof MobEntity && !(livingEntity2 instanceof VillagerEntity) && !(livingEntity2 instanceof AnimalEntity)) {
                  flag3 = targets.mobs.getValue();
               } else if (livingEntity2 instanceof VillagerEntity) {
                  flag3 = targets.villagers.getValue();
               } else if (livingEntity2 instanceof AnimalEntity) {
                  flag3 = targets.animals.getValue();
               } else {
                  flag3 = false;
               }
            } else {
               flag3 = false;
            }

            boolean flag4;
            label264: {
               if (flag3) {
                  Entity entity = livingEntity;
                  boolean flag5;
                  if (!(entity instanceof PlayerEntity)) {
                     flag5 = false;
                  } else if (Module.minecraftClient.player == null) {
                     flag5 = false;
                  } else {
                     ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                     Class<Teams> clazz = Teams.class;
                     ModuleManager moduleManager2 = moduleManager;
                     Class clazz2 = clazz;
                     Class clazz3 = clazz2;
                     if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
                        flag5 = false;
                     } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                        int teamColorValue = entity.getTeamColorValue();
                        int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                        boolean flag6;
                        if (teamColorValue == teamColorValue2) {
                           flag6 = true;
                        } else {
                           flag6 = false;
                        }

                        flag5 = flag6;
                     } else {
                        String scoreboardTeamName = Teams.getScoreboardTeamName(entity);
                        String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                        flag5 = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                     }
                  }

                  if (flag5) {
                     flag4 = true;
                     break label264;
                  }
               }

               flag4 = false;
            }

            flag2 = flag4;
         } else {
            flag2 = false;
         }

         Entity entity2 = livingEntity;
         ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
         Class<AntiBot> clazz4 = AntiBot.class;
         ModuleManager moduleManager4 = moduleManager3;
         Class clazz5 = clazz4;
         Class clazz6 = clazz5;
         boolean flag7;
         if (!moduleManager4.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x)).findFirst().orElseThrow().isEnabled()) {
            flag7 = false;
         } else if (entity2 instanceof PlayerEntity playerEntity2) {
            if (playerEntity2.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
               flag7 = true;
            } else {
               label303: {
                  if (AntiBot.checkLatestBot.getValue()) {
                     if (AntiBot.latestBotList.contains(entity2)) {
                        flag7 = false;
                        break label303;
                     }

                     boolean flag8 = true;

                     for (ItemStack itemStack : playerEntity2.getInventory().armor) {
                        if (!itemStack.isEmpty()) {
                           flag8 = false;
                           break;
                        }
                     }

                     boolean flag9;
                     if (playerEntity2.getMainHandStack().isEmpty() && playerEntity2.getOffHandStack().isEmpty()) {
                        flag9 = true;
                     } else {
                        flag9 = false;
                     }

                     if (flag8 && flag9) {
                        float f2 = Math.abs(MathHelper.wrapDegrees(playerEntity2.getYaw()));
                        boolean flag10;
                        if (!(f2 <= 0.0F) && !(Math.abs(f2 - 90.0F) <= 0.0F) && !(Math.abs(f2 - 180.0F) <= 0.0F)) {
                           flag10 = false;
                        } else {
                           flag10 = true;
                        }

                        if (flag10) {
                           flag7 = true;
                           break label303;
                        }

                        AntiBot.latestBotList.add(entity2);
                     }
                  }

                  if (playerEntity2.isAlive() && !playerEntity2.isInvisible() && playerEntity2.getHealth() != 0.0F) {
                     flag7 = false;
                  } else {
                     flag7 = true;
                  }
               }
            }
         } else {
            flag7 = true;
         }

         entity2 = livingEntity;
         GodItemDetector godItemDetector = GodItemDetector.getInstance();
         boolean flag11;
         if (godItemDetector != null && godItemDetector.isEnabled() && GodItemDetector.godAxeEntities.contains(entity2)) {
            flag11 = true;
         } else {
            flag11 = false;
         }

         moduleManager3 = Southside.INSTANCE.getModuleManager();
         Class<HackerDetector> clazz7 = HackerDetector.class;
         ModuleManager moduleManager5 = moduleManager3;
         Class clazz8 = clazz7;
         boolean flag12 = ((HackerDetector)moduleManager5.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz8, var1x)).findFirst().orElseThrow())
            .isFlaggedHacker(livingEntity);
         Entity entity3 = livingEntity;
         godItemDetector = GodItemDetector.getInstance();
         boolean flag13;
         if (godItemDetector != null && godItemDetector.isEnabled() && GodItemDetector.endCrystalEntities.contains(entity3)) {
            flag13 = true;
         } else {
            flag13 = false;
         }

         entity3 = livingEntity;
         godItemDetector = GodItemDetector.getInstance();
         boolean flag14;
         if (godItemDetector != null && godItemDetector.isEnabled() && GodItemDetector.godAppleEntities.contains(entity3)) {
            flag14 = true;
         } else {
            flag14 = false;
         }

         entity3 = livingEntity;
         godItemDetector = GodItemDetector.getInstance();
         boolean flag15;
         if (godItemDetector != null && godItemDetector.isEnabled() && GodItemDetector.maceEntities.contains(entity3)) {
            flag15 = true;
         } else {
            flag15 = false;
         }

         Vec3d lerpedPos = livingEntity.getLerpedPos(f);
         double d = ((double)livingEntity.getWidth() + 0.2) / 2.0;
         double height = (double)livingEntity.getHeight();
         double d2;
         double d3;
         if (!livingEntity.isSneaking()) {
            double d4 = height;
            d3 = 0.2;
            d2 = d4;
         } else {
            d3 = -0.3;
            d2 = height;
         }

         double d5 = d2 + d3 + 0.05;
         Vec2f boxScreenCenter = WorldToScreen.getBoxScreenCenter(lerpedPos.x, lerpedPos.y, lerpedPos.z, d, d5);
         if (boxScreenCenter != null) {
            if (this.showGodItem.getValue()) {
               GodItemDetector.DetectionSource detectionSource = GodItemDetector.DetectionSource.NAMETAG;
               GodItemDetector.DetectionSource detectionSource2 = detectionSource;
               godItemDetector = GodItemDetector.getInstance();
               boolean flag16;
               if (godItemDetector != null && godItemDetector.isEnabled()) {
                  GodItemDetector.GodItemTagMode godItemTagMode = GodItemDetector.GodItemTagMode.values()[godItemDetector.godItemTags.getValue()];
                  if (godItemTagMode != GodItemDetector.GodItemTagMode.BOTH
                     && (godItemTagMode != GodItemDetector.GodItemTagMode.NAMETAG || detectionSource2 != GodItemDetector.DetectionSource.NAMETAG)
                     && (godItemTagMode != GodItemDetector.GodItemTagMode.DETECTOR || detectionSource2 != GodItemDetector.DetectionSource.DETECTOR)) {
                     flag16 = false;
                  } else {
                     flag16 = true;
                  }
               } else {
                  flag16 = false;
               }

               if (flag16) {
                  if (flag11) {
                     String str2 = String.valueOf(Formatting.GOLD);
                     String str3 = String.valueOf(Formatting.RESET);
                     string = str2 + "[GodAxe] " + str3 + string;
                  }

                  if (flag13) {
                     String str4 = String.valueOf(Formatting.DARK_PURPLE);
                     String str5 = String.valueOf(Formatting.RESET);
                     string = str4 + "[Crystal] " + str5 + string;
                  }

                  if (flag14) {
                     String str6 = String.valueOf(Formatting.LIGHT_PURPLE);
                     String str7 = String.valueOf(Formatting.RESET);
                     string = str6 + "[GApple] " + str7 + string;
                  }

                  if (flag15) {
                     String str8 = String.valueOf(Formatting.YELLOW);
                     String str9 = String.valueOf(Formatting.RESET);
                     string = str8 + "[Mace] " + str9 + string;
                  }
               }
            }

            if (this.showMurder.getValue() && MurderFinder.isMurderer(livingEntity)) {
               String str10 = String.valueOf(Formatting.DARK_RED);
               String str11 = String.valueOf(Formatting.RESET);
               string = str10 + "[Murder] " + str11 + string;
            }

            if (flag2) {
               String str12 = String.valueOf(Formatting.GREEN);
               String str13 = String.valueOf(Formatting.RESET);
               string = str12 + "[Team] " + str13 + string;
            }

            if (flag) {
               String str14 = String.valueOf(Formatting.GREEN);
               String str15 = String.valueOf(Formatting.RESET);
               string = str14 + "[Friend] " + str15 + string;
            }

            if (flag7) {
               String str16 = String.valueOf(Formatting.RED);
               String str17 = String.valueOf(Formatting.RESET);
               string = str16 + "[Bot] " + str17 + string;
            }

            if (flag12) {
               String str18 = String.valueOf(Formatting.DARK_RED);
               String str19 = String.valueOf(Formatting.RESET);
               string = str18 + "[Hacker] " + str19 + string;
            }

            if (atomicBoolean.get()) {
               string = Formatting.AQUA + "(" + (String)atomicReference.get() + ")" + Formatting.RESET + string;
               if (NameProtect.isIrcProtectionActive()) {
                  string = Formatting.AQUA + "(" + (String)atomicReference.get() + ")";
               }
            }

            NanoVGRenderer instance = NanoVGRenderer.instance;
            ScissorStack instance2 = ScissorStack.instance;
            String str20 = string;
            instance.beginFrame(74081765030516L, true, var7 -> this.drawNameTag(livingEntity, f, boxScreenCenter, instance, instance2, str20, var7));
         }
      }
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.customScale.getName(), this.distanceScale::getValue);
      this.addOptionVisibilitySupplier(24850799458744L, this.scale.getName(), this::isScaleSliderHidden);
   }
}
