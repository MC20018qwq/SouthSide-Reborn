package dev.southside.utils.text;

import dev.southside.Southside;
import dev.southside.orbit.EventHandler;
import dev.southside.event.Stage;
import dev.southside.event.events.ServerSessionResetEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.manager.IrcManager;
import dev.southside.module.impl.render.HUD;
import dev.southside.module.impl.render.NameProtect;
import dev.southside.utils.MinecraftInstance;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import wtf.southside.OnlineUser;

public final class NameProtectManager implements MinecraftInstance {
   private static final Map<String, String> SERVER_RANK_REPLACEMENTS = new HashMap<>(Map.of(
      "\ue0f8", "[VIP1]", "\ue0f9", "[VIP2]", "\ue0fa", "[VIP3]", "\ue0fb", "[VIP4]",
      "\ue0fc", "[VIP5]", "\ue0fd", "[VIP6]", "\ue0fe", "[VIP7]", "\ue0ff", "[VIP8]"
   ));
   private static final List<TextReplacement> replacements = new CopyOnWriteArrayList<>();
   private static final Map<String, String> replacementCache = new ConcurrentHashMap<>();
   private static final int GRAY_COLOR = ChatFormatting.GRAY.getColor();
   private static int lastHash = 0;
   private static NameProtectManager instance;

   private NameProtectManager() {
   }

   public static void initialize() {
      NameProtectManager manager = new NameProtectManager();
      instance = manager;
      Southside.INSTANCE.getEventBus().subscribe(manager);
   }

   private void refreshIfChanged() {
      HUD hud = Southside.INSTANCE.getModuleManager().getModuleByClass(HUD.class);
      NameProtect nameProtect = Southside.INSTANCE.getModuleManager().getModuleByClass(NameProtect.class);
      String serverReplacement = hud.serverReplaceTo.getValue();
      boolean enabled = nameProtect.isEnabled();
      String replacementName = nameProtect.replacementName.getValue();
      int replacementColor = nameProtect.replacementColor.getValue().getRGB();
      int rankHash = SERVER_RANK_REPLACEMENTS.hashCode();
      String playerName = client.player != null ? client.player.getGameProfile().name() : "";
      int currentHash = Objects.hash(serverReplacement, enabled, replacementName, replacementColor, rankHash, playerName, IrcManager.nameOverrides);

      if (currentHash != lastHash || replacements.isEmpty()) {
         lastHash = currentHash;
         this.rebuildReplacements(serverReplacement, nameProtect, playerName);
         IrcManager.nameOverrides.forEach(NameProtectManager::addOnlineUserReplacement);
      }
   }

   private void rebuildReplacements(String serverReplacement, NameProtect nameProtect, String playerName) {
      replacements.clear();
      replacementCache.clear();
      replacements.add(new TextReplacement("布吉岛", serverReplacement, List.of()));
      if (nameProtect.isEnabled() && !playerName.isEmpty()) {
         String replacementName = nameProtect.replacementName.getValue();
         List<ColorRange> colors = List.of(new ColorRange(0, replacementName.length() - 1, nameProtect.replacementColor.getValue().getRGB()));
         replacements.add(new TextReplacement(playerName, replacementName, colors));
      }
      SERVER_RANK_REPLACEMENTS.forEach(NameProtectManager::addServerNameReplacement);
   }

   private static void addOnlineUserReplacement(OnlineUser user, String playerName) {
      String replacementName = "(" + user.getUsername() + ")";
      List<ColorRange> colors = List.of(
         new ColorRange(0, 0, GRAY_COLOR),
         new ColorRange(1, replacementName.length() - 2, NameProtect.ircColor.getValue().getRGB()),
         new ColorRange(replacementName.length() - 1, replacementName.length() - 1, GRAY_COLOR)
      );
      replacements.add(new TextReplacement(playerName, replacementName, colors));
   }

   private static void addServerNameReplacement(String source, String replacement) {
      replacements.add(new TextReplacement(source, replacement, List.of(
         new ColorRange(0, 0, GRAY_COLOR),
         new ColorRange(1, replacement.length() - 2, ChatFormatting.GREEN.getColor()),
         new ColorRange(replacement.length() - 1, replacement.length() - 1, GRAY_COLOR)
      )));
   }

   public static String applyCachedReplacements(String text) {
      return text != null && !text.isEmpty() ? replacementCache.computeIfAbsent(text, NameProtectManager::applyReplacements) : text;
   }

