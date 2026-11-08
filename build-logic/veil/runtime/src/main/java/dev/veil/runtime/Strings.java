package dev.veil.runtime;
public final class Strings {
    private Strings() {}
    public static String decode(String hex, int key) {
        char[] out = new char[hex.length() / 4];
        int state = key;
        for (int i = 0; i < out.length; i++) {
            state = state * 1664525 + 1013904223;
            out[i] = (char) (Integer.parseInt(hex, i * 4, i * 4 + 4, 16) ^ (state >>> 16));
        }
        // Opt-in value-only mode: callers must use equals(), never literal identity.
        return new String(out);
    }
}
