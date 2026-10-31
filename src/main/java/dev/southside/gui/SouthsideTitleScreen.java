package dev.southside.gui;

import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.widget.CustomButton;
import dev.southside.netease.NelScreen;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.compat.IasAccountScreenFactory;
import dev.southside.util.render.SvgIcons;
import java.awt.Color;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerWarningScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.text.Text;

public class SouthsideTitleScreen extends Screen {
   public CustomButton.TextAlignment buttonAlignment;
   public float scale;
   public float buttonSpacingRatio = 0.3F;
   public float buttonSpacingRatio2 = 0.3F;
   public float sideMarginRatio = 0.25F;

   public void openSingleplayerScreen(CustomButton customButton) {
      this.client.setScreen(new SelectWorldScreen(this));
   }

   public void renderLogoPanel(
      NanoVGRenderer nanoVGRenderer,
      int n,
      int n2,
      int n3,
      int n4,
      int n5,
      int n6,
      float f,
      float f2,
      int n7,
      int n8,
      int n9,
      int n10,
      long l
   ) {
      nanoVGRenderer.drawRect(l, 0.0F, 47859392016180L, 0.0F, (float)this.width, (float)this.height, new Color(20, 25, 30).getRGB());
      nanoVGRenderer.drawRoundedRect(
         l,
         (float)(n - n2),
         (float)(n3 - n4),
         (float)n5,
         51467338689617L,
         (float)n6,
         new Color(35, 40, 45, 235).getRGB(),
         (float)this.scalePx(12)
      );
      nanoVGRenderer.drawSvgIconTinted(
         l,
         SvgIcons.brandLogoIcon,
         f,
         f2,
         14158315226253L,
         (float)n7,
         (float)n7,
         new Color(255, 255, 255, 190).getRGB(),
         (float)this.scalePx(22)
      );
      nanoVGRenderer.drawTextLeftTop(
         l,
         "Southside",
         f + (float)n8,
         (float)this.height / 2.0F - (float)this.scalePx(12),
         new Color(255, 255, 255, 220).getRGB(),
         (float)n9,
         FontRegistry.interSemiBold
      );
      nanoVGRenderer.drawTextLeftTop(
         l,
         "Next Generation",
         f + (float)n8,
         (float)this.height / 2.0F - (float)this.scalePx(12) + nanoVGRenderer.getLineHeight(l, (float)n9, FontRegistry.interSemiBold) * 0.9F,
         new Color(255, 255, 255, 140).getRGB(),
         (float)n10,
         FontRegistry.interRegular
      );
   }

   public int scalePx(int n) {
      return Math.round((float)n * this.scale);
   }

   public void createMenuButtons(int n, int n2, int n3, int n4, int n5) {
      if (this.client != null) {
         this.addDrawableChild(
            CustomButton.create(Text.literal("Single Player"), this::openSingleplayerScreen, this.buttonAlignment).bounds(n, n2, n3, n4).build()
         );
         this.addDrawableChild(
            CustomButton.create(Text.literal("Multiplayer"), this::openMultiplayerScreen, this.buttonAlignment).bounds(n, n2 + n5, n3, n4).build()
         );
         boolean flag = FabricLoader.getInstance().isModLoaded("ias");
         CustomButton customButton = this.addDrawableChild(
            CustomButton.create(Text.literal("Account Manager"), var2x -> this.openAccountManager(flag, var2x), this.buttonAlignment)
               .bounds(n, n2 + n5 * 2, n3, n4)
               .build()
         );
         if (!flag) {
            customButton.setTooltip(Tooltip.of(Text.literal("主播你不装IAS我怎么manage。")));
         }

         this.addDrawableChild(
            CustomButton.create(Text.literal("NEL"), this::openNelScreen, this.buttonAlignment).bounds(n, n2 + n5 * 3, n3, n4).build()
         );
         this.addDrawableChild(
            CustomButton.create(Text.literal("Exit"), SouthsideTitleScreen::quitGame, this.buttonAlignment).bounds(n, n2 + n5 * 4, n3, n4).build()
         );
      }
   }

