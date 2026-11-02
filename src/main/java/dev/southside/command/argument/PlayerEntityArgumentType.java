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
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

public class PlayerEntityArgumentType implements ArgumentType<PlayerEntity> {
   private static final DynamicCommandExceptionType PLAYER_NOT_FOUND = new DynamicCommandExceptionType(
      name -> Text.literal("Player with name " + name + " doesn't exist.")
   );
   private static final Collection<String> EXAMPLES = List.of("cao_jia_hao");

   public static PlayerEntityArgumentType playerEntity() {
      return new PlayerEntityArgumentType();
   }

   public static PlayerEntity getPlayer(CommandContext<?> context) {
      return context.getArgument("player", PlayerEntity.class);
   }

   @Override
   public PlayerEntity parse(StringReader reader) throws CommandSyntaxException {
      String name = reader.readString();
      for (PlayerEntity player : MinecraftInstance.client.world.getPlayers()) {
         if (player.getName().getString().equalsIgnoreCase(name)) {
            return player;
         }
      }
      throw PLAYER_NOT_FOUND.create(name);
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      return CommandSource.suggestMatching(
         MinecraftInstance.client.world.getPlayers().stream().map(player -> player.getName().getString()), builder
      );
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }
}
