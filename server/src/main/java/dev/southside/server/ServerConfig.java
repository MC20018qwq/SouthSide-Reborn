package dev.southside.server;

import java.util.Map;

record ServerConfig(String databaseUrl, String databaseUser, String databasePassword, String host,
                    int port, int poolSize, int workers, int maxConnections, int sessionMinutes, boolean cloudflareTunnel, boolean reverseProxy, boolean allowLegacyLogin, String accessKeyFile) {
    static ServerConfig environment() {
        Map<String, String> env = System.getenv();
        String url = required(env, "SOUTHSIDE_DB_URL");
        if (!url.startsWith("jdbc:postgresql:")) throw new IllegalArgumentException("SOUTHSIDE_DB_URL must use jdbc:postgresql:");
        return new ServerConfig(url, required(env, "SOUTHSIDE_DB_USER"), required(env, "SOUTHSIDE_DB_PASSWORD"),
            env.getOrDefault("SOUTHSIDE_BIND", "127.0.0.1"), integer(env, "SOUTHSIDE_PORT", 13789, 1, 65535),
            integer(env, "SOUTHSIDE_DB_POOL", 8, 1, 64), integer(env, "SOUTHSIDE_WORKERS", Math.min(8, Math.max(2, Runtime.getRuntime().availableProcessors())), 1, 64),
            integer(env, "SOUTHSIDE_MAX_CONNECTIONS", 512, 1, 10000), integer(env, "SOUTHSIDE_SESSION_MINUTES", 60, 1, 1440),
            flag(env, "SOUTHSIDE_CLOUDFLARE_TUNNEL", false), flag(env, "SOUTHSIDE_REVERSE_PROXY", false),
            flag(env, "SOUTHSIDE_ALLOW_LEGACY_LOGIN", true),
            env.getOrDefault("SOUTHSIDE_ACCESS_KEY_FILE", "/etc/southside/access-lease.pk8"));
    }
    private static boolean flag(Map<String, String> env, String name, boolean fallback) {
        String value = env.getOrDefault(name, Boolean.toString(fallback));
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        throw new IllegalArgumentException(name + " must be true or false");
    }
    private static String required(Map<String, String> env, String name) {
        String value = env.get(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Missing environment variable: " + name);
        return value;
    }
    private static int integer(Map<String, String> env, String name, int fallback, int min, int max) {
        try {
            int value = Integer.parseInt(env.getOrDefault(name, Integer.toString(fallback)));
            if (value < min || value > max) throw new NumberFormatException();
            return value;
        } catch (NumberFormatException failure) { throw new IllegalArgumentException(name + " must be between " + min + " and " + max); }
    }
    @Override public String toString() { return "ServerConfig[credentials redacted]"; }
}
