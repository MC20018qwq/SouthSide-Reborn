package dev.southside.command.impl;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.southside.Southside;
import dev.southside.command.Command;
import dev.southside.player.FriendManager;
import dev.southside.util.ChatUtil;
import java.util.Collections;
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
import net.minecraft.text.ClickEvent.Action;
import net.minecraft.util.Formatting;

public class FriendCommand extends Command {
   public MutableText buildFriendLine(String str) {
      return Text.empty()
         .append(Text.literal("- ").formatted(Formatting.GRAY))
         .append(Text.literal(str).formatted(Formatting.GREEN))
         .append(Text.literal(" "))
         .append(this.makeClickButton("删除", Formatting.RED, ".friend del " + str, "点击删除好友 " + str));
   }

   public int listFriends() {
      FriendManager friendManager = Southside.INSTANCE.getFriendManager();
      if (Collections.unmodifiableList(friendManager.friends).isEmpty()) {
         Object[] objs = new Object[]{68720743407206L, "好友列表为空。", new Object[0]};
         String str = "好友列表为空。";
         Object[] objs2 = (Object[])objs[2];
         Object[] objs3 = new Object[]{12982386259513L, str, objs2};
         String str2 = "好友列表为空。";
         Object[] objs4 = (Object[])objs3[2];
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            Object[] objs5 = new Object[]{str2, 6303195427365L, objs4};
            MutableText mutableText2 = mutableText;
            ChatHud chatHud2 = chatHud;
            String str3 = "好友列表为空。";
            Object[] objs6 = (Object[])objs5[2];
            String str4 = str3;

            for (Object obj : objs6) {
               String str5;
               String str6;
               String str7;
               if (obj != null) {
                  String str8 = "\\{}";
                  str7 = obj.toString();
                  str6 = str8;
                  str5 = str4;
               } else {
                  str7 = "null";
                  str6 = "\\{}";
                  str5 = str4;
               }

               str4 = str5.replaceFirst(str6, str7);
            }

            chatHud2.addMessage(mutableText2.append(Text.literal(str4)));
         }
      } else {
         String str9 = "好友列表 (" + Collections.unmodifiableList(friendManager.friends).size() + "):";
         long l = 68720743407206L;
         Object[] objs7 = new Object[0];
         String str10 = str9;
         String str11 = str10;
         Object[] objs8 = objs7;
         String str12 = str11;
         Object[] objs9 = objs8;
         if (str12 != null && MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud4 = chatHud3;
            String str13 = str12;
            Object[] objs10 = objs9;
            String str14 = str13;

            for (Object obj2 : objs10) {
               String str15;
               String str16;
               String str17;
               if (obj2 != null) {
                  String str18 = "\\{}";
                  str17 = obj2.toString();
                  str16 = str18;
                  str15 = str14;
               } else {
                  str17 = "null";
                  str16 = "\\{}";
                  str15 = str14;
               }

               str14 = str15.replaceFirst(str16, str17);
            }

            chatHud4.addMessage(mutableText3.append(Text.literal(str14)));
         }

         Collections.unmodifiableList(friendManager.friends).stream().sorted(String.CASE_INSENSITIVE_ORDER).forEach(this::printFriendEntry);
      }

      if (client.getNetworkHandler() != null) {
         List<String> strings = client.getNetworkHandler()
            .getPlayerList()
            .stream()
            .map(PlayerListEntry::getProfile)
            .map(FriendCommand::getProfileName2)
            .filter(FriendCommand::isNotBlank)
            .filter(FriendCommand::isNotSelf)
            .filter(var1 -> isNotFriend2(friendManager, var1))
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .toList();
         if (!strings.isEmpty()) {
            Object[] objs11 = new Object[]{68720743407206L, "在线玩家，可点击添加:", new Object[0]};
            String str19 = "在线玩家，可点击添加:";
            Object[] objs12 = (Object[])objs11[2];
            Object[] objs13 = new Object[]{12982386259513L, str19, objs12};
            String str20 = "在线玩家，可点击添加:";
            Object[] objs14 = (Object[])objs13[2];
            if (MinecraftClient.getInstance().inGameHud != null) {
               ChatHud chatHud5 = MinecraftClient.getInstance().inGameHud.getChatHud();
               MutableText mutableText4 = Text.empty().append(ChatUtil.chatPrefix);
               Object[] objs15 = new Object[]{str20, 6303195427365L, objs14};
               MutableText mutableText5 = mutableText4;
               ChatHud chatHud6 = chatHud5;
               String str21 = "在线玩家，可点击添加:";
               Object[] objs16 = (Object[])objs15[2];
               String str22 = str21;

               for (Object obj3 : objs16) {
                  String str23;
                  String str24;
                  String str25;
                  if (obj3 != null) {
                     String str26 = "\\{}";
                     str25 = obj3.toString();
                     str24 = str26;
                     str23 = str22;
                  } else {
                     str25 = "null";
                     str24 = "\\{}";
                     str23 = str22;
                  }

                  str22 = str23.replaceFirst(str24, str25);
               }

               chatHud6.addMessage(mutableText5.append(Text.literal(str22)));
            }

            strings.forEach(this::printAddablePlayer);
         }
      }

