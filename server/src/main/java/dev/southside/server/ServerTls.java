package dev.southside.server;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Arrays;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import org.java_websocket.server.DefaultSSLWebSocketServerFactory;

/** Enables direct TLS termination so the server retains the client's peer address. */
final class ServerTls {
    private ServerTls() {}

    static void configure(AuthServer server) throws IOException, GeneralSecurityException {
        String keyStoreFile = System.getenv("SOUTHSIDE_TLS_KEYSTORE");
        String passwordFile = System.getenv("SOUTHSIDE_TLS_PASSWORD_FILE");
        if (keyStoreFile == null && passwordFile == null) return;
        if (keyStoreFile == null || keyStoreFile.isBlank() || passwordFile == null || passwordFile.isBlank()) {
            throw new IllegalArgumentException("Set both SOUTHSIDE_TLS_KEYSTORE and SOUTHSIDE_TLS_PASSWORD_FILE for WSS");
        }
        char[] password;
        try (var reader = Files.newBufferedReader(Path.of(passwordFile))) {
            String value = reader.readLine();
            if (value == null || value.isEmpty()) throw new IOException("The TLS password file is empty");
            password = value.toCharArray();
        }
        KeyManagerFactory keys = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        try (var input = Files.newInputStream(Path.of(keyStoreFile))) {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(input, password);
            keys.init(keyStore, password);
        } finally {
            Arrays.fill(password, '\0');
        }
        SSLContext tls = SSLContext.getInstance("TLS");
        tls.init(keys.getKeyManagers(), null, null);
        server.setWebSocketFactory(new DefaultSSLWebSocketServerFactory(tls));
    }
}
