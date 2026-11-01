package dev.southside.utils;

import java.util.Optional;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;

public class EnchantmentUtil {
   public static boolean getLevel(RegistryKey registryKey, RegistryEntry registryEntry) {
      return registryEntry.matchesKey(registryKey);
   }

   public static Integer getLevel(ItemStack itemStack, RegistryEntry registryEntry) {
      return EnchantmentHelper.getLevel(registryEntry, itemStack);
   }

   public static int getLevel(RegistryKey registryKey, ItemStack itemStack) {
      if (itemStack == null) {
         return 0;
      } else {
         Optional<RegistryEntry<net.minecraft.enchantment.Enchantment>> registryEntry = itemStack.getEnchantments().getEnchantments().stream().filter(var1x -> getLevel(registryKey, var1x)).findFirst();
         return registryEntry.<Integer>map(var1x -> getLevel(itemStack, var1x)).orElse(0);
      }
   }
}
