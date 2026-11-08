package demo;
import dev.veil.annotation.Native;
@Native
public final class ProtectedLogic {
    private int A=7, B=13;
    public int getA() { return A; }
    public int getB() { return B; }
    public int calculate(int x) { A=x; int r=B; for(int i=0;i<16;i++) r=(r*31)^(x>>>i); return r+A; }
}
