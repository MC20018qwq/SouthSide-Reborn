package dev.southside.item;

import dev.southside.Southside;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup.StackVisibility;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;

public final class SpecialCreativeItems {
   private static final String OP_KIT_RESOURCE = "/assets/southside/items/two_b_op_kit.nbt";

   private SpecialCreativeItems() {
   }

   public static void register() {
      NbtCompound opKit = loadOpKit();
      Registry.register(Registries.ITEM_GROUP, Identifier.of("southside", "special_items"), FabricItemGroup.builder()
         .displayName(Text.translatable("itemGroup.southside.special_items"))
         .icon(Items.BARRIER::getDefaultStack)
         .entries((context, entries) -> {
            // Use vanilla stacks and let the server enforce its normal creative and operator rules.
            for (Item item : new Item[] {
               Items.BARRIER, Items.LIGHT, Items.STRUCTURE_VOID, Items.STRUCTURE_BLOCK, Items.JIGSAW,
               Items.COMMAND_BLOCK, Items.CHAIN_COMMAND_BLOCK, Items.REPEATING_COMMAND_BLOCK,
               Items.COMMAND_BLOCK_MINECART, Items.DEBUG_STICK, Items.KNOWLEDGE_BOOK, Items.PETRIFIED_OAK_SLAB,
               Items.SPAWNER, Items.TRIAL_SPAWNER, Items.VAULT, Items.BEDROCK, Items.END_PORTAL_FRAME
            }) {
               entries.add(item, StackVisibility.PARENT_TAB_ONLY);
            }
            if (opKit != null) {
               ItemStack.fromNbt(context.lookup(), opKit)
                  .filter(stack -> !stack.isEmpty())
                  .ifPresent(stack -> entries.add(stack.copyWithCount(1), StackVisibility.PARENT_TAB_ONLY));
            }
         })
         .build());
   }

   private static NbtCompound loadOpKit() {
      try (var resource = SpecialCreativeItems.class.getResourceAsStream(OP_KIT_RESOURCE)) {
         if (resource == null) {
            throw new IOException("Missing resource: " + OP_KIT_RESOURCE);
         }
         return NbtIo.readCompound(new DataInputStream(new BufferedInputStream(resource)),
            NbtSizeTracker.of(1024 * 1024));
      } catch (IOException exception) {
         Southside.LOGGER.warn("Could not load the hidden items kit", exception);
         return null;
      }
   }
}
