package dev.southside.gui.hud;

import cc.polyfrost.oneconfig.gui.animations.CubicBezier;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.animation.ChatLineAnimations;
import dev.southside.mixin.hud.ChatHudAccessor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.GuiMessage.Line;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public class ChatRenderer {
   private static final Minecraft minecraftClient = Minecraft.getInstance();
   private static final Map<Integer, ChatLineAnimations> lineAnimations = new HashMap<>();
   private static final Set<Integer> initializedLineHashes = new HashSet<>();
   private static final Map<Integer, Integer> lineCreationTicks = new HashMap<>();
   private static final List<Line> visibleLines = new ArrayList<>();
   private static int lastPruneTick = -1;
   private static ChatLineAnimations backgroundAnimations;
   private static ChatLineAnimations openStateAnimation;
   private static boolean chatOpen;
   private static CubicBezier scrollAnimation;
   private static int lastScroll;
   private static float smoothedScroll;
   private static CubicBezier newLineSlideAnimation;
   private static int lastTopLineHash = Integer.MIN_VALUE;
   private static float newLineSlideOffset;

   public static void renderChat(GuiGraphics context, int tick, int mouseX, int mouseY) {
      ChatHudAccessor chat = (ChatHudAccessor) minecraftClient.gui.getChat();
      if (chat.invokeIsChatHidden()) {
         return;
      }
      int visibleLineCount = chat.invokeGetVisibleLineCount();
      int messageCount = chat.getVisibleMessages().size();
      int scroll = chat.getScrolledLines();
      boolean focused = chat.invokeIsChatFocused();
      boolean canShowChat = focused || visibleLineCount > 0;
      if (chatOpen != canShowChat) {
         if (openStateAnimation == null) {
            openStateAnimation = new ChatLineAnimations(200, 0.0F, 0.0F, chatOpen ? 1.0F : 0.0F, 0.0F, 0.0F);
         }
         openStateAnimation.animateTo(200, 0.0F, 0.0F, canShowChat ? 1.0F : 0.0F);
         chatOpen = canShowChat;
      }

      if (lastScroll != scroll) {
         lastScroll = scroll;
         float start = scrollAnimation != null && !scrollAnimation.isFinished()
            ? scrollAnimation.get() : smoothedScroll;
         scrollAnimation = new CubicBezier(new float[]{0.25F, 0.01F, 0.25F, 1.0F}, 300.0F, start, (float) scroll, false);
      }
      float currentScroll = (float) scroll;
      if (scrollAnimation != null && !scrollAnimation.isFinished()) {
         currentScroll = scrollAnimation.get();
      }
      smoothedScroll = currentScroll;
      if (messageCount <= 0) {
         renderCollapsedBackground(context, chat, openStateAnimation == null ? 1.0F : openStateAnimation.getAlpha());
         return;
      }
      collectVisibleLines(chat, scroll, visibleLineCount);
      pruneStaleAnimations(chat, tick);
      registerNewLineAnimations(tick);
      updateNewLineSlide(chat, scroll);
      drawChatPanel(context, chat, tick, mouseX, mouseY, focused, canShowChat, currentScroll, visibleLineCount,
         openStateAnimation == null ? 1.0F : openStateAnimation.getAlpha());
   }

   private static void collectVisibleLines(ChatHudAccessor chat, int scroll, int visibleLineCount) {
      visibleLines.clear();
      int end = scroll + visibleLineCount;
      for (int index = scroll; index < Math.min(end, chat.getVisibleMessages().size()); index++) {
         if (index >= 0) {
            Line line = chat.getVisibleMessages().get(index);
            if (line != null) {
               visibleLines.add(line);
            }
         }
      }
   }

   private static void registerNewLineAnimations(int tick) {
      for (Line line : visibleLines) {
         int hash = Objects.hash(line.addedTime(), line.content());
         if (!initializedLineHashes.contains(hash)) {
            getOrCreateLineAnimation(hash, tick);
         }
      }
   }

   private static void pruneStaleAnimations(ChatHudAccessor chat, int tick) {
      if (lastPruneTick == tick) {
         return;
      }
      lastPruneTick = tick;
      List<Line> messages = chat.getVisibleMessages();
      if (messages.isEmpty()) {
         lineAnimations.clear();
         initializedLineHashes.clear();
         lineCreationTicks.clear();
         return;
      }
      Set<Integer> currentHashes = new HashSet<>(messages.size());
      for (Line line : messages) {
         if (line != null) {
            currentHashes.add(Objects.hash(line.addedTime(), line.content()));
         }
      }
      lineAnimations.keySet().removeIf(hash -> !currentHashes.contains(hash));
      initializedLineHashes.removeIf(hash -> !currentHashes.contains(hash));
      lineCreationTicks.keySet().removeIf(hash -> !currentHashes.contains(hash));
   }

   private static ChatLineAnimations getOrCreateLineAnimation(int hash, int tick) {
      ChatLineAnimations animation = lineAnimations.get(hash);
      if (animation != null) {
         return animation;
      }
      initializedLineHashes.add(hash);
      lineCreationTicks.put(hash, tick);
      animation = new ChatLineAnimations(800, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
      animation.animateTo(800, 0.0F, 0.0F, 1.0F);
      lineAnimations.put(hash, animation);
      return animation;
   }

   private static void drawChatPanel(GuiGraphics context, ChatHudAccessor chat, int tick, int mouseX, int mouseY,
      boolean focused, boolean limitMessageAge, float scroll, int visibleLineCount, float openAlpha) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      float scale = (float) chat.invokeGetChatScale();
      int windowHeight = context.guiHeight();
      context.pose().pushMatrix();
      context.pose().scale(scale, scale);
      context.pose().translate(4.0F, 0.0F);
      int bottom = Mth.floor((float) (windowHeight - 40) / scale);
      int hoveredLine = ChatHudLayout.invokeGetMessageIndex(chat, ChatHudLayout.invokeToChatLineX(chat, (double) mouseX), ChatHudLayout.invokeToChatLineY(chat, (double) mouseY));
      double chatOpacity = chat.getClient().options.chatOpacity().get() * 0.9 + 0.1;
      double backgroundOpacity = chat.getClient().options.textBackgroundOpacity().get();
      double spacing = chat.getClient().options.chatLineSpacing().get();
      int lineHeight = chat.invokeGetLineHeight();
      int textYOffset = (int) Math.round(-8.0 * (spacing + 1.0) + 4.0 * spacing);
      ChatSize size = measureVisibleChat(chat, tick, focused, limitMessageAge);
      if (backgroundAnimations == null) {
         backgroundAnimations = new ChatLineAnimations(200, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F);
      }
      if (openAlpha > 0.0F) {
         backgroundAnimations.animateBackground(200, (float) size.width(), (float) size.height(), 1.0F);
      } else {
         backgroundAnimations.animateBackground(200, 0.0F, 0.0F, 0.0F);
      }
      float width = backgroundAnimations.getBackgroundWidth();
      float height = backgroundAnimations.getBackgroundHeight();
      float alpha = backgroundAnimations.getBackgroundAlpha() * openAlpha;
      if ((size.height() > 0 || height > 0.1F) && alpha > 0.0F) {
         int opacity = (int) (255.0 * backgroundOpacity * (double) alpha);
         renderer.setupAndDraw(true, vg -> drawChatBackground(renderer, bottom, height, width, opacity, vg));
      }

      float left = -4.0F;
      float top = (float) bottom - height + 3.0F;
      float right = width + 6.0F;
      float lowerEdge = (float) bottom - 1.0F;
      int clipLeft = Mth.floor((left + 4.0F - 2.0F) * scale);
      int clipTop = Mth.floor((top - 4.0F) * scale);
      int clipRight = Mth.ceil((right + 4.0F + 2.0F) * scale);
      int clipBottom = Mth.ceil((lowerEdge + 3.0F) * scale);
      context.enableScissor(clipLeft, clipTop, clipRight, clipBottom);
      drawChatLines(context, chat, tick, focused, limitMessageAge, chatOpacity, lineHeight, textYOffset,
         bottom, hoveredLine, scroll, visibleLineCount, openAlpha, newLineSlideOffset);
      context.disableScissor();
      context.pose().popMatrix();
   }

   private static void drawChatLines(GuiGraphics context, ChatHudAccessor chat, int tick, boolean focused,
      boolean limitMessageAge, double chatOpacity, int lineHeight, int textYOffset, int bottom,
      int hoveredLine, float scroll, int visibleLineCount, float openAlpha, float slideOffset) {
      int first = Math.max(0, (int) Math.floor(scroll) - 1);
      int end = Math.min(chat.getVisibleMessages().size(), (int) Math.ceil(scroll) + visibleLineCount + 1);
      for (int index = first; index < end; index++) {
         Line line = chat.getVisibleMessages().get(index);
         if (line == null) {
            continue;
         }
         int age = tick - line.addedTime();
         int hash = Objects.hash(line.addedTime(), line.content());
         if (!(age < 200 || focused || !limitMessageAge)) {
            continue;
         }
         double ageOpacity = focused ? 1.0 : ChatHudLayout.invokeGetMessageOpacityMultiplier(age);
         int opacity = (int) (255.0 * ageOpacity * chatOpacity);
         if (opacity <= 3) {
            continue;
         }
         ChatLineAnimations animation = getOrCreateLineAnimation(hash, tick);
         if (animation.getAlphaTarget() < 0.999F) {
            animation.animateTo(800, 0.0F, 0.0F, 1.0F);
         }
         float animationAlpha = animation.getAlpha();
         float initialFade = Mth.clamp(((float) age + 1.0F) / 5.0F, 0.0F, 1.0F);
         float alpha = animationAlpha * openAlpha * initialFade;
         int textAlpha = (int) ((float) opacity * alpha);
         if (textAlpha <= 3) {
            continue;
         }
         float relativeIndex = (float) index - scroll;
         int lineY = bottom - (int) (relativeIndex * (float) lineHeight);
         int shiftedY = lineY + (int) slideOffset;
         int textY = shiftedY + textYOffset;
         GuiMessageTag indicator = line.tag();
         if (indicator != null) {
            int color = indicator.indicatorColor() & 16777215 | textAlpha << 24;
            context.fill(-4, shiftedY - lineHeight, -2, shiftedY, color);
            if (index == hoveredLine && indicator.icon() != null) {
               int indicatorX = ChatHudLayout.invokeGetIndicatorX(chat, line);
               ChatHudLayout.invokeDrawIndicatorIcon(chat, context, indicatorX, textY + 9, indicator.icon());
            }
         }
         context.drawString(chat.getClient().font, line.content(),
            (int) animation.getXOffset(), textY, 16777215 + (textAlpha << 24));
      }
   }

   private static ChatSize measureVisibleChat(ChatHudAccessor chat, int tick, boolean focused, boolean limitMessageAge) {
      int height = 0;
      int width = 0;
      for (Line line : visibleLines) {
         int age = tick - line.addedTime();
         if (age < 200 || focused || !limitMessageAge) {
            height += chat.invokeGetLineHeight();
            int lineWidth = chat.getClient().font.width(line.content());
            if (lineWidth > width) {
               width = lineWidth;
            }
         }
      }
      return new ChatSize(height, width);
   }

   private static void drawChatBackground(NanoVGHelper renderer, int bottom, float height, float width, int opacity, long vg) {
      renderer.drawRoundedRect(vg, -4.0F, (float) bottom - height, width + 10.0F, height + 2.0F, opacity << 24, 3.0F);
   }

   private static void renderCollapsedBackground(GuiGraphics context, ChatHudAccessor chat, float openAlpha) {
      if (backgroundAnimations != null) {
         backgroundAnimations.animateBackground(200, 0.0F, 0.0F, 0.0F);
      }
      float scale = (float) chat.invokeGetChatScale();
      int windowHeight = context.guiHeight();
      int bottom = Mth.floor((float) (windowHeight - 40) / scale);
      context.pose().pushMatrix();
      context.pose().scale(scale, scale);
      context.pose().translate(4.0F, 0.0F);
      double backgroundOpacity = chat.getClient().options.textBackgroundOpacity().get();
      if (backgroundAnimations != null) {
         float width = backgroundAnimations.getBackgroundWidth();
         float height = backgroundAnimations.getBackgroundHeight();
         float alpha = backgroundAnimations.getBackgroundAlpha() * openAlpha;
         if (alpha > 0.0F) {
            int opacity = (int) (255.0 * backgroundOpacity * (double) alpha);
            context.fill(-4, bottom - (int) height, (int) width + 8, bottom, opacity << 24);
         }
      }
      context.pose().popMatrix();
   }

   private static void updateNewLineSlide(ChatHudAccessor chat, int scroll) {
      if (chat.getVisibleMessages().isEmpty()) {
         newLineSlideOffset = 0.0F;
         lastTopLineHash = Integer.MIN_VALUE;
         return;
      }
      Line topLine = chat.getVisibleMessages().getFirst();
      int hash = Objects.hash(topLine.addedTime(), topLine.content());
      if (lastTopLineHash != Integer.MIN_VALUE && hash != lastTopLineHash && scroll == 0) {
         float lineHeight = (float) chat.invokeGetLineHeight();
         newLineSlideAnimation = new CubicBezier(new float[]{0.22F, 1.0F, 0.36F, 1.0F}, 180.0F, lineHeight, 0.0F, false);
      }
      lastTopLineHash = hash;
      newLineSlideOffset = newLineSlideAnimation != null && !newLineSlideAnimation.isFinished()
         ? newLineSlideAnimation.get() : 0.0F;
   }

   private record ChatSize(int height, int width) {
   }
}
