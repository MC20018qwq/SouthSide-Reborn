package dev.southside.hud;

import dev.southside.gui.animation.ChatLineAnimations;
import dev.southside.gui.animation.CubicBezierAnimation;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.mixin.ChatHudAccessor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.util.math.MathHelper;

public class ChatRenderer {
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static final Map<Integer, ChatLineAnimations> lineAnimations = new HashMap<>();
   public static final Set<Integer> lineAnimationsMissing = new HashSet<>();
   public static final Map<Integer, Integer> lineCreationTick = new HashMap<>();
   public static int lastPruneTick = -1;
   public static ChatLineAnimations backgroundAnimations = null;
   public static ChatLineAnimations openStateAnimation = null;
   public static boolean chatOpen = false;
   public static final List<Visible> visibleLines = new ArrayList<>();
   public static CubicBezierAnimation scrollAnimation = null;
   public static int lastScroll = 0;
   public static final float FLOAT_VALUE = 3.0F;
   public static final float FLOAT_VALUE2 = 5.0F;
   public static final float FLOAT_VALUE3 = 2.0F;
   public static final float FLOAT_VALUE4 = 4.0F;
   public static final float FLOAT_VALUE5 = 3.0F;
   public static CubicBezierAnimation newLineSlideAnimation = null;
   public static int lastTopLineHash = Integer.MIN_VALUE;
   public static float newLineSlideOffset = 0.0F;
   public static final float FLOAT_VALUE6 = 180.0F;
   public static float smoothedScroll = 0.0F;

   public static void drawChatLines(
      DrawContext drawContext,
      ChatHudAccessor chatHudAccessor,
      int n,
      boolean flag,
      boolean flag2,
      double d,
      int n2,
      int n3,
      int n4,
      int n5,
      float f,
      int n6,
      float f2,
      float f3
   ) {
      int n7 = Math.max(0, (int)Math.floor((double)f) - 1);
      int n8 = Math.min(chatHudAccessor.getVisibleMessages().size(), (int)Math.ceil((double)f) + n6 + 1);

      for (int i = n7; i < n8; i++) {
         Visible visible = chatHudAccessor.getVisibleMessages().get(i);
         if (visible != null) {
            int n9 = n - visible.addedTime();
            int n10 = Objects.hash(visible.addedTime(), visible.content());
            if (n9 < 200 || flag || !flag2) {
               double d2;
               if (flag) {
                  d2 = 1.0;
               } else {
                  d2 = ChatHudAccessor.invokeGetMessageOpacityMultiplier(n9);
               }

               int n11 = (int)(255.0 * d2 * d);
               if (n11 > 3) {
                  ChatLineAnimations orCreateLineAnimation = getOrCreateLineAnimation(n10, n);
                  if (orCreateLineAnimation.getAlphaTarget() < 0.999F) {
                     orCreateLineAnimation.animateTo(800, 0.0F, 0.0F, 1.0F);
                  }

                  float alpha = orCreateLineAnimation.getAlpha();
                  float f4 = MathHelper.clamp(((float)n9 + 1.0F) / 5.0F, 0.0F, 1.0F);
                  float f5 = alpha * f2 * f4;
                  int n12 = (int)((float)n11 * f5);
                  if (n12 > 3) {
                     float f6 = (float)i - f;
                     int n13 = n4 - (int)(f6 * (float)n2);
                     int n14 = n13 + (int)f3;
                     int n15 = n14 + n3;
                     MessageIndicator messageIndicator = visible.indicator();
                     if (messageIndicator != null) {
                        int n16 = messageIndicator.indicatorColor() & 16777215 | n12 << 24;
                        drawContext.fill(-4, n14 - n2, -2, n14, n16);
                        if (i == n5 && messageIndicator.icon() != null) {
                           int n17 = chatHudAccessor.invokeGetIndicatorX(visible);
                           int n18 = n15 + 9;
                           chatHudAccessor.invokeDrawIndicatorIcon(drawContext, n17, n18, messageIndicator.icon());
                        }
                     }

                     drawContext.drawTextWithShadow(chatHudAccessor.getClient().textRenderer, visible.content(), (int)orCreateLineAnimation.getXOffset(), n15, 16777215 + (n12 << 24));
                  }
               }
            }
         }
      }
   }

