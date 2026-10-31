package dev.southside.command.argument;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.southside.Southside;
import dev.southside.config.ConfigFile;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import lombok.SneakyThrows;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

public class ConfigArgumentType implements ArgumentType<String> {
   public static final ConfigArgumentType instance = new ConfigArgumentType();
   public static final DynamicCommandExceptionType dynamicCommandExceptionType = new DynamicCommandExceptionType(ConfigArgumentType::createUnknownConfigMessage);
   public static final Collection<String> collection = Southside.INSTANCE
      .getConfigManager()
      .configs
      .stream()
      .limit(3L)
      .map(ConfigArgumentType::parseConfigName)
      .collect(Collectors.toList());

   public static String getConfigName(ConfigFile configFile) {
      return configFile.name;
   }

   @Override
   public Collection<String> getExamples() {
      return collection;
   }

   public static Message createUnknownConfigMessage(Object obj) {
      return Text.literal("Config with name " + obj + " doesn't exist.");
   }

   public static ConfigArgumentType getInstance() {
      return instance;
   }

   private ConfigArgumentType() {
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
      return CommandSource.suggestMatching(Southside.INSTANCE.getConfigManager().configs.stream().map(ConfigArgumentType::getConfigName), suggestionsBuilder);
   }

   public static String getConfigName(CommandContext<?> commandContext) {
      return commandContext.getArgument("config", String.class);
   }

   @SneakyThrows
   public String parse(StringReader stringReader) throws CommandSyntaxException {
      String string = stringReader.readString();
      if (!Southside.INSTANCE.getConfigManager().configFileExists(string)) {
         throw dynamicCommandExceptionType.create(string);
      } else {
         return string;
      }
   }

   public static String parseConfigName(ConfigFile configFile) {
      return configFile.name;
   }
}
