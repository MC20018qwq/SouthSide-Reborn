package dev.southside.utils.command;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.southside.utils.MinecraftInstance;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import lombok.SneakyThrows;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

public class PlayerListEntryArgumentType implements ArgumentType<PlayerListEntry> {
   public static final DynamicCommandExceptionType playerNotFound = new DynamicCommandExceptionType(PlayerListEntryArgumentType::getPlayerName);
   public static final Collection<String> collection = List.of("cao_jia_hao");

   public static PlayerListEntry getPlayerName(CommandContext commandContext) {
      return (PlayerListEntry)commandContext.getArgument("player", PlayerListEntry.class);
   }

   public static String getPlayerName(PlayerListEntry playerListEntry) {
      return playerListEntry.getProfile().getName();
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
      return CommandSource.suggestMatching(
         MinecraftInstance.client.getNetworkHandler().getPlayerList().stream().map(PlayerListEntryArgumentType::getPlayerName), suggestionsBuilder
      );
   }

   @SneakyThrows
   public PlayerListEntry parse(StringReader stringReader) throws CommandSyntaxException {
      String string = stringReader.readString();
      PlayerListEntry playerListEntry = null;

      for (PlayerListEntry playerListEntry2 : MinecraftInstance.client.getNetworkHandler().getPlayerList()) {
         if (playerListEntry2.getProfile().getName().equalsIgnoreCase(string)) {
            playerListEntry = playerListEntry2;
            break;
         }
      }

      if (playerListEntry == null) {
         throw playerNotFound.create(string);
      } else {
         return playerListEntry;
      }
   }

   public static Message getPlayerName(Object obj) {
      return Text.literal("Player list entry with name " + obj + " doesn't exist.");
   }

   public static PlayerListEntryArgumentType playerListEntry() {
      return new PlayerListEntryArgumentType();
   }

   @Override
   public Collection<String> getExamples() {
      return collection;
   }
}
