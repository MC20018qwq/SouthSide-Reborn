package dev.southside.utils;

import dev.southside.gui.render.MinecraftRenderer;
import dev.southside.gui.render.MinecraftRendererImpl;
import dev.southside.wrapper.MouseInput;
import dev.southside.wrapper.MouseInputImpl;

public interface ClientPlatform {
   static ClientConnectionInfo getConnectionInfo() {
      return ClientPlatform.PlatformServices.instance.connectionInfo;
   }

   ClientPlatform.ModLoaderType getModLoader();

   static ScreenManager getScreenManager() {
      return ClientPlatform.PlatformServices.instance.screenManager;
   }

   boolean isDevelopmentEnvironment();

   static ClientPlatform getPlatform() {
      return ClientPlatform.PlatformServices.instance.platform;
   }

   int getBuildNumber();

   boolean isOnClientThread();

   static Translator getTranslator() {
      return ClientPlatform.PlatformServices.instance.translator;
   }

   static MouseInput getMouseInput() {
      return ClientPlatform.PlatformServices.instance.mouseInput;
   }

   static MinecraftRenderer getRenderer() {
      return ClientPlatform.PlatformServices.instance.renderer;
   }

   public static enum ModLoaderType {
      FORGE,
      FABRIC;

      public static final ClientPlatform.ModLoaderType[] allModLoaders = allValues();

      public static ClientPlatform.ModLoaderType byName(String str) {
         return Enum.valueOf(ClientPlatform.ModLoaderType.class, str);
      }

      public static ClientPlatform.ModLoaderType[] allValues() {
         return new ClientPlatform.ModLoaderType[]{FORGE, FABRIC};
      }
   }

   public static class PlatformServices {
      public static ClientPlatform.PlatformServices instance = new ClientPlatform.PlatformServices();
      public ClientPlatform platform = new FabricPlatform();
      public MouseInput mouseInput = new MouseInputImpl();
      public ClientConnectionInfo connectionInfo = new ClientConnectionInfoImpl();
      public MinecraftRenderer renderer = new MinecraftRendererImpl();
      public ScreenManager screenManager = new ScreenManagerImpl();
      public Translator translator = new TranslatorImpl();

      private PlatformServices() {
      }
   }
}
