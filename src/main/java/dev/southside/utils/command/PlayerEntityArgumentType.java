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
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

public class PlayerEntityArgumentType implements ArgumentType<PlayerEntity> {
   public static final DynamicCommandExceptionType playerNotFound = new DynamicCommandExceptionType(PlayerEntityArgumentType::playerNotFoundMessage);
   public static final Collection<String> collection = List.of("cao_jia_hao");

   @Override
   public Collection<String> getExamples() {
      return collection;
   }

   public static PlayerEntityArgumentType playerEntity() {
      return new PlayerEntityArgumentType();
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
      return CommandSource.suggestMatching(MinecraftInstance.client.world.getPlayers().stream().map(PlayerEntityArgumentType::getPlayerName), suggestionsBuilder);
   }

   public static PlayerEntity getPlayer(CommandContext commandContext) {
      return (PlayerEntity)commandContext.getArgument("player", PlayerEntity.class);
   }

   @SneakyThrows
   public PlayerEntity parse(StringReader stringReader) throws CommandSyntaxException {
      String string = stringReader.readString();
      PlayerEntity playerEntity = null;

      for (PlayerEntity playerEntity2 : MinecraftInstance.client.world.getPlayers()) {
         if (playerEntity2.getName().getString().equalsIgnoreCase(string)) {
            playerEntity = playerEntity2;
            break;
         }
      }

      if (playerEntity == null) {
         throw playerNotFound.create(string);
      } else {
         return playerEntity;
      }
   }

   public static String getPlayerName(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return abstractClientPlayerEntity.getName().getString();
   }

   public static Message playerNotFoundMessage(Object obj) {
      return Text.literal("Player with name " + obj + " doesn't exist.");
   }
}
