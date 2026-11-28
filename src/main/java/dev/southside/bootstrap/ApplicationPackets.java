package dev.southside.bootstrap;

import java.util.ArrayDeque;
import java.util.function.BiConsumer;

/** Keeps native login independent of Minecraft classes until the game initializes. */
public final class ApplicationPackets {
    private record Packet(int type, String text) { }
    private static final ArrayDeque<Packet> pending = new ArrayDeque<>();
    private static BiConsumer<Integer, String> receiver;
    private static Runnable clear;
    private static Runnable presence;
    private ApplicationPackets() { }

    public static synchronized void attach(BiConsumer<Integer, String> handler, Runnable reset, Runnable sync) {
        receiver = handler;
        clear = reset;
        presence = sync;
        while (!pending.isEmpty()) {
            Packet packet = pending.removeFirst();
            receiver.accept(packet.type(), packet.text());
        }
    }
    public static synchronized void receive(int type, String text) {
        if (receiver != null) receiver.accept(type, text);
        else {
            if (pending.size() == 128) pending.removeFirst();
            pending.addLast(new Packet(type, text));
        }
    }
    public static synchronized void clear() {
        pending.clear();
        if (clear != null) clear.run();
    }
    public static synchronized void syncPresence() {
        if (presence != null) presence.run();
    }
}
