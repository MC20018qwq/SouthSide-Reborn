package dev.southside.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.Southside;
import dev.southside.command.Command;
import dev.southside.command.arg.StickerArgumentType;
import dev.southside.render.StickerManager;
import java.util.List;
import net.minecraft.text.Text;

public class StickersCommand extends Command {
   public int disableSticker(CommandContext commandContext) throws CommandSyntaxException {
      Southside.INSTANCE.getStickerManager().clearSelection();
      this.sendMessage("§7Sticker disabled");
      return 1;
   }

   public int listStickers(CommandContext commandContext) throws CommandSyntaxException {
      StickerManager stickerManager = Southside.INSTANCE.getStickerManager();
      List<String> strings = stickerManager.getStickerNames();
      if (strings.isEmpty()) {
         this.sendMessage("§cNo stickers found. Place .png/.gif files in Southside-nextgen/stickers/");
      } else {
         this.sendMessage("§eAvailable stickers (" + strings.size() + "):");
         String str = stickerManager.getSelectedStickerName();

         for (String str2 : strings) {
            if (str2.equals(str)) {
               this.sendMessage("§a  ▶ " + str2 + " §7(active)");
            } else {
               this.sendMessage("§7  • " + str2);
            }
         }
      }

      return 1;
   }

   public int reloadStickers(CommandContext commandContext) throws CommandSyntaxException {
      Southside.INSTANCE.getStickerManager().reload();
      List list = Southside.INSTANCE.getStickerManager().getStickerNames();
      this.sendMessage("§aReloaded! Found " + list.size() + " sticker(s)");
      return 1;
   }

   public int useSticker(CommandContext commandContext) throws CommandSyntaxException {
      String str = ((String)commandContext.getArgument("name", String.class)).trim();
      StickerManager stickerManager = Southside.INSTANCE.getStickerManager();
      List list2 = stickerManager.getStickerNames();
      if (list2.contains(str)) {
         stickerManager.selectSticker(str);
         this.sendMessage("§aSticker set to: §f" + str);
      } else {
         this.sendMessage("§cSticker not found: §f" + str);
         this.sendMessage("§7Use .stickers list to see available stickers");
      }

      return 1;
   }

   public void sendMessage(String str) {
      if (client.player != null) {
         client.player.sendMessage(Text.literal(str), false);
      }
   }

   public StickersCommand() {
      super("stickers", "Manage HUD stickers", "sticker");
   }

   public int printUsage(CommandContext commandContext) throws CommandSyntaxException {
      this.sendMessage("§eUsage:");
      this.sendMessage("§7  .stickers list §8- List available stickers");
      this.sendMessage("§7  .stickers use <name> §8- Show a sticker");
      this.sendMessage("§7  .stickers off §8- Hide current sticker");
      this.sendMessage("§7  .stickers reload §8- Reload stickers folder");
      return 1;
   }

   @Override
   public void build(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(this::printUsage);
      literalArgumentBuilder.then(literal("list").executes(this::listStickers));
      literalArgumentBuilder.then(literal("use").then(argument("name", StickerArgumentType.getInstance()).executes(this::useSticker)));
      literalArgumentBuilder.then(literal("off").executes(this::disableSticker));
      literalArgumentBuilder.then(literal("reload").executes(this::reloadStickers));
   }
}
