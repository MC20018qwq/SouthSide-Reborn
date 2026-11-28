package dev.southside.auth;

import dev.southside.bootstrap.WebsocketClient;

/** Capability decisions are made against the native verified, expiring server lease. */
public final class ClientAccess {
    public static final int MODULES = 1;
    public static final int NEL = 2;
    public static final int SKINS = 4;
    private ClientAccess() { }

    public static boolean permits(int capability) {
        return WebsocketClient.getInstance().hasAccess(capability);
    }

    public static void require(int capability) {
        if (!permits(capability)) throw new IllegalStateException("Southside 授权不可用或已过期，请完成登录或等待重新连接。");
    }
}
