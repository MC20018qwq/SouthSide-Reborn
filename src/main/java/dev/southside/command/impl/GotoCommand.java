package dev.southside.command.impl;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.southside.command.Command;
import dev.southside.utils.path.PathFinder;
import net.minecraft.command.CommandSource;
import net.minecraft.util.math.BlockPos;

public class GotoCommand extends Command {
   public GotoCommand() {
      super("goto", "走路到指定坐标");
   }

   private static int stopPath(CommandContext<CommandSource> context) {
      PathFinder.stop();
      return SINGLE_SUCCESS;
   }

   private static int gotoCoordinates(CommandContext<CommandSource> context) {
      int x = IntegerArgumentType.getInteger(context, "x");
      int y = IntegerArgumentType.getInteger(context, "y");
      int z = IntegerArgumentType.getInteger(context, "z");
      client.execute(() -> PathFinder.navigateTo(new BlockPos(x, y, z)));
      return SINGLE_SUCCESS;
   }

   private int printUsage(CommandContext<CommandSource> context) {
      this.sendChatPrefix("Usage: .goto <x> <y> <z>");
      return SINGLE_SUCCESS;
   }

   @Override
   public void build(LiteralArgumentBuilder<CommandSource> builder) {
      builder.executes(this::printUsage);
      builder.then(
         argument("x", IntegerArgumentType.integer())
            .then(argument("y", IntegerArgumentType.integer()).then(argument("z", IntegerArgumentType.integer()).executes(GotoCommand::gotoCoordinates)))
      );
      builder.then(literal("stop").executes(GotoCommand::stopPath));
   }
}