   public static void renderChat(DrawContext drawContext, int n, int n2, int n3) {
      ChatHudAccessor chatHud = getChatHud();
      if (!chatHud.invokeIsChatHidden()) {
         int n4 = chatHud.invokeGetVisibleLineCount();
         int n5 = chatHud.getVisibleMessages().size();
         int scrolledLines = chatHud.getScrolledLines();
         boolean flag = chatHud.invokeIsChatFocused();
         boolean flag2;
         if (!flag && n4 <= 0) {
            flag2 = false;
         } else {
            flag2 = true;
         }

         if (chatOpen != flag2) {
            if (openStateAnimation == null) {
               short s;
               float f;
               float f2;
               float f3;
               if (!chatOpen) {
                  float f4 = 0.0F;
                  float f5 = 0.0F;
                  short s2 = 200;
                  f3 = 0.0F;
                  f2 = f4;
                  f = f5;
                  s = s2;
               } else {
                  f3 = 1.0F;
                  f2 = 0.0F;
                  f = 0.0F;
                  s = 200;
               }

               float f6 = 0.0F;
               float f7 = 0.0F;
               openStateAnimation = new ChatLineAnimations(s, f, f2, f3, f7, f6);
            }

            ChatLineAnimations chatLineAnimations;
            short s3;
            float f8;
            float f9;
            float f10;
            if (!flag2) {
               float f11 = 0.0F;
               float f12 = 0.0F;
               short s4 = 200;
               ChatLineAnimations chatLineAnimations2 = openStateAnimation;
               f10 = 0.0F;
               f9 = f11;
               f8 = f12;
               s3 = s4;
               chatLineAnimations = chatLineAnimations2;
            } else {
               f10 = 1.0F;
               f9 = 0.0F;
               f8 = 0.0F;
               s3 = 200;
               chatLineAnimations = openStateAnimation;
            }

            chatLineAnimations.animateTo(s3, f8, f9, f10);
            chatOpen = flag2;
         }

         if (lastScroll != scrolledLines) {
            float[] fs;
            float f13;
            float f14;
            label65: {
               lastScroll = scrolledLines;
               float[] fs2 = new float[]{0.25F, 0.01F, 0.25F, 1.0F};
               float[] fs3;
               float f15;
               if (scrollAnimation == null) {
                  f15 = 300.0F;
                  fs3 = fs2;
               } else {
                  if (!scrollAnimation.isFinished()) {
                     f14 = scrollAnimation.getCurrentValue();
                     f13 = 300.0F;
                     fs = fs2;
                     break label65;
                  }

                  f15 = 300.0F;
                  fs3 = fs2;
               }

               f14 = smoothedScroll;
               f13 = f15;
               fs = fs3;
            }

            float f16 = (float)scrolledLines;
            boolean flag3 = false;
            float f17 = f16;
            scrollAnimation = new CubicBezierAnimation(fs, f13, f14, f17, flag3);
         }

         float f18 = (float)scrolledLines;
         if (scrollAnimation != null && !scrollAnimation.isFinished()) {
            f18 = scrollAnimation.getCurrentValue();
         }

         smoothedScroll = f18;
         if (n5 <= 0) {
            DrawContext drawContext2;
            ChatHudAccessor chatHudAccessor;
            float f19;
            if (openStateAnimation == null) {
               f19 = 1.0F;
               chatHudAccessor = chatHud;
               drawContext2 = drawContext;
            } else {
               f19 = openStateAnimation.getAlpha();
               chatHudAccessor = chatHud;
               drawContext2 = drawContext;
            }

            renderCollapsedBackground(drawContext2, chatHudAccessor, f19);
         } else {
            eq(chatHud, scrolledLines, n4);
            pruneStaleAnimations(chatHud, n);
            registerNewLineAnimations(n);
            updateNewLineSlide(chatHud, scrolledLines);
            DrawContext drawContext3;
            ChatHudAccessor chatHudAccessor2;
            int n6;
            int n7;
            int n8;
            boolean flag4;
            boolean flag5;
            float f20;
            int n9;
            float f21;
            if (openStateAnimation == null) {
               f21 = 1.0F;
               n9 = n4;
               f20 = f18;
               flag5 = flag2;
               flag4 = flag;
               n8 = n3;
               n7 = n2;
               n6 = n;
               chatHudAccessor2 = chatHud;
               drawContext3 = drawContext;
            } else {
               f21 = openStateAnimation.getAlpha();
               n9 = n4;
               f20 = f18;
               flag5 = flag2;
               flag4 = flag;
               n8 = n3;
               n7 = n2;
               n6 = n;
               chatHudAccessor2 = chatHud;
               drawContext3 = drawContext;
            }

            drawChatPanel(drawContext3, chatHudAccessor2, n6, n7, n8, flag4, flag5, f20, n9, f21);
         }
      }
   }

   public static ChatHudAccessor getChatHud() {
      return (ChatHudAccessor)minecraftClient.inGameHud.getChatHud();
   }

