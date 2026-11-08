package demo;
import dev.veil.annotation.Reflective;
@Reflective
public final class Module {
    public static long combine(int a,long b) { return a*31L+b; }
}
