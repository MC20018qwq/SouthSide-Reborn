package dev.southside.command.impl;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.command.Command;
import dev.southside.util.path.PathFinder;
import net.minecraft.util.math.BlockPos;

public class GotoCommand extends Command {
   public GotoCommand() {
      super("goto", "走路到指定坐标");
   }

   public static void startPathTo(int n, int n2, int n3) {
      PathFinder.cia$k(new BlockPos(n, n2, n3));
   }

   public static int stopPath(CommandContext commandContext) throws CommandSyntaxException {
      PathFinder.stop();
      return 1;
   }

   public static int gotoCoordinates(CommandContext commandContext) throws CommandSyntaxException {
      int integer = IntegerArgumentType.getInteger(commandContext, "x");
      int integer2 = IntegerArgumentType.getInteger(commandContext, "y");
      int integer3 = IntegerArgumentType.getInteger(commandContext, "z");
      client.execute(() -> startPathTo(integer, integer2, integer3));
      return 1;
   }

   public void printUsage() {
      String str = "Usage: .goto <x> <y> <z>";
      this.sendChatPrefix(24451319280204L, str, new Object[0]);
   }

   public int onGotoCommand(CommandContext commandContext) throws CommandSyntaxException {
      this.printUsage();
      return 1;
   }

   @Override
   public void build(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(this::onGotoCommand);
      literalArgumentBuilder.then(
         argument("x", IntegerArgumentType.integer())
            .then(argument("y", IntegerArgumentType.integer()).then(argument("z", IntegerArgumentType.integer()).executes(GotoCommand::gotoCoordinates)))
      );
      literalArgumentBuilder.then(literal("stop").executes(GotoCommand::stopPath));
   }
}
