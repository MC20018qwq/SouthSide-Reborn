package dev.southside.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.command.Command;
import dev.southside.player.FakePlayerEntity;

public class FakeplayerCommand extends Command {
   public FakePlayerEntity fakePlayer;

   @Override
   public void build(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(this::toggleFakePlayer);
   }

   public FakeplayerCommand() {
      super("fakeplayer", "Spawn or remove a stationary fake player.");
   }

   public int toggleFakePlayer(CommandContext commandContext) throws CommandSyntaxException {
      if (this.fakePlayer != null) {
         if (client.world != null) {
            this.fakePlayer.despawn();
         }

         this.fakePlayer = null;
         this.sendChatPrefix(24451319280204L, "Fake player removed.", new Object[0]);
         return 1;
      } else if (client.player != null && client.world != null) {
         this.fakePlayer = new FakePlayerEntity(client.player, 15817041658721L, "fakeplayer", 20.0F, true);
         this.fakePlayer.spawned = true;
         this.fakePlayer.targeted = true;
         this.fakePlayer.spawn();
         this.fakePlayer.setVelocity(0.0, 0.0, 0.0);
         this.sendChatPrefix(24451319280204L, "Spawned fake player 'fakeplayer'.", new Object[0]);
         return 1;
      } else {
         this.sendChatErrorPlaceholder(36677624575760L, "You must be in a world to use this command.", new Object[0]);
         return 1;
      }
   }
}
