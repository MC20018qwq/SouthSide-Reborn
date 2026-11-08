package dev.southside.server;

import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;
import java.security.*;
import java.util.*;
import java.util.concurrent.Semaphore;
import static dev.southside.server.Problem.require;
import static dev.southside.wire.Wire.*;

public final class Passwords {
    private final Semaphore budget=new Semaphore(2);
    public String hash(String password) {
        require(password!=null && !password.isEmpty() && password.length()<=128,400,"PASSWORD_LENGTH");
        byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);
        return "$argon2id$v=19$m=65536,t=3,p=1$"+b64(salt)+"$"+b64(derive(password,salt));
    }
    public boolean matches(String password,String encoded) {
        if(password==null || password.isEmpty() || password.length()>128)return false;
        try {
            String[] p=encoded.split("\\$");
            if(p.length!=6 || !p[1].equals("argon2id") || !p[2].equals("v=19") || !p[3].equals("m=65536,t=3,p=1"))return false;
            return MessageDigest.isEqual(derive(password,un64(p[4])),un64(p[5]));
        } catch(IllegalArgumentException e){return false;}
    }
    private byte[] derive(String password,byte[] salt) {
        require(budget.tryAcquire(),429,"PASSWORD_BUSY");
        char[] chars=password.toCharArray();
        try {
            Argon2BytesGenerator g=new Argon2BytesGenerator();
            g.init(new Argon2Parameters.Builder(Argon2Parameters.ARGON2_id).withVersion(19).withMemoryAsKB(65536)
                .withIterations(3).withParallelism(1).withSalt(salt).build());
            byte[] out=new byte[32];g.generateBytes(chars,out);return out;
        } finally {Arrays.fill(chars,'\0');budget.release();}
    }
}
