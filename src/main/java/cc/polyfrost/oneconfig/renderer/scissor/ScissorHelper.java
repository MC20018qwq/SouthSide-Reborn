package cc.polyfrost.oneconfig.renderer.scissor;

import cc.polyfrost.oneconfig.renderer.LwjglManager;

public interface ScissorHelper {
   ScissorHelper INSTANCE = LwjglManager.INSTANCE.getScissorHelper();

   void pop(long nvgContext);

   void push();

   void reset(long nvgContext);

   void resetScissor(long nvgContext, Scissor scissor);

   Scissor scissor(long nvgContext, float x, float y, float width, float height);
}
