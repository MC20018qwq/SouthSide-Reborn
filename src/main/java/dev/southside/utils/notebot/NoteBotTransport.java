package dev.southside.utils.notebot;

import dev.southside.Southside;
import dev.southside.utils.types.Rotation;
import io.netty.channel.ChannelFuture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;

/** Transport evidence only. A successful channel write is not a server acceptance. */
public final class NoteBotTransport {
    private static volatile long generation;
    private static volatile boolean tracking;
    private static ClientConnection connection;
    private static Vec3d position;
    private static Rotation rotation;

    private NoteBotTransport() { }

    public static void setTracking(boolean enabled) {
        tracking = false;
        invalidate();
        tracking = enabled;
    }

    public static boolean isTracking() {
        return tracking;
    }

    // Capture mutable movement fields before another module can reuse the packet.
    public static void observe(ClientConnection source, Packet<?> packet, ChannelFuture future) {
        long epoch = generation;
        if (!tracking) return;
        PlayerMoveC2SPacket move = packet instanceof PlayerMoveC2SPacket p ? p : null;
        Vec3d pos = move != null && move.changesPosition()
                ? new Vec3d(move.getX(0), move.getY(0), move.getZ(0)) : null;
        Rotation look = move != null && move.changesLook()
                ? new Rotation(move.getYaw(0), move.getPitch(0)) : null;
        future.addListener(done -> MinecraftClient.getInstance().execute(() -> {
            var client = MinecraftClient.getInstance();
            if (!tracking || epoch != generation || client.getNetworkHandler() == null
                    || client.getNetworkHandler().getConnection() != source) return;
            if (connection != source) {
                connection = source;
                position = null;
                rotation = null;
            }
            if (!done.isSuccess()) {
                invalidate();
            } else {
                if (pos != null) position = pos;
                if (look != null) rotation = look;
            }
            Southside.INSTANCE.getEventBus().post(new Written(packet, done.isSuccess()));
        }));
    }

    // Called on the client thread after vanilla resolves relative teleport flags.
    public static void invalidate() {
        generation++;
        connection = null;
        position = null;
        rotation = null;
    }

    public static Rotation rotation() { return rotation; }
    public static Vec3d position() { return position; }

    public record Written(Packet<?> packet, boolean success) { }
    public record Applied(Packet<?> packet) { }
}