   public static String applyReplacements(String text) {
      StringBuilder result = new StringBuilder();
      char[] characters = text.toCharArray();
      boolean formattingCode = false;
      int index = 0;

      while (index < characters.length) {
         char character = characters[index++];
         if (character == '\u00a7') {
            formattingCode = true;
            result.append(character);
         } else if (formattingCode) {
            formattingCode = false;
            result.append(character);
         } else {
            boolean replaced = false;
            for (TextReplacement replacement : replacements) {
               int matchedLength = matchReplacementLength(replacement, characters, index - 1);
               if (matchedLength == -1) {
                  continue;
               }
               index += matchedLength - 1;
               result.append(replacement.replacement());
               replaced = true;
               break;
            }
            if (!replaced) {
               result.append(character);
            }
         }
      }
      return result.toString();
   }

   private static int matchReplacementLength(TextReplacement replacement, char[] characters, int startIndex) {
      char[] source = replacement.source().toCharArray();
      int inputIndex = startIndex;
      int sourceIndex = 0;
      boolean formattingCode = false;

      while (sourceIndex < source.length) {
         if (inputIndex > characters.length - 1) {
            return -1;
         }
         char character = characters[inputIndex++];
         if (character == '\u00a7') {
            formattingCode = true;
         } else if (formattingCode) {
            formattingCode = false;
         } else if (character != source[sourceIndex++]) {
            return -1;
         }
      }
      return inputIndex - startIndex;
   }

   @EventHandler
   public void onServerSessionReset(ServerSessionResetEvent event) {
      replacements.clear();
      replacementCache.clear();
      lastHash = 0;
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (Minecraft.getInstance() == null || Minecraft.getInstance().player == null || Minecraft.getInstance().level == null) {
         return;
      }
      if (event.getState() == Stage.PRE) {
         this.refreshIfChanged();
      }
   }

   private record ColorRange(int firstIndex, int lastIndex, int color) {
   }

   private record TextReplacement(String source, String replacement, List<ColorRange> colorRanges) {
   }

   private record StyledGlyph(Style style, int codePoint) {
   }

   public static final class TextReplacer implements FormattedCharSequence {
      private final List<StyledGlyph> glyphs = new ArrayList<>();

      public TextReplacer(FormattedCharSequence text) {
         List<StyledGlyph> sourceGlyphs = new ArrayList<>();
         text.accept((index, style, codePoint) -> {
            sourceGlyphs.add(new StyledGlyph(style, codePoint));
            return true;
         });

         int index = 0;
         while (index < sourceGlyphs.size()) {
            StyledGlyph glyph = sourceGlyphs.get(index);
            int matchedLength = this.replaceAt(index, sourceGlyphs, glyph.style());
            if (matchedLength > 0) {
               index += matchedLength;
            } else {
               this.glyphs.add(glyph);
               index++;
            }
         }
      }

      private static TextColor findColor(int index, List<ColorRange> colors) {
         if (colors != null) {
            for (ColorRange range : colors) {
               if (index >= range.firstIndex() && index <= range.lastIndex()) {
                  return TextColor.fromRgb(range.color());
               }
            }
         }
         return null;
      }

      private int replaceAt(int startIndex, List<StyledGlyph> sourceGlyphs, Style style) {
         for (TextReplacement replacement : replacements) {
            String source = replacement.source();
            if (source.isEmpty()) {
               continue;
            }
            boolean matches = true;
            for (int offset = 0; offset < source.length(); offset++) {
               int index = startIndex + offset;
               if (sourceGlyphs.size() <= index || sourceGlyphs.get(index).codePoint() != source.charAt(offset)) {
                  matches = false;
                  break;
               }
            }
            if (!matches) {
               continue;
            }

            int colorIndex = 0;
            for (char character : replacement.replacement().toCharArray()) {
               TextColor color = findColor(colorIndex, replacement.colorRanges());
               this.glyphs.add(new StyledGlyph(color == null ? style : style.withColor(color), character));
               colorIndex++;
            }
            return source.length();
         }
         return 0;
      }

      @Override
      public boolean accept(FormattedCharSink visitor) {
         int index = 0;
         for (StyledGlyph glyph : this.glyphs) {
            if (!visitor.accept(index, glyph.style(), glyph.codePoint())) {
               return false;
            }
            index++;
         }
         return true;
      }
   }
}
