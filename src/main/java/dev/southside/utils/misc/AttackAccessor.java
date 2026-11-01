package dev.southside.utils.misc;

public interface AttackAccessor {
   boolean hasTicked();

   int getInitialTickCount();

   void setScreenCloseFlag(boolean screenClosed);

   boolean getScreenCloseFlag();

   void useItem();

   void setAttackCooldown(int cooldownTicks);

   void attack();
}
