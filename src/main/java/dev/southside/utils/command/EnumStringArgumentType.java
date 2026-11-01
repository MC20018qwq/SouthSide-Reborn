package dev.southside.utils.command;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import lombok.SneakyThrows;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

public class EnumStringArgumentType implements ArgumentType<String> {
   public static final DynamicCommandExceptionType dynamicCommandExceptionType = new DynamicCommandExceptionType(EnumStringArgumentType::invalidOptionMessage);
   public final Collection<String> allowedValues;

   public static String getEnumString(CommandContext commandContext, String str) {
      return (String)commandContext.getArgument(str, String.class);
   }

   @Override
   public Collection<String> getExamples() {
      return this.allowedValues;
   }

   public static Message invalidOptionMessage(Object obj) {
      return Text.literal(obj + " is not a valid option.");
   }

   public EnumStringArgumentType(Collection<String> strings) {
      this.allowedValues = strings;
   }

   @SneakyThrows
   public String parse(StringReader stringReader) throws CommandSyntaxException {
      String unquotedString = stringReader.readUnquotedString();
      if (!this.allowedValues.contains(unquotedString)) {
         throw dynamicCommandExceptionType.create(unquotedString);
      } else {
         return unquotedString;
      }
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
      return CommandSource.suggestMatching(this.allowedValues, suggestionsBuilder);
   }

   @Override
   public String toString() {
      return "string()";
   }
}
