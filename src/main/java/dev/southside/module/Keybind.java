package dev.southside.module;

import dev.southside.util.ClientPlatform;
import dev.southside.util.KeyUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Keybind {
   public final ArrayList<Integer> keys = new ArrayList<>();
   public transient Runnable runnable;
   public transient boolean triggered;
   public static Map cipherCache;

   public void addKey(int n, boolean flag) {
      if (!this.keys.contains(n)) {
         ArrayList arrayList;
         int n2;
         if (!flag) {
            ArrayList keys = this.keys;
            n2 = n;
            arrayList = keys;
         } else {
            n2 = n - 100;
            arrayList = this.keys;
         }

         arrayList.add(n2);
      }
   }

   public int getKeyCount() {
      return this.keys.size();
   }

   public void setAction(Runnable runnable) {
      this.runnable = runnable;
   }

   public boolean isHeld() {
      if (this.keys.isEmpty()) {
         return false;
      } else {
         for (int n : this.keys) {
            if (!KeyUtil.isKeyPressed(n)) {
               this.triggered = false;
               return false;
            }
         }

         return true;
      }
   }

   public Keybind(boolean flag, int... ns) {
      for (int n : ns) {
         ArrayList arrayList;
         int n2;
         if (!flag) {
            ArrayList keys = this.keys;
            n2 = n;
            arrayList = keys;
         } else {
            n2 = n - 100;
            arrayList = this.keys;
         }

         arrayList.add(n2);
      }
   }

   public Keybind(int... ns) {
      this(false, ns);
   }

   public void clearKeys() {
      this.keys.clear();
   }

   public void trigger() {
      if (this.runnable != null && !this.triggered) {
         this.runnable.run();
         this.triggered = true;
      }
   }

   public String getDisplayName() {
      StringBuilder stringBuilder = new StringBuilder();

      for (int n : this.keys) {
         if (!stringBuilder.isEmpty()) {
            stringBuilder.append(" + ");
         }

         stringBuilder.append(ClientPlatform.getTranslator().getKeyNameByCode(n));
      }

      return stringBuilder.toString().trim();
   }

   public Runnable getAction() {
      return this.runnable;
   }

   public void addKeyOnce(int n) {
      this.addKey(n, false);
   }

   public ArrayList<Integer> getKeys() {
      return this.keys;
   }

   static {
      clinit$body();
   }

   public Keybind() {
   }

   private static void clinit$body() {
      cipherCache = new HashMap(13);
   }
}
