package dev.southside.wrapper;

public interface MouseInput {
   boolean isLeftButtonDown();

   double getScrollDelta();

   double getMouseX();

   double getCursorDeltaY();

   double getMouseY();

   double getCursorDeltaX();

   int getMouseButton(int n);
}
