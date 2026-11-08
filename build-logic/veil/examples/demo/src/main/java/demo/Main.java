package demo;
public final class Main {
    public static void main(String[] args) {
        ProtectedLogic logic=new ProtectedLogic();
        long result=0;
        for(int i=0;i<64;i++) result+=Module.combine(logic.calculate(i),i);
        System.out.println("native="+result+", A="+logic.getA()+", B="+logic.getB()+", java="+scramble(19));
    }
    private static int scramble(int x) { int r=x; for(int i=0;i<20;i++) r=(r*31)^i; return r; }
}
