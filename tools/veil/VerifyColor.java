import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.awt.Color;

/** Run with Java 25 source launcher; no Minecraft launch or account connection is needed. */
public final class VerifyColor {
    public static void main(String[] args) throws Exception {
        if(args.length!=3) throw new IllegalArgumentException("original.jar protected.jar mapping.json");
        String mapping=Files.readString(Path.of(args[2]));
        Matcher match=Pattern.compile("\"dev/southside/utils/color/ColorUtil\"\\s*:\\s*\"([^\"]+)\"").matcher(mapping);
        if(!match.find()) throw new AssertionError("ColorUtil was not renamed");
        try(var original=new URLClassLoader(new java.net.URL[]{Path.of(args[0]).toUri().toURL()},ClassLoader.getPlatformClassLoader());
            var protectedLoader=new URLClassLoader(new java.net.URL[]{Path.of(args[1]).toUri().toURL()},ClassLoader.getPlatformClassLoader())) {
            Class<?> a=original.loadClass("dev.southside.utils.color.ColorUtil"), b=protectedLoader.loadClass(match.group(1).replace('/','.'));
            Random random=new Random(25319);
            for(int i=0;i<1000;i++) {
                int rgb=random.nextInt(), alpha=random.nextInt(), blue=random.nextInt(), green=random.nextInt();
                equal(a.getMethod("withAlphaInt",int.class,int.class).invoke(null,rgb,alpha),b.getMethod(mapped(mapping,"withAlphaInt"),int.class,int.class).invoke(null,rgb,alpha));
                equal(a.getMethod("toArgb",int.class,int.class,int.class,int.class).invoke(null,blue,green,rgb,alpha),b.getMethod(mapped(mapping,"toArgb"),int.class,int.class,int.class,int.class).invoke(null,blue,green,rgb,alpha));
                float lower=random.nextFloat(),upper=random.nextFloat(),hue=random.nextFloat()*4-2;
                equal(a.getMethod("hueToRgb",float.class,float.class,float.class).invoke(null,lower,upper,hue),b.getMethod(mapped(mapping,"hueToRgb"),float.class,float.class,float.class).invoke(null,lower,upper,hue));
                Color input=new Color(rgb,true); float factor=random.nextFloat();
                equal(a.getMethod("scaleRgb",Color.class,float.class).invoke(null,input,factor),b.getMethod(mapped(mapping,"scaleRgb"),Color.class,float.class).invoke(null,input,factor));
            }
            System.out.println("PASS: 4,000 original/protected color behavior comparisons; "+b.getName());
        }
    }
    private static String mapped(String json,String name){Matcher m=Pattern.compile("\"dev/southside/utils/color/ColorUtil\\."+name+"\\([^\"]*\"\\s*:\\s*\"([^\"]+)\"").matcher(json);return m.find()?m.group(1):name;}
    private static void equal(Object a,Object b) { if(!Objects.equals(a,b)) throw new AssertionError(a+" != "+b); }
}
