package dev.southside.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.java_websocket.WebSocket;
import org.java_websocket.exceptions.WebsocketNotConnectedException;

/** Authenticated chat and online presence. Publishing under one lock preserves snapshot order. */
final class IrcChannel {
    private static final Pattern UUID = Pattern.compile("[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}");
    private static final Pattern PARTY_INVITE = Pattern.compile("\\$ +zd(?: +(.*))?");
    private static final Pattern PARTY_CODE = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    // Southside's wire ID for Minecraft's RUN_COMMAND click action.
    private static final int RUN_COMMAND = 2;
    private final Map<WebSocket, Member> members = new HashMap<>();

    synchronized void join(WebSocket socket, String username, long deadline) {
        if (!socket.isOpen() || System.currentTimeMillis() >= deadline) return;
        members.put(socket, new Member(username, deadline));
        publishRoster();
    }

    synchronized void leave(WebSocket socket) {
        if (members.remove(socket) != null) publishRoster();
    }

    synchronized void expire(long now) {
        if (members.values().removeIf(member -> now >= member.deadline)) publishRoster();
    }

    void handle(WebSocket socket, JsonObject packet) {
        long kind = NativeProtocol.integer(packet, "t");
        if (kind == 6) {
            String uuid = NativeProtocol.text(packet, "ui", 36);
            JsonElement enabled = packet.get("a");
            if ((!uuid.isEmpty() && !UUID.matcher(uuid).matches())
                    || enabled == null || !enabled.isJsonPrimitive() || !enabled.getAsJsonPrimitive().isBoolean())
                throw new ProtocolException("Invalid IRC presence.");
            updatePresence(socket, uuid.toLowerCase(Locale.ROOT), !uuid.isEmpty() && enabled.getAsBoolean());
        } else if (kind == 7) {
            String message = NativeProtocol.text(packet, "m", 1020);
            if (message.isBlank() || message.codePointCount(0, message.length()) > 255 || message.codePoints().anyMatch(Character::isISOControl))
                throw new ProtocolException("IRC messages must contain 1-255 characters without control characters.");
            chat(socket, message);
        } else {
            throw new ProtocolException("Unsupported application request.");
        }
    }

    private synchronized void updatePresence(WebSocket socket, String uuid, boolean pvp) {
        Member member = members.get(socket);
        if (member == null || !member.active(System.currentTimeMillis())) return;
        if (member.uuid.equals(uuid) && member.pvp == pvp) return;
        member.uuid = uuid;
        member.pvp = pvp;
        publishRoster();
    }

    private synchronized void chat(WebSocket socket, String message) {
        Member member = members.get(socket);
        if (member == null || !member.active(System.currentTimeMillis())) return;
        JsonObject component = chatComponent(member.username, message);
        broadcast(NativeProtocol.encode(Map.of("t", 22, "m", component.toString())));
    }

    private static JsonObject chatComponent(String username, String message) {
        var invite = PARTY_INVITE.matcher(message.strip());
        if (!invite.matches()) return literal(username + ": " + message);
        String code = invite.group(1);
        if (code == null || !PARTY_CODE.matcher(code).matches()) {
            throw new ProtocolException("用法：$ zd 组队号。组队号只能使用字母、数字、下划线或连字符，最多 64 位。");
        }

        JsonObject component = literal(username + "邀请您加入队伍" + code + "，");
        JsonObject join = literal("点击加入");
        JsonObject click = new JsonObject();
        click.addProperty("1", RUN_COMMAND);
        click.addProperty("2", "/zd j " + code);
        JsonObject style = join.getAsJsonObject("3");
        style.addProperty("4", 1); // Underlined
        style.add("7", click);
        component.getAsJsonArray("2").add(join);
        return component;
    }

    private static JsonObject literal(String text) {
        JsonObject literal = new JsonObject();
        literal.addProperty("1", text);
        JsonObject component = new JsonObject();
        component.add("1", literal);
        component.add("2", new JsonArray());
        component.add("3", new JsonObject());
        return component;
    }

    private void publishRoster() {
        long now = System.currentTimeMillis();
        Map<String, OnlineUser> users = new TreeMap<>();
        for (var entry : members.entrySet()) {
            Member member = entry.getValue();
            if (!entry.getKey().isOpen() || !member.active(now)) continue;
            OnlineUser user = users.computeIfAbsent(member.username, ignored -> new OnlineUser());
            if (!member.uuid.isEmpty()) {
                user.uuids.add(member.uuid);
                user.pvp &= member.pvp;
            }
        }
        JsonArray snapshot = new JsonArray();
        users.forEach((username, user) -> {
            JsonObject row = new JsonObject();
            row.addProperty("name", username);
            row.addProperty("pvp", !user.uuids.isEmpty() && user.pvp);
            JsonArray uuids = new JsonArray();
            user.uuids.forEach(uuids::add);
            row.add("uuids", uuids);
            snapshot.add(row);
        });
        broadcast(NativeProtocol.encode(Map.of("t", 21, "ul", snapshot.toString())));
    }

    private void broadcast(String ciphertext) {
        long now = System.currentTimeMillis();
        members.forEach((socket, member) -> {
            if (socket.isOpen() && member.active(now)) {
                try { socket.send(ciphertext); }
                catch (WebsocketNotConnectedException ignored) { /* Socket closed during publish. */ }
            }
        });
    }

    private static final class Member {
        final String username;
        final long deadline;
        String uuid = "";
        boolean pvp;
        Member(String username, long deadline) { this.username = username; this.deadline = deadline; }
        boolean active(long now) { return now < deadline; }
    }

    private static final class OnlineUser {
        final SortedSet<String> uuids = new TreeSet<>();
        boolean pvp = true;
    }
}
