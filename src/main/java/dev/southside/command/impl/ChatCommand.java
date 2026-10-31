package dev.southside.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.ai.DeepSeekChatClient;
import dev.southside.command.Command;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ChatCommand extends Command {
   public final AtomicLong atomicLong = new AtomicLong(0L);

   public ChatCommand() {
      super("chat", "Ask questions to sexy GPT");
   }

   public void printAssistantReply(String str) {
      String str2 = "[Anthropic GPT]";
      this.sendChat(str2, Formatting.GRAY);
      this.sendChat(str + Formatting.UNDERLINE, Formatting.WHITE);
   }

   public int askQuestion(CommandContext commandContext) throws CommandSyntaxException {
      long l = this.atomicLong.get() + 6000L - System.currentTimeMillis();
      if (l > 0L) {
         this.sendChat("Please wait " + l / 1000L + " more seconds before asking another question.", Formatting.RED);
         return 1;
      } else {
         this.atomicLong.set(System.currentTimeMillis());
         String argument = (String)commandContext.getArgument("question", String.class);
         this.sendChat("Asking ChatGPT: " + argument, Formatting.WHITE);
         new Thread(() -> this.requestAnswer(argument)).start();
         return 1;
      }
   }

   public void sendChat(String str, Formatting formatting) {
      client.player.sendMessage(Text.literal(str).formatted(formatting), false);
   }

   public void requestAnswer(String str) {
      String str2 = DeepSeekChatClient.sendChat(str);
      client.execute(() -> this.printAssistantReply(str2));
   }

   @Override
   public void build(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(this::printUsage);
      literalArgumentBuilder.then(argument("question", StringArgumentType.greedyString()).executes(this::askQuestion));
   }

   public int printUsage(CommandContext commandContext) throws CommandSyntaxException {
      this.sendChat("Usage: .chat <question> - Ask GPT a question", Formatting.RED);
      return 1;
   }
}
