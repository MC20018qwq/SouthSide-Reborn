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
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.CoordinateArgument;
import net.minecraft.server.command.CommandManager;
import net.minecraft.util.math.Vec3d;

public class Vec3ArgumentType implements ArgumentType<Vec3d> {
   public static final Collection<String> examples = Arrays.asList("0 0 0", "~ ~ ~", "~0.5 ~1 ~-5");
   public static final MinecraftClient CLIENT = MinecraftClient.getInstance();

   public static Vec3ArgumentType getVec3Argument() {
      return new Vec3ArgumentType();
   }

   public static Vec3d getVec3FromContext(CommandContext<?> context, String argumentName) {
      return context.getArgument(argumentName, Vec3d.class);
   }

   @Override
   public Vec3d parse(StringReader reader) throws CommandSyntaxException {
      int start = reader.getCursor();
      CoordinateArgument x = CoordinateArgument.parse(reader);
      readSeparator(reader, start);
      CoordinateArgument y = CoordinateArgument.parse(reader);
      readSeparator(reader, start);
      CoordinateArgument z = CoordinateArgument.parse(reader);
      return new Vec3d(
         x.toAbsoluteCoordinate(CLIENT.player.getX()),
         y.toAbsoluteCoordinate(CLIENT.player.getY()),
         z.toAbsoluteCoordinate(CLIENT.player.getZ())
      );
   }

   private static void readSeparator(StringReader reader, int start) throws CommandSyntaxException {
      if (!reader.canRead() || reader.peek() != ' ') {
         reader.setCursor(start);
         throw net.minecraft.command.argument.Vec3ArgumentType.INCOMPLETE_EXCEPTION.createWithContext(reader);
      }
      reader.skip();
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      if (context.getSource() instanceof CommandSource source) {
         var positions = source.getBlockPositionSuggestions();
         return CommandSource.suggestPositions(builder.getRemaining(), positions, builder, CommandManager.getCommandValidator(this::parse));
      }
      return Suggestions.empty();
   }
}
