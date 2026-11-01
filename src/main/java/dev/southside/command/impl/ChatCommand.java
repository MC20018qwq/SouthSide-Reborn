package dev.southside.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.southside.ai.DeepSeekChatClient;
import dev.southside.command.Command;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ChatCommand extends Command {
   private static final long QUESTION_COOLDOWN_MILLIS = 6000L;
   private final AtomicLong lastQuestionTime = new AtomicLong(0L);

   public ChatCommand() {
      super("chat", "Ask questions to sexy GPT");
   }

   private void printAssistantReply(String reply) {
      this.printMessage("[Anthropic GPT]", Formatting.GRAY);
      this.printMessage(reply + Formatting.UNDERLINE, Formatting.WHITE);
   }

   private int askQuestion(CommandContext<CommandSource> context) {
      long remainingMillis = this.lastQuestionTime.get() + QUESTION_COOLDOWN_MILLIS - System.currentTimeMillis();
      if (remainingMillis > 0L) {
         this.printMessage("Please wait " + remainingMillis / 1000L + " more seconds before asking another question.", Formatting.RED);
         return SINGLE_SUCCESS;
      }

      this.lastQuestionTime.set(System.currentTimeMillis());
      String question = context.getArgument("question", String.class);
      this.printMessage("Asking ChatGPT: " + question, Formatting.WHITE);
      new Thread(() -> this.requestAnswer(question)).start();
      return SINGLE_SUCCESS;
   }

   private void printMessage(String message, Formatting color) {
      client.player.sendMessage(Text.literal(message).formatted(color), false);
   }

   private void requestAnswer(String question) {
      String reply = DeepSeekChatClient.sendChat(question);
      client.execute(() -> this.printAssistantReply(reply));
   }

   @Override
   public void build(LiteralArgumentBuilder<CommandSource> builder) {
      builder.executes(this::printUsage);
      builder.then(argument("question", StringArgumentType.greedyString()).executes(this::askQuestion));
   }

   private int printUsage(CommandContext<CommandSource> context) {
      this.printMessage("Usage: .chat <question> - Ask GPT a question", Formatting.RED);
      return SINGLE_SUCCESS;
   }
}
