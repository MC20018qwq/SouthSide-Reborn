package dev.southside.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.southside.command.Command;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.utils.ChatUtils;
import dev.southside.manager.IrcManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandSource;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.HoverEvent.Action;
import net.minecraft.util.Formatting;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;
import wtf.southside.WebsocketClient;

public class IrcCommand extends Command {

   public IrcCommand() {
      super("irc", "Southside irc (TM)");
   }

   private int sendIrcMessage(CommandContext<CommandSource> context) {
      String message = StringArgumentType.getString(context, "message");
      if (ClientSettings.ircEnabled.getValue()) {
         return IrcManager.INSTANCE.sendIrcMessage(message) ? SINGLE_SUCCESS : 0;
      } else {
         this.sendChatErrorPlaceholder("未开启IRC聊天");
      }

      return 0;
   }

   @Override
   public void build(LiteralArgumentBuilder<CommandSource> builder) {
      builder.then(literal("users").executes(IrcCommand::listOnlineUsers));
      builder.then(literal("chat").then(argument("message", StringArgumentType.greedyString()).executes(this::sendIrcMessage)));
   }

   private static int listOnlineUsers(CommandContext<CommandSource> context) {
      if (!WebsocketClient.getInstance().isConnected()) {
         ChatUtils.sendError(Text.literal("IRC 尚未连接，无法获取在线用户。"));
         return 0;
      }
      MutableText message = Text.literal(" ").formatted(Formatting.GRAY).append("[").append(Text.literal("IRC").formatted(Formatting.GOLD)).append("] ");
      message.append(Text.literal("online(" + UserUUIDList.onlineUsers.size() + "): ").formatted(Formatting.GRAY));
      UserUUIDList.onlineUsers.forEach(user -> appendOnlineUser(message, user));
      if (MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.empty().append(ChatUtils.chatPrefix).append(message));
      }

      return SINGLE_SUCCESS;
   }

   private static void appendOnlineUser(MutableText message, OnlineUser onlineUser) {
      Style uuidStyle = Style.EMPTY.withColor(onlineUser.getUuids().isEmpty() ? Formatting.RED : Formatting.LIGHT_PURPLE);
      String uuidText = onlineUser.getUuids().isEmpty() ? "Not in game" : "Hidden";
      if (onlineUser.getUuids().contains(client.player.getUuid().toString())) {
         uuidText = onlineUser.getUuids().toString();
      }

      message.append(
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
                              .append(Text.literal(uuidText).setStyle(uuidStyle))
                        )
                     )
               )
         )
         .append(", ");
   }
}
