package dev.southside.mixin.hud;

import dev.southside.Southside;
import dev.southside.manager.IrcManager;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.Teams;
import dev.southside.module.impl.render.NameProtect;
import dev.southside.player.FriendManager;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import wtf.southside.OnlineUser;

@Mixin({PlayerListHud.class})
public abstract class MixinPlayerListHud {
   @Redirect(
      method = {"Lnet/minecraft/client/gui/hud/PlayerListHud;render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/PlayerListHud;getPlayerName(Lnet/minecraft/client/network/PlayerListEntry;)Lnet/minecraft/text/Text;"
      )
   )
   private Text renderPlayerNameWithTags(PlayerListHud playerListHud, PlayerListEntry entry) {
      Text playerName = playerListHud.getPlayerName(entry);
      Southside southside = Southside.INSTANCE;
      MinecraftClient client = MinecraftClient.getInstance();
      if (southside == null || client == null) {
         return playerName;
      }

      FriendManager friendManager = southside.getFriendManager();
      UUID uuid = entry.getProfile() != null ? entry.getProfile().getId() : null;
      String profileName = entry.getProfile() != null ? entry.getProfile().getName() : null;
      PlayerEntity player = client.world != null && uuid != null ? client.world.getPlayerByUuid(uuid) : null;
      OnlineUser onlineUser = IrcManager.findOnlineUser(entry.getProfile().getId().toString());
      boolean bot = player != null && AntiBot.isBot(player);
      boolean friend = friendManager != null && profileName != null && friendManager.friends.contains(profileName);
      boolean teammate = player != null && Teams.isTeammate(player);
      if (onlineUser == null && !bot && !friend && !teammate) {
         return playerName;
      }

      MutableText taggedName = Text.empty();
      if (onlineUser != null) {
         taggedName.append(Text.literal("[").formatted(Formatting.GRAY))
            .append(Text.literal(onlineUser.getUsername()).formatted(Formatting.AQUA))
            .append(Text.literal("] ").formatted(Formatting.GRAY));
         if (NameProtect.isIrcProtectionActive()) {
            IrcManager.nameOverrides.put(onlineUser, entry.getProfile().getName());
         }
      }
      if (bot) {
         taggedName.append(Text.literal("[Bot] ").formatted(Formatting.RED));
      }
      if (friend) {
         taggedName.append(Text.literal("[Friend] ").formatted(Formatting.GREEN));
      }
      if (teammate) {
         taggedName.append(Text.literal("[Team] ").formatted(Formatting.GREEN));
      }
      return taggedName.append(playerName.copy());
   }
}
