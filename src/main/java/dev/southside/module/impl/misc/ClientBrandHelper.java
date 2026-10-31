package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;

public class ClientBrandHelper {
   public static String passthroughBrand(String str) {
      return str;
   }

   public static String applyClientBrand(String str) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<ClientSpoof> clazz = ClientSpoof.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      if (((ClientSpoof)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow()).isEnabled()) {
         moduleManager = Southside.INSTANCE.getModuleManager();
         Class<ClientSpoof> clazz3 = ClientSpoof.class;
         moduleManager2 = moduleManager;
         Class clazz4 = clazz3;
         return ((ClientSpoof)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz4, var1)).findFirst().orElseThrow()).getClientBrand();
      } else {
         return str;
      }
   }
}
