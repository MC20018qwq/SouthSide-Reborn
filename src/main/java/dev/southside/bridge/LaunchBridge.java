package dev.southside.bridge;

import dev.southside.auth.LoginService;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import java.awt.EventQueue;
import java.util.concurrent.CompletableFuture;

/** Opens a JDK AWT/Swing window before Minecraft.main; never loads a Minecraft class. */
public final class LaunchBridge implements PreLaunchEntrypoint {
    private static LoginService service;
    private static LoginWindow window;
    private static volatile Runnable accepted=()->{};
    private static volatile Runnable cancelled=()->{};
    public static LoginService service() {
        if(service==null)throw new IllegalStateException("Pre-launch entrypoint was not executed");
        return service;
    }
    @Override public void onPreLaunch() {
        var loader=FabricLoader.getInstance();
        String version=loader.getModContainer("southside").orElseThrow().getMetadata().getVersion().getFriendlyString();
        service=new LoginService(loader.getGameDir().resolve("Southside-nextgen-reborn/configs"),version);
        CompletableFuture<Boolean> result=new CompletableFuture<>();
        accepted=()->result.complete(true);cancelled=()->result.complete(false);
        EventQueue.invokeLater(()->{
            try {
                window=new LoginWindow(service,LaunchBridge::complete,LaunchBridge::cancel);
                window.restore();window.show();
            }catch(Throwable e){result.completeExceptionally(e);}
        });
        // Only the launch thread waits. AWT and network work stay responsive.
        boolean approved;
        try {approved=result.join();}
        catch(RuntimeException e){service.close();dispose();throw e;}
        accepted=()->{};cancelled=()->{};
        if(!approved) {service.close();dispose();System.exit(0);}
        Runtime.getRuntime().addShutdownHook(new Thread(()->{service.close();dispose();},"southside-account-stop"));
    }
    public static void callbacks(Runnable success,Runnable cancel){accepted=success;cancelled=cancel;}
    public static void show() {
        EventQueue.invokeLater(()->{
            if(service().ready())return;
            if(window==null)window=new LoginWindow(service(),LaunchBridge::complete,LaunchBridge::cancel);
            window.show();
        });
    }
    private static void complete() {
        if(!service().ready())return;
        if(window!=null){window.dispose();window=null;}
        accepted.run();
    }
    private static void cancel() {
        if(window!=null){window.dispose();window=null;}
        cancelled.run();
    }
    public static void dispose(){EventQueue.invokeLater(()->{if(window!=null){window.dispose();window=null;}});}
}
