package dev.southside.utils;

import net.minecraft.client.MinecraftClient;

public interface MinecraftInstance {
   MinecraftClient client = MinecraftClient.getInstance();
}
