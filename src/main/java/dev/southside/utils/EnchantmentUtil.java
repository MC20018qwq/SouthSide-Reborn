package dev.southside.utils;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;

public class EnchantmentUtil {
    public static int getLevel(RegistryKey<Enchantment> enchantment, ItemStack stack) {
        if (stack == null) {
            return 0;
        }
        return stack.getEnchantments().getEnchantments().stream()
                .filter(entry -> entry.matchesKey(enchantment))
                .mapToInt(entry -> EnchantmentHelper.getLevel(entry, stack))
                .findFirst()
                .orElse(0);
    }
}
