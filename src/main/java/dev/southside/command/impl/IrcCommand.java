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
import dev.southside.manager.ServerIdentityManager;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.ClickEvent;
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
      builder.then(literal("identity").executes(IrcCommand::showIdentity)
         .then(literal("auto").executes(context -> {
            if (!ServerIdentityManager.INSTANCE.useAutomatic()) return notInGame();
            ChatUtils.sendInfo(Component.literal("已重新开始自动识别，等待新的玩家信息更新。"));
            return showIdentity(context);
         }))
         .then(literal("list").executes(IrcCommand::listIdentityProfiles))
         .then(literal("set").then(argument("player", StringArgumentType.greedyString())
            .suggests((context, suggestions) -> SharedSuggestionProvider.suggest(
               ServerIdentityManager.INSTANCE.selectableProfiles().stream().map(GameProfile::name), suggestions))
            .executes(context -> {
               if (client.player == null) return notInGame();
               String name = StringArgumentType.getString(context, "player").strip();
               if (!ServerIdentityManager.INSTANCE.select(name)) {
                  ChatUtils.sendError(Component.literal("无法在当前玩家列表中唯一找到该角色，请用 .irc identity list 查看名字或 UUID。"));
                  return 0;
               }
               return showIdentity(context);
            }))));
      builder.then(literal("chat").then(argument("message", StringArgumentType.greedyString()).executes(this::sendIrcMessage)));
   }

   private static int notInGame() {
      ChatUtils.sendError(Component.literal("请先进入服务器。"));
      return 0;
   }

   private static int showIdentity(CommandContext<SharedSuggestionProvider> context) {
      if (client.player == null || client.getConnection() == null) return notInGame();
      ServerIdentityManager.Identity identity = ServerIdentityManager.INSTANCE.current();
      String status = switch (identity.mode()) {
         case LOCAL -> "使用连接身份";
         case RESOLVING -> "身份未确认（候选 " + identity.candidates() + "）";
         case AUTOMATIC -> "自动识别";
         case MANUAL -> identity.server() == null ? "手动角色已离线，请重新选择" : "手动选择";
      };
      MutableComponent statusMessage = Component.literal("服务器身份：" + status);
      for (ServerIdentityManager.EntryMethod method : identity.entryMethods()) {
         statusMessage.append(" · ").append(method.label());
      }
      ChatUtils.sendInfo(statusMessage);
      GameProfile local = identity.local();
      if (local != null) ChatUtils.sendInfo(Component.literal("本地：" + local.name() + " · " + local.id()));
      GameProfile server = identity.server();
      if (server != null) {
         ChatUtils.sendInfo(Component.literal("上报：" + server.name() + " · " + server.id()));
      } else {
         ChatUtils.sendInfo(Component.literal("暂不上报游戏 UUID。可用 .irc identity list 选择自己的真实角色。"));
      }
      return SINGLE_SUCCESS;
   }

   private static int listIdentityProfiles(CommandContext<SharedSuggestionProvider> context) {
      if (client.player == null || client.getConnection() == null) return notInGame();
      var profiles = ServerIdentityManager.INSTANCE.selectableProfiles();
      ChatUtils.sendInfo(Component.literal("当前角色（" + profiles.size() + "）：点击名字填入选择命令；仅选择你自己的角色。"));
      // Bound chat output; autocomplete and exact name/UUID selection cover larger rosters.
      profiles.stream().limit(30).forEach(profile -> ChatUtils.sendInfo(
         Component.literal(profile.name() + " · " + profile.id()).withStyle(style -> style
            .withClickEvent(new ClickEvent.SuggestCommand(".irc identity set " + profile.id()))
            .withHoverEvent(new HoverEvent.ShowText(Component.literal("选择 " + profile.name()))))));
      if (profiles.size() > 30) ChatUtils.sendInfo(Component.literal("这里只显示前 30 个。用 .irc identity set 后按 Tab 补全其他名字。"));
      return SINGLE_SUCCESS;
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
      if (onlineUser.equals(IrcManager.getSelfUser())) {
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
