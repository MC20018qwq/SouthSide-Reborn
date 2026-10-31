package dev.southside.util.discord;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.nio.charset.Charset;
import java.util.function.Consumer;
import lombok.SneakyThrows;

public class UnixDiscordIpcConnection extends DiscordIpcConnection {
   public final Selector selector = Selector.open();
   public final SocketChannel socketChannel;
   public final Consumer<DiscordPayload> consumer;

   @Override
   public void write(ByteBuffer byteBuffer) {
      try {
         this.socketChannel.write(byteBuffer);
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   public void readLoop() {
      UnixDiscordIpcConnection.DiscordReadState discordReadState = UnixDiscordIpcConnection.DiscordReadState.Opcode;
      ByteBuffer byteBuffer = ByteBuffer.allocate(4);
      ByteBuffer byteBuffer2 = null;
      DiscordOpcode discordOpcode = null;

      try {
         while (true) {
            this.selector.select();
            switch (discordReadState) {
               case Opcode:
                  this.socketChannel.read(byteBuffer);
                  if (!byteBuffer.hasRemaining()) {
                     discordOpcode = DiscordOpcode.byId(Integer.reverseBytes(byteBuffer.getInt(0)));
                     discordReadState = UnixDiscordIpcConnection.DiscordReadState.Length;
                     byteBuffer.rewind();
                  }
                  break;
               case Length:
                  this.socketChannel.read(byteBuffer);
                  boolean remaining = byteBuffer.hasRemaining();
                  if (!remaining) {
                     byteBuffer2 = ByteBuffer.allocate(Integer.reverseBytes(byteBuffer.getInt(0)));
                     discordReadState = UnixDiscordIpcConnection.DiscordReadState.Data;
                     byteBuffer.rewind();
                  }
                  break;
               case Data:
                  this.socketChannel.read(byteBuffer2);
                  if (!byteBuffer2.hasRemaining()) {
                     String str = Charset.defaultCharset().decode(byteBuffer2.rewind()).toString();
                     this.consumer.accept(new DiscordPayload(discordOpcode, JsonParser.parseString(str).getAsJsonObject()));
                     byteBuffer2 = null;
                     discordReadState = UnixDiscordIpcConnection.DiscordReadState.Opcode;
                  }
            }
         }
      } catch (Exception exception) {
      }
   }

   @SneakyThrows
   public UnixDiscordIpcConnection(int n, String str, short s, Consumer<DiscordPayload> consumer, int n2) throws IOException {
      this.socketChannel = SocketChannel.open(UnixDomainSocketAddress.of(str));
      this.consumer = consumer;
      this.socketChannel.configureBlocking(false);
      this.socketChannel.register(this.selector, 1);
      Thread thread2 = new Thread(this::readLoop);
      thread2.setName("Discord IPC - Read thread");
      thread2.start();
   }

   @Override
   public void close() {
      try {
         this.selector.close();
         this.socketChannel.close();
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   public static enum DiscordReadState {
      Opcode,
      Length,
      Data;

      public static final UnixDiscordIpcConnection.DiscordReadState[] valuesCache = valuesArray();

      public static UnixDiscordIpcConnection.DiscordReadState[] valuesArray() {
         return new UnixDiscordIpcConnection.DiscordReadState[]{Opcode, Length, Data};
      }

      public static UnixDiscordIpcConnection.DiscordReadState fromName(String str) {
         return Enum.valueOf(UnixDiscordIpcConnection.DiscordReadState.class, str);
      }
   }
}
