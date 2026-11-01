package dev.southside.command.arg;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.southside.Southside;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.CommandSource;

public class StickerArgumentType implements ArgumentType<String> {
   public static final StickerArgumentType instance = new StickerArgumentType();

   public static StickerArgumentType getInstance() {
      return instance;
   }

   @Override
   public Collection<String> getExamples() {
      return List.of("sh1t.gif", "example.png");
   }

   public String parse(StringReader stringReader) throws CommandSyntaxException {
      return stringReader.readUnquotedString();
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
      return CommandSource.suggestMatching(Southside.INSTANCE.getStickerManager().getStickerNames(), suggestionsBuilder);
   }

   private StickerArgumentType() {
   }
}
