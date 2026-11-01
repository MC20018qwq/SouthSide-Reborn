package dev.southside.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.command.Command;
import dev.southside.command.argument.ModuleArgumentType;
import dev.southside.module.Module;

public class ToggleCommand extends Command {
   public ToggleCommand() {
      super("toggle", "Toggle a module.", "t");
   }

   @Override
   public void build(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(argument("module", ModuleArgumentType.getInstance()).executes(this::toggleModule));
   }

   public int toggleModule(CommandContext<?> context) throws CommandSyntaxException {
      Module module = context.getArgument("module", Module.class);
      if (module == null) {
         this.sendChatPrefix("Module not found.");
         return 1;
      }
      module.setEnabled(!(Boolean)module.enabledToggle.getValue());
      this.sendChatPrefix(module.getDisplayName() + " is " + (module.isEnabled() ? "enabled" : "disabled"));
      return 1;
   }
}
