package dev.southside.netease.skin;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** The model comes from the signed payload, never from an unsigned database hint. */
record SignedSkin(String value, String signature, int mode) {
    static SignedSkin read(JsonObject object) {
        String value = object.get("value").getAsString();
        String signature = object.get("signature").getAsString();
        if (value.length() > 16384 || signature.length() > 1024
                || Base64.getDecoder().decode(signature).length != 512) {
            throw new IllegalArgumentException("Invalid skin property size");
        }
        JsonObject payload = JsonParser.parseString(new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8)).getAsJsonObject();
        JsonObject skin = payload.getAsJsonObject("textures").getAsJsonObject("SKIN");
        if (!skin.get("url").getAsString().matches("https?://textures\\.minecraft\\.net/texture/[A-Fa-f0-9]+")) {
            throw new IllegalArgumentException("Invalid signed skin URL");
        }
        JsonObject metadata = skin.getAsJsonObject("metadata");
        int mode = metadata != null && metadata.has("model") && "slim".equals(metadata.get("model").getAsString()) ? 1 : 0;
        return new SignedSkin(value, signature, mode);
    }

    Property property() { return new Property("textures", value, signature); }

    JsonObject json() {
        JsonObject object = new JsonObject();
        object.addProperty("value", value);
        object.addProperty("signature", signature);
        return object;
    }
}
