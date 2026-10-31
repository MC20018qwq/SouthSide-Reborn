package dev.southside.command.argument;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.southside.util.NameMapper;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import lombok.SneakyThrows;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

public class EnumArgumentType<T extends Enum<?>> implements ArgumentType<T> {
   public static final DynamicCommandExceptionType exceptionType = new DynamicCommandExceptionType(EnumArgumentType::create);
   public T[] enumConstants;

   public static Enum getEnumArgument(CommandContext commandContext, String str, Enum enumValue) {
      return (Enum) commandContext.getArgument(str, enumValue.getClass());
   }

   @SneakyThrows
   public T parse(StringReader stringReader) throws CommandSyntaxException {
      String string = stringReader.readString();

      for (T t : this.enumConstants) {
         if (t.toString().equals(string)) {
            return t;
         }
      }

      throw exceptionType.create(string);
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
      return CommandSource.suggestMatching(Arrays.<Enum>stream(this.enumConstants).map(Enum::toString), suggestionsBuilder);
   }

   public EnumArgumentType(T t) {
      try {
         Class classValue = t.getClass();
         Class[] clazzs = new Class[0];
         this.enumConstants = (T[])((Enum[])classValue.getMethod(NameMapper.mapMethodName("values", classValue, clazzs), clazzs).invoke(null));
      } catch (InvocationTargetException | NoSuchMethodException | IllegalAccessException illegalAccessException) {
         illegalAccessException.printStackTrace();
      }
   }

   public static EnumArgumentType create(Enum enumValue) {
      return new EnumArgumentType(enumValue);
   }

   public static Message create(Object obj) {
      return Text.literal(obj + " is not a valid argument.");
   }
}
