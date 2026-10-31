package dev.southside.module.impl.misc;

import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.ModeSetting;

public class ClientSpoof extends Module {
   public ModeSetting spoofMode = new ModeSetting("Spoof Mode", "Forge", "Vanilla", "Forge");

   public String getClientBrand() {
      String currentValue = this.spoofMode.getCurrentValue();

      return switch (currentValue) {
         case "Vanilla" -> "vanilla";
         case "Forge" -> "forge";
         default -> "fabric";
      };
   }

   public ClientSpoof() {
      super(Category.Misc, "ClientSpoof", "Spoof your client");
   }
}
