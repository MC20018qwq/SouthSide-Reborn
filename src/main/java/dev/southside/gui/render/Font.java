package dev.southside.gui.render;

import dev.southside.util.misc.ByteBufferLoader;
import java.nio.ByteBuffer;
import lombok.Generated;

public class Font {
   public final String setPath;
   public final String name;
   public boolean initialized = false;
   public int handle = -1;
   public ByteBuffer byteBuffer = null;

   @Generated
   public int getHandle() {
      return this.handle;
   }

   public void setInitialized(boolean flag) {
      this.initialized = flag;
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public String getPath() {
      return this.setPath;
   }

   @Generated
   public void setHandle(int n) {
      this.handle = n;
   }

   public ByteBuffer getData() {
      return this.byteBuffer;
   }

   public Font(String str, String str2) {
      this.name = str;
      this.setPath = str2;

      try {
         this.byteBuffer = ByteBufferLoader.readStream(Font.class.getResourceAsStream(str2)).flip();
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public String getName() {
      return this.name;
   }

   public void setData(ByteBuffer byteBuffer) {
      this.byteBuffer = byteBuffer;
   }
}
