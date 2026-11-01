/*
 * This file is part of OneConfig.
 * OneConfig - Next Generation Config Library for Minecraft: Java Edition
 * Copyright (C) 2021~2023 Polyfrost.
 *   <https://polyfrost.cc> <https://github.com/Polyfrost/>
 *
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *   OneConfig is licensed under the terms of version 3 of the GNU Lesser
 * General Public License as published by the Free Software Foundation, AND
 * under the Additional Terms Applicable to OneConfig, as published by Polyfrost,
 * either version 1.0 of the Additional Terms, or (at your option) any later
 * version.
 *
 *   This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 *   You should have received a copy of the GNU Lesser General Public
 * License.  If not, see <https://www.gnu.org/licenses/>. You should
 * have also received a copy of the Additional Terms Applicable
 * to OneConfig, as published by Polyfrost. If not, see
 * <https://polyfrost.cc/legal/oneconfig/additional-terms>
 */

package cc.polyfrost.oneconfig.platform.impl;

import cc.polyfrost.oneconfig.libs.universal.UMinecraft;
import cc.polyfrost.oneconfig.libs.universal.UScreen;
import cc.polyfrost.oneconfig.platform.GuiPlatform;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.AbstractSoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.random.Random;

public class GuiPlatformImpl implements GuiPlatform {
   @Override
   public Object getCurrentScreen() {
      return UScreen.getCurrentScreen();
   }

   @Override
   public void setCurrentScreen(Object screen) {
      UScreen.displayScreen((Screen)screen);
   }

   @Override
   public boolean isInChat() {
      return getCurrentScreen() instanceof ChatScreen;
   }

   @Override
   public boolean isInDebug() {
      return UMinecraft.getMinecraft().getDebugHud().shouldShowDebugHud();
   }

   @Override
   public void playClickSound() {
      ClickSoundInstance sound = new ClickSoundInstance(
         SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON, SoundCategory.PLAYERS, Random.create(114514L)
      );
      UMinecraft.getMinecraft().getSoundManager().play(sound);
   }

   private static class ClickSoundInstance extends AbstractSoundInstance {
      private ClickSoundInstance(SoundEvent sound, SoundCategory category, Random random) {
         super(sound, category, random);
      }
   }
}
