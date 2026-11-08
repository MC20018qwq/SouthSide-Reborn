package dev.southside.server;
public final class Problem extends RuntimeException {
    public final int status;
    public final String code;
    public Problem(int status,String code){super(code);this.status=status;this.code=code;}
    public static void require(boolean value,int status,String code){if(!value)throw new Problem(status,code);}
}
