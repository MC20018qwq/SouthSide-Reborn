package cc.polyfrost.oneconfig.renderer.font;

import dev.southside.utils.misc.ByteBufferLoader;
import java.io.InputStream;
import java.nio.ByteBuffer;
import lombok.Generated;

public class Font {
   public final String path;
   public final String name;
   public boolean initialized = false;
   public int handle = -1;
   public ByteBuffer fontData = null;

   @Generated
   public int getHandle() {
      return this.handle;
   }

   public void setInitialized(boolean initialized) {
      this.initialized = initialized;
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public String getPath() {
      return this.path;
   }

   @Generated
   public void setHandle(int handle) {
      this.handle = handle;
   }

   public ByteBuffer getData() {
      return this.fontData;
   }

   public Font(String name, String path) {
      this.name = name;
      this.path = path;

      try (InputStream stream = Font.class.getResourceAsStream(path)) {
         this.fontData = ByteBufferLoader.readStream(stream).flip();
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public String getName() {
      return this.name;
   }

   public void setData(ByteBuffer fontData) {
      this.fontData = fontData;
   }
}
