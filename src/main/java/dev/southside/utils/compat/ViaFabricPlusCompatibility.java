package dev.southside.utils.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.network.ServerInfo;

/** Optional ViaFabricPlus integration for NEL's local relay connection. */
public final class ViaFabricPlusCompatibility {
    private ViaFabricPlusCompatibility() {}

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
