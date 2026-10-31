package dev.southside.util.discord;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.function.Consumer;
import lombok.SneakyThrows;

public class WindowsDiscordIpcConnection extends DiscordIpcConnection {
   public final RandomAccessFile randomAccessFile;
   public final Consumer<DiscordPayload> consumer;

   @Override
   public void close() {
      try {
         this.randomAccessFile.close();
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   public void readLoop() {
      ByteBuffer byteBuffer = ByteBuffer.allocate(4);

      try {
         while (true) {
            this.readFully(byteBuffer);
            DiscordOpcode discordOpcode = DiscordOpcode.byId(Integer.reverseBytes(byteBuffer.getInt(0)));
            this.readFully(byteBuffer);
            int n = Integer.reverseBytes(byteBuffer.getInt(0));
            ByteBuffer byteBuffer2 = ByteBuffer.allocate(n);
            this.readFully(byteBuffer2);
            String str = Charset.defaultCharset().decode(byteBuffer2.rewind()).toString();
            this.consumer.accept(new DiscordPayload(discordOpcode, JsonParser.parseString(str).getAsJsonObject()));
         }
      } catch (Exception exception) {
      }
   }

   @SneakyThrows
   WindowsDiscordIpcConnection(String str, Consumer<DiscordPayload> consumer) throws IOException {
      this.randomAccessFile = new RandomAccessFile(str, "rw");
      this.consumer = consumer;
      Thread thread2 = new Thread(this::readLoop);
      thread2.setName("Discord IPC - Read thread");
      thread2.start();
   }

   @Override
   public void write(ByteBuffer byteBuffer) {
      try {
         this.randomAccessFile.write(byteBuffer.array());
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   @SneakyThrows
   public void readFully(ByteBuffer byteBuffer) throws IOException {
      byteBuffer.rewind();

      while (this.randomAccessFile.length() < (long)byteBuffer.remaining()) {
         Thread.onSpinWait();

         try {
            Thread.sleep(100L);
         } catch (InterruptedException interruptedException) {
            interruptedException.printStackTrace();
         }
      }

      while (byteBuffer.hasRemaining()) {
         this.randomAccessFile.getChannel().read(byteBuffer);
      }
   }
}
