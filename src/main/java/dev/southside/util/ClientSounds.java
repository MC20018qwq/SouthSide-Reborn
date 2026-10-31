package dev.southside.util;

import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ClientSounds {
   public static final Identifier identifier = Identifier.of("southside:sactivate");
   public static final Identifier identifier2 = Identifier.of("southside:sdeactivate");
   public static final Identifier identifier3 = Identifier.of("southside", "toggleon");
   public static final Identifier identifier4 = Identifier.of("southside", "toggleoff");
   public static final Identifier identifier5 = Identifier.of("southside", "toggleon2");
   public static final Identifier identifier6 = Identifier.of("southside", "toggleoff2");
   public static final SoundEvent soundEvent = SoundEvent.of(identifier);
   public static final SoundEvent soundEvent2 = SoundEvent.of(identifier2);
   public static final SoundEvent soundEvent3 = SoundEvent.of(identifier3);
   public static final SoundEvent soundEvent4 = SoundEvent.of(identifier4);
   public static final SoundEvent soundEvent5 = SoundEvent.of(identifier5);
   public static final SoundEvent soundEvent6 = SoundEvent.of(identifier6);
}
