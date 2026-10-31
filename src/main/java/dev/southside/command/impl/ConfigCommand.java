package dev.southside.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.Southside;
import dev.southside.command.Command;
import dev.southside.command.argument.ConfigArgumentType;
import dev.southside.config.ConfigFile;
import dev.southside.config.ConfigReloadScheduler;
import net.minecraft.util.Formatting;

public class ConfigCommand extends Command {
   public ConfigCommand() {
      super("config", "Config command", "cfg");
   }

   public int deleteConfig(CommandContext commandContext) throws CommandSyntaxException {
      Southside.INSTANCE.getConfigManager().refreshConfigList();
      String argument = (String) commandContext.getArgument("name", String.class);

      try {
         Southside.INSTANCE.getConfigManager().deleteConfig(argument);
         this.sendChatGrayPlaceholder("成功删除参数 " + argument + ".", new Object[0]);
      } catch (Exception exception) {
         this.sendChatErrorPlaceholder(36677624575760L, "Error: " + exception, new Object[0]);
      }

      return 1;
   }

   public int saveConfig(CommandContext commandContext) throws CommandSyntaxException {
      String argument = (String) commandContext.getArgument("name", String.class);

      try {
         Southside.INSTANCE.getConfigManager().saveConfig(argument);
         this.sendChatGrayPlaceholder("成功保存参数 " + argument + ".", new Object[0]);
      } catch (Exception exception) {
         this.sendChatErrorPlaceholder(36677624575760L, "Error: " + exception, new Object[0]);
      }

      return 1;
   }

   public int loadConfig(CommandContext commandContext) throws CommandSyntaxException {
      Southside.INSTANCE.getConfigManager().refreshConfigList();
      String argument = (String) commandContext.getArgument("name", String.class);

      try {
         ConfigReloadScheduler.scheduledSave();
         Southside.INSTANCE.getConfigManager().loadConfig(argument);
         this.sendChatGrayPlaceholder("成功加载参数 " + argument + ".", new Object[0]);
      } catch (Exception exception) {
         this.sendChatErrorPlaceholder(36677624575760L, "Error: " + exception, new Object[0]);
      }

      return 1;
   }

   @Override
   public void build(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(literal("list").executes(this::listConfigs));
      literalArgumentBuilder.then(literal("load").then(argument("name", ConfigArgumentType.getInstance()).executes(this::loadConfig)));
      literalArgumentBuilder.then(literal("remove").then(argument("name", ConfigArgumentType.getInstance()).executes(this::deleteConfig)));
      literalArgumentBuilder.then(literal("save").then(argument("name", StringArgumentType.string()).executes(this::saveConfig)));
   }

   public int listConfigs(CommandContext commandContext) throws CommandSyntaxException {
      Southside.INSTANCE.getConfigManager().refreshConfigList();
      this.sendChatPrefix(24451319280204L, "------Configs------", new Object[0]);

      for (ConfigFile configFile : Southside.INSTANCE.getConfigManager().configs) {
         this.sendChatInfo(60676290860426L, Formatting.RED + configFile.name, new Object[0]);
      }

      return 1;
   }
}
