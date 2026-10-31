package dev.southside.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import lombok.SneakyThrows;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.CoordinateArgument;
import net.minecraft.server.command.CommandManager;
import net.minecraft.util.math.Vec3d;

public class Vec3ArgumentType implements ArgumentType<Vec3d> {
   public static final Collection<String> examples = Arrays.asList("0 0 0", "~ ~ ~", "~0.5 ~1 ~-5");
   public static final MinecraftClient CLIENT = MinecraftClient.getInstance();

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
      if (commandContext.getSource() instanceof CommandSource) {
         String remaining = suggestionsBuilder.getRemaining();
         Collection blockPositionSuggestions = ((CommandSource)commandContext.getSource()).getBlockPositionSuggestions();
         return CommandSource.suggestPositions(remaining, blockPositionSuggestions, suggestionsBuilder, CommandManager.getCommandValidator(this::parse));
      } else {
         return Suggestions.empty();
      }
   }

   @SneakyThrows
   public Vec3d parse(StringReader stringReader) throws CommandSyntaxException {
      int cursor = stringReader.getCursor();
      CoordinateArgument coordinateArgument = CoordinateArgument.parse(stringReader);
      if (stringReader.canRead() && stringReader.peek() == ' ') {
         stringReader.skip();
         CoordinateArgument coordinateArgument2 = CoordinateArgument.parse(stringReader);
         if (stringReader.canRead() && stringReader.peek() == ' ') {
            stringReader.skip();
            CoordinateArgument coordinateArgument3 = CoordinateArgument.parse(stringReader);
            double d = coordinateArgument.toAbsoluteCoordinate(CLIENT.player.getX());
            double d2 = coordinateArgument2.toAbsoluteCoordinate(CLIENT.player.getY());
            double d3 = coordinateArgument3.toAbsoluteCoordinate(CLIENT.player.getZ());
            return new Vec3d(d, d2, d3);
         } else {
            stringReader.setCursor(cursor);
            throw net.minecraft.command.argument.Vec3ArgumentType.INCOMPLETE_EXCEPTION.createWithContext(stringReader);
         }
      } else {
         stringReader.setCursor(cursor);
         throw net.minecraft.command.argument.Vec3ArgumentType.INCOMPLETE_EXCEPTION.createWithContext(stringReader);
      }
   }

   public static Vec3ArgumentType getVec3Argument() {
      return new Vec3ArgumentType();
   }

   public static Vec3d getVec3FromContext(CommandContext<?> commandContext, String str) {
      return commandContext.getArgument(str, Vec3d.class);
   }
}
