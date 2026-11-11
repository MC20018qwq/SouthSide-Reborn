package dev.southside.gui.hud;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.hud.Hud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.Southside;
import dev.southside.mixin.hud.InGameHudAccessor;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.ScoreBoard;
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
import net.minecraft.text.Text;

public class ScoreboardElement extends Hud {
   private static final Text SCORE_SEPARATOR = Text.literal(": ");
   private static final float PADDING = 5.0F;
   private static final float HEADER_HEIGHT = 16.0F;
   private static final float ROW_HEIGHT = 9.0F;
   public final Switch noScore = new Switch("No Score", true);

   public ScoreboardElement(float x, float y, float scale) {
      super(x, y, 1, scale);
   }

   private boolean isVanillaStyle() {
      ScoreBoard module = getScoreBoardModule();
      return module != null && module.style.isMode("Vanilla");
   }

   private boolean isSimpleStyle() {
      ScoreBoard module = getScoreBoardModule();
      return module != null && module.style.isMode("Simple");
   }

   private boolean isNoScore() {
      return noScore == null || noScore.getValue();
   }

   private ScoreBoard getScoreBoardModule() {
      Southside southside = Southside.INSTANCE;
      if (southside == null || southside.getModuleManager() == null) {
         return null;
      }
      return southside.getModuleManager().modules.stream()
         .filter(module -> ModuleManager.hasExactClass(ScoreBoard.class, module))
         .map(ScoreBoard.class::cast)
         .findFirst()
         .orElse(null);
   }

   @Override
   public float getWidth(float scale, boolean preview) {
      ScoreboardLayout layout = resolveData(preview);
      if (layout == null) {
         return 0.0F;
      }
      return (layout.width() + (isVanillaStyle() ? 8.0F : 10.0F)) * scale;
   }

   @Override
   public float getHeight(float scale, boolean preview) {
      ScoreboardLayout layout = resolveData(preview);
      if (layout == null) {
         return 0.0F;
      }
      return getPanelHeight(layout, isVanillaStyle()) * scale;
   }

   private static float getPanelHeight(ScoreboardLayout layout, boolean vanilla) {
      if (vanilla) {
         return Math.max((layout.lines().length + 1) * ROW_HEIGHT, ROW_HEIGHT + 4.0F);
      }
      float bodyHeight = layout.lines().length > 0
         ? layout.lines().length * ROW_HEIGHT + PADDING * 2.0F
         : ROW_HEIGHT + PADDING * 2.0F;
      return HEADER_HEIGHT + bodyHeight;
   }

   @Override
   public void draw(DrawContext context, UMatrixStack matrixStack, float x, float y, float scale, boolean preview) {
      ScoreboardLayout layout = resolveData(preview);
      if (layout == null) {
         return;
      }
      boolean vanilla = isVanillaStyle();
      float width = layout.width() + (vanilla ? 8.0F : PADDING * 2.0F);
      float height = getPanelHeight(layout, vanilla);
      drawBackground(x, y, width, height, scale, vanilla);
      drawContents(context, layout, x, y, scale, vanilla);
   }

