package dev.southside.command.impl;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.Southside;
import dev.southside.command.Command;
import dev.southside.hud.ProgressBarRenderer;
import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.Nullable;

public class TestCommand extends Command {
   public static void runProgressBar(int n, ProgressBarRenderer.NotificationHandle notificationHandle) {
      for (int i = 1; i <= n; i++) {
         if (!notificationHandle.isActive()) {
            return;
         }

         notificationHandle.setProgress(i);

         try {
            Thread.sleep(200L);
         } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            return;
         }
      }

      notificationHandle.complete();
   }

   @Override
   public void build(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(
         ((LiteralArgumentBuilder)literal("progressbar").executes(this::showDemoProgressBar))
            .then(
               ((RequiredArgumentBuilder)argument("steps", IntegerArgumentType.integer(1)).executes(this::startProgressBarWithSteps))
                  .then(argument("title", StringArgumentType.greedyString()).executes(this::startProgressBarWithTitle))
            )
      );
   }

   public TestCommand() {
      super("test", "Collection of small test helpers.");
   }

   public int showDemoProgressBar(CommandContext commandContext) throws CommandSyntaxException {
      return this.startProgressBar(20, "Demo Task");
   }

   public int startProgressBar(int n, @Nullable String str) {
      ProgressBarRenderer progressBarRenderer = Southside.INSTANCE.getProgressBarRenderer();
      if (progressBarRenderer == null) {
         this.sendChatErrorPlaceholder(36677624575760L, "Progress bar overlay is not ready yet.", new Object[0]);
         return 1;
      } else {
         ProgressBarRenderer.NotificationHandle notificationHandle = progressBarRenderer.createTask(n, str);
         this.sendChatPrefix(24451319280204L, "Displaying demo progress bar (" + n + " steps).", new Object[0]);
         CompletableFuture.runAsync(() -> runProgressBar(n, notificationHandle));
         return 1;
      }
   }

   public int startProgressBarWithSteps(CommandContext commandContext) throws CommandSyntaxException {
      return this.startProgressBar(IntegerArgumentType.getInteger(commandContext, "steps"), null);
   }

   public int startProgressBarWithTitle(CommandContext commandContext) throws CommandSyntaxException {
      return this.startProgressBar(IntegerArgumentType.getInteger(commandContext, "steps"), StringArgumentType.getString(commandContext, "title"));
   }
}
