package dev.southside.util;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.SetWorldEvent;
import java.util.ArrayList;
import java.util.List;

public class AttackCounter implements MinecraftInstance {
   public static AttackCounter instance = new AttackCounter();
   public List<Integer> attackTicks = new ArrayList<>();

   public static boolean isExpired(Integer integer) {
      boolean flag;
      if (client.player.age >= integer && client.player.age - integer <= 20) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.attackTicks.clear();
   }

   public void recordAttack() {
      if (client.player == null) {
         this.attackTicks.clear();
      } else {
         this.attackTicks.add(client.player.age);
      }
   }

   public int getAttackCount() {
      if (client.player == null) {
         this.attackTicks.clear();
      }

      this.attackTicks.removeIf(AttackCounter::isExpired);
      return this.attackTicks.size();
   }
}
