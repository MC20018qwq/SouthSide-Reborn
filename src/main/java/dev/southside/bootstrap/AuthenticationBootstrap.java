package dev.southside.bootstrap;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Blocks FML before both its loading window and Minecraft's window exist. */
public final class AuthenticationBootstrap implements GraphicsBootstrapper {
    private static final Logger LOG = LogManager.getLogger(AuthenticationBootstrap.class);

    @Override
    public String name() {
        return "Southside native authentication";
    }

    @Override
    public void bootstrap(String[] arguments) {
        if (FMLLoader.getCurrent().getDist() != Dist.CLIENT) return;
        LOG.info("Waiting for native authentication before creating the game window");
        if (!NativeWebsocketClient.initializeLogin()) {
            throw new IllegalStateException("Native login closed without authentication");
        }
        LOG.info("Native authentication completed; game window creation may proceed");
    }
}
