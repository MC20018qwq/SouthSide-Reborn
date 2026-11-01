package dev.southside.gui;

import cc.polyfrost.oneconfig.internal.assets.SVGs;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import dev.southside.gui.widget.CustomButton;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.compat.IasAccountScreenFactory;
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
   private CustomButton.TextAlignment buttonAlignment;
   private float scale;
   private float panelVerticalPaddingRatio = 0.3F;
   private float panelHorizontalPaddingRatio = 0.3F;
   private float buttonGapRatio = 0.25F;

   public SouthsideTitleScreen() {
      super(Text.literal("Southside Main Menu"));
   }

   @Override
   public void init() {
      this.buttonAlignment = CustomButton.TextAlignment.LEFT;
      this.updateScale();
      MenuLayout layout = this.calculateMenuLayout();
      this.createMenuButtons(layout);
   }

   private void updateScale() {
      this.scale = Math.max(0.6F, Math.min(this.width / 1920.0F, this.height / 1080.0F));
   }

   private MenuLayout calculateMenuLayout() {
      int buttonHeight = this.scalePx(40);
      return new MenuLayout(
         Math.round(this.width * 0.2F),
         Math.round(this.height * 0.33F),
         this.scalePx(200),
         buttonHeight,
         Math.max(this.scalePx(8), Math.round(buttonHeight * this.buttonGapRatio)),
         Math.max(this.scalePx(12), Math.round(buttonHeight * this.panelVerticalPaddingRatio)),
         Math.max(this.scalePx(12), Math.round(buttonHeight * this.panelHorizontalPaddingRatio))
      );
   }

   private void createMenuButtons(MenuLayout layout) {
      if (this.client == null) {
         return;
      }

      int step = layout.buttonHeight() + layout.buttonGap();
      this.addDrawableChild(
         CustomButton.create(Text.literal("Single Player"), button -> this.client.setScreen(new SelectWorldScreen(this)), this.buttonAlignment)
            .bounds(layout.x(), layout.y(), layout.buttonWidth(), layout.buttonHeight()).build()
      );
      this.addDrawableChild(
         CustomButton.create(Text.literal("Multiplayer"), button -> this.openMultiplayerScreen(), this.buttonAlignment)
            .bounds(layout.x(), layout.y() + step, layout.buttonWidth(), layout.buttonHeight()).build()
      );

      boolean accountManagerAvailable = FabricLoader.getInstance().isModLoaded("ias");
      CustomButton accountButton = this.addDrawableChild(
         CustomButton.create(Text.literal("Account Manager"), button -> this.openAccountManager(accountManagerAvailable), this.buttonAlignment)
            .bounds(layout.x(), layout.y() + step * 2, layout.buttonWidth(), layout.buttonHeight()).build()
      );
      if (!accountManagerAvailable) {
         accountButton.setTooltip(Tooltip.of(Text.literal("主播你不装IAS我怎么manage。")));
      }

      this.addDrawableChild(
         CustomButton.create(Text.literal("Exit"), button -> MinecraftInstance.client.scheduleStop(), this.buttonAlignment)
            .bounds(layout.x(), layout.y() + step * 3, layout.buttonWidth(), layout.buttonHeight()).build()
      );
   }

   private void openMultiplayerScreen() {
      Screen screen = this.client.options.skipMultiplayerWarning ? new MultiplayerScreen(this) : new MultiplayerWarningScreen(this);
      this.client.setScreen(screen);
   }

   private void openAccountManager(boolean available) {
      if (available) {
         this.client.setScreen(IasAccountScreenFactory.createAccountScreen(this));
      }
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      this.updateScale();
      MenuLayout layout = this.calculateMenuLayout();
      int buttonCount = (int)this.drawables.stream().filter(drawable -> drawable instanceof CustomButton).count();
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      renderer.setupAndDraw(true, vg -> this.drawLogoPanel(renderer, layout, buttonCount, vg));

      for (Drawable drawable : this.drawables) {
         drawable.render(context, mouseX, mouseY, delta);
      }
   }

   private void drawLogoPanel(NanoVGHelper renderer, MenuLayout layout, int buttonCount, long vg) {
      int contentHeight = buttonCount > 0 ? buttonCount * layout.buttonHeight() + (buttonCount - 1) * layout.buttonGap() : 0;
      int panelHeight = contentHeight + layout.verticalPadding() * 2;
      int panelWidth = layout.buttonWidth() + layout.horizontalPadding() * 2;
      int logoSize = this.scalePx(80);
      float logoX = (float)(this.width * 0.5555555555555556);
      float logoY = this.height / 2.0F - this.scalePx(40);
      int titleFontSize = this.scalePxClamped(34);
      int subtitleFontSize = this.scalePxClamped(22);
      int textOffset = this.scalePx(74);

      renderer.drawRect(vg, 0.0F, 0.0F, this.width, this.height, new Color(20, 25, 30).getRGB());
      renderer.drawRoundedRect(
         vg, layout.x() - layout.horizontalPadding(), layout.y() - layout.verticalPadding(), panelWidth, panelHeight,
         new Color(35, 40, 45, 235).getRGB(), this.scalePx(12)
      );
      renderer.drawSvg(
         vg, SVGs.SOUTHSIDE, logoX, logoY, logoSize, logoSize, new Color(255, 255, 255, 190).getRGB(), this.scalePx(22)
      );
      renderer.drawText(
         vg, "Southside", logoX + textOffset, this.height / 2.0F - this.scalePx(12),
         new Color(255, 255, 255, 220).getRGB(), titleFontSize, Fonts.SEMIBOLD
      );
      renderer.drawText(
         vg, "Next Generation", logoX + textOffset,
         this.height / 2.0F - this.scalePx(12) + renderer.getTextHeight(vg, titleFontSize, Fonts.SEMIBOLD) * 0.9F,
         new Color(255, 255, 255, 140).getRGB(), subtitleFontSize, Fonts.REGULAR
      );
   }

   private int scalePx(int pixels) {
      return Math.round(pixels * this.scale);
   }

   private int scalePxClamped(int pixels) {
      return Math.max(12, Math.round(pixels * this.scale));
   }

   public SouthsideTitleScreen setButtonGapRatio(float ratio) {
      this.buttonGapRatio = ratio;
      return this;
   }

   public SouthsideTitleScreen setPanelPaddingRatios(float vertical, float horizontal) {
      this.panelVerticalPaddingRatio = vertical;
      this.panelHorizontalPaddingRatio = horizontal;
      return this;
   }

   @Override
   public void resize(MinecraftClient client, int width, int height) {
      super.resize(client, width, height);
      this.clearAndInit();
   }

   private record MenuLayout(int x, int y, int buttonWidth, int buttonHeight, int buttonGap, int verticalPadding, int horizontalPadding) {
   }
}
