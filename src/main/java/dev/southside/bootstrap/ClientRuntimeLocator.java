package dev.southside.bootstrap;

import java.nio.file.Path;
import java.util.List;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.jarcontents.JarContents;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFileCandidateLocator;
import net.neoforged.neoforgespi.locating.IncompatibleFileReporting;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;

/** Discovers the game portion of an early-service JAR without duplicating its JNI/session classes. */
public final class ClientRuntimeLocator implements IModFileCandidateLocator {
    private static final String GRAPHICS_SERVICE =
            "META-INF/services/net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper";
    private static final String LOCATOR_SERVICE =
            "META-INF/services/net.neoforged.neoforgespi.locating.IModFileCandidateLocator";

    @Override
    public void findCandidates(ILaunchContext context, IDiscoveryPipeline pipeline) {
        if (FMLLoader.getCurrent().getDist() != Dist.CLIENT) return;
        NativeWebsocketClient.requireAuthenticated();
        try {
            Path source = Path.of(getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
            boolean hasGameContent;
            try (var contents = JarContents.ofPath(source);
                 var metadata = contents.openFile("META-INF/neoforge.mods.toml")) {
                hasGameContent = metadata != null;
            }
            // Development supplies the game classes through FML's regular mod folders.
            if (hasGameContent) {
                var contents = JarContents.ofFilteredPaths(List.of(new JarContents.FilteredPath(source,
                        path -> !path.startsWith("dev/southside/bootstrap/")
                                && !path.startsWith("native/")
                                && !path.equals(GRAPHICS_SERVICE) && !path.equals(LOCATOR_SERVICE))));
                if (pipeline.addJarContent(contents, ModFileDiscoveryAttributes.DEFAULT,
                        IncompatibleFileReporting.ERROR).isEmpty()) {
                    throw new IllegalStateException("Southside game content could not be discovered");
                }
            }
            var runtime = new CloudBootstrap().prepareRuntime();
            if (runtime != null && pipeline.addPath(runtime, ModFileDiscoveryAttributes.DEFAULT,
                    IncompatibleFileReporting.ERROR).isEmpty()) {
                throw new IllegalStateException("Authenticated Southside runtime could not be discovered by NeoForge");
            }
        } catch (Exception failure) {
            WebsocketClient.getInstance().disconnect();
            throw new IllegalStateException("Southside game discovery failed", failure);
        }
    }
}
