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
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import lombok.SneakyThrows;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

public class ModuleArgumentType implements ArgumentType<Module> {
   public static final ModuleArgumentType INSTANCE = new ModuleArgumentType();
   public static final DynamicCommandExceptionType dynamicCommandExceptionType = new DynamicCommandExceptionType(ModuleArgumentType::getModule);
   public static final Collection<String> collection = Southside.INSTANCE
      .getModuleManager()
      .getConfigModules()
      .stream()
      .limit(3L)
      .map(Module::getNameId)
      .collect(Collectors.toList());

   private ModuleArgumentType() {
   }

   public static Module getModule(CommandContext<?> commandContext) {
      return commandContext.getArgument("module", Module.class);
   }

   @Override
   public Collection<String> getExamples() {
      return collection;
   }

   @SneakyThrows
   public Module parse(StringReader stringReader) throws CommandSyntaxException {
      String string = stringReader.readString();
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      String str = string.replaceAll("-", " ");
      ModuleManager moduleManager2 = moduleManager;
      String str2 = str;
      Module module = moduleManager2.modules.stream().filter(var1x -> ModuleManager.matchesName(str2, var1x)).findFirst().orElse(null);
      if (module == null) {
         throw dynamicCommandExceptionType.create(string);
      } else {
         return module;
      }
   }

   public static Message getModule(Object obj) {
      return Text.literal("Module with name " + obj + " doesn't exist.");
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
      return CommandSource.suggestMatching(Southside.INSTANCE.getModuleManager().getConfigModules().stream().map(Module::getNameId), suggestionsBuilder);
   }

   public static ModuleArgumentType getModule() {
      return INSTANCE;
   }
}
