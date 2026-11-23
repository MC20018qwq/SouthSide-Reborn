package dev.southside.utils.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.network.ServerInfo;

/** Optional ViaFabricPlus integration for NEL's local relay connection. */
public final class ViaFabricPlusCompatibility {
    private ViaFabricPlusCompatibility() {}

    /** Match only the reported truncated list or unknown entity-data type in NEL's protocol path. */
    public static boolean isMalformedEntityData(Throwable error) {
        if (!(error instanceof io.netty.handler.codec.DecoderException)) return false;
        boolean entityPacket = false, malformedList = false;
        Throwable cause = error;
        for (int depth = 0; cause != null && depth < 16; depth++, cause = cause.getCause()) {
            if (cause.getClass().getName().equals("com.viaversion.viaversion.exception.InformativeException")) {
                String message = cause.getMessage();
                entityPacket |= message != null && message.contains("Packet Type: SET_ENTITY_DATA,")
                        && message.contains("Client Protocol: 1.21.4,")
                        && message.contains("Server Protocol: 1.20.5-1.20.6,")
                        && message.contains("Type: Entity data list,");
            }
            if (cause instanceof IndexOutOfBoundsException) {
                boolean readingList = false, readingType = false;
                StackTraceElement[] frames = cause.getStackTrace();
                for (StackTraceElement frame : frames) {
                    if (frame.getClassName().equals("com.viaversion.viaversion.api.type.types.entitydata.EntityDataListType")
                            && frame.getMethodName().equals("read")) readingList = true;
                    if (frame.getClassName().equals("com.viaversion.viaversion.api.type.types.entitydata.EntityDataType")
                            && frame.getMethodName().equals("getType")) readingType = true;
                }
                boolean truncated = cause.getMessage() != null && cause.getMessage().contains("exceeds writerIndex");
                // The second report reads type 37 from a 31-entry registry. Match
                // the lookup that failed, without suppressing unrelated array errors.
                boolean unknownType = cause instanceof ArrayIndexOutOfBoundsException && readingType && frames.length != 0
                        && frames[0].getClassName().equals("com.viaversion.viaversion.api.minecraft.entitydata.types.AbstractEntityDataTypes")
                        && frames[0].getMethodName().equals("byId");
                malformedList |= readingList && (truncated || unknownType);
            }
        }
        return entityPacket && malformedList;
    }

    public static void configureNelConnection(ServerInfo server) {
        if (!FabricLoader.getInstance().isModLoaded("viafabricplus")) return;
        try {
            Class<?> protocolVersion = Class.forName("com.viaversion.viaversion.api.protocol.version.ProtocolVersion");
            // ViaVersion uses v1_20_5 for both 1.20.5 and 1.20.6 (protocol 766).
            Object targetVersion = protocolVersion.getField("v1_20_5").get(null);
            Class<?> serverInfo = Class.forName("com.viaversion.viafabricplus.injection.access.base.IServerInfo");
            if (!serverInfo.isInstance(server)) {
                throw new IllegalStateException("ViaFabricPlus 的服务器连接适配未加载，请检查模组版本");
            }
            // Let ViaFabricPlus apply the version during connect and restore it on disconnect.
            // Only this NEL ServerInfo is changed; the global version preference is preserved.
            serverInfo.getMethod("viaFabricPlus$forceVersion", protocolVersion).invoke(server, targetVersion);
        } catch (ReflectiveOperationException | LinkageError error) {
            throw new IllegalStateException("无法将 NEL 连接切换到 1.20.6，请检查 ViaFabricPlus 版本", error);
        }
    }
}
