package dev.southside.util;

import net.minecraft.client.MinecraftClient;

public interface MinecraftInstance {
   MinecraftClient client = MinecraftClient.getInstance();
}
