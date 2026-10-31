package dev.southside.gui;

import dev.southside.game.GobangAi;
import dev.southside.game.GobangBoard;
import java.awt.Color;
import java.awt.Point;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class GobangScreen extends Screen {
   public static final int INT_VALUE = 30;
   public static final int INT_VALUE2 = 20;
   public GobangBoard board;
   public static boolean vsAi = true;
   public long nextAiMoveTime = 0L;
   public static final String[] STRING_ARRAY = new String[]{
      "White",
      "Press Enter to Restart",
      " (Press 'M' to toggle)",
      "Mode: ",
      "Gobang",
      "Black",
      "Player vs Player",
      "White",
      " Wins!",
      "Current Turn: ",
      "Player vs AI",
      "It's a Draw!",
      "Black"
   };

   public void drawStatusText(DrawContext drawContext) {
      String str;
      if (this.board.isGameOver()) {
         if (this.board.getWinner() != null) {
            String str2;
            if (this.board.getWinner() == GobangBoard.GobangStone.BLACK) {
               str2 = "Black";
            } else {
               String[] strs = STRING_ARRAY;
               str2 = strs[0];
            }

            str = str2 + " Wins!";
         } else {
            str = "It's a Draw!";
         }
      } else {
         String str3;
         if (this.board.getCurrentStone() == GobangBoard.GobangStone.BLACK) {
            str3 = "Black";
         } else {
            String[] strs2 = STRING_ARRAY;
            str3 = strs2[7];
         }

         str = "Current Turn: " + str3;
      }

      drawContext.drawCenteredTextWithShadow(this.textRenderer, str, this.width / 2, 20, Color.WHITE.getRGB());
      String str4;
      if (vsAi) {
         str4 = "Player vs AI";
      } else {
         String[] strs3 = STRING_ARRAY;
         str4 = strs3[6];
      }

      String str5 = "Mode: " + str4 + " (Press 'M' to toggle)";
      drawContext.drawCenteredTextWithShadow(this.textRenderer, str5, this.width / 2, this.height - 20, Color.GRAY.getRGB());
   }

   public void drawHoverHighlight(DrawContext drawContext, int n, int n2) {
      if (!this.board.isGameOver()) {
         int boardOriginX = this.getBoardOriginX();
         int boardOriginY = this.getBoardOriginY();
         if (n >= boardOriginX - 15 && n <= boardOriginX + 420 + 15 && n2 >= boardOriginY - 15 && n2 <= boardOriginY + 420 + 15) {
            int n3 = (n - boardOriginX + 15) / 30;
            int n4 = (n2 - boardOriginY + 15) / 30;
            if (n3 >= 0 && n3 < 15 && n4 >= 0 && n4 < 15) {
               int n5 = boardOriginX + n3 * 30;
               int n6 = boardOriginY + n4 * 30;
               Color color;
               if (this.board.getCurrentStone() == GobangBoard.GobangStone.BLACK) {
                  color = new Color(0, 0, 0, 128);
               } else {
                  color = new Color(255, 255, 255, 128);
               }

               drawContext.fill(n5 - 13, n6 - 13, n5 + 13 + 1, n6 + 13 + 1, color.getRGB());
            }
         }
      }
   }

   @Override
   public void render(DrawContext drawContext, int n, int n2, float f) {
      super.render(drawContext, n, n2, f);
      if (vsAi
         && !this.board.isGameOver()
         && this.board.getCurrentStone() == GobangBoard.GobangStone.WHITE
         && System.currentTimeMillis() >= this.nextAiMoveTime) {
         Point point = GobangAi.findBestMove(this.board, GobangBoard.GobangStone.WHITE);
         if (point != null) {
            long l = 75925160244537L;
            int n3 = point.y;
            int n4 = point.x;
            this.board.placeStone(n4, n3);
         }
      }

      this.drawBoard(drawContext);
      this.drawStones(drawContext);
      this.drawHoverHighlight(drawContext, n, n2);
      this.drawStatusText(drawContext);
      if (this.board.isGameOver()) {
         this.drawRestartHint(drawContext);
      }
   }

   public GobangScreen() {
      super(Text.of("Gobang"));
      this.board = new GobangBoard();
   }

   public int getBoardOriginX() {
      return (this.width - 420) / 2;
   }

   public void drawRestartHint(DrawContext drawContext) {
      String str = "Press Enter to Restart";
      drawContext.drawCenteredTextWithShadow(this.textRenderer, str, this.width / 2, 40, Color.GREEN.getRGB());
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   public int getBoardOriginY() {
      return (this.height - 420) / 2;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (n == 0 && !this.board.isGameOver()) {
         if (vsAi && this.board.getCurrentStone() == GobangBoard.GobangStone.WHITE) {
            return super.mouseClicked(d, d2, n);
         }

         int boardOriginX = this.getBoardOriginX();
         int boardOriginY = this.getBoardOriginY();
         int n2 = (int)Math.round((d - (double)boardOriginX) / 30.0);
         int n3 = (int)Math.round((d2 - (double)boardOriginY) / 30.0);
         if (this.board.placeStone(n2, n3) && vsAi && !this.board.isGameOver() && this.board.getCurrentStone() == GobangBoard.GobangStone.WHITE) {
            this.nextAiMoveTime = System.currentTimeMillis() + 300L;
         }
      }

      return super.mouseClicked(d, d2, n);
   }

   public void drawStones(DrawContext drawContext) {
      GobangBoard.GobangStone.getDebugString();
      int boardOriginX = this.getBoardOriginX();
      int boardOriginY = this.getBoardOriginY();
      GobangBoard.GobangStone[][] board = this.board.getBoard();

      for (int i = 0; i < 15; i++) {
         for (int j = 0; j < 15; j++) {
            if (board[i][j] != null) {
               Color color;
               if (board[i][j] == GobangBoard.GobangStone.BLACK) {
                  color = Color.BLACK;
               } else {
                  color = Color.WHITE;
               }

               int n = boardOriginX + j * 30;
               int n2 = boardOriginY + i * 30;
               drawContext.fill(n - 13, n2 - 13, n + 13 + 1, n2 + 13 + 1, color.getRGB());
            }
         }
      }
   }

   @Override
   protected void init() {
      this.board.resetBoard();
      super.init();
   }

   public void drawBoard(DrawContext drawContext) {
      int boardOriginX = this.getBoardOriginX();
      int boardOriginY = this.getBoardOriginY();
      drawContext.fill(boardOriginX - 20, boardOriginY - 20, boardOriginX + 420 + 20, boardOriginY + 420 + 20, new Color(210, 180, 140).getRGB());

      for (int i = 0; i < 15; i++) {
         drawContext.drawHorizontalLine(boardOriginX, boardOriginX + 420, boardOriginY + i * 30, Color.BLACK.getRGB());
         drawContext.drawVerticalLine(boardOriginX + i * 30, boardOriginY, boardOriginY + 420, Color.BLACK.getRGB());
      }

      int[] ns = new int[]{3, 11};

      for (int n : ns) {
         for (int n2 : ns) {
            this.drawStarPoint(drawContext, boardOriginX + n * 30, boardOriginY + n2 * 30);
         }
      }

      this.drawStarPoint(drawContext, boardOriginX + 210, boardOriginY + 210);
   }

   public void drawStarPoint(DrawContext drawContext, int n, int n2) {
      drawContext.fill(n - 2, n2 - 2, n + 3, n2 + 3, Color.BLACK.getRGB());
   }

   @Override
   public boolean keyPressed(int n, int n2, int n3) {
      if (n == 77) {
         boolean flag;
         if (!vsAi) {
            flag = true;
         } else {
            flag = false;
         }

         vsAi = flag;
         this.board.resetBoard();
         return true;
      } else if (n == 257 && this.board.isGameOver()) {
         this.board.resetBoard();
         return true;
      } else {
         return super.keyPressed(n, n2, n3);
      }
   }
}
