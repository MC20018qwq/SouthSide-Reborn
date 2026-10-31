package dev.southside.module.impl.render;

import dev.southside.Southside;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ButtonSetting;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import lombok.Generated;
import lombok.SneakyThrows;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

public class PlayerAppearance extends Module {
   public BooleanSetting clientCape = new BooleanSetting("Client Cape", true);
   public BooleanSetting playerSkin = new BooleanSetting("Player Skin", true);
   public BooleanSetting dragonWings = new BooleanSetting("Dragon Wings", true);
   public ButtonSetting setCape = new ButtonSetting("Set Cape", "File Selector", (short)0, "cnm", 1, 130991357, '⎃', this.getCapeFileDialogAction());
   public ButtonSetting setSkin = new ButtonSetting("Set Skin", "File Selector", (short)0, "cnm", 1, 130991357, '⎃', this.getSkinFileDialogAction());
   public Identifier identifier;
   public Identifier identifier2;

   @SneakyThrows
   public void openCapeFileDialog() {
      NoRender.getConfigurables();
      Object[] objs = new Object[]{"Select Cape", 33430397111767L};
      String str = "Select Cape";

      String str2;
      try (MemoryStack memoryStack = MemoryStack.stackPush()) {
         PointerBuffer pointerBuffer = memoryStack.mallocPointer(1);
         pointerBuffer.put(memoryStack.UTF8("*.png")).flip();
         str2 = TinyFileDialogs.tinyfd_openFileDialog(str, null, pointerBuffer, "PNG (*.png)", false);
      }

      String str3 = str2;
      if (str3 != null) {
         File file = new File(str3);
         if (file.isFile()) {
            File file2 = Southside.DIRECTORY;
            if (!file2.exists()) {
               file2.mkdirs();
            }

            File file3 = new File(file2, "cape.png");

            try {
               Files.copy(file.toPath(), file3.toPath(), StandardCopyOption.REPLACE_EXISTING);
               if (this.identifier != null) {
                  MinecraftClient.getInstance().getTextureManager().destroyTexture(this.identifier);
               }

               this.identifier = this.registerLocalTexture("cape", "custom_cape", file3.getAbsolutePath());
            } catch (Exception exception) {
            }
         }
      }
   }

   @SneakyThrows
   public static void loadTexture(File file, Identifier identifier) {
      try (FileInputStream fileInputStream = new FileInputStream(file)) {
         NativeImage nativeImage = NativeImage.read(fileInputStream);
         NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(nativeImage);
         MinecraftClient.getInstance().getTextureManager().registerTexture(identifier, nativeImageBackedTexture);
         System.out.println("Successfully loaded custom texture: " + identifier);
      } catch (IOException ioException) {
         System.err.println("Failed to load texture: " + file.getAbsolutePath());
         ioException.printStackTrace();
      }
   }

   public Runnable getCapeFileDialogAction() {
      return this::openCapeFileDialog;
   }

   public Runnable getSkinFileDialogAction() {
      return this::openSkinFileDialog;
   }

   public PlayerAppearance() {
      super(Category.Render, "Player Appearance", "Allows you to change your player's appearance.");
   }

   @SneakyThrows
   public void openSkinFileDialog() {
      NoRender.getConfigurables();
      Object[] objs = new Object[]{"Select Skin", 33430397111767L};
      String str = "Select Skin";

      String str2;
      try (MemoryStack memoryStack = MemoryStack.stackPush()) {
         PointerBuffer pointerBuffer = memoryStack.mallocPointer(1);
         pointerBuffer.put(memoryStack.UTF8("*.png")).flip();
         str2 = TinyFileDialogs.tinyfd_openFileDialog(str, null, pointerBuffer, "PNG (*.png)", false);
      }

      String str3 = str2;
      if (str3 != null) {
         File file = new File(str3);
         if (file.isFile()) {
            File file2 = Southside.DIRECTORY;
            if (!file2.exists()) {
               file2.mkdirs();
            }

            File file3 = new File(file2, "skin.png");

            try {
               Files.copy(file.toPath(), file3.toPath(), StandardCopyOption.REPLACE_EXISTING);
               if (this.identifier2 != null) {
                  MinecraftClient.getInstance().getTextureManager().destroyTexture(this.identifier2);
               }

               this.identifier2 = this.registerLocalTexture("skin", "custom_skin", file3.getAbsolutePath());
            } catch (Exception exception) {
            }
         }
      }
   }

   public Identifier registerLocalTexture(String str, String str2, String str3) {
      try {
         String lowerCase = Southside.NAME.toLowerCase();
         String str4 = "textures/" + str + "/" + str2;
         Identifier identifier = Identifier.of(lowerCase, str4);
         this.loadTextureAsync(identifier, new File(str3));
         return identifier;
      } catch (Exception exception) {
         System.err.println("Failed to load texture from: " + str3);
         exception.printStackTrace();
         return null;
      }
   }

   @Generated
   public Identifier getCapeTexture() {
      return this.identifier;
   }

   @Generated
   public Identifier getSkinTexture() {
      return this.identifier2;
   }

   @Override
   public void onEnable$k() {
      NoRender.getConfigurables();
      if (Southside.DIRECTORY.exists() && Southside.DIRECTORY.isDirectory()) {
         File[] files = Southside.DIRECTORY.listFiles();
         if (files != null) {
            for (File file : files) {
               String str = file.getName().toLowerCase();
               if (str.equals("cape.png")) {
                  this.identifier = this.registerLocalTexture("cape", "custom_cape", file.getAbsolutePath());
               } else if (str.equals("skin.png")) {
                  this.identifier2 = this.registerLocalTexture("skin", "custom_skin", file.getAbsolutePath());
               }
            }
         }
      }

      if (this.identifier2 == null) {
         this.identifier2 = Identifier.of(Southside.NAME.toLowerCase(), "textures/skin/skin.png");
      }

      if (this.identifier == null) {
         this.identifier = Identifier.of(Southside.NAME.toLowerCase(), "textures/cape/peiban.png");
      }

      super.onEnable$k();
   }

   @Override
   public void onDisable() {
      NoRender.getConfigurables();
      if (Southside.DIRECTORY.exists() && Southside.DIRECTORY.isDirectory()) {
         File[] files = Southside.DIRECTORY.listFiles();
         if (files != null) {
            for (File file : files) {
               String str = file.getName().toLowerCase();
               if (str.equals("cape.png")) {
                  MinecraftClient.getInstance().getTextureManager().destroyTexture(this.identifier);
               } else if (str.equals("skin.png")) {
                  MinecraftClient.getInstance().getTextureManager().destroyTexture(this.identifier2);
               }
            }
         }
      }

      this.identifier = null;
      this.identifier2 = null;
      super.onDisable();
   }

   public void loadTextureAsync(Identifier identifier, File file) {
      MinecraftClient.getInstance().execute(() -> loadTexture(file, identifier));
   }
}
