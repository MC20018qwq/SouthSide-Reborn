package dev.southside.command.impl;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.southside.Southside;
import dev.southside.command.Command;
import dev.southside.player.FriendManager;
import dev.southside.utils.ChatUtils;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.command.CommandSource;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class FriendCommand extends Command {
   public FriendCommand() {
      super("friend", "管理好友列表", "f");
   }

   @Override
   public void build(LiteralArgumentBuilder<CommandSource> builder) {
      builder.executes(context -> this.listFriends());
      builder.then(literal("list").executes(context -> this.listFriends()));
      builder.then(literal("add").then(argument("name", StringArgumentType.word())
         .suggests(this::suggestOnlinePlayers)
         .executes(context -> this.addFriend(StringArgumentType.getString(context, "name")))));
      builder.then(literal("del").then(argument("name", StringArgumentType.word())
         .suggests(this::suggestFriends)
         .executes(context -> this.removeFriend(StringArgumentType.getString(context, "name")))));
   }

   private int listFriends() {
      FriendManager manager = Southside.INSTANCE.getFriendManager();
      if (manager.friends.isEmpty()) {
         this.printFriendMessage("好友列表为空。", null);
      } else {
         this.printFriendMessage("好友列表 (" + manager.friends.size() + "):", null);
         manager.friends.stream().sorted(String.CASE_INSENSITIVE_ORDER)
            .forEach(name -> this.printFriendText(this.buildFriendLine(name)));
      }

      if (client.getNetworkHandler() != null) {
         List<String> onlinePlayers = this.getAddablePlayers(manager).toList();
         if (!onlinePlayers.isEmpty()) {
            this.printFriendMessage("在线玩家，可点击添加:", null);
            onlinePlayers.forEach(name -> this.printFriendText(this.buildAddableLine(name)));
         }
      }
      return SINGLE_SUCCESS;
   }

   private int addFriend(String name) {
      FriendManager manager = Southside.INSTANCE.getFriendManager();
      if (manager.friends.contains(name)) {
         this.printFriendMessage(name + " 已经在好友列表中。", Formatting.RED);
      } else {
         manager.addFriend(name);
         this.printFriendMessage("已添加好友: " + name, Formatting.GRAY);
      }
      return SINGLE_SUCCESS;
   }

   private int removeFriend(String name) {
      FriendManager manager = Southside.INSTANCE.getFriendManager();
      if (!manager.friends.contains(name)) {
         this.printFriendMessage("好友不存在: " + name, Formatting.RED);
      } else {
         manager.removeFriend(name);
         this.printFriendMessage("已删除好友: " + name, Formatting.GRAY);
      }
      return SINGLE_SUCCESS;
   }

   private CompletableFuture<Suggestions> suggestOnlinePlayers(CommandContext<CommandSource> context, SuggestionsBuilder builder) {
      if (client.getNetworkHandler() == null) {
         return Suggestions.empty();
      }
      FriendManager manager = Southside.INSTANCE.getFriendManager();
      return CommandSource.suggestMatching(this.getAddablePlayers(manager), builder);
   }

   private CompletableFuture<Suggestions> suggestFriends(CommandContext<CommandSource> context, SuggestionsBuilder builder) {
      FriendManager manager = Southside.INSTANCE.getFriendManager();
      return CommandSource.suggestMatching(manager.friends.stream().sorted(String.CASE_INSENSITIVE_ORDER), builder);
   }

   private Stream<String> getAddablePlayers(FriendManager manager) {
      return client.getNetworkHandler().getPlayerList().stream()
         .map(PlayerListEntry::getProfile)
         .map(GameProfile::getName)
         .filter(name -> name != null && !name.isBlank())
         .filter(name -> !(client.player != null && name.equalsIgnoreCase(client.player.getName().getString())))
         .filter(name -> !manager.friends.contains(name))
         .sorted(String.CASE_INSENSITIVE_ORDER);
   }

   private MutableText buildFriendLine(String name) {
      return Text.empty()
         .append(Text.literal("- ").formatted(Formatting.GRAY))
         .append(Text.literal(name).formatted(Formatting.GREEN))
         .append(Text.literal(" "))
         .append(this.makeClickButton("删除", Formatting.RED, ".friend del " + name, "点击删除好友 " + name));
   }

   private MutableText buildAddableLine(String name) {
      return Text.empty()
         .append(Text.literal("- ").formatted(Formatting.GRAY))
         .append(Text.literal(name).formatted(Formatting.WHITE))
         .append(Text.literal(" "))
         .append(this.makeClickButton("添加", Formatting.GREEN, ".friend add " + name, "点击添加好友 " + name));
   }

   private MutableText makeClickButton(String label, Formatting color, String command, String tooltip) {
      return Text.literal("[" + label + "]").setStyle(Style.EMPTY.withColor(color)
         .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
         .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal(tooltip))));
   }

   private void printFriendMessage(String message, Formatting color) {
      if (MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText prefix = Text.empty().append(ChatUtils.chatPrefix);
         MutableText text = Text.literal(message);
         if (color != null) {
            text.setStyle(Style.EMPTY.withColor(color));
         }
         chatHud.addMessage(prefix.append(text));
      }
   }

   private void printFriendText(Text text) {
      if (text != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.empty().append(ChatUtils.chatPrefix).append(text));
      }
   }
}
