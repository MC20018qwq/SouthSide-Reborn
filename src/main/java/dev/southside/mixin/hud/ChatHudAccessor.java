package dev.southside.mixin.hud;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.client.gui.hud.MessageIndicator.Icon;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({ChatHud.class})
public interface ChatHudAccessor {
   @Accessor("visibleMessages")
   List<Visible> getVisibleMessages();

   @Accessor("scrolledLines")
   void setScrolledLines(int lines);

   @Accessor("scrolledLines")
   int getScrolledLines();

   @Invoker("getIndicatorX")
   int invokeGetIndicatorX(Visible line);

   @Invoker("toChatLineX")
   double invokeToChatLineX(double mouseX);

   @Invoker("getHeight")
   int invokeGetHeight();

   @Accessor("client")
   MinecraftClient getClient();

   @Invoker("toChatLineY")
   double invokeToChatLineY(double mouseY);

   @Invoker("getChatScale")
   double invokeGetChatScale();

   @Invoker("isChatFocused")
   boolean invokeIsChatFocused();

   @Invoker("addMessage")
   void invokeAddMessage(Text text);

   @Invoker("drawIndicatorIcon")
   void invokeDrawIndicatorIcon(DrawContext context, int x, int y, Icon icon);

   @Invoker("getMessageOpacityMultiplier")
   static double invokeGetMessageOpacityMultiplier(int age) {
      return 0.0;
   }

   @Accessor("hasUnreadNewMessages")
   void setHasUnreadNewMessages(boolean hasUnreadMessages);

   @Invoker("getLineHeight")
   int invokeGetLineHeight();

   @Invoker("isChatHidden")
   boolean invokeIsChatHidden();

   @Invoker("getMessageIndex")
   int invokeGetMessageIndex(double chatX, double chatY);

   @Invoker("getWidth")
   int invokeGetWidth();

   @Invoker("mouseClicked")
   boolean invokeMouseClicked(double mouseX, double mouseY);

   @Accessor("hasUnreadNewMessages")
   boolean getHasUnreadNewMessages();

   @Invoker("getVisibleLineCount")
   int invokeGetVisibleLineCount();

   @Accessor("messages")
   List<ChatHudLine> getMessages();
}