   private void drawBackground(float x, float y, float width, float height, float scale, boolean vanilla) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      if (vanilla) {
         renderer.setupAndDraw(true, vg -> {
            renderer.drawRect(vg, x, y, width * scale, height * scale, 0x50000000);
            renderer.drawRect(vg, x, y, width * scale, ROW_HEIGHT * scale, 0x60303030);
         });
      } else if (isSimpleStyle()) {
         renderer.setupAndDraw(true, vg -> {
            renderer.drawRect(vg, x, y, width * scale, height * scale, 0xB4000000);
            renderer.drawRect(vg, x, y, width * scale, HEADER_HEIGHT * scale, 0x20FFFFFF);
         });
      } else {
         int backgroundColor = client.options.getTextBackgroundColor(0.3F);
         int headerColor = client.options.getTextBackgroundColor(0.4F);
         renderer.setupAndDraw(true, vg -> {
            float radius = 5.0F * scale;
            renderer.drawRoundedRect(vg, x, y, width * scale, height * scale, backgroundColor, radius);
            renderer.drawRoundedRectVaried(vg, x, y, width * scale, HEADER_HEIGHT * scale,
               headerColor, radius, radius, 0.0F, 0.0F);
         });
      }
   }

   private void drawContents(DrawContext context, ScoreboardLayout layout, float x, float y, float scale, boolean vanilla) {
      MatrixStack matrices = context.getMatrices();
      matrices.push();
      matrices.translate(x, y, 0.0F);
      matrices.scale(scale, scale, 1.0F);
      int padding = vanilla ? 4 : (int) PADDING;
      int titleX = vanilla
         ? (int) ((layout.width() + 8.0F - layout.titleWidth()) / 2.0F)
         : (int) (padding + (layout.width() - layout.titleWidth()) / 2.0F);
      context.drawText(client.textRenderer, layout.title(), titleX, vanilla ? 1 : 5, -1, false);

      float firstRowY = vanilla ? ROW_HEIGHT : HEADER_HEIGHT + PADDING;
      ScoreboardLine[] lines = layout.lines();
      for (int index = 0; index < lines.length; index++) {
         ScoreboardLine line = lines[index];
         int rowY = (int) (firstRowY + index * ROW_HEIGHT);
         context.drawText(client.textRenderer, line.name(), padding, rowY, -1, false);
         drawEntryScore(context, layout, line, padding, rowY);
      }
      matrices.pop();
   }

   private void drawEntryScore(DrawContext context, ScoreboardLayout layout, ScoreboardLine line, int x, int y) {
      if (!isNoScore() && line.scoreWidth() > 0) {
         int scoreX = x + layout.width() - line.scoreWidth();
         context.drawText(client.textRenderer, SCORE_SEPARATOR, scoreX - layout.separatorWidth(), y, -1, false);
         context.drawText(client.textRenderer, line.score(), scoreX, y, -1, false);
      }
   }

   private ScoreboardLayout resolveData(boolean preview) {
      ScoreboardObjective objective = getDisplayObjective();
      InGameHudAccessor hud = (InGameHudAccessor) client.inGameHud;
      if (hud == null) {
         return null;
      }
      TextRenderer textRenderer = hud.invokeGetTextRenderer();
      if (objective == null) {
         if (!preview) {
            return null;
         }
         ScoreboardLine[] demoLines = {
            createDemoLine(textRenderer, "Player 1", "12"),
            createDemoLine(textRenderer, "Player 2", "7"),
            createDemoLine(textRenderer, "Player 3", "3")
         };
         return createLayout(Text.literal("Scoreboard"), demoLines, textRenderer);
      }
      return createLayout(objective.getDisplayName(), createEntriesFor(objective, textRenderer), textRenderer);
   }

   private ScoreboardObjective getDisplayObjective() {
      if (client.world == null) {
         return null;
      }
      Scoreboard scoreboard = client.world.getScoreboard();
      Team team = client.player == null ? null : scoreboard.getScoreHolderTeam(client.player.getNameForScoreboard());
      if (team != null) {
         ScoreboardDisplaySlot teamSlot = ScoreboardDisplaySlot.fromFormatting(team.getColor());
         if (teamSlot != null) {
            ScoreboardObjective objective = scoreboard.getObjectiveForSlot(teamSlot);
            if (objective != null) {
               return objective;
            }
         }
      }
      return scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
   }

   private ScoreboardLine[] createEntriesFor(ScoreboardObjective objective, TextRenderer textRenderer) {
      NumberFormat numberFormat = objective.getNumberFormatOr(StyledNumberFormat.RED);
      if (client.world == null) {
         return new ScoreboardLine[0];
      }
      Scoreboard scoreboard = client.world.getScoreboard();
      return scoreboard.getScoreboardEntries(objective).stream()
         .filter(entry -> !entry.hidden())
         .sorted(InGameHudAccessor.getSCOREBOARD_ENTRY_COMPARATOR())
         .limit(15L)
         .map(entry -> createLine(scoreboard, numberFormat, textRenderer, entry))
         .toArray(ScoreboardLine[]::new);
   }

   private static ScoreboardLine createLine(Scoreboard scoreboard, NumberFormat numberFormat,
                                           TextRenderer textRenderer, ScoreboardEntry entry) {
      Team team = scoreboard.getScoreHolderTeam(entry.owner());
      Text name = Team.decorateName(team, entry.name());
      Text score = entry.formatted(numberFormat);
      return new ScoreboardLine(name, score, textRenderer.getWidth(score));
   }

   private static ScoreboardLine createDemoLine(TextRenderer textRenderer, String name, String score) {
      Text scoreText = Text.literal(score);
      return new ScoreboardLine(Text.literal(name), scoreText, textRenderer.getWidth(scoreText));
   }

   private ScoreboardLayout createLayout(Text title, ScoreboardLine[] lines, TextRenderer textRenderer) {
      int titleWidth = textRenderer.getWidth(title);
      int separatorWidth = textRenderer.getWidth(SCORE_SEPARATOR);
      boolean showScores = !isNoScore();
      int width = titleWidth;
      for (ScoreboardLine line : lines) {
         int lineWidth = textRenderer.getWidth(line.name());
         if (showScores && line.scoreWidth() > 0) {
            lineWidth += separatorWidth + line.scoreWidth();
         }
         width = Math.max(width, lineWidth);
      }
      return new ScoreboardLayout(title, lines, width, titleWidth, separatorWidth);
   }

   private record ScoreboardLayout(Text title, ScoreboardLine[] lines, int width, int titleWidth, int separatorWidth) {
   }

   private record ScoreboardLine(Text name, Text score, int scoreWidth) {
   }
}
