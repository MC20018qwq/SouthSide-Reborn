package dev.southside.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.command.Command;
import dev.southside.command.argument.ModuleArgumentType;
import dev.southside.module.Module;

public class ToggleCommand extends Command {
   public static boolean flag = false;
   public static final String[] STRING_ARRAY = new String[]{
      "module", " is ", "enabled", "module", "toggle", "Toggle a module.", "disabled", "Module '", "' not found."
   };

   public ToggleCommand() {
      super("toggle", "Toggle a module.", "t");
   }

   @Override
   public void build(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(argument("module", ModuleArgumentType.getModule()).executes(this::toggleModule));
   }

   public static void setState(boolean flag2) {
      flag = flag2;
   }

   public int toggleModule(CommandContext commandContext) throws CommandSyntaxException {
      Module argument = (Module)commandContext.getArgument("module", Module.class);
      if (argument == null) {
         this.sendChatPrefix(24451319280204L, "Module '" + argument.getName() + "' not found.", new Object[0]);
         return 1;
      } else {
         Module module2;
         boolean flag;
         if ((Boolean)argument.enabledToggle.getValue()) {
            flag = false;
            module2 = argument;
         } else {
            flag = true;
            module2 = argument;
         }

         module2.setEnabledSilently(flag);
         String displayName = argument.getDisplayName();
         String str;
         String str2;
         if (!argument.isEnabled()) {
            String str3 = displayName;
            String[] strs = STRING_ARRAY;
            str2 = strs[6];
            str = str3;
         } else {
            str2 = "enabled";
            str = displayName;
         }

         this.sendChatPrefix(24451319280204L, str + " is " + str2, new Object[0]);
         return 1;
      }
   }
}
