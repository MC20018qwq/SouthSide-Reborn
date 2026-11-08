package com.example.yourmod.reflect;
import dev.veil.annotation.Reflective;
@Reflective
public final class ReflectiveModule {
    public static long combine(int a, long b) { return a * 31L + b; }
}
