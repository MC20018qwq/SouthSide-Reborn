package dev.southside.util.misc;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.SeekableByteChannel;
import lombok.SneakyThrows;
import org.lwjgl.system.MemoryUtil;

public class ByteBufferLoader {
   @SneakyThrows
   public static ByteBuffer readByteBuffer(ReadableByteChannel readableByteChannel) throws IOException {
      ByteBuffer byteBuffer = null;

      try {
         if (readableByteChannel instanceof SeekableByteChannel seekableByteChannel) {
            SeekableByteChannel seekableByteChannel2 = seekableByteChannel;
            long l = seekableByteChannel.size() - seekableByteChannel.position() + 1L;
            byteBuffer = MemoryUtil.memAlloc((int)Math.min(l, 2147483647L));

            while (seekableByteChannel2.read(byteBuffer) > 0) {
            }
         } else {
            byteBuffer = MemoryUtil.memAlloc(4096);

            while (readableByteChannel.read(byteBuffer) != -1) {
               if (!byteBuffer.hasRemaining()) {
                  long l2 = (long)byteBuffer.capacity();
                  if (l2 == 2147483647L) {
                     break;
                  }

                  byteBuffer = MemoryUtil.memRealloc(byteBuffer, (int)Math.min(l2 + (l2 >> 1), 2147483647L));
               }
            }
         }

         return byteBuffer;
      } catch (Throwable throwable) {
         MemoryUtil.memFree(byteBuffer);
         throw throwable;
      }
   }

   @SneakyThrows
   public static ByteBuffer readStream(InputStream inputStream) throws IOException {
      return readByteBuffer(Channels.newChannel(inputStream));
   }
}
