package dev.southside.utils;

import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class ClientSounds {
   public static final Identifier SIGMA_ENABLE_ID = Identifier.of("southside:sactivate");
   public static final Identifier SIGMA_DISABLE_ID = Identifier.of("southside:sdeactivate");
   public static final Identifier DEFAULT_ENABLE_ID = Identifier.of("southside", "toggleon");
   public static final Identifier DEFAULT_DISABLE_ID = Identifier.of("southside", "toggleoff");
   public static final Identifier PIANO_ENABLE_ID = Identifier.of("southside", "toggleon2");
   public static final Identifier PIANO_DISABLE_ID = Identifier.of("southside", "toggleoff2");
   public static final SoundEvent SIGMA_ENABLE = SoundEvent.of(SIGMA_ENABLE_ID);
   public static final SoundEvent SIGMA_DISABLE = SoundEvent.of(SIGMA_DISABLE_ID);
   public static final SoundEvent DEFAULT_ENABLE = SoundEvent.of(DEFAULT_ENABLE_ID);
   public static final SoundEvent DEFAULT_DISABLE = SoundEvent.of(DEFAULT_DISABLE_ID);
   public static final SoundEvent PIANO_ENABLE = SoundEvent.of(PIANO_ENABLE_ID);
   public static final SoundEvent PIANO_DISABLE = SoundEvent.of(PIANO_DISABLE_ID);

   private ClientSounds() {
   }
}
