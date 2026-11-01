package cc.polyfrost.oneconfig.libs.universal;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class UChat {
   public static void chat(String message) {
      MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.literal(message));
   }

   public static void say(String message) {
      UMinecraft.getMinecraft().player.networkHandler.sendChatMessage(message);
   }
}