   public void openNelScreen(CustomButton customButton) {
      this.client.setScreen(NelScreen.getInstance());
   }

   public static void quitGame(CustomButton customButton) {
      MinecraftInstance.client.scheduleStop();
   }

   @Override
   public void render(DrawContext drawContext, int n, int n2, float f) {
      this.scale = Math.max(0.6F, Math.min((float)this.width / 1920.0F, (float)this.height / 1080.0F));
      int n3 = Math.round((float)this.width * 0.2F);
      int n4 = Math.round((float)this.height * 0.33F);
      int n5 = this.scalePx(40);
      int n6 = Math.max(this.scalePx(8), Math.round((float)n5 * this.sideMarginRatio));
      int n7 = this.scalePx(200);
      int n8 = Math.max(this.scalePx(12), Math.round((float)n5 * this.buttonSpacingRatio));
      int n9 = Math.max(this.scalePx(12), Math.round((float)n5 * this.buttonSpacingRatio2));
      int n10 = (int)this.drawables.stream().filter(SouthsideTitleScreen::isCustomButton).count();
      int n11;
      if (n10 > 0) {
         n11 = n10 * n5 + (n10 - 1) * n6;
      } else {
         n11 = 0;
      }

      int n12 = n11 + n8 * 2;
      int n13 = n7 + n9 * 2;
      int n14 = this.scalePx(80);
      float f2 = (float)((double)this.width * 0.5555555555555556);
      float f3 = (float)this.height / 2.0F - (float)this.scalePx(40);
      int n15 = this.scalePxClamped(34);
      int n16 = this.scalePxClamped(22);
      int n17 = this.scalePx(74);
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.beginFrame(
         74081765030516L, true, var14 -> this.renderLogoPanel(instance, n3, n9, n4, n8, n13, n12, f2, f3, n14, n17, n15, n16, var14)
      );

      for (Drawable drawable : this.drawables) {
         drawable.render(drawContext, n, n2, f);
      }
   }

   public SouthsideTitleScreen setSideMarginRatio(float f) {
      this.sideMarginRatio = f;
      return this;
   }

   public int scalePxClamped(int n) {
      return Math.max(12, Math.round((float)n * this.scale));
   }

   @Override
   public void close() {
      super.close();
   }

   public void openMultiplayerScreen(CustomButton customButton) {
      Object obj;
      if (this.client.options.skipMultiplayerWarning) {
         obj = new MultiplayerScreen(this);
      } else {
         obj = new MultiplayerWarningScreen(this);
      }

      this.client.setScreen((Screen)obj);
   }

   @Override
   public void resize(MinecraftClient minecraftClient, int n, int n2) {
      super.resize(minecraftClient, n, n2);
      this.clearAndInit();
   }

   public void openAccountManager(boolean flag, CustomButton customButton) {
      if (flag) {
         this.client.setScreen(IasAccountScreenFactory.createAccountScreen(this));
      }
   }

   @Override
   public void init() {
      this.buttonAlignment = CustomButton.TextAlignment.LEFT;
      this.scale = Math.max(0.6F, Math.min((float)this.width / 1920.0F, (float)this.height / 1080.0F));
      int n = Math.round((float)this.width * 0.2F);
      int n2 = Math.round((float)this.height * 0.33F);
      int n3 = this.scalePx(40);
      int n4 = Math.max(this.scalePx(8), Math.round((float)n3 * this.sideMarginRatio));
      int n5 = n3 + n4;
      int n6 = this.scalePx(200);
      this.createMenuButtons(n, n2, n6, n3, n5);
   }

   public SouthsideTitleScreen() {
      super(Text.literal("Southside Main Menu"));
   }

   public SouthsideTitleScreen openAccountManager(float f, float f2) {
      this.buttonSpacingRatio = f;
      this.buttonSpacingRatio2 = f2;
      return this;
   }

   public static boolean isCustomButton(Drawable drawable) {
      return drawable instanceof CustomButton;
   }
}
