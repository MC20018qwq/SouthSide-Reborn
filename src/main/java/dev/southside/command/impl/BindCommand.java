package dev.southside.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.Southside;
import dev.southside.command.Command;
import dev.southside.command.argument.KeyArgumentType;
import dev.southside.command.argument.ModuleArgumentType;
import dev.southside.module.Module;
import java.util.ArrayList;
import net.minecraft.client.util.InputUtil;

public class BindCommand extends Command {
   public static int bindModule(CommandContext commandContext) throws CommandSyntaxException {
      Module argument = (Module)commandContext.getArgument("module", Module.class);
      KeyArgumentType.KeyInput argument2 = (KeyArgumentType.KeyInput)commandContext.getArgument("bind", KeyArgumentType.KeyInput.class);
      argument.bind.getValue().clearKeys();
      argument.bind.getValue().addKeyOnce(argument2.getKeyCode());
      argument.sendChatPrefix(24451319280204L, "Bound module '" + argument.getName() + "' to " + argument2.getKeyName(), new Object[0]);
      return 1;
   }

   @Override
   public void build(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(literal("list").executes(this::listBinds));
      literalArgumentBuilder.then(argument("module", ModuleArgumentType.getModule()).then(argument("bind", KeyArgumentType.parseKey()).executes(BindCommand::bindModule)));
   }

   public int listBinds(CommandContext commandContext) throws CommandSyntaxException {
      boolean flag = false;

      for (Module module : Southside.INSTANCE.getModuleManager().getConfigModules()) {
         ArrayList<Integer> integers = module.getBind().getValue().getKeys();
         if (!integers.isEmpty()) {
            Integer first = integers.getFirst();
            if (first != 0 && first != -1) {
               this.sendChatPrefix(24451319280204L, "- {}: {}", new Object[]{module.getName(), InputUtil.fromKeyCode(first, 0).getLocalizedText().getString()});
               flag = true;
            }
         }
      }

      if (!flag) {
         this.sendChatPrefix(24451319280204L, "No modules are currently bound to any keys.", new Object[0]);
      }

      return 1;
   }

   public BindCommand() {
      super("bind", "Bound a module to a key");
   }
}
