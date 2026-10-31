package dev.southside.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.command.Command;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.util.ChatUtil;
import dev.southside.util.IrcManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.HoverEvent.Action;
import net.minecraft.util.Formatting;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class IrcCommand extends Command {
   public static final String[] STRING_ARRAY = new String[]{
      "IRC",
      "Southside irc (TM)",
      "message",
      "): ",
      "name: ",
      "chat",
      "users",
      "uuid: ",
      "message",
      ", ",
      "pvp: ",
      "Hidden",
      "online(",
      "未开启IRC聊天",
      "] ",
      "irc",
      "Not in game"
   };

   public IrcCommand() {
      super("irc", "Southside irc (TM)");
   }

   public int sendIrcMessage(CommandContext commandContext) throws CommandSyntaxException {
      String string = StringArgumentType.getString(commandContext, "message");
      if (ClientSettings.booleanSetting.getValue()) {
         IrcManager.instance.sendIrcMessage(string);
      } else {
         this.sendChatErrorPlaceholder(36677624575760L, "未开启IRC聊天", new Object[0]);
      }

      return 1;
   }

   @Override
   public void build(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(literal("users").executes(IrcCommand::listOnlineUsers));
      literalArgumentBuilder.then(literal("chat").then(argument("message", StringArgumentType.greedyString()).executes(this::sendIrcMessage)));
   }

   public static int listOnlineUsers(CommandContext commandContext) throws CommandSyntaxException {
      MutableText mutableText = Text.literal(" ").formatted(Formatting.GRAY).append("[").append(Text.literal("IRC").formatted(Formatting.GOLD)).append("] ");
      mutableText.append(Text.literal("online(" + UserUUIDList.onlineUsers.size() + "): ").formatted(Formatting.GRAY));
      UserUUIDList.onlineUsers.forEach(var1 -> appendOnlineUser(mutableText, var1));
      Text text = mutableText;
      Text text2 = text;
      if (text2 != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.empty().append(ChatUtil.chatPrefix).append(text2));
      }

      return 1;
   }

   public static void appendOnlineUser(MutableText mutableText, OnlineUser onlineUser) {
      Style style = Style.EMPTY;
      Style style2;
      Formatting formatting;
      if (!onlineUser.getUuids().isEmpty()) {
         Style style3 = style;
         formatting = Formatting.LIGHT_PURPLE;
         style2 = style3;
      } else {
         formatting = Formatting.RED;
         style2 = style;
      }

      Style style4 = style2.withColor(formatting);
      String str;
      if (onlineUser.getUuids().isEmpty()) {
         str = "Not in game";
      } else {
         String[] strs = STRING_ARRAY;
         str = strs[11];
      }

      String str2 = str;
      if (onlineUser.getUuids().contains(client.player.getUuid().toString())) {
         str2 = onlineUser.getUuids().toString();
      }

      mutableText.append(
            Text.literal(onlineUser.getUsername())
               .setStyle(
                  Style.EMPTY
                     .withColor(Formatting.GREEN)
                     .withHoverEvent(
                        new HoverEvent(
                           Action.SHOW_TEXT,
                           Text.literal("")
                              .formatted(Formatting.GRAY)
                              .append("name: ")
                              .append(Text.literal(onlineUser.getUsername()).formatted(Formatting.AQUA))
                              .append("\n")
                              .append("pvp: ")
                              .append(Text.literal(String.valueOf(onlineUser.isPvpEnabled())).formatted(Formatting.DARK_PURPLE))
                              .append("\n")
                              .append("uuid: ")
                              .append(Text.literal(str2).setStyle(style4))
                        )
                     )
               )
         )
         .append(", ");
   }
}