   public static void eq(ChatHudAccessor chatHudAccessor, int n, int n2) {
      visibleLines.clear();
      int n3 = n + n2;

      for (int i = n; i < Math.min(n3, chatHudAccessor.getVisibleMessages().size()); i++) {
         if (i >= 0) {
            Visible visible = chatHudAccessor.getVisibleMessages().get(i);
            if (visible != null) {
               visibleLines.add(visible);
            }
         }
      }
   }

   public static void registerNewLineAnimations(int n) {
      for (Visible visible : visibleLines) {
         int n2 = Objects.hash(visible.addedTime(), visible.content());
         if (!lineAnimationsMissing.contains(n2)) {
            getOrCreateLineAnimation(n2, n);
         }
      }
   }

   public static void drawChatBackground(NanoVGRenderer nanoVGRenderer, int n, float f, float f2, int n2, long l) {
      nanoVGRenderer.drawRoundedRect(l, -4.0F, (float)n - f, f2 + 10.0F, 51467338689617L, f + 2.0F, n2 << 24, 3.0F);
   }

   public static void pruneStaleAnimations(ChatHudAccessor chatHudAccessor, int n) {
      if (lastPruneTick != n) {
         lastPruneTick = n;
         List<Visible> visibles = chatHudAccessor.getVisibleMessages();
         if (visibles.isEmpty()) {
            lineAnimations.clear();
            lineAnimationsMissing.clear();
            lineCreationTick.clear();
         } else {
            HashSet hashSet = new HashSet(visibles.size());

            for (Visible visible : visibles) {
               if (visible != null) {
                  hashSet.add(Objects.hash(visible.addedTime(), visible.content()));
               }
            }

            lineAnimations.keySet().removeIf(var1x -> eq(hashSet, var1x));
            lineAnimationsMissing.removeIf(var1x -> isHashMissing2(hashSet, var1x));
            lineCreationTick.keySet().removeIf(var1x -> isHashMissing(hashSet, var1x));
         }
      }
   }

