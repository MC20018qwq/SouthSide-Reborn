package dev.southside.command.argument;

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
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

public class PlayerListEntryArgumentType implements ArgumentType<PlayerListEntry> {
   private static final DynamicCommandExceptionType PLAYER_NOT_FOUND = new DynamicCommandExceptionType(
      name -> Text.literal("Player list entry with name " + name + " doesn't exist.")
   );
   private static final Collection<String> EXAMPLES = List.of("cao_jia_hao");

   public static PlayerListEntryArgumentType playerListEntry() {
      return new PlayerListEntryArgumentType();
   }

   public static PlayerListEntry getPlayerEntry(CommandContext<?> context) {
      return context.getArgument("player", PlayerListEntry.class);
   }

   @Override
   public PlayerListEntry parse(StringReader reader) throws CommandSyntaxException {
      String name = reader.readString();
      for (PlayerListEntry entry : MinecraftInstance.client.getNetworkHandler().getPlayerList()) {
         if (entry.getProfile().getName().equalsIgnoreCase(name)) {
            return entry;
         }
      }
      throw PLAYER_NOT_FOUND.create(name);
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      return CommandSource.suggestMatching(
         MinecraftInstance.client.getNetworkHandler().getPlayerList().stream().map(entry -> entry.getProfile().getName()), builder
      );
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }
}
