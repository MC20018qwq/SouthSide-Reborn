package dev.southside.game;

import lombok.Generated;

public class GobangBoard {
   public static final int INT_VALUE = 15;
   public final GobangBoard.GobangStone[][] board = new GobangBoard.GobangStone[15][15];
   public GobangBoard.GobangStone currentStone;
   public boolean gameOver;
   public GobangBoard.GobangStone winner;
   public int moveCount;

   public GobangBoard() {
      this.resetBoard();
   }

   @Generated
   public int getMoveCount() {
      return this.moveCount;
   }

   @Generated
   public boolean isGameOver() {
      return this.gameOver;
   }

   public boolean checkWin(int n, int n2) {
      GobangBoard.GobangStone gobangStone = this.board[n2][n];
      boolean flag;
      if (!this.checkWinDirection(n, n2, 1, 0, gobangStone)
         && !this.checkWinDirection(n, n2, 0, 1, gobangStone)
         && !this.checkWinDirection(n, n2, 1, 1, gobangStone)
         && !this.checkWinDirection(n, n2, 1, -1, gobangStone)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   @Generated
   public GobangBoard.GobangStone getCurrentStone() {
      return this.currentStone;
   }

   @Generated
   public GobangBoard.GobangStone getWinner() {
      return this.winner;
   }

   public boolean checkWinDirection(int n, int n2, int n3, int n4, GobangBoard.GobangStone gobangStone) {
      GobangBoard.GobangStone.getDebugString();
      int n5 = 1 + this.countInDirection(n, n2, n3, n4, gobangStone);
      n5 += this.countInDirection(n, n2, -n3, -n4, gobangStone);
      boolean flag;
      if (n5 >= 5) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Generated
   public GobangBoard.GobangStone[][] getBoard() {
      return this.board;
   }

   public boolean placeStone(int n, int n2) {
      if (!this.gameOver && n >= 0 && n < 15 && n2 >= 0 && n2 < 15 && this.board[n2][n] == null) {
         this.board[n2][n] = this.currentStone;
         this.moveCount++;
         if (this.checkWin(n, n2)) {
            this.gameOver = true;
            this.winner = this.currentStone;
         } else if (this.moveCount == 225) {
            this.gameOver = true;
         } else {
            GobangBoard.GobangStone gobangStone;
            if (this.currentStone != GobangBoard.GobangStone.BLACK) {
               gobangStone = GobangBoard.GobangStone.BLACK;
            } else {
               gobangStone = GobangBoard.GobangStone.WHITE;
            }

            this.currentStone = gobangStone;
         }

         return true;
      } else {
         return false;
      }
   }

   public void resetBoard() {
      for (int i = 0; i < 15; i++) {
         for (int j = 0; j < 15; j++) {
            this.board[i][j] = null;
         }
      }

      this.currentStone = GobangBoard.GobangStone.BLACK;
      this.gameOver = false;
      this.winner = null;
      this.moveCount = 0;
   }

   public int countInDirection(int n, int n2, int n3, int n4, GobangBoard.GobangStone gobangStone) {
      int n5 = 0;

      for (int i = 1; i < 5; i++) {
         int n6 = n + i * n3;
         int n7 = n2 + i * n4;
         if (n6 < 0 || n6 >= 15 || n7 < 0 || n7 >= 15 || this.board[n7][n6] != gobangStone) {
            break;
         }

         n5++;
      }

      return n5;
   }

   public static enum GobangStone {
      BLACK,
      WHITE;

      public static final GobangBoard.GobangStone[] allStones = allValues();
      public static String debugString = "UNwTN";

      public static GobangBoard.GobangStone[] allValues() {
         return new GobangBoard.GobangStone[]{BLACK, WHITE};
      }

      public static void setDebugString(String str) {
         debugString = str;
      }

      public static GobangBoard.GobangStone byName(String str) {
         return Enum.valueOf(GobangBoard.GobangStone.class, str);
      }

      public static String getDebugString() {
         return debugString;
      }
   }
}
