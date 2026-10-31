package dev.southside.module.impl.client;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.MouseButtonEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.player.FriendManager;
import dev.southside.util.Stopwatch;
import dev.southside.util.StringUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;

public class MCF extends Module {
   public final Stopwatch clickStopwatch = new Stopwatch();
   public boolean middleClickPending;

   public MCF() {
      super(Category.Client, "MCF", "鼠标中键添加Friend");
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.isWindowFocused() && this.middleClickPending) {
         if (this.clickStopwatch.hasElapsed(200.0)) {
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<KillAura> clazz = KillAura.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            Class clazz3 = clazz2;
            if ((
                  !moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()
                     || KillAura.entity == null
               )
               && Module.minecraftClient.crosshairTarget != null
               && Module.minecraftClient.crosshairTarget.getType() == Type.ENTITY
               && Module.minecraftClient.crosshairTarget instanceof EntityHitResult entityHitResult
               && entityHitResult.getEntity() instanceof PlayerEntity playerEntity) {
               String str = StringUtil.stripColors(playerEntity.getName().getString());
               FriendManager friendManager = Southside.INSTANCE.getFriendManager();
               String str2 = str;
               if (friendManager.friends.contains(str2)) {
                  friendManager.toggleFriend(str);
                  this.sendChatPrefix(24451319280204L, "Removed " + str + " from friends", new Object[0]);
               } else {
                  friendManager.addFriend(str);
                  this.sendChatPrefix(24451319280204L, "Added " + str + " to friends", new Object[0]);
               }
            }

            this.clickStopwatch.reset();
         }

         this.middleClickPending = false;
      }
   }

   @EventTarget
   public void onMouseButton(MouseButtonEvent mouseButtonEvent) {
      if (mouseButtonEvent.getAction() == 0) {
         boolean flag;
         if (mouseButtonEvent.getButton() != 2) {
            flag = false;
         } else {
            flag = true;
         }

         this.middleClickPending = flag;
      }
   }
}
