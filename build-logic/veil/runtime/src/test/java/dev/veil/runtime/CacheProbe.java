package dev.veil.runtime;
public final class CacheProbe {
    public static void main(String[] args) throws Exception {
        System.out.print(NativeCache.extract(new byte[]{1,2,3},"veil.dll").toAbsolutePath());
    }
}
