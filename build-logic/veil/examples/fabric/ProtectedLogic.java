package com.example.yourmod;

import dev.veil.annotation.Native;
import dev.veil.annotation.Obfuscate;
import dev.veil.annotation.Strength;

@Native
@Obfuscate(Strength.EXTREME)
public final class ProtectedLogic {
    private int A = 7;
    private int B = 13;

    public int getA() { return A; }
    public int getB() { return B; }

    public int calculate(int value) {
        A = value;
        int result = B;
        for (int i = 0; i < 16; i++) result = (result * 31) ^ (value >>> i);
        return result + A;
    }
}
