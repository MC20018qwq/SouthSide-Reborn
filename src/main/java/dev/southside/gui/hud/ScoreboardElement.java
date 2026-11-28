package dev.southside.gui.hud;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.hud.Hud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.southside.Southside;
import dev.southside.mixin.hud.InGameHudAccessor;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.ScoreBoard;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

public class ScoreboardElement extends Hud {
   private static final Component SCORE_SEPARATOR = Component.literal(": ");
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
   public void draw(GuiGraphics context, UMatrixStack matrixStack, float x, float y, float scale, boolean preview) {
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
         int backgroundColor = client.options.getBackgroundColor(0.3F);
         int headerColor = client.options.getBackgroundColor(0.4F);
         renderer.setupAndDraw(true, vg -> {
            float radius = 5.0F * scale;
            renderer.drawRoundedRect(vg, x, y, width * scale, height * scale, backgroundColor, radius);
            renderer.drawRoundedRectVaried(vg, x, y, width * scale, HEADER_HEIGHT * scale,
               headerColor, radius, radius, 0.0F, 0.0F);
         });
      }
   }

   private void drawContents(GuiGraphics context, ScoreboardLayout layout, float x, float y, float scale, boolean vanilla) {
      var matrices = context.pose();
      matrices.pushMatrix();
      matrices.translate(x, y);
      matrices.scale(scale, scale);
      int padding = vanilla ? 4 : (int) PADDING;
      int titleX = vanilla
         ? (int) ((layout.width() + 8.0F - layout.titleWidth()) / 2.0F)
         : (int) (padding + (layout.width() - layout.titleWidth()) / 2.0F);
      context.drawString(client.font, layout.title(), titleX, vanilla ? 1 : 5, -1, false);

      float firstRowY = vanilla ? ROW_HEIGHT : HEADER_HEIGHT + PADDING;
      ScoreboardLine[] lines = layout.lines();
      for (int index = 0; index < lines.length; index++) {
         ScoreboardLine line = lines[index];
         int rowY = (int) (firstRowY + index * ROW_HEIGHT);
         context.drawString(client.font, line.name(), padding, rowY, -1, false);
         drawEntryScore(context, layout, line, padding, rowY);
      }
      matrices.popMatrix();
   }

   private void drawEntryScore(GuiGraphics context, ScoreboardLayout layout, ScoreboardLine line, int x, int y) {
      if (!isNoScore() && line.scoreWidth() > 0) {
         int scoreX = x + layout.width() - line.scoreWidth();
         context.drawString(client.font, SCORE_SEPARATOR, scoreX - layout.separatorWidth(), y, -1, false);
         context.drawString(client.font, line.score(), scoreX, y, -1, false);
      }
   }

   private ScoreboardLayout resolveData(boolean preview) {
      Objective objective = getDisplayObjective();
      InGameHudAccessor hud = (InGameHudAccessor) client.gui;
      if (hud == null) {
         return null;
      }
      Font textRenderer = hud.invokeGetTextRenderer();
      if (objective == null) {
         if (!preview) {
            return null;
         }
         ScoreboardLine[] demoLines = {
            createDemoLine(textRenderer, "Player 1", "12"),
            createDemoLine(textRenderer, "Player 2", "7"),
            createDemoLine(textRenderer, "Player 3", "3")
         };
         return createLayout(Component.literal("Scoreboard"), demoLines, textRenderer);
      }
      return createLayout(objective.getDisplayName(), createEntriesFor(objective, textRenderer), textRenderer);
   }

   private Objective getDisplayObjective() {
      if (client.level == null) {
         return null;
      }
      Scoreboard scoreboard = client.level.getScoreboard();
      PlayerTeam team = client.player == null ? null : scoreboard.getPlayersTeam(client.player.getScoreboardName());
      if (team != null) {
         DisplaySlot teamSlot = DisplaySlot.teamColorToSlot(team.getColor());
         if (teamSlot != null) {
            Objective objective = scoreboard.getDisplayObjective(teamSlot);
            if (objective != null) {
               return objective;
            }
         }
      }
      return scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
   }

   private ScoreboardLine[] createEntriesFor(Objective objective, Font textRenderer) {
      NumberFormat numberFormat = objective.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT);
      if (client.level == null) {
         return new ScoreboardLine[0];
      }
      Scoreboard scoreboard = client.level.getScoreboard();
      return scoreboard.listPlayerScores(objective).stream()
         .filter(entry -> !entry.isHidden())
         .sorted(InGameHudAccessor.getSCOREBOARD_ENTRY_COMPARATOR())
         .limit(15L)
         .map(entry -> createLine(scoreboard, numberFormat, textRenderer, entry))
         .toArray(ScoreboardLine[]::new);
   }

   private static ScoreboardLine createLine(Scoreboard scoreboard, NumberFormat numberFormat,
                                           Font textRenderer, PlayerScoreEntry entry) {
      PlayerTeam team = scoreboard.getPlayersTeam(entry.owner());
      Component name = PlayerTeam.formatNameForTeam(team, entry.ownerName());
      Component score = entry.formatValue(numberFormat);
      return new ScoreboardLine(name, score, textRenderer.width(score));
   }

   private static ScoreboardLine createDemoLine(Font textRenderer, String name, String score) {
      Component scoreText = Component.literal(score);
      return new ScoreboardLine(Component.literal(name), scoreText, textRenderer.width(scoreText));
   }

   private ScoreboardLayout createLayout(Component title, ScoreboardLine[] lines, Font textRenderer) {
      int titleWidth = textRenderer.width(title);
      int separatorWidth = textRenderer.width(SCORE_SEPARATOR);
      boolean showScores = !isNoScore();
      int width = titleWidth;
      for (ScoreboardLine line : lines) {
         int lineWidth = textRenderer.width(line.name());
         if (showScores && line.scoreWidth() > 0) {
            lineWidth += separatorWidth + line.scoreWidth();
         }
         width = Math.max(width, lineWidth);
      }
      return new ScoreboardLayout(title, lines, width, titleWidth, separatorWidth);
   }

   private record ScoreboardLayout(Component title, ScoreboardLine[] lines, int width, int titleWidth, int separatorWidth) {
   }

   private record ScoreboardLine(Component name, Component score, int scoreWidth) {
   }
}
