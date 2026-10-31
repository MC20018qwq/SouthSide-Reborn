package dev.southside.util;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.IEventBus;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.Event_oc;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.HUD;
import dev.southside.module.impl.render.NameProtect;
import dev.southside.util.obfuscation.ControlFlowState;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.CharacterVisitor;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import wtf.southside.OnlineUser;

public class NameProtectManager implements MinecraftInstance {
   public static final List<NameProtectManager.TextReplacement> replacements = new CopyOnWriteArrayList<>();
   public static final Map<String, String> replacementCache = new ConcurrentHashMap<>();
   public static final int INT_VALUE = Formatting.GRAY.getColorValue();
   public static int lastHash = 0;
   public static NameProtectManager instance;
   public static final long LONG_VALUE = 115114024674406L;

   public void refreshIfChanged() {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<HUD> clazz = HUD.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      HUD hud = (HUD)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
      moduleManager = Southside.INSTANCE.getModuleManager();
      Class<NameProtect> clazz3 = NameProtect.class;
      moduleManager2 = moduleManager;
      Class clazz4 = clazz3;
      NameProtect nameProtect = (NameProtect)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz4, var1)).findFirst().orElseThrow();
      String serverReplaceTo = hud.serverReplaceTo.getValue();
      boolean enabled = nameProtect.isEnabled();
      String name = nameProtect.name.getValue();
      int argb = nameProtect.color.getValue().getArgb();
      int n = ControlFlowState.nameProtectReplacements.hashCode();
      String str;
      if (client.player != null) {
         str = client.player.getGameProfile().getName();
      } else {
         str = "";
      }

      int n2 = Objects.hash(serverReplaceTo, enabled, name, argb, n, str, IrcManager.nameOverrides);
      if (n2 != lastHash || replacements.isEmpty()) {
         lastHash = n2;
         this.rebuildReplacements(serverReplaceTo, nameProtect, str);
         IrcManager.nameOverrides.forEach(NameProtectManager::addOnlineUserReplacement);
      }
   }

   public static String applyReplacements(String str) {
      StringBuilder stringBuilder = new StringBuilder();
      char[] charArray = str.toCharArray();
      boolean flag = false;
      int n = 0;

      while (n < charArray.length) {
         char c = charArray[n++];
         if (c == 167) {
            flag = true;
            stringBuilder.append(c);
         } else if (flag) {
            flag = false;
            stringBuilder.append(c);
         } else {
            boolean flag2 = false;
            Iterator<NameProtectManager.TextReplacement> textReplacementIterator = replacements.iterator();

            while (true) {
               if (textReplacementIterator.hasNext()) {
                  NameProtectManager.TextReplacement textReplacement = textReplacementIterator.next();
                  int n2 = matchReplacementLength(textReplacement, charArray, n - 1);
                  if (n2 == -1) {
                     continue;
                  }

                  n += n2 - 1;
                  stringBuilder.append(textReplacement.replacement);
                  flag2 = true;
               }

               if (!flag2) {
                  stringBuilder.append(c);
               }
               break;
            }
         }
      }

      return stringBuilder.toString();
   }

   public void rebuildReplacements(String str, NameProtect nameProtect, String str2) {
      replacements.clear();
      replacementCache.clear();
      replacements.add(new NameProtectManager.TextReplacement("布吉岛", str, List.of()));
      if (nameProtect.isEnabled() && !str2.isEmpty()) {
         String name = nameProtect.name.getValue();
         ArrayList<net.minecraft.util.Pair<int[], Integer>> pairs = new ArrayList<>();
         pairs.add(new net.minecraft.util.Pair<>(new int[]{0, name.length() - 1}, nameProtect.color.getValue().getArgb()));
         replacements.add(new NameProtectManager.TextReplacement(str2, name, pairs));
      }

      ControlFlowState.nameProtectReplacements.forEach(NameProtectManager::addServerNameReplacement);
   }

   public static void addOnlineUserReplacement(OnlineUser onlineUser, String str) {
      String str2 = "(" + onlineUser.getUsername() + ")";
      ArrayList<net.minecraft.util.Pair<int[], Integer>> pairs = new ArrayList<>(
         List.of(
            new net.minecraft.util.Pair<>(new int[]{0, 0}, 11184810),
            new net.minecraft.util.Pair<>(new int[]{1, str2.length() - 2}, NameProtect.colorSetting.getValue().getArgb()),
            new net.minecraft.util.Pair<>(new int[]{str2.length() - 1, str2.length() - 1}, 11184810)
         )
      );
      replacements.add(new NameProtectManager.TextReplacement(str, str2, pairs));
   }

   public static int matchReplacementLength(NameProtectManager.TextReplacement textReplacement, char[] cs, int n) {
      char[] charArray = textReplacement.source.toCharArray();
      int n2 = n;
      int n3 = 0;
      boolean flag = false;

      while (n3 < charArray.length) {
         if (n2 > cs.length - 1) {
            return -1;
         }

         char c = cs[n2++];
         if (c == 167) {
            flag = true;
         } else if (flag) {
            flag = false;
         } else if (c != charArray[n3++]) {
            return -1;
         }
      }

      return n2 - n;
   }

   public static String applyCachedReplacements(String str) {
      return str != null && !str.isEmpty() ? replacementCache.computeIfAbsent(str, NameProtectManager::applyReplacements) : str;
   }

   @EventTarget
   public void onEventoc(Event_oc event_oc) {
      replacements.clear();
      replacementCache.clear();
      lastHash = 0;
   }

   public static void initialize() {
      long l = LONG_VALUE ^ 28068303775184L;
      NameProtectManager nameProtectManager = new NameProtectManager();
      instance = nameProtectManager;
      Southside southside = Southside.INSTANCE;
      IEventBus eventBus = southside.getEventBus();
      Object[] objs = new Object[]{l, nameProtectManager};
      IEventBus iEventBus = eventBus;
      Object[] objs2 = objs;
      iEventBus.postArray((Long)objs2[0], objs2[1]);
   }

   public static void addServerNameReplacement(String str, String str2) {
      replacements.add(
         new NameProtectManager.TextReplacement(
            str,
            str2,
            List.of(
               new net.minecraft.util.Pair<>(new int[]{0, 0}, 11184810),
               new net.minecraft.util.Pair<>(new int[]{1, str2.length() - 2}, Formatting.GREEN.getColorValue()),
               new net.minecraft.util.Pair<>(new int[]{str2.length() - 1, str2.length() - 1}, 11184810)
            )
         )
      );
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         if (clientTickPostEvent.getPhase() == EventPhase.PRE) {
            this.refreshIfChanged();
         }
      }
   }

   public static record StyledGlyph(Style style, boolean colored, int codePoint) {

      public Style getStyle() {
         return this.style;
      }

      public int getCodePoint() {
         return this.codePoint;
      }

      public boolean isColored() {
         return this.colored;
      }
   }

   public static record TextReplacement(String source, String replacement, List<net.minecraft.util.Pair<int[], Integer>> colorRanges) {

      public String getReplacement() {
         return this.replacement;
      }

      public String getSource() {
         return this.source;
      }

      public List<net.minecraft.util.Pair<int[], Integer>> getColorRanges() {
         return this.colorRanges;
      }
   }

   public static class TextReplacer implements OrderedText {
      public final List<NameProtectManager.StyledGlyph> chars = new ArrayList<>();

      public TextColor findColor(int n, List<net.minecraft.util.Pair<int[], Integer>> pairs) {
         if (pairs == null) {
            return null;
         } else {
            for (net.minecraft.util.Pair var6 : pairs) {
               int[] left = (int[])var6.getLeft();
               Integer right = (Integer)var6.getRight();
               int n2 = left[0];
               int n3 = left[1];
               if (n >= n2 && n <= n3) {
                  return TextColor.fromRgb(right);
               }
            }

            return null;
         }
      }

      public TextReplacer(OrderedText orderedText) {
         ArrayList arrayList = new ArrayList();
         orderedText.accept((var1x, var2, var3) -> collectChar(arrayList, var1x, var2, var3));
         int n = 0;

         while (n < arrayList.size()) {
            NameProtectManager.StyledGlyph styledGlyph = (NameProtectManager.StyledGlyph)arrayList.get(n);
            if (!styledGlyph.colored) {
               Integer integer = this.replaceAt(n, arrayList, styledGlyph.style);
               if (integer != null) {
                  n += integer;
                  continue;
               }
            }

            this.chars.add(styledGlyph);
            n++;
         }
      }

      public static boolean collectChar(List list, int n, Style style, int n2) {
         list.add(new NameProtectManager.StyledGlyph(style, false, n2));
         return true;
      }

      public Integer replaceAt(int n, List<NameProtectManager.StyledGlyph> styledGlyphs, Style style) {
         for (NameProtectManager.TextReplacement textReplacement : NameProtectManager.replacements) {
            if (!textReplacement.source.isEmpty()) {
               boolean flag = true;

               for (int i = 0; i < textReplacement.source.length(); i++) {
                  int n2 = n + i;
                  if (styledGlyphs.size() <= n2 || ((NameProtectManager.StyledGlyph)styledGlyphs.get(n2)).codePoint != textReplacement.source.charAt(i)) {
                     flag = false;
                     break;
                  }
               }

               if (flag) {
                  int n3 = 0;

                  for (char c : textReplacement.replacement.toCharArray()) {
                     TextColor textColor = this.findColor(n3, textReplacement.colorRanges);
                     List chars = this.chars;
                     List list;
                     Style style2;
                     if (textColor == null) {
                        List chars2 = this.chars;
                        style2 = style;
                        list = chars2;
                     } else {
                        style2 = style.withColor(textColor);
                        list = chars;
                     }

                     boolean flag2 = false;
                     list.add(new NameProtectManager.StyledGlyph(style2, flag2, c));
                     n3++;
                  }

                  return textReplacement.source.length();
               }
            }
         }

         return null;
      }

      @Override
      public boolean accept(CharacterVisitor characterVisitor) {
         int n = 0;

         for (NameProtectManager.StyledGlyph styledGlyph : this.chars) {
            if (!characterVisitor.accept(n, styledGlyph.style, styledGlyph.codePoint)) {
               return false;
            }

            n++;
         }

         return true;
      }
   }
}
