package dev.southside.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import dev.southside.util.KeyedLogger;
import dev.southside.util.MinecraftInstance;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import lombok.Generated;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.registry.BuiltinRegistries;
import org.jetbrains.annotations.NotNull;

public abstract class Command implements KeyedLogger, Comparable<Command>, MinecraftInstance {
   public static final CommandRegistryAccess commandRegistryAccess = net.minecraft.server.command.CommandManager.createRegistryAccess(
      BuiltinRegistries.createWrapperLookup()
   );
   public static final int INT_VALUE = 1;
   public final String name;
   public final String description;
   public final List<String> aliases = new ArrayList<>();
   public static String[] commandAliases;

   public static LiteralArgumentBuilder literal(String str) {
      return LiteralArgumentBuilder.literal(str);
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   public static String[] getCommandAliases() {
      return commandAliases;
   }

   public final void byn(CommandDispatcher commandDispatcher) {
      getCommandAliases();
      this.registerAlias(commandDispatcher, this.name);

      for (String str : this.aliases) {
         this.registerAlias(commandDispatcher, str);
      }
   }

   public int compareTo(@NotNull Command command) {
      return this.name.compareTo(command.name);
   }

   public static RequiredArgumentBuilder argument(String str, ArgumentType argumentType) {
      return RequiredArgumentBuilder.argument(str, argumentType);
   }

   public Command(String str, String str2, String... strs) {
      this.name = str;
      this.description = str2;
      Collections.addAll(this.aliases, strs);
   }

   @Generated
   public List<String> getAliases() {
      return this.aliases;
   }

   public void registerAlias(CommandDispatcher commandDispatcher, String str) {
      LiteralArgumentBuilder literalArgumentBuilder = LiteralArgumentBuilder.literal(str);
      this.build(literalArgumentBuilder);
      commandDispatcher.register(literalArgumentBuilder);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.name);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         Command command = (Command)obj;
         return Objects.equals(this.name, command.name);
      } else {
         return false;
      }
   }

   static {
      setCommandAliases(null);
   }

   @Generated
   public String getName() {
      return this.name;
   }

   public abstract void build(LiteralArgumentBuilder literalArgumentBuilder);

   public static void setCommandAliases(String[] strs) {
      commandAliases = strs;
   }
}
