package dev.veil.engine;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.*;

/** Standard ChaCha20 payload encoding. Embedded keys remain recoverable by a determined analyst. */
final class NativeCipher {
    private static final SecureRandom RANDOM=new SecureRandom();
    static byte[] random(int length){byte[] value=new byte[length];RANDOM.nextBytes(value);return value;}
    static byte[] encrypt(byte[] input,byte[] key,byte[] nonce){
        try {
            Cipher cipher=Cipher.getInstance("ChaCha20");
            cipher.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(key,"ChaCha20"),new ChaCha20ParameterSpec(nonce,1));
            return cipher.doFinal(input);
        } catch(GeneralSecurityException e){throw new IllegalStateException("ChaCha20 unavailable",e);}
    }
    static String swift(){return """
        @inline(never) private func chachaBlock(_ key:[UInt8],_ nonce:[UInt8],_ counter:UInt32)->[UInt8] {
            var initial:[UInt32]=[0x61707865,0x3320646e,0x79622d32,0x6b206574]
            for i in 0..<8 { initial.append(u32(key,i*4)) }
            initial.append(counter);for i in 0..<3 { initial.append(u32(nonce,i*4)) }
            var state=initial
            func rotate(_ value:UInt32,_ shift:Int)->UInt32 {(value &<< shift) | (value &>> (32-shift))}
            func quarter(_ a:Int,_ b:Int,_ c:Int,_ d:Int) {
                state[a]=state[a] &+ state[b];state[d]=rotate(state[d]^state[a],16)
                state[c]=state[c] &+ state[d];state[b]=rotate(state[b]^state[c],12)
                state[a]=state[a] &+ state[b];state[d]=rotate(state[d]^state[a],8)
                state[c]=state[c] &+ state[d];state[b]=rotate(state[b]^state[c],7)
            }
            for _ in 0..<10 {
                quarter(0,4,8,12);quarter(1,5,9,13);quarter(2,6,10,14);quarter(3,7,11,15)
                quarter(0,5,10,15);quarter(1,6,11,12);quarter(2,7,8,13);quarter(3,4,9,14)
            }
            var result=[UInt8]();result.reserveCapacity(64)
            for i in 0..<16 {let value=state[i] &+ initial[i];for shift in 0..<4 {result.append(UInt8(truncatingIfNeeded:value &>> (shift*8)))}}
            return result
        }
        private func decipher(_ data:[UInt8],_ start:Int,_ count:Int,_ key:[UInt8],_ nonce:[UInt8])->[UInt8] {
            var result=[UInt8](repeating:0,count:count)
            for block in 0..<((count+63)/64) {
                let stream=chachaBlock(key,nonce,UInt32(block)+1)
                for i in 0..<min(64,count-block*64) {result[block*64+i]=data[start+block*64+i]^stream[i]}
            }
            return result
        }
        """;}
}
