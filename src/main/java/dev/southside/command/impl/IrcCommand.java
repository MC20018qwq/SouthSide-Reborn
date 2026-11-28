package dev.southside.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.southside.command.Command;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.utils.ChatUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.HoverEvent.Action;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import dev.southside.manager.IrcManager;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;
import dev.southside.bootstrap.WebsocketClient;

public class IrcCommand extends Command {

   public IrcCommand() {
      super("irc", "Southside irc (TM)");
   }

   private int sendIrcMessage(CommandContext<SharedSuggestionProvider> context) {
      String message = StringArgumentType.getString(context, "message");
      if (ClientSettings.ircEnabled.getValue()) {
         return IrcManager.INSTANCE.sendIrcMessage(message) ? SINGLE_SUCCESS : 0;
      } else {
         this.sendChatErrorPlaceholder("未开启IRC聊天");
      }

      return 0;
   }

   @Override
   public void build(LiteralArgumentBuilder<SharedSuggestionProvider> builder) {
      builder.then(literal("users").executes(IrcCommand::listOnlineUsers));
      builder.then(literal("chat").then(argument("message", StringArgumentType.greedyString()).executes(this::sendIrcMessage)));
   }

   private static int listOnlineUsers(CommandContext<SharedSuggestionProvider> context) {
      if (!WebsocketClient.getInstance().isConnected()) {
         ChatUtils.sendError(Component.literal("IRC 尚未连接，无法获取在线用户。"));
         return 0;
      }
      MutableComponent message = Component.literal(" ").withStyle(ChatFormatting.GRAY).append("[").append(Component.literal("IRC").withStyle(ChatFormatting.GOLD)).append("] ");
      message.append(Component.literal("online(" + UserUUIDList.onlineUsers.size() + "): ").withStyle(ChatFormatting.GRAY));
      UserUUIDList.onlineUsers.forEach(user -> appendOnlineUser(message, user));
      if (Minecraft.getInstance().gui != null) {
         Minecraft.getInstance().gui.getChat().addMessage(Component.empty().append(ChatUtils.chatPrefix).append(message));
      }

      return SINGLE_SUCCESS;
   }

   private static void appendOnlineUser(MutableComponent message, OnlineUser onlineUser) {
      Style uuidStyle = Style.EMPTY.withColor(onlineUser.getUuids().isEmpty() ? ChatFormatting.RED : ChatFormatting.LIGHT_PURPLE);
      String uuidText = onlineUser.getUuids().isEmpty() ? "Not in game" : "Hidden";
      if (onlineUser.getUuids().contains(client.player.getUUID().toString())) {
         uuidText = onlineUser.getUuids().toString();
      }

      message.append(
            Component.literal(onlineUser.getUsername())
               .setStyle(
                  Style.EMPTY
                     .withColor(ChatFormatting.GREEN)
                     .withHoverEvent(
                        new HoverEvent.ShowText(Component.literal("")
                              .withStyle(ChatFormatting.GRAY)
                              .append("name: ")
                              .append(Component.literal(onlineUser.getUsername()).withStyle(ChatFormatting.AQUA))
                              .append("\n")
                              .append("pvp: ")
                              .append(Component.literal(String.valueOf(onlineUser.isPvpEnabled())).withStyle(ChatFormatting.DARK_PURPLE))
                              .append("\n")
                              .append("uuid: ")
                              .append(Component.literal(uuidText).setStyle(uuidStyle))
                        )
                     )
               )
         )
         .append(", ");
   }
}
