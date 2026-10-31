package dev.southside.util;

import dev.southside.config.Configurable;
import dev.southside.gui.GuiScreenBase;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.AbstractSoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.random.Random;

public class ScreenManagerImpl implements ScreenManager {
   public static Configurable[] configurableArray;

   @Override
   public void setScreen(Object obj) {
      GuiScreenBase.openScreen((Screen)obj);
   }

   public static void setConfigurables(Configurable[] configurables) {
      configurableArray = configurables;
   }

   @Override
   public void playClickSound() {
      ScreenManagerImpl.ClickSoundInstance clickSoundInstance = new ScreenManagerImpl.ClickSoundInstance(
         this, SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON, SoundCategory.PLAYERS, Random.create(114514L)
      );
      MinecraftUtil.getClient().getSoundManager().play(clickSoundInstance);
   }

   public static Configurable[] getConfigurables() {
      return configurableArray;
   }

   @Override
   public boolean isDebugHudReduced() {
      return MinecraftUtil.getOptions().getReducedDebugInfo().getValue();
   }

   @Override
   public boolean isChatScreenOpen() {
      return this.getScreen() instanceof ChatScreen;
   }

   @Override
   public Object getScreen() {
      return GuiScreenBase.getCurrentScreen();
   }

   public static class ClickSoundInstance extends AbstractSoundInstance {
      ClickSoundInstance(ScreenManagerImpl screenManagerImpl, SoundEvent soundEvent, SoundCategory soundCategory, Random random) {
         super(soundEvent, soundCategory, random);
      }
   }
}
