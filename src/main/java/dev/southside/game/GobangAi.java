package dev.southside.game;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Random;

public class GobangAi {
   public static final Random random = new Random();

   public static Point findBestMove(GobangBoard gobangBoard, GobangBoard.GobangStone gobangStone) {
      GobangBoard.GobangStone[][] board = gobangBoard.getBoard();
      GobangBoard.GobangStone gobangStone2;
      if (gobangStone == GobangBoard.GobangStone.BLACK) {
         gobangStone2 = GobangBoard.GobangStone.WHITE;
      } else {
         gobangStone2 = GobangBoard.GobangStone.BLACK;
      }

      GobangBoard.GobangStone gobangStone3 = gobangStone2;
      int n = -1;
      ArrayList arrayList = new ArrayList();
      boolean flag = true;

      for (int i = 0; i < 15; i++) {
         for (int j = 0; j < 15; j++) {
            if (board[i][j] != null) {
               flag = false;
            } else {
               int n2 = evaluateCell(board, j, i, gobangStone);
               int n3 = evaluateCell(board, j, i, gobangStone3);
               int n4 = n2 + (int)((double)n3 * 1.2);
               if (n4 > n) {
                  n = n4;
                  arrayList.clear();
                  arrayList.add(new Point(j, i));
               } else if (n4 == n) {
                  arrayList.add(new Point(j, i));
               }
            }
         }
      }

      if (flag) {
         return new Point(15 / 2, 15 / 2);
      } else {
         return arrayList.isEmpty() ? new Point(15 / 2, 15 / 2) : (Point)arrayList.get(random.nextInt(arrayList.size()));
      }
   }

   public static int scoreDirection(GobangBoard.GobangStone[][] gobangStones, int n, int n2, int n3, int n4, GobangBoard.GobangStone gobangStone) {
      int n5 = 1;
      int n6 = 0;
      int n7 = n + n3;

      int n8;
      for (n8 = n2 + n4; n7 >= 0 && n7 < 15 && n8 >= 0 && n8 < 15 && gobangStones[n8][n7] == gobangStone; n8 += n4) {
         n5++;
         n7 += n3;
      }

      if (n7 >= 0 && n7 < 15 && n8 >= 0 && n8 < 15 && gobangStones[n8][n7] == null) {
         n6++;
      }

      n7 = n - n3;

      for (n8 = n2 - n4; n7 >= 0 && n7 < 15 && n8 >= 0 && n8 < 15 && gobangStones[n8][n7] == gobangStone; n8 -= n4) {
         n5++;
         n7 -= n3;
      }

      if (n7 >= 0 && n7 < 15 && n8 >= 0 && n8 < 15 && gobangStones[n8][n7] == null) {
         n6++;
      }

      if (n5 >= 5) {
         return 100000;
      } else {
         if (n5 == 4) {
            if (n6 == 2) {
               return 10000;
            }

            if (n6 == 1) {
               return 1000;
            }
         }

         if (n5 == 3) {
            if (n6 == 2) {
               return 1000;
            }

            if (n6 == 1) {
               return 100;
            }
         }

         if (n5 == 2) {
            if (n6 == 2) {
               return 100;
            }

            if (n6 == 1) {
               return 10;
            }
         }

         if (n5 == 1) {
            if (n6 == 2) {
               return 10;
            }

            if (n6 == 1) {
               return 1;
            }
         }

         return 0;
      }
   }

   public static int evaluateCell(GobangBoard.GobangStone[][] gobangStones, int n, int n2, GobangBoard.GobangStone gobangStone) {
      int n3 = 0 + scoreDirection(gobangStones, n, n2, 1, 0, gobangStone);
      n3 += scoreDirection(gobangStones, n, n2, 0, 1, gobangStone);
      n3 += scoreDirection(gobangStones, n, n2, 1, 1, gobangStone);
      return n3 + scoreDirection(gobangStones, n, n2, 1, -1, gobangStone);
   }
}
