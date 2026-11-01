package dev.southside.utils.render;

import dev.southside.render.BlurManager;

public interface BlurRenderer {
   BlurRenderer blurManager = new BlurManager();

   void setBlurScreen(Object obj);
}
