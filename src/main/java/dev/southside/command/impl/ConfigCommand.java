package dev.southside.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.southside.Southside;
import dev.southside.command.Command;
import dev.southside.command.argument.ConfigArgumentType;
import dev.southside.config.ConfigFile;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.SharedSuggestionProvider;
import cc.polyfrost.oneconfig.internal.config.core.ConfigCore;

public class ConfigCommand extends Command {
   public ConfigCommand() {
      super("config", "Config command", "cfg");
   }

   private int deleteConfig(CommandContext<SharedSuggestionProvider> context) {
      Southside.INSTANCE.getConfigManager().refreshConfigList();
      String name = context.getArgument("name", String.class);

      try {
         Southside.INSTANCE.getConfigManager().deleteConfig(name);
         this.sendChatGrayPlaceholder("成功删除参数 " + name + ".");
      } catch (Exception exception) {
         this.sendChatErrorPlaceholder("Error: " + exception);
      }

      return SINGLE_SUCCESS;
   }

   private int saveConfig(CommandContext<SharedSuggestionProvider> context) {
      String name = context.getArgument("name", String.class);

      try {
         Southside.INSTANCE.getConfigManager().saveConfig(name);
         this.sendChatGrayPlaceholder("成功保存参数 " + name + ".");
      } catch (Exception exception) {
         this.sendChatErrorPlaceholder("Error: " + exception);
      }

      return SINGLE_SUCCESS;
   }

   private int loadConfig(CommandContext<SharedSuggestionProvider> context) {
      Southside.INSTANCE.getConfigManager().refreshConfigList();
      String name = context.getArgument("name", String.class);

      try {
         ConfigCore.saveAll();
         Southside.INSTANCE.getConfigManager().loadConfig(name);
         this.sendChatGrayPlaceholder("成功加载参数 " + name + ".");
      } catch (Exception exception) {
         this.sendChatErrorPlaceholder("Error: " + exception);
      }

      return SINGLE_SUCCESS;
   }

   @Override
   public void build(LiteralArgumentBuilder<SharedSuggestionProvider> builder) {
      builder.then(literal("list").executes(this::listConfigs));
      builder.then(literal("load").then(argument("name", ConfigArgumentType.getInstance()).executes(this::loadConfig)));
      builder.then(literal("remove").then(argument("name", ConfigArgumentType.getInstance()).executes(this::deleteConfig)));
      builder.then(literal("save").then(argument("name", StringArgumentType.string()).executes(this::saveConfig)));
   }

   private int listConfigs(CommandContext<SharedSuggestionProvider> context) {
      Southside.INSTANCE.getConfigManager().refreshConfigList();
      this.sendChatPrefix("------Configs------");

      for (ConfigFile configFile : Southside.INSTANCE.getConfigManager().configs) {
         this.sendChatInfo(ChatFormatting.RED + configFile.name);
      }

      return SINGLE_SUCCESS;
   }
}
