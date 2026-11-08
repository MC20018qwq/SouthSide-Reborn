package dev.veil.engine;
import org.junit.jupiter.api.Test;
import java.util.HexFormat;
import static org.junit.jupiter.api.Assertions.*;
class NativeCipherTest {
    @Test void matchesRfc8439BlockVector(){
        var hex=HexFormat.of();byte[] key=new byte[32];for(int i=0;i<32;i++)key[i]=(byte)i;
        assertEquals("10f1e7e4d13b5915500fdd1fa32071c4c7d1f4c733c068030422aa9ac3d46c4ed2826446079faa0914c2d705d98b02a2b5129cd1de164eb9cbd083e8a2503c4e",
            hex.formatHex(NativeCipher.encrypt(new byte[64],key,hex.parseHex("000000090000004a00000000"))));
    }
}
