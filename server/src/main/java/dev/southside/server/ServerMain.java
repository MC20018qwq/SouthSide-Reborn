package dev.southside.server;

import java.io.Console;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;

public final class ServerMain {
    private ServerMain() {}
    public static void main(String[] args) {
        if (args.length == 0 || args[0].equals("--help")) { usage(); return; }
        try {
            ServerConfig config = ServerConfig.environment();
            try (AccountStore store = new AccountStore(config)) {
                switch (args[0]) {
                    case "serve" -> {
                        exact(args, 1);
                        try (AuthServer server = new AuthServer(store, config)) {
                            ServerTls.configure(server);
                            CountDownLatch stop = new CountDownLatch(1);
                            Thread shutdown = new Thread(() -> { server.close(); stop.countDown(); }, "auth-shutdown");
                            Runtime.getRuntime().addShutdownHook(shutdown);
                            try { server.start(); server.awaitStartup(); stop.await(); }
                            finally { try { Runtime.getRuntime().removeShutdownHook(shutdown); } catch (IllegalStateException shuttingDown) {} }
                        }
                    }
                    case "migrate" -> { exact(args, 1); System.out.println("PostgreSQL schema is current."); }
                    case "import-skins" -> {
                        exact(args, 1); new SkinStore(store).importBundled();
                        System.out.println("Shared skin seed is current.");
                    }
                    case "create-user" -> {
                        if (args.length < 2 || args.length > 3) throw new IllegalArgumentException("create-user USER [DAYS|forever]");
                        Integer days = args.length == 3 ? days(args[2]) : null;
                        Console console = System.console();
                        char[] password;
                        if (console != null) {
                            password = console.readPassword("Password: ");
                            char[] confirmation = console.readPassword("Repeat password: ");
                            boolean matches = password != null && Arrays.equals(password, confirmation);
                            if (confirmation != null) Arrays.fill(confirmation, (char) 0);
                            if (!matches) { if (password != null) Arrays.fill(password, (char) 0); throw new IllegalArgumentException("Passwords do not match."); }
                        } else {
                            String value = System.getenv("SOUTHSIDE_INITIAL_PASSWORD");
                            if (value == null || value.isEmpty()) throw new IllegalArgumentException("Use an interactive console or set SOUTHSIDE_INITIAL_PASSWORD for this command.");
                            password = value.toCharArray();
                        }
                        try { store.createUser(args[1], password, days); } finally { Arrays.fill(password, (char) 0); }
                        System.out.println("Account created.");
                    }
                    case "issue-card" -> {
                        if (args.length < 2 || args.length > 3) throw new IllegalArgumentException("issue-card DAYS|forever [COUNT]");
                        int count = args.length == 3 ? Integer.parseInt(args[2]) : 1;
                        if (count < 1 || count > 10000) throw new IllegalArgumentException("COUNT must be 1..10000");
                        store.issueCards(days(args[1]), count).forEach(System.out::println);
                    }
                    case "list-users" -> { exact(args, 1); System.out.println("id\tusername\tenabled\texpiry_ms\thardware_bound"); store.users().forEach(System.out::println); }
                    case "enable", "disable", "reset-hwid" -> { exact(args, 2); store.manage(args[1], args[0]); System.out.println("Account updated."); }
                    default -> throw new IllegalArgumentException("Unknown command. Use --help.");
                }
            }
        } catch (Exception failure) {
            System.err.println("Server command failed: " + failure.getMessage());
            System.exit(1);
        }
    }
    private static Integer days(String value) {
        if (value.equals("forever")) return null;
        int days = Integer.parseInt(value);
        if (days < 1 || days > 36500) throw new IllegalArgumentException("DAYS must be 1..36500 or forever");
        return days;
    }
    private static void exact(String[] args, int size) { if (args.length != size) throw new IllegalArgumentException("Unexpected arguments. Use --help."); }
    private static void usage() {
        System.out.println("""
            Southside native authentication server (Java 21+ / PostgreSQL)
            Commands:
              serve
              migrate
              import-skins
              create-user USER [DAYS|forever]
              issue-card DAYS|forever [COUNT]
              list-users
              enable USER | disable USER | reset-hwid USER
            Required environment: SOUTHSIDE_DB_URL, SOUTHSIDE_DB_USER, SOUTHSIDE_DB_PASSWORD
            Optional: SOUTHSIDE_BIND, SOUTHSIDE_PORT, SOUTHSIDE_DB_POOL, SOUTHSIDE_WORKERS,
                      SOUTHSIDE_CLOUDFLARE_TUNNEL, SOUTHSIDE_REVERSE_PROXY, SOUTHSIDE_ALLOW_LEGACY_LOGIN, SOUTHSIDE_ACCESS_KEY_FILE, SOUTHSIDE_CLOUD_DIRECTORY
            """);
    }
}
