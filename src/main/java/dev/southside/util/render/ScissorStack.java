package dev.southside.util.render;

public interface ScissorStack {
   ScissorStack instance = RenderServiceProvider.instance.getScissorStack();

   void pop(long l);

   void push();

   void reset(long l);

   void removeScissor(long l, Rect rect);

   Rect pushScissor(long l, float f, long l2, float f2, float f3, float f4);
}
