package dev.southside.util.render;

import dev.southside.render.BlurManager;

public interface BlurRenderer {
   BlurRenderer blurManager = new BlurManager();

   void setBlurScreen(Object obj);
}
