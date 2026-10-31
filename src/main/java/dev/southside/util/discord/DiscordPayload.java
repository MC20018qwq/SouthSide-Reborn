package dev.southside.util.discord;

import com.google.gson.JsonObject;

public record DiscordPayload(DiscordOpcode opcode, JsonObject jsonObject) {
}
