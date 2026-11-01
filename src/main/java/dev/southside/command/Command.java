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

   public static LiteralArgumentBuilder literal(String name) {
      return LiteralArgumentBuilder.literal(name);
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   public static String[] getCommandAliases() {
      return commandAliases;
   }

   public final void register(CommandDispatcher dispatcher) {
      getCommandAliases();
      this.registerAlias(dispatcher, this.name);

      for (String alias : this.aliases) {
         this.registerAlias(dispatcher, alias);
      }
   }

   public int compareTo(@NotNull Command other) {
      return this.name.compareTo(other.name);
   }

   public static RequiredArgumentBuilder argument(String name, ArgumentType argumentType) {
      return RequiredArgumentBuilder.argument(name, argumentType);
   }

   public Command(String name, String description, String... aliases) {
      this.name = name;
      this.description = description;
      Collections.addAll(this.aliases, aliases);
   }

   @Generated
   public List<String> getAliases() {
      return this.aliases;
   }

   public void registerAlias(CommandDispatcher dispatcher, String alias) {
      LiteralArgumentBuilder builder = LiteralArgumentBuilder.literal(alias);
      this.build(builder);
      dispatcher.register(builder);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.name);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (other != null && this.getClass() == other.getClass()) {
         Command otherCommand = (Command)other;
         return Objects.equals(this.name, otherCommand.name);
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

   public abstract void build(LiteralArgumentBuilder builder);

   public static void setCommandAliases(String[] strs) {
      commandAliases = strs;
   }
}
