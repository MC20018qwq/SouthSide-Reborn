package dev.southside.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup.StackVisibility;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class SpecialCreativeItems {
   private SpecialCreativeItems() {
   }

   public static void register() {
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
         })
         .build());
   }
}