      return 1;
   }

   public int addFriendByName(CommandContext commandContext) throws CommandSyntaxException {
      return this.removeFriend(StringArgumentType.getString(commandContext, "name"));
   }

   public int removeFriendByName(CommandContext commandContext) throws CommandSyntaxException {
      return this.addFriend(StringArgumentType.getString(commandContext, "name"));
   }

   public int addFriend(String str) {
      FriendManager friendManager = Southside.INSTANCE.getFriendManager();
      String str2 = str;
      if (friendManager.friends.contains(str2)) {
         String str3 = str + " 已经在好友列表中。";
         long l = 83476882149184L;
         Object[] objs = new Object[0];
         String str4 = str3;
         String str5 = str4;
         Object[] objs2 = objs;
         if (str5 != null && MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud2 = chatHud;
            String str6 = str5;
            Object[] objs3 = objs2;
            String str7 = str6;

            for (Object obj : objs3) {
               String str8;
               String str9;
               String str10;
               if (obj != null) {
                  String str11 = "\\{}";
                  str10 = obj.toString();
                  str9 = str11;
                  str8 = str7;
               } else {
                  str10 = "null";
                  str9 = "\\{}";
                  str8 = str7;
               }

               str7 = str8.replaceFirst(str9, str10);
            }

            chatHud2.addMessage(mutableText.append(Text.literal(str7).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }

         return 1;
      } else {
         friendManager.addFriend(str);
         String str12 = "已添加好友: " + str;
         Object[] objs4 = new Object[0];
         long l2 = 76290634169619L;
         Object[] objs5 = objs4;
         String str13 = str12;
         String str14 = str13;
         Object[] objs6 = objs5;
         if (str14 != null && MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText2 = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud4 = chatHud3;
            String str15 = str14;
            Object[] objs7 = objs6;
            String str16 = str15;

            for (Object obj2 : objs7) {
               String str17;
               String str18;
               String str19;
               if (obj2 != null) {
                  String str20 = "\\{}";
                  str19 = obj2.toString();
                  str18 = str20;
                  str17 = str16;
               } else {
                  str19 = "null";
                  str18 = "\\{}";
                  str17 = str16;
               }

               str16 = str17.replaceFirst(str18, str19);
            }

            chatHud4.addMessage(mutableText2.append(Text.literal(str16).setStyle(Style.EMPTY.withColor(Formatting.GRAY))));
         }

         return 1;
      }
   }

   public static boolean isNotFriend(FriendManager friendManager, String str) {
      String str2 = str;
      boolean flag;
      if (!friendManager.friends.contains(str2)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void printAddablePlayer(String str) {
      MutableText mutableText = this.buildAddableLine(str);
      long l = 70829465382762L;
      MutableText mutableText2 = mutableText;
      Text text = mutableText2;
      Text text2 = text;
      if (text2 != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.empty().append(ChatUtil.chatPrefix).append(text2));
      }
   }

   public MutableText makeClickButton(String str, Formatting formatting, String str2, String str3) {
      return Text.literal("[" + str + "]")
         .setStyle(
            Style.EMPTY
               .withColor(formatting)
               .withClickEvent(new ClickEvent(Action.RUN_COMMAND, str2))
               .withHoverEvent(new HoverEvent(net.minecraft.text.HoverEvent.Action.SHOW_TEXT, Text.literal(str3)))
         );
   }

   @Override
   public void build(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(this::showFriendsCommand);
      literalArgumentBuilder.then(literal("list").executes(this::listFriendsCommand));
      literalArgumentBuilder.then(literal("add").then(argument("name", StringArgumentType.word()).suggests(this::suggestOnlinePlayers).executes(this::removeFriendByName)));
      literalArgumentBuilder.then(literal("del").then(argument("name", StringArgumentType.word()).suggests(this::suggestFriends).executes(this::addFriendByName)));
   }

   public static boolean isNotSelf(String str) {
      boolean flag;
      if (client.player != null && str.equalsIgnoreCase(client.player.getName().getString())) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public static boolean isNotBlank(String str) {
      boolean flag;
      if (str != null && !str.isBlank()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static String getProfileName2(GameProfile gameProfile) {
      return gameProfile.getName();
   }

   public int listFriendsCommand(CommandContext commandContext) throws CommandSyntaxException {
      return this.listFriends();
   }

   public FriendCommand() {
      super("friend", "管理好友列表", "f");
   }

   public void printFriendEntry(String str) {
      MutableText mutableText = this.buildFriendLine(str);
      long l = 70829465382762L;
      MutableText mutableText2 = mutableText;
      Text text = mutableText2;
      Text text2 = text;
      if (text2 != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.empty().append(ChatUtil.chatPrefix).append(text2));
      }
   }

   public static String getProfileName(GameProfile gameProfile) {
      return gameProfile.getName();
   }

   public static boolean isNotFriend2(FriendManager friendManager, String str) {
      String str2 = str;
      boolean flag;
      if (!friendManager.friends.contains(str2)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public MutableText buildAddableLine(String str) {
      return Text.empty()
         .append(Text.literal("- ").formatted(Formatting.GRAY))
         .append(Text.literal(str).formatted(Formatting.WHITE))
         .append(Text.literal(" "))
         .append(this.makeClickButton("添加", Formatting.GREEN, ".friend add " + str, "点击添加好友 " + str));
   }

   public int showFriendsCommand(CommandContext commandContext) throws CommandSyntaxException {
      return this.listFriends();
   }

   public CompletableFuture<Suggestions> suggestOnlinePlayers(CommandContext<CommandSource> commandContext, SuggestionsBuilder suggestionsBuilder) {
      if (client.getNetworkHandler() == null) {
         return Suggestions.empty();
      } else {
         FriendManager friendManager = Southside.INSTANCE.getFriendManager();
         Stream stream = client.getNetworkHandler()
            .getPlayerList()
            .stream()
            .map(PlayerListEntry::getProfile)
            .map(FriendCommand::getProfileName)
            .filter(FriendCommand::isNotBlankName)
            .filter(FriendCommand::isNotSelfPlayer)
            .filter(var1x -> isNotFriend(friendManager, var1x))
            .sorted(String.CASE_INSENSITIVE_ORDER);
         return CommandSource.suggestMatching(stream, suggestionsBuilder);
      }
   }

   public CompletableFuture<Suggestions> suggestFriends(CommandContext<CommandSource> commandContext, SuggestionsBuilder suggestionsBuilder) {
      FriendManager friendManager = Southside.INSTANCE.getFriendManager();
      Stream stream = Collections.unmodifiableList(friendManager.friends).stream().sorted(String.CASE_INSENSITIVE_ORDER);
      return CommandSource.suggestMatching(stream, suggestionsBuilder);
   }

   public static boolean isNotSelfPlayer(String str) {
      boolean flag;
      if (client.player != null && str.equalsIgnoreCase(client.player.getName().getString())) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public int removeFriend(String str) {
      FriendManager friendManager = Southside.INSTANCE.getFriendManager();
      String str2 = str;
      if (!friendManager.friends.contains(str2)) {
         String str3 = "好友不存在: " + str;
         long l = 83476882149184L;
         Object[] objs = new Object[0];
         String str4 = str3;
         String str5 = str4;
         Object[] objs2 = objs;
         if (str5 != null && MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud2 = chatHud;
            String str6 = str5;
            Object[] objs3 = objs2;
            String str7 = str6;

            for (Object obj : objs3) {
               String str8;
               String str9;
               String str10;
               if (obj != null) {
                  String str11 = "\\{}";
                  str10 = obj.toString();
                  str9 = str11;
                  str8 = str7;
               } else {
                  str10 = "null";
                  str9 = "\\{}";
                  str8 = str7;
               }

               str7 = str8.replaceFirst(str9, str10);
            }

            chatHud2.addMessage(mutableText.append(Text.literal(str7).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }

         return 1;
      } else {
         friendManager.toggleFriend(str);
         String str12 = "已删除好友: " + str;
         Object[] objs4 = new Object[0];
         long l2 = 76290634169619L;
         Object[] objs5 = objs4;
         String str13 = str12;
         String str14 = str13;
         Object[] objs6 = objs5;
         if (str14 != null && MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText2 = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud4 = chatHud3;
            String str15 = str14;
            Object[] objs7 = objs6;
            String str16 = str15;

            for (Object obj2 : objs7) {
               String str17;
               String str18;
               String str19;
               if (obj2 != null) {
                  String str20 = "\\{}";
                  str19 = obj2.toString();
                  str18 = str20;
                  str17 = str16;
               } else {
                  str19 = "null";
                  str18 = "\\{}";
                  str17 = str16;
               }

               str16 = str17.replaceFirst(str18, str19);
            }

            chatHud4.addMessage(mutableText2.append(Text.literal(str16).setStyle(Style.EMPTY.withColor(Formatting.GRAY))));
         }

         return 1;
      }
   }

   public static boolean isNotBlankName(String str) {
      boolean flag;
      if (str != null && !str.isBlank()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }
}
