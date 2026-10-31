package dev.southside.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.command.Command;
import dev.southside.util.AutoReport;

public class ReportCommand extends Command {
   public ReportCommand() {
      super("report", "Report a player");
   }

   public static int reportPlayer(CommandContext commandContext) throws CommandSyntaxException {
      String string = StringArgumentType.getString(commandContext, "player_name");
      AutoReport.startReport(string);
      return 1;
   }

   @Override
   public void build(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(argument("player_name", StringArgumentType.word()).executes(ReportCommand::reportPlayer));
   }
}
