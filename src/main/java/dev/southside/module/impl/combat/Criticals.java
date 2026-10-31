package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.AttackEntityEvent;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.setting.ModeSetting;
import dev.southside.util.EnchantmentUtil;
import dev.southside.util.misc.FreecamBridge;
import net.minecraft.client.MinecraftClient;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;

public class Criticals extends Module {
   public static final ModeSetting modeSetting;
   public int previousSlot;
   public int attackCounter;
   public boolean fakeCritReady;
   public boolean flag2;
   public static final String[] STRING_ARRAY = new String[]{"Stuck", "Stuck", "Mode", "Switch", "Switch", "Criticals", "idk", "Packet"};

   static {
      String[] strs = STRING_ARRAY;
      modeSetting = new ModeSetting(strs[2], strs[4], strs[3], strs[0], strs[7]);
   }

   @EventTarget
   public void onAttackEntity(AttackEntityEvent attackEntityEvent) {
      ModeSetting modeSetting2 = modeSetting;
      (new Object[1])[0] = "Stuck";
      ModeSetting modeSetting3 = modeSetting2;
      String str = "Stuck";
      if (modeSetting3.options[modeSetting3.getValue()].equalsIgnoreCase(str) && attackEntityEvent.fmv$1 == EventPhase.PRE) {
         this.attackCounter++;
         if (this.attackCounter % 2 == 0) {
            this.fakeCritReady = true;
         }
      }

      modeSetting2 = modeSetting;
      (new Object[1])[0] = "Switch";
      modeSetting3 = modeSetting2;
      str = "Switch";
      if (modeSetting3.options[modeSetting3.getValue()].equalsIgnoreCase(str)) {
         if (attackEntityEvent.fmv$1 == EventPhase.PRE) {
            this.previousSlot = -1;
            long l = 59266129852686L;
            PlayerScreenHandler playerScreenHandler = Module.minecraftClient.player.playerScreenHandler;
            ScreenHandler screenHandler = playerScreenHandler;
            double d = 0.0;
            int n = -1;

            for (int i = 36; i < 45; i++) {
               ItemStack stack = screenHandler.getSlot(i).getStack();
               if (!stack.isEmpty() && Module.minecraftClient.player.getInventory().selectedSlot != i - 36) {
                  ItemStack itemStack = stack;
                  double d2 = 0.0;
                  if (itemStack.hasEnchantments()) {
                     d2 += (double)EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack) * 0.5;
                  }

                  if (d2 > d) {
                     d = d2;
                     n = i - 36;
                  }
               }
            }

            if (n == -1) {
               return;
            }

            if (Module.minecraftClient.player.getInventory().selectedSlot != n) {
               this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
               Module.minecraftClient.player.getInventory().selectedSlot = n;
            }
         } else if (this.previousSlot != -1) {
            Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
            int n2 = Module.minecraftClient.player.getInventory().selectedSlot;
            if (n2 != Module.minecraftClient.interactionManager.lastSelectedSlot) {
               Module.minecraftClient.interactionManager.lastSelectedSlot = n2;
               Module.minecraftClient
                  .interactionManager
                  .networkHandler
                  .sendPacket(new UpdateSelectedSlotC2SPacket(Module.minecraftClient.interactionManager.lastSelectedSlot));
            }
         }
      }
   }

   public Criticals() {
      super(Category.Combat, "Criticals", "idk");
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      ModeSetting modeSetting2 = modeSetting;
      (new Object[1])[0] = "Stuck";
      ModeSetting modeSetting3 = modeSetting2;
      String str = "Stuck";
      if (modeSetting3.options[modeSetting3.getValue()].equalsIgnoreCase(str)) {
         if (KillAura.entity != null) {
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<KillAura> clazz = KillAura.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            if (((KillAura)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow())
               .canAttackThroughRaycast(KillAura.entity)) {
               if (Module.minecraftClient.player.fallDistance > 0.0F && !this.fakeCritReady && Module.minecraftClient.player.getVelocity().y < 0.05) {
                  boolean flag;
                  if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
                     flag = false;
                  } else {
                     flag = true;
                  }

                  if (!flag
                     && FreecamBridge.minecraftClient.player.getVelocity() != null
                     && !FreecamBridge.externalOverride
                     && FreecamBridge.minecraftClient.player != null
                     && !FreecamBridge.velocityHeld) {
                     FreecamBridge.velocityHeld = true;
                     FreecamBridge.cameraOffset = FreecamBridge.minecraftClient.player.getVelocity();
                     FreecamBridge.savedFallDistance = FreecamBridge.minecraftClient.player.fallDistance;
                     return;
                  }
               } else if (this.fakeCritReady) {
                  this.fakeCritReady = false;
                  return;
               }

               return;
            }
         }

         this.attackCounter = 0;
      }
   }
}
