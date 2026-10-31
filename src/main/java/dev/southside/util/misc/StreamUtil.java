package dev.southside.util.misc;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import lombok.SneakyThrows;

public class StreamUtil {
   @SneakyThrows
   public static byte[] readAllBytes(InputStream inputStream) throws IOException {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      byte[] bs = new byte[1024];

      while (true) {
         int n = inputStream.read(bs, 0, bs.length);
         if (n == -1) {
            byteArrayOutputStream.flush();
            return byteArrayOutputStream.toByteArray();
         }

         byteArrayOutputStream.write(bs, 0, n);
      }
   }

   @SneakyThrows
   public static ByteBuffer readByteBuffer(InputStream inputStream) throws IOException {
      byte[] bs = readAllBytes(inputStream);
      ByteBuffer byteBuffer = ByteBuffer.allocate(bs.length);
      byteBuffer.put(bs);
      byteBuffer.flip();
      return byteBuffer;
   }
}
