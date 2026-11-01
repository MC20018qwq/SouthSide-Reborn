package dev.southside.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.southside.Southside;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

public class ConfigArgumentType implements ArgumentType<String> {
   private static final ConfigArgumentType INSTANCE = new ConfigArgumentType();
   private static final DynamicCommandExceptionType UNKNOWN_CONFIG = new DynamicCommandExceptionType(
      name -> Text.literal("Config with name " + name + " doesn't exist.")
   );
   private static final Collection<String> EXAMPLES = Southside.INSTANCE.getConfigManager().configs.stream()
      .limit(3L)
      .map(config -> config.name)
      .collect(Collectors.toList());

   private ConfigArgumentType() {
   }

   public static ConfigArgumentType getInstance() {
      return INSTANCE;
   }

   public static String getConfigName(CommandContext<?> context) {
      return context.getArgument("config", String.class);
   }

   @Override
   public String parse(StringReader reader) throws CommandSyntaxException {
      String name = reader.readString();
      if (!Southside.INSTANCE.getConfigManager().configFileExists(name)) {
         throw UNKNOWN_CONFIG.create(name);
      }
      return name;
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      return CommandSource.suggestMatching(Southside.INSTANCE.getConfigManager().configs.stream().map(config -> config.name), builder);
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }
}
