package dev.southside.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.southside.command.Command;
import dev.southside.command.argument.ModuleArgumentType;
import dev.southside.module.Module;
import net.minecraft.command.CommandSource;

public class ToggleCommand extends Command {
   public ToggleCommand() {
      super("toggle", "Toggle a module.", "t");
   }

   @Override
   public void build(LiteralArgumentBuilder<CommandSource> builder) {
      builder.then(argument("module", ModuleArgumentType.getInstance()).executes(this::toggleModule));
   }

   private int toggleModule(CommandContext<CommandSource> context) {
      Module module = context.getArgument("module", Module.class);
      if (module == null) {
         this.sendChatPrefix("Module not found.");
         return SINGLE_SUCCESS;
      }
      module.setEnabled(!module.enabledToggle.getValue());
      this.sendChatPrefix(module.getDisplayName() + " is " + (module.isEnabled() ? "enabled" : "disabled"));
      return SINGLE_SUCCESS;
   }
}