   public static ChatLineAnimations getOrCreateLineAnimation(int n, int n2) {
      ChatLineAnimations chatLineAnimations = lineAnimations.get(n);
      if (chatLineAnimations != null) {
         return chatLineAnimations;
      } else {
         lineAnimationsMissing.add(n);
         lineCreationTick.put(n, n2);
         ChatLineAnimations chatLineAnimations2 = new ChatLineAnimations(800, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
         chatLineAnimations2.animateTo(800, 0.0F, 0.0F, 1.0F);
         lineAnimations.put(n, chatLineAnimations2);
         return chatLineAnimations2;
      }
   }

   public static boolean isHashMissing(Set set, Integer integer) {
      boolean flag;
      if (!set.contains(integer)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean eq(Set set, Integer integer) {
      boolean flag;
      if (!set.contains(integer)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static void drawChatPanel(
      DrawContext drawContext, ChatHudAccessor chatHudAccessor, int n, int n2, int n3, boolean flag, boolean flag2, float f, int n4, float f2
   ) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      float f3 = (float)chatHudAccessor.invokeGetChatScale();
      int scaledWindowHeight = drawContext.getScaledWindowHeight();
      drawContext.getMatrices().push();
      drawContext.getMatrices().scale(f3, f3, 1.0F);
      drawContext.getMatrices().translate(4.0F, 0.0F, 0.0F);
      int n5 = MathHelper.floor((float)(scaledWindowHeight - 40) / f3);
      int n6 = chatHudAccessor.invokeGetMessageIndex(chatHudAccessor.invokeToChatLineX((double)n2), chatHudAccessor.invokeToChatLineY((double)n3));
      double d = chatHudAccessor.getClient().options.getChatOpacity().getValue() * 0.9 + 0.1;
      double value = chatHudAccessor.getClient().options.getTextBackgroundOpacity().getValue();
      double value2 = chatHudAccessor.getClient().options.getChatLineSpacing().getValue();
      int n7 = chatHudAccessor.invokeGetLineHeight();
      int n8 = (int)Math.round(-8.0 * (value2 + 1.0) + 4.0 * value2);
      int[] visibleChatSize = getVisibleChatSize(chatHudAccessor, n, flag, flag2);
      int n9 = visibleChatSize[0];
      int n10 = visibleChatSize[1];
      if (backgroundAnimations == null) {
         backgroundAnimations = new ChatLineAnimations(200, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F);
      }

      if (f2 > 0.0F) {
         backgroundAnimations.animateBackground(200, (float)n10, (float)n9, 1.0F);
      } else {
         backgroundAnimations.animateBackground(200, 0.0F, 0.0F, 0.0F);
      }

      float backgroundWidth = backgroundAnimations.getBackgroundWidth();
      float backgroundHeight = backgroundAnimations.getBackgroundHeight();
      float f4 = backgroundAnimations.getBackgroundAlpha() * f2;
      if ((n9 > 0 || backgroundHeight > 0.1F) && f4 > 0.0F) {
         int n11 = (int)(255.0 * value * (double)f4);
         instance.beginFrame(74081765030516L, true, var5x -> drawChatBackground(instance, n5, backgroundHeight, backgroundWidth, n11, var5x));
      }

      float f5 = -4.0F;
      float f6 = (float)n5 - backgroundHeight + 3.0F;
      float f7 = backgroundWidth + 6.0F;
      float f8 = (float)n5 - 1.0F;
      int n12 = MathHelper.floor((f5 + 4.0F - 2.0F) * f3);
      int n13 = MathHelper.floor((f6 - 4.0F) * f3);
      int n14 = MathHelper.ceil((f7 + 4.0F + 2.0F) * f3);
      int n15 = MathHelper.ceil((f8 + 3.0F) * f3);
      drawContext.enableScissor(n12, n13, n14, n15);
      drawChatLines(drawContext, chatHudAccessor, n, flag, flag2, d, n7, n8, n5, n6, f, n4, f2, newLineSlideOffset);
      drawContext.disableScissor();
      drawContext.getMatrices().pop();
   }

   public static int[] getVisibleChatSize(ChatHudAccessor chatHudAccessor, int n, boolean flag, boolean flag2) {
      int n2 = 0;
      int n3 = 0;

      for (Visible visible : visibleLines) {
         int n4 = n - visible.addedTime();
         if (n4 < 200 || flag || !flag2) {
            n2 += chatHudAccessor.invokeGetLineHeight();
            int n5 = chatHudAccessor.getClient().textRenderer.getWidth(visible.content());
            if (n5 > n3) {
               n3 = n5;
            }
         }
      }

      return new int[]{n2, n3};
   }

   public static void renderCollapsedBackground(DrawContext drawContext, ChatHudAccessor chatHudAccessor, float f) {
      if (backgroundAnimations != null) {
         backgroundAnimations.animateBackground(200, 0.0F, 0.0F, 0.0F);
      }

      float f2 = (float)chatHudAccessor.invokeGetChatScale();
      int scaledWindowHeight = drawContext.getScaledWindowHeight();
      int n = MathHelper.floor((float)(scaledWindowHeight - 40) / f2);
      drawContext.getMatrices().push();
      drawContext.getMatrices().scale(f2, f2, 1.0F);
      drawContext.getMatrices().translate(4.0F, 0.0F, 0.0F);
      double value = chatHudAccessor.getClient().options.getTextBackgroundOpacity().getValue();
      if (backgroundAnimations != null) {
         float backgroundWidth = backgroundAnimations.getBackgroundWidth();
         float backgroundHeight = backgroundAnimations.getBackgroundHeight();
         float f3 = backgroundAnimations.getBackgroundAlpha() * f;
         if (f3 > 0.0F) {
            int n2 = (int)(255.0 * value * (double)f3);
            drawContext.fill(-4, n - (int)backgroundHeight, (int)backgroundWidth + 8, n, n2 << 24);
         }
      }

      drawContext.getMatrices().pop();
   }

   public static boolean isHashMissing2(Set set, Integer integer) {
      boolean flag;
      if (!set.contains(integer)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static void updateNewLineSlide(ChatHudAccessor chatHudAccessor, int n) {
      if (chatHudAccessor.getVisibleMessages().isEmpty()) {
         newLineSlideOffset = 0.0F;
         lastTopLineHash = Integer.MIN_VALUE;
      } else {
         Visible visible = chatHudAccessor.getVisibleMessages().get(0);
         int n2 = Objects.hash(visible.addedTime(), visible.content());
         if (lastTopLineHash != Integer.MIN_VALUE && n2 != lastTopLineHash && n == 0) {
            float[] fs = new float[]{0.22F, 1.0F, 0.36F, 1.0F};
            float f = (float)chatHudAccessor.invokeGetLineHeight();
            newLineSlideAnimation = new CubicBezierAnimation(fs, 180.0F, f, 0.0F, false);
         }

         lastTopLineHash = n2;
         if (newLineSlideAnimation != null && !newLineSlideAnimation.isFinished()) {
            newLineSlideOffset = newLineSlideAnimation.getCurrentValue();
         } else {
            newLineSlideOffset = 0.0F;
         }
      }
   }
}
