package dev.southside.bridge;

import com.google.gson.*;
import java.nio.file.*;
import java.security.*;
import static dev.southside.wire.Wire.*;

/** Plain account data in the mod configuration directory. Never stores passwords. */
public final class Pocket {
    private final Path file;
    private final KeyPair pair;
    private String refresh="";
    public Pocket(Path directory)throws Exception {
        file=directory.resolve("auth.dat");
        if(Files.isRegularFile(file)) {
            try {
                if(Files.size(file)>16384)throw new IllegalArgumentException();
                JsonObject data=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                pair=new KeyPair(publicKey(str(data,"public")),privateKey(str(data,"private")));
                refresh=str(data,"refresh","");
                if(refresh.length()>128||!check(pair.getPublic(),"device",sign(pair.getPrivate(),"device")))throw new IllegalArgumentException();
            } catch(Exception e){throw new Link.Failure("DEVICE_STORAGE");}
        } else {pair=keyPair();save();}
    }
    public KeyPair pair(){return pair;}
    public String refresh(){return refresh;}
    public void remember(String value)throws Exception{refresh=value;save();}
    private void save()throws Exception {
        Files.createDirectories(file.getParent());
        String data=JSON.toJson(object("v",1,"public",b64(pair.getPublic().getEncoded()),"private",b64(pair.getPrivate().getEncoded()),"refresh",refresh));
        Path temporary=file.resolveSibling("auth.dat.tmp");
        Files.writeString(temporary,data);
        try{Files.move(temporary,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
        catch(AtomicMoveNotSupportedException e){Files.move(temporary,file,StandardCopyOption.REPLACE_EXISTING);}
    }
}
