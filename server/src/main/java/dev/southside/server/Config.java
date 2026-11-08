package dev.southside.server;

import java.security.*;

public record Config(String database,String dbUser,String dbPassword,String host,int port,
                     KeyPair signing,String adminHash,boolean strictRelease,boolean rejectRisk,
                     boolean trustedProxy) {}
