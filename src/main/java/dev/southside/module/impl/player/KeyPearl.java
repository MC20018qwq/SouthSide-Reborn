package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.MouseButtonEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.setting.ModeSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

public class KeyPearl extends Module {
   public ModeSetting keyModes = new ModeSetting("Key Modes", "Mouse3", "Mouse3", "Mouse4", "Middle");
   public int savedHotbarSlot = -1;
   public boolean isPearlKeyHeld = false;
   public boolean pearlThrownPending;
   public boolean pearlKeyPressed;
   public boolean pearlKeyReleased;
   public int boundMouseButton;

   @EventTarget
   public void onMouseButton(MouseButtonEvent mouseButtonEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         String currentValue = this.keyModes.getCurrentValue();
         switch (currentValue) {
            case "Mouse3":
               this.boundMouseButton = 3;
               break;
            case "Mouse4":
               this.boundMouseButton = 4;
               break;
            case "Middle":
               this.boundMouseButton = 2;
         }

         if (mouseButtonEvent.getAction() == 1) {
            if (mouseButtonEvent.getButton() == this.boundMouseButton) {
               this.pearlKeyPressed = true;
               this.pearlThrownPending = true;
            }
         } else if (mouseButtonEvent.getAction() == 0 && mouseButtonEvent.getButton() == this.boundMouseButton && this.pearlThrownPending) {
            this.pearlKeyReleased = true;
            this.pearlThrownPending = false;
         }
      }
   }

   public void swapBackToOriginalSlot() {
      if (this.isPearlKeyHeld && this.savedHotbarSlot != -1) {
         long l = 109545756577395L;
         Hand hand = Hand.MAIN_HAND;
         ClientPlayerEntity player = Module.minecraftClient.player;
         ActionResult actionResult = this.useItemInteraction(player, hand);
         if (actionResult.isAccepted()) {
            Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
         }

         Module.minecraftClient.player.getInventory().selectedSlot = this.savedHotbarSlot;
         this.isPearlKeyHeld = false;
         this.savedHotbarSlot = -1;
      }
   }

   public ActionResult useItemInteraction(PlayerEntity playerEntity, Hand hand) {
      return (ActionResult)(Module.minecraftClient.interactionManager != null
         ? Module.minecraftClient.interactionManager.interactItem(playerEntity, hand)
         : ActionResult.FAIL);
   }

   public KeyPearl() {
      super(Category.Player, "KeyPearl");
   }

   public void selectEnderPearlSlot() {
      this.savedHotbarSlot = Module.minecraftClient.player.getInventory().selectedSlot;

      for (int i = 0; i < 9; i++) {
         Item item = Module.minecraftClient.player.getInventory().getStack(i).getItem();
         if (item == Items.ENDER_PEARL) {
            Module.minecraftClient.player.getInventory().selectedSlot = i;
            this.isPearlKeyHeld = true;
            break;
         }
      }
   }

   public static boolean isPearlActionPending() {
      StealerB.getObfuscatedState();
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<KeyPearl> clazz = KeyPearl.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      KeyPearl keyPearl = (KeyPearl)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
      boolean flag;
      if (keyPearl == null || !keyPearl.isEnabled() || !keyPearl.isPearlKeyHeld && !keyPearl.pearlKeyPressed && !keyPearl.pearlKeyReleased) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   @EventTarget(
      priority = -7891
   )
   public void onUpdate(UpdateEvent updateEvent) {
      if (this.pearlKeyPressed) {
         this.selectEnderPearlSlot();
         updateEvent.setPre(true);
         this.pearlKeyPressed = false;
      }

      if (Module.minecraftClient.player != null && Module.minecraftClient.player.getMainHandStack().isOf(Items.ENDER_PEARL)) {
         updateEvent.setPre(true);
      }

      if (this.pearlKeyReleased) {
         this.swapBackToOriginalSlot();
         updateEvent.setPre(true);
         this.pearlKeyReleased = false;
      }
   }
}
