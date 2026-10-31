package dev.southside.hud;

import dev.southside.Southside;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.mixin.InGameHudAccessor;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.ScoreBoard;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.util.render.MatrixStackWrapper;
import java.util.NoSuchElementException;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.number.NumberFormat;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class ScoreboardElement extends HudElement {
   public static final Text text = Text.literal(": ");
   public final BooleanSetting noScore = new BooleanSetting("No Score", true);

   public boolean isVanillaStyle() {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      ScoreBoard scoreBoardModule = this.getScoreBoardModule();
      if (scoreBoardModule != null) {
         ModeSetting style = scoreBoardModule.style;
         (new Object[1])[0] = "Vanilla";
         ModeSetting modeSetting = style;
         String str = "Vanilla";
         if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            return true;
         }
      }

      return false;
   }

   public boolean isNoScore() {
      boolean flag;
      if (this.noScore != null && !this.noScore.getValue()) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      ScoreboardElement.ScoreboardLayout scoreboardLayout = this.resolveData(flag);
      if (scoreboardLayout != null) {
         if (this.isVanillaStyle()) {
            this.renderVanillaStyle(drawContext, scoreboardLayout, f, f2, f3);
         } else if (this.isSimpleStyle()) {
            this.renderSimpleStyle(drawContext, scoreboardLayout, f, f2, f3);
         } else {
            this.renderModernStyle(drawContext, scoreboardLayout, f, f2, f3);
         }
      }
   }

   public static void drawSimplePanelBackground(
      NanoVGRenderer nanoVGRenderer, float f, float f2, float f3, float f4, float f5, int n, float f6, int n2, long l
   ) {
      nanoVGRenderer.drawRect(l, f, 47859392016180L, f2, f3 * f4, f5 * f4, n);
      nanoVGRenderer.drawRect(l, f, 47859392016180L, f2, f3 * f4, f6 * f4, n2);
   }

   public void renderSimpleStyle(DrawContext drawContext, ScoreboardElement.ScoreboardLayout scoreboardLayout, float f, float f2, float f3) {
      ScoreboardElement.ScoreboardLine[] scoreboardLines = scoreboardLayout.lines();
      float f4 = 5.0F;
      float f5 = 16.0F;
      float f6 = 9.0F;
      float f7;
      if (scoreboardLines.length > 0) {
         f7 = (float)scoreboardLines.length * f6 + f4 * 2.0F;
      } else {
         f7 = f6 + f4 * 2.0F;
      }

      float f8 = f5 + f7;
      float f9 = (float)scoreboardLayout.width() + f4 * 2.0F;
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.beginFrame(74081765030516L, true, var7 -> drawVanillaPanelBackground(instance, f, f2, f9, f3, f8, -1275068416, f5, var7));
      MatrixStack matrices = drawContext.getMatrices();
      matrices.push();
      matrices.translate(f, f2, 0.0F);
      matrices.scale(f3, f3, 1.0F);
      int n = (int)f4;
      int n2 = (int)((float)n + (float)(scoreboardLayout.width() - scoreboardLayout.textWidth()) / 2.0F);
      drawContext.drawText(client.textRenderer, scoreboardLayout.text(), n2, 5, -1, false);
      float f10 = f5 + f4;

      for (int i = 0; i < scoreboardLines.length; i++) {
         ScoreboardElement.ScoreboardLine scoreboardLine = scoreboardLines[i];
         int n3 = (int)(f10 + (float)i * f6);
         drawContext.drawText(client.textRenderer, scoreboardLine.name, n, n3, -1, false);
         this.drawEntryScore(drawContext, scoreboardLayout, scoreboardLine, n, n3);
      }

      matrices.pop();
   }

   public ScoreboardElement(float f, float f2, float f3) {
      super(f, f2, 1, f3);
   }

   public ScoreboardElement.ScoreboardLayout createScoreboardData(Text text2, ScoreboardElement.ScoreboardLine[] scoreboardLines, InGameHudAccessor inGameHudAccessor) {
      TextRenderer textRenderer = inGameHudAccessor.invokeGetTextRenderer();
      int width = textRenderer.getWidth(text2);
      int width2 = textRenderer.getWidth(text);
      boolean flag;
      if (!this.isNoScore()) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag2 = flag;
      int n = width;

      for (ScoreboardElement.ScoreboardLine scoreboardLine : scoreboardLines) {
         int width3 = textRenderer.getWidth(scoreboardLine.name);
         if (flag2 && scoreboardLine.scoreWidth > 0) {
            width3 += width2 + scoreboardLine.scoreWidth;
         }

         n = Math.max(n, width3);
      }

      return new ScoreboardElement.ScoreboardLayout(text2, scoreboardLines, n, width, width2);
   }

   public ScoreboardElement.ScoreboardLine createDemoLine(TextRenderer textRenderer, String str, String str2) {
      MutableText mutableText = Text.literal(str);
      MutableText mutableText2 = Text.literal(str2);
      int width = textRenderer.getWidth(mutableText2);
      return new ScoreboardElement.ScoreboardLine(mutableText, mutableText2, width);
   }

   public void drawEntryScore(DrawContext drawContext, ScoreboardElement.ScoreboardLayout scoreboardLayout, ScoreboardElement.ScoreboardLine scoreboardLine, int n, int n2) {
      if (!this.isNoScore() && scoreboardLine.scoreWidth > 0) {
         int n3 = n + (scoreboardLayout.width() - scoreboardLine.scoreWidth);
         int n4 = n3 - scoreboardLayout.separatorWidth();
         drawContext.drawText(client.textRenderer, text, n4, n2, -1, false);
         drawContext.drawText(client.textRenderer, scoreboardLine.score, n3, n2, -1, false);
      }
   }

   public static boolean isEntryVisible(ScoreboardEntry scoreboardEntry) {
      boolean flag;
      if (!scoreboardEntry.hidden()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      ScoreboardElement.ScoreboardLayout scoreboardLayout = this.resolveData(flag);
      if (scoreboardLayout == null) {
         return 0.0F;
      } else {
         float f2;
         if (this.isVanillaStyle()) {
            f2 = (float)scoreboardLayout.width() + 8.0F;
         } else {
            f2 = (float)scoreboardLayout.width() + 10.0F;
         }

         return f2 * f;
      }
   }

   public ScoreboardObjective getDisplayObjective() {
      Scoreboard scoreboard = null;
      if (client.world != null) {
         scoreboard = client.world.getScoreboard();
      }

      Team team = null;
      if (scoreboard != null && client.player != null) {
         team = scoreboard.getScoreHolderTeam(client.player.getNameForScoreboard());
      }

      ScoreboardObjective scoreboardObjective = null;
      if (team != null) {
         ScoreboardDisplaySlot scoreboardDisplaySlot = ScoreboardDisplaySlot.fromFormatting(team.getColor());
         if (scoreboardDisplaySlot != null) {
            scoreboardObjective = scoreboard.getObjectiveForSlot(scoreboardDisplaySlot);
         }
      }

      if (scoreboard != null) {
         ScoreboardObjective scoreboardObjective2;
         if (scoreboardObjective != null) {
            scoreboardObjective2 = scoreboardObjective;
         } else {
            scoreboardObjective2 = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
         }

         return scoreboardObjective2;
      } else {
         return null;
      }
   }

   public static void drawModernPanelBackground(
      NanoVGRenderer nanoVGRenderer, float f, float f2, float f3, float f4, float f5, int n, float f6, float f7, int n2, long l
   ) {
      nanoVGRenderer.drawRoundedRect(l, f, f2, f3 * f4, 51467338689617L, f5 * f4, n, f6 * f4);
      float f8 = f3 * f4;
      float f9 = f7 * f4;
      float f10 = f6 * f4;
      long l2 = 99538967651463L;
      float f11 = f6 * f4;
      float f12 = 0.0F;
      float f13 = 0.0F;
      float f14 = f11;
      float f15 = f10;
      float f16 = f9;
      float f17 = f8;
      nanoVGRenderer.drawRoundedRectVarying(l, f, f2, f17, f16, n2, f15, f14, f13, f12);
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      ScoreboardElement.ScoreboardLayout scoreboardLayout = this.resolveData(flag);
      if (scoreboardLayout == null) {
         return 0.0F;
      } else {
         float f2;
         if (this.isVanillaStyle()) {
            float f3 = 9.0F;
            f2 = Math.max((float)(scoreboardLayout.lines().length + 1) * f3, f3 + 4.0F);
         } else {
            float f4 = 5.0F;
            float f5 = 16.0F;
            float f6 = 9.0F;
            float f7;
            if (scoreboardLayout.lines().length > 0) {
               f7 = (float)scoreboardLayout.lines().length * f6 + f4 * 2.0F;
            } else {
               f7 = f6 + f4 * 2.0F;
            }

            f2 = f5 + f7;
         }

         return f2 * f;
      }
   }

   public ScoreboardElement.ScoreboardLine[] getDemoLines(TextRenderer textRenderer) {
      return new ScoreboardElement.ScoreboardLine[]{
         this.createDemoLine(textRenderer, "Player 1", "12"), this.createDemoLine(textRenderer, "Player 2", "7"), this.createDemoLine(textRenderer, "Player 3", "3")
      };
   }

   public boolean isSimpleStyle() {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      ScoreBoard scoreBoardModule = this.getScoreBoardModule();
      if (scoreBoardModule != null) {
         ModeSetting style = scoreBoardModule.style;
         (new Object[1])[0] = "Simple";
         ModeSetting modeSetting = style;
         String str = "Simple";
         if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            return true;
         }
      }

      return false;
   }

   public static void drawVanillaPanelBackground(
      NanoVGRenderer nanoVGRenderer, float f, float f2, float f3, float f4, float f5, int n, float f6, long l
   ) {
      nanoVGRenderer.drawRect(l, f, 47859392016180L, f2, f3 * f4, f5 * f4, n);
      nanoVGRenderer.drawRect(l, f, 47859392016180L, f2, f3 * f4, f6 * f4, 553648127);
   }

   public static ScoreboardElement.ScoreboardLine[] newLineArray(int n) {
      return new ScoreboardElement.ScoreboardLine[n];
   }

   public void renderVanillaStyle(DrawContext drawContext, ScoreboardElement.ScoreboardLayout scoreboardLayout, float f, float f2, float f3) {
      ScoreboardElement.ScoreboardLine[] scoreboardLines = scoreboardLayout.lines();
      float f4 = 9.0F;
      float f5 = (float)scoreboardLayout.width() + 8.0F;
      float f6 = Math.max((float)(scoreboardLines.length + 1) * f4, f4 + 4.0F);
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.beginFrame(74081765030516L, true, var7 -> drawSimplePanelBackground(instance, f, f2, f5, f3, f6, 1342177280, f4, 1613770800, var7));
      MatrixStack matrices = drawContext.getMatrices();
      matrices.push();
      matrices.translate(f, f2, 0.0F);
      matrices.scale(f3, f3, 1.0F);
      int n = (int)((f5 - (float)scoreboardLayout.textWidth()) / 2.0F);
      drawContext.drawText(client.textRenderer, scoreboardLayout.text(), n, 1, -1, false);

      for (int i = 0; i < scoreboardLines.length; i++) {
         ScoreboardElement.ScoreboardLine scoreboardLine = scoreboardLines[i];
         int n2 = (int)((float)(i + 1) * f4);
         drawContext.drawText(client.textRenderer, scoreboardLine.name, 4, n2, -1, false);
         this.drawEntryScore(drawContext, scoreboardLayout, scoreboardLine, 4, n2);
      }

      matrices.pop();
   }

   public static ScoreboardElement.ScoreboardLine toScoreboardLine(NumberFormat numberFormat, InGameHudAccessor inGameHudAccessor, ScoreboardEntry scoreboardEntry) {
      Team team = client.world.getScoreboard().getScoreHolderTeam(scoreboardEntry.owner());
      MutableText mutableText = Team.decorateName(team, scoreboardEntry.name());
      MutableText mutableText2 = scoreboardEntry.formatted(numberFormat);
      int width = inGameHudAccessor.invokeGetTextRenderer().getWidth(mutableText2);
      return new ScoreboardElement.ScoreboardLine(mutableText, mutableText2, width);
   }

   public ScoreBoard getScoreBoardModule() {
      Southside southside = Southside.INSTANCE;
      if (southside != null && southside.getModuleManager() != null) {
         try {
            ModuleManager moduleManager = southside.getModuleManager();
            Class<ScoreBoard> clazz = ScoreBoard.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            return (ScoreBoard)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
         } catch (NoSuchElementException noSuchElementException) {
            return null;
         }
      } else {
         return null;
      }
   }

   public void renderModernStyle(DrawContext drawContext, ScoreboardElement.ScoreboardLayout scoreboardLayout, float f, float f2, float f3) {
      ScoreboardElement.ScoreboardLine[] scoreboardLines = scoreboardLayout.lines();
      float f4 = 5.0F;
      float f5 = 16.0F;
      float f6 = 9.0F;
      float f7;
      if (scoreboardLines.length > 0) {
         f7 = (float)scoreboardLines.length * f6 + f4 * 2.0F;
      } else {
         f7 = f6 + f4 * 2.0F;
      }

      float f8 = f5 + f7;
      float f9 = (float)scoreboardLayout.width() + f4 * 2.0F;
      float f10 = 5.0F;
      int textBackgroundColor = client.options.getTextBackgroundColor(0.3F);
      int textBackgroundColor2 = client.options.getTextBackgroundColor(0.4F);
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.beginFrame(74081765030516L, true, var10 -> drawModernPanelBackground(instance, f, f2, f9, f3, f8, textBackgroundColor, f10, f5, textBackgroundColor2, var10));
      MatrixStack matrices = drawContext.getMatrices();
      matrices.push();
      matrices.translate(f, f2, 0.0F);
      matrices.scale(f3, f3, 1.0F);
      int n = (int)f4;
      int n2 = (int)((float)n + (float)(scoreboardLayout.width() - scoreboardLayout.textWidth()) / 2.0F);
      drawContext.drawText(client.textRenderer, scoreboardLayout.text(), n2, 5, -1, false);
      float f11 = f5 + f4;

      for (int i = 0; i < scoreboardLines.length; i++) {
         ScoreboardElement.ScoreboardLine scoreboardLine = scoreboardLines[i];
         int n3 = (int)(f11 + (float)i * f6);
         drawContext.drawText(client.textRenderer, scoreboardLine.name, n, n3, -1, false);
         this.drawEntryScore(drawContext, scoreboardLayout, scoreboardLine, n, n3);
      }

      matrices.pop();
   }

   public ScoreboardElement.ScoreboardLine[] createEntriesFor(ScoreboardObjective scoreboardObjective) {
      InGameHudAccessor inGameHud = (InGameHudAccessor)client.inGameHud;
      NumberFormat numberFormatOr = scoreboardObjective.getNumberFormatOr(StyledNumberFormat.RED);
      return client.world != null
         ? client.world
            .getScoreboard()
            .getScoreboardEntries(scoreboardObjective)
            .stream()
            .filter(ScoreboardElement::isEntryVisible)
            .sorted(InGameHudAccessor.getSCOREBOARD_ENTRY_COMPARATOR())
            .limit(15L)
            .map(var2 -> toScoreboardLine(numberFormatOr, inGameHud, var2))
            .toArray(ScoreboardElement::newLineArray)
         : new ScoreboardElement.ScoreboardLine[0];
   }

   public ScoreboardElement.ScoreboardLayout resolveData(boolean flag) {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      ScoreboardObjective displayObjective = this.getDisplayObjective();
      InGameHudAccessor inGameHud = (InGameHudAccessor)client.inGameHud;
      if (inGameHud == null) {
         return null;
      } else {
         TextRenderer textRenderer = inGameHud.invokeGetTextRenderer();
         if (displayObjective == null) {
            return !flag ? null : this.createScoreboardData(Text.literal("Scoreboard"), this.getDemoLines(textRenderer), inGameHud);
         } else {
            return this.createScoreboardData(displayObjective.getDisplayName(), this.createEntriesFor(displayObjective), inGameHud);
         }
      }
   }

   public static record ScoreboardLayout(Text text, ScoreboardElement.ScoreboardLine[] lines, int width, int textWidth, int separatorWidth) {
   }

   public static record ScoreboardLine(Text name, Text score, int scoreWidth) {

      public int getScoreWidth() {
         return this.scoreWidth;
      }

      public Text getName() {
         return this.name;
      }

      public Text getScore() {
         return this.score;
      }
   }
}
