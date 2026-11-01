package dev.southside.util.render;

public interface ScissorStack {
   ScissorStack instance = RenderServiceProvider.instance.getScissorStack();

   void pop(long nvgContext);

   void push();

   void reset(long nvgContext);

   void removeScissor(long nvgContext, Rect scissor);

   Rect pushScissor(long nvgContext, float x, float y, float width, float height);
}
