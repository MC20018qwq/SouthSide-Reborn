package dev.southside.util.discord;

import com.google.gson.JsonObject;
import dev.southside.config.Configurable;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.UUID;
import java.util.function.Consumer;

public abstract class DiscordIpcConnection {
   public static final String[] runtimeDirEnvVars = new String[]{"XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP"};

   public void send(DiscordOpcode discordOpcode, JsonObject jsonObject) {
      jsonObject.addProperty("nonce", UUID.randomUUID().toString());
      byte[] bytes = jsonObject.toString().getBytes();
      ByteBuffer byteBuffer = ByteBuffer.allocate(bytes.length + 8);
      byteBuffer.putInt(Integer.reverseBytes(discordOpcode.ordinal()));
      byteBuffer.putInt(Integer.reverseBytes(bytes.length));
      byteBuffer.put(bytes);
      byteBuffer.rewind();
      this.write(byteBuffer);
   }

   public abstract void close();

   public static void chu(Configurable[] configurables) {
   }

   public static DiscordIpcConnection openConnection(Consumer<DiscordPayload> consumer) {
      String str = System.getProperty("os.name").toLowerCase();
      if (str.contains("win")) {
         for (int i = 0; i < 10; i++) {
            try {
               return new WindowsDiscordIpcConnection("\\\\?\\pipe\\discord-ipc-" + i, consumer);
            } catch (IOException ioException) {
            }
         }
      } else {
         String str2 = null;

         for (String str3 : runtimeDirEnvVars) {
            str2 = System.getenv(str3);
            if (str2 != null) {
               break;
            }
         }

         if (str2 == null) {
            str2 = "/tmp";
         }

         String str4 = str2 + "/discord-ipc-";

         for (int j = 0; j < 10; j++) {
            try {
               return new UnixDiscordIpcConnection(3005, str4 + j, (short)1361, consumer, 25755);
            } catch (IOException ioException2) {
            }
         }
      }

      return null;
   }

   public abstract void write(ByteBuffer byteBuffer);
}
