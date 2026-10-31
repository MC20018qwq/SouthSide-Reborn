package dev.southside.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Lifecycle;
import dev.southside.Southside;
import dev.southside.command.impl.BindCommand;
import dev.southside.command.impl.ChatCommand;
import dev.southside.command.impl.ConfigCommand;
import dev.southside.command.impl.FakeplayerCommand;
import dev.southside.command.impl.FriendCommand;
import dev.southside.command.impl.GotoCommand;
import dev.southside.command.impl.IrcCommand;
import dev.southside.command.impl.StickersCommand;
import dev.southside.command.impl.TestCommand;
import dev.southside.command.impl.ToggleCommand;
import dev.southside.config.Configurable;
import dev.southside.event.IEventBus;
import dev.southside.util.MinecraftInstance;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import lombok.SneakyThrows;
import net.minecraft.client.network.ClientCommandSource;
import net.minecraft.command.CommandSource;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.SimpleRegistry;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public class CommandManager {
   public static CommandManager instance;
   public static final CommandManager.CommandRegistry commandRegistry = new CommandManager.CommandRegistry();
   public final CommandDispatcher<CommandSource> commandDispatcher = new CommandDispatcher<>();
   public final CommandSource commandSource = new ClientCommandSource(null, MinecraftInstance.client);
   public final List<Command> commands = new ArrayList<>();
   public static final long LONG_VALUE = 80063638895944L;

   public void registerCommand(Command command) {
      this.commands.removeIf(var1x -> findCommand(command, var1x));
      command.byn(this.commandDispatcher);
      this.commands.add(command);
   }

   public static CommandManager findCommand() {
      return instance;
   }

   public void findCommand(Object obj) {
      if (obj != null) {
         boolean flag = obj instanceof Long;
      }

      long l = 39971904249615L ^ LONG_VALUE;
      String[] commandAliases = Command.getCommandAliases();
      Southside southside = Southside.INSTANCE;
      IEventBus eventBus = southside.getEventBus();
      Object[] objs = new Object[]{l ^ 140096958752505L, this};
      IEventBus iEventBus = eventBus;
      Object[] objs2 = objs;
      iEventBus.registerListenerObject(objs2[1]);
      ChatCommand chatCommand = new ChatCommand();
      this.registerCommand(chatCommand);
      BindCommand bindCommand = new BindCommand();
      this.registerCommand(bindCommand);
      ToggleCommand toggleCommand = new ToggleCommand();
      this.registerCommand(toggleCommand);
      ConfigCommand configCommand = new ConfigCommand();
      this.registerCommand(configCommand);
      GotoCommand gotoCommand = new GotoCommand();
      this.registerCommand(gotoCommand);
      FakeplayerCommand fakeplayerCommand = new FakeplayerCommand();
      this.registerCommand(fakeplayerCommand);
      TestCommand testCommand = new TestCommand();
      this.registerCommand(testCommand);
      IrcCommand ircCommand = new IrcCommand();
      this.registerCommand(ircCommand);
      StickersCommand stickersCommand = new StickersCommand();
      this.registerCommand(stickersCommand);
      FriendCommand friendCommand = new FriendCommand();
      this.registerCommand(friendCommand);
      List<Command> commands = this.commands;
      MethodHandles.lookup();
      Comparator<Command> comparator = Command::compareTo;
      comparator = comparator;
      commands.sort(comparator);
      if (commandAliases != null) {
         Configurable.setGlobalFlag(false);
      }
   }

   @SneakyThrows
   public void executeCommand(String str) throws CommandSyntaxException {
      this.commandDispatcher.execute(str, this.commandSource);
   }

   public static boolean findCommand(Command command, Command command2) {
      return command2.name.equals(command.name);
   }

   static {
      String[] strs = new String[]{
         "dev/southside/command/impl/ChatCommand",
         "dev/southside/command/impl/BindCommand",
         "dev/southside/command/impl/ToggleCommand",
         "dev/southside/command/impl/ConfigCommand",
         "dev/southside/command/impl/GotoCommand",
         "dev/southside/command/impl/FakeplayerCommand",
         "dev/southside/command/impl/TestCommand",
         "dev/southside/command/impl/IrcCommand",
         "dev/southside/command/impl/StickersCommand",
         "dev/southside/command/impl/FriendCommand"
      };
   }

   public CommandManager() {
      instance = this;
   }

   public Command findCommand(String str) {
      for (Command command : this.commands) {
         if (command.name.equals(str)) {
            return command;
         }
      }

      return null;
   }

   public static class CommandIterator implements Iterator<Command> {
      public final Iterator<Command> iterator = Southside.INSTANCE.getCommandManager().commands.iterator();

      public Command next() {
         return this.iterator.next();
      }

      @Override
      public boolean hasNext() {
         return this.iterator.hasNext();
      }

      private CommandIterator() {
      }
   }

   public static class CommandRegistry extends SimpleRegistry<Command> {
      @Override
      public int size() {
         return CommandManager.findCommand().commands.size();
      }

      @NotNull
      @Override
      public Iterator<Command> iterator() {
         return new CommandManager.CommandIterator();
      }

      public CommandRegistry() {
         super(RegistryKey.ofRegistry(Identifier.of("southside", "commands")), Lifecycle.stable());
      }
   }
}
