package dev.southside.module.impl.client;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.event.impl.KeyboardKeyPreEvent;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.gui.render.Font;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.util.anim.SmoothFloat;
import dev.southside.util.color.GradientUtil;
import dev.southside.util.render.NvgTexture;
import dev.southside.util.render.TextureCache;
import java.awt.Color;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import org.lwjgl.BufferUtils;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.opengl.GL11;

public class TabGUI extends Module {
   public TabGUI.TabGuiState can;
   public static float uiScale = 2.0F;

   public static MinecraftClient mc() {
      return Module.minecraftClient;
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      int selectedCategory = this.can.selectedCategory;
      TabGUI.TabGuiCategoryTab tabGuiCategoryTab = this.can.categories.get(selectedCategory);
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Category category = tabGuiCategoryTab.category;
      ModuleManager moduleManager2 = moduleManager;
      Category category2 = category;
      List list = moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInCategory(category2, var1x)).collect(Collectors.toCollection(java.util.ArrayList::new));
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.renderFrame(var5 -> this.can(instance, gameRendererRenderEvent, list, tabGuiCategoryTab, var5));
   }

   public static MinecraftClient can() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mc2() {
      return Module.minecraftClient;
   }

   public void can(NanoVGRenderer nanoVGRenderer, GameRendererRenderEvent gameRendererRenderEvent, List list, TabGUI.TabGuiCategoryTab tabGuiCategoryTab, long l) {
      this.can.categoryPanel.setBounds(uiScale * 5.0F, uiScale * 50.0F, uiScale * 75.0F, uiScale * (float)(this.can.categories.size() * 15));
      float f = uiScale * 5.0F;
      float f2 = uiScale * 50.0F;
      long l2 = 131403094619445L;
      float f3 = uiScale * 75.0F;
      float f4 = uiScale * (float)(this.can.categories.size() * 15);
      Color color = new Color(0, 0, 0, 30);
      float f5 = 0.0F;
      float f6 = 4.0F;
      float f7 = 4.0F;
      float f8 = f4;
      float f9 = f3;
      float f10 = f2;
      float f11 = f;
      nanoVGRenderer.drawRoundedGlowShadow(l, f11, f10, f9, f8, f7, f6, f5, color);
      this.can.categoryPanel.sampleAndDraw(l, gameRendererRenderEvent.getTickDelta());
      this.can.selectorY = this.can.selectorAnim.getEasedValue();
      f2 = uiScale * 5.0F;
      f3 = uiScale * (50.0F + this.can.selectorY);
      f4 = uiScale * 75.0F;
      Object[] objs = new Object[]{null, null, null, null, null, null, uiScale * 15.0F};
      objs[5] = f4;
      objs[4] = f3;
      objs[3] = f2;
      objs[2] = "slector.png";
      objs[1] = 35214641361117L;
      objs[0] = l;
      this.drawSelectorSprite(objs);
      int n = 0;

      for (TabGUI.TabGuiCategoryTab tabGuiCategoryTab2 : this.can.categories) {
         tabGuiCategoryTab2.highlightProgress = tabGuiCategoryTab2.tabAnimation.getEasedValue();
         nanoVGRenderer.drawTextLeftTop(
            l,
            tabGuiCategoryTab2.category.name(),
            uiScale * (5.0F + tabGuiCategoryTab2.highlightProgress + 5.5F),
            uiScale * (float)(50 + n * 15 + 5 + 3),
            Color.WHITE.getRGB(),
            20.0F,
            FontRegistry.jelloLight
         );
         n++;
      }

      if (this.can.moduleListOpen) {
         int n2 = list.size();
         float easedValue = tabGuiCategoryTab.moduleListAnimation.getEasedValue();
         int n3 = 0;
         if (n2 != 0) {
            this.can.modulePanel.setBounds(uiScale * 85.5F, uiScale * 50.0F, uiScale * 84.0F, uiScale * 15.0F * (float)list.size());
            float f12 = uiScale * 85.5F;
            float f13 = uiScale * 50.0F;
            long l3 = 131403094619445L;
            f2 = uiScale * 84.0F;
            f3 = uiScale * 15.0F * (float)list.size();
            Color color2 = new Color(0, 0, 0, 30);
            float f14 = 0.0F;
            float f15 = 4.0F;
            float f16 = 4.0F;
            float f17 = f3;
            float f18 = f2;
            float f19 = f13;
            float f20 = f12;
            nanoVGRenderer.drawRoundedGlowShadow(l, f20, f19, f18, f17, f16, f15, f14, color2);
            this.can.modulePanel.sampleAndDraw(l, gameRendererRenderEvent.getTickDelta());
            float f21 = uiScale * 85.0F;
            f2 = uiScale * (50.0F + easedValue);
            f3 = uiScale * 85.0F;
            Object[] objs2 = new Object[]{null, null, null, null, null, null, uiScale * 15.0F};
            objs2[5] = f3;
            objs2[4] = f2;
            objs2[3] = f21;
            objs2[2] = "slector.png";
            objs2[1] = 35214641361117L;
            objs2[0] = l;
            this.drawSelectorSprite(objs2);
         }

         for (Module module : (List<Module>)list) {
            TabGUI.TabModuleAnimation tabModuleAnimation = this.can.moduleAnimations.get(module);
            String displayName = module.getDisplayName();
            f = uiScale * (90.5F + tabModuleAnimation.offsetAnim.getEasedValue());
            float f22 = uiScale * (float)(50 + 15 * n3 + 5 + 3);
            NanoVGRenderer nanoVGRenderer2;
            long l4;
            String str;
            float f23;
            float f24;
            byte b;
            float f25;
            Font font;
            if (!(Boolean)module.enabledToggle.getValue()) {
               float f26 = 20.0F;
               byte b2 = -1;
               float f27 = f22;
               float f28 = f;
               String str2 = displayName;
               font = FontRegistry.jelloLight;
               f25 = f26;
               b = b2;
               f24 = f27;
               f23 = f28;
               str = str2;
               l4 = l;
               nanoVGRenderer2 = nanoVGRenderer;
            } else {
               font = FontRegistry.jelloMedium;
               f25 = 20.0F;
               b = -1;
               f24 = f22;
               f23 = f;
               str = displayName;
               l4 = l;
               nanoVGRenderer2 = nanoVGRenderer;
            }

            nanoVGRenderer2.drawTextLeftTop(l4, str, f23, f24, b, f25, font);
            n3++;
         }
      }
   }

   public static MinecraftClient mc3() {
      return Module.minecraftClient;
   }

   public void can(long l, NvgTexture nvgTexture, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
      float width = (float)nvgTexture.getWidth();
      float height = (float)nvgTexture.getHeight();
      float f9 = f3 / width;
      float f10 = f4 / height;
      float f11 = (f3 + f7) / width;
      float f12 = (f4 + f8) / height;
      float f13 = f11 - f9;
      float f14 = f12 - f10;
      NVGPaint nvgPaint = NVGPaint.calloc();
      NanoVG.nvgImagePattern(l, f, f2, f5, f6, 0.0F, nvgTexture.getImageHandle(), 1.0F, nvgPaint);
      FloatBuffer floatBuffer = nvgPaint.xform();
      float f15 = floatBuffer.get(0);
      float f16 = floatBuffer.get(1);
      float f17 = floatBuffer.get(2);
      float f18 = floatBuffer.get(3);
      float f19 = floatBuffer.get(4);
      float f20 = floatBuffer.get(5);
      floatBuffer.put(0, f13 * f15);
      floatBuffer.put(1, f14 * f16);
      floatBuffer.put(2, f13 * f17);
      floatBuffer.put(3, f14 * f18);
      floatBuffer.put(4, f13 * f19 + f9);
      floatBuffer.put(5, f14 * f20 + f10);
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgRect(l, f, f2, f5, f6);
      NanoVG.nvgFillPaint(l, nvgPaint);
      NanoVG.nvgFill(l);
      nvgPaint.free();
   }

   public static void can(AtomicBoolean atomicBoolean, TextureCache textureCache, String str, long l) {
      atomicBoolean.set(textureCache.loadImage(l, str, TabGUI.class));
   }

   public void drawSelectorSprite(Object[] objs) {
      long l = (Long)objs[0];
      String str = "slector.png";
      float f = (Float)objs[3];
      float f2 = (Float)objs[4];
      float f3 = (Float)objs[5];
      float f4 = (Float)objs[6];
      NanoVGRenderer instance = NanoVGRenderer.instance;
      TextureCache textureCache = TextureCache.ge;
      AtomicBoolean atomicBoolean = new AtomicBoolean(false);
      String str2 = "/assets/southside/textures/gui/hud/tabgui/" + str;
      instance.renderFrame(var3x -> can(atomicBoolean, textureCache, str2, var3x));
      if (atomicBoolean.get()) {
         NvgTexture image = textureCache.getImage(str2);
         float width = (float)image.getWidth();
         float height = (float)image.getHeight();
         this.can(l, image, f, f2, 0.0F, 0.0F, f3, f4, width, height);
      }
   }

   @EventTarget
   public void onKeyboardKeyPre(KeyboardKeyPreEvent keyboardKeyPreEvent) {
      if (keyboardKeyPreEvent.getKeyCode() == 265) {
         this.can.moveUp();
      }

      if (keyboardKeyPreEvent.getKeyCode() == 262) {
         this.can.moveRight();
      }

      if (keyboardKeyPreEvent.getKeyCode() == 264) {
         this.can.moveDown();
      }

      if (keyboardKeyPreEvent.getKeyCode() == 263) {
         this.can.moveLeft();
      }
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      this.can.categoryPanel.clampColors();
      this.can.modulePanel.clampColors();

      for (TabGUI.TabGuiCategoryTab tabGuiCategoryTab : this.can.categories) {
         boolean flag = tabGuiCategoryTab.equals(this.can.categories.get(this.can.selectedCategory));
         SmoothFloat smoothFloat;
         float f;
         if (!flag) {
            SmoothFloat tabAnimation = tabGuiCategoryTab.tabAnimation;
            f = 0.0F;
            smoothFloat = tabAnimation;
         } else {
            f = 7.0F;
            smoothFloat = tabGuiCategoryTab.tabAnimation;
         }

         smoothFloat.animateTo(f, -1.0);
      }

      this.can.selectorAnim.animateTo((float)(this.can.selectedCategory * 15), 3.0);
      int n = 0;
      int selectedCategory = this.can.selectedCategory;
      TabGUI.TabGuiCategoryTab tabGuiCategoryTab2 = this.can.categories.get(selectedCategory);
      tabGuiCategoryTab2.moduleListAnimation.animateTo((float)tabGuiCategoryTab2.selectedModuleIndex * 15.0F, 3.0);
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Category category = tabGuiCategoryTab2.category;
      ModuleManager moduleManager2 = moduleManager;
      Category category2 = category;

      for (Module module : (List<Module>)(List<?>)moduleManager2.modules
         .stream()
         .filter(var1x -> ModuleManager.isInCategory(category2, var1x))
         .collect(Collectors.toCollection(java.util.ArrayList::new))) {
         TabGUI.TabModuleAnimation tabModuleAnimation = this.can.moduleAnimations.get(module);
         if (n == tabGuiCategoryTab2.selectedModuleIndex) {
            tabModuleAnimation.offsetAnim.animateTo(5.0F, 3.0);
         } else {
            tabModuleAnimation.offsetAnim.animateTo(0.0F, 3.0);
         }

         n++;
      }
   }

   public void drawTabGuiTexture(long l, String str, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      TextureCache textureCache = TextureCache.ge;
      AtomicBoolean atomicBoolean = new AtomicBoolean(false);
      String str2 = "/assets/southside/textures/gui/hud/tabgui/" + str;
      instance.renderFrame(var3x -> loadTextureAsync(atomicBoolean, textureCache, str2, var3x));
      if (atomicBoolean.get()) {
         NvgTexture image = textureCache.getImage(str2);
         this.can(l, image, f, f2, f3, f4, f5, f6, f7, f8);
      }
   }

   public static MinecraftClient mc4() {
      return Module.minecraftClient;
   }

   public static MinecraftClient mc5() {
      return Module.minecraftClient;
   }

   public static void loadTextureAsync(AtomicBoolean atomicBoolean, TextureCache textureCache, String str, long l) {
      atomicBoolean.set(textureCache.loadImage(l, str, TabGUI.class));
   }

   @Override
   public void onEnable$k() {
      this.can = new TabGUI.TabGuiState();
   }

   public TabGUI() {
      super(Category.Client, "TabGUI", "Jello tab gui");
   }

   public static class BackdropSampler {
      public int topR;
      public int topG;
      public int topB;
      public int previousTopR;
      public int previousTopG;
      public int previousTopB;
      public int bottomR;
      public int bottomG;
      public int bottomB;
      public int previousBottomR;
      public int previousBottomG;
      public int previousBottomB;
      public int posX;
      public int posY;
      public int width;
      public int height;

      public void clampColors() {
         this.previousTopR = this.topR;
         this.previousTopG = this.topG;
         this.previousTopB = this.topB;
         this.previousBottomR = this.bottomR;
         this.previousBottomG = this.bottomG;
         this.previousBottomB = this.bottomB;
         this.topR = Math.min(this.topR, 255);
         this.topG = Math.min(this.topG, 255);
         this.topB = Math.min(this.topB, 255);
         this.topR = Math.max(this.topR, 0);
         this.topG = Math.max(this.topG, 0);
         this.topB = Math.max(this.topB, 0);
         this.bottomR = Math.min(this.bottomR, 255);
         this.bottomG = Math.min(this.bottomG, 255);
         this.bottomB = Math.min(this.bottomB, 255);
         this.bottomR = Math.max(this.bottomR, 0);
         this.bottomG = Math.max(this.bottomG, 0);
         this.bottomB = Math.max(this.bottomB, 0);
      }

      public void setBounds(float f, float f2, float f3, float f4) {
         this.posX = (int)f;
         this.posY = (int)f2;
         this.width = (int)f3;
         this.height = (int)f4;
      }

      public int lerpChannel(double d, double d2, float f) {
         return (int)(d * (double)f + d2 * (double)(1.0F - f));
      }

      public void sampleAndDraw(long l, float f) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         if (!(TabGUI.can().currentScreen instanceof ChatScreen)) {
            int n = Math.min(this.posX, TabGUI.mc4().getWindow().getFramebufferWidth());
            int n2 = Math.min(this.posY, TabGUI.mc5().getWindow().getFramebufferHeight());
            int n3 = Math.min(n + this.width, TabGUI.mc3().getWindow().getFramebufferWidth());
            int n4 = Math.min(n2 + this.height, TabGUI.mc2().getWindow().getFramebufferHeight());
            int n5 = n3 - n;
            int n6 = n4 - n2;
            IntBuffer intBuffer = BufferUtils.createIntBuffer(n5 * n6);
            GL11.glPixelStorei(3333, 1);
            GL11.glPixelStorei(3317, 1);
            GL11.glReadPixels(n, TabGUI.mc().getWindow().getFramebufferHeight() - n6 - n2, n5, n6, 32993, 33639, intBuffer);
            int n7 = intBuffer.get(n5 * n6 - 1);
            int n8 = intBuffer.get(n5 * (n6 - 1));
            int n9 = intBuffer.get(n5 - 1);
            int n10 = intBuffer.get(0);
            intBuffer.clear();
            Color color = GradientUtil.mixHalf(new Color(n7), new Color(n8));
            Color color2 = GradientUtil.mixHalf(new Color(n10), new Color(n9));
            this.bottomR = (int)((double)this.bottomR + (double)((color2.getRed() - this.bottomR) / 5) + 0.1);
            this.bottomG = (int)((double)this.bottomG + (double)((color2.getGreen() - this.bottomG) / 5) + 0.1);
            this.bottomB = (int)((double)this.bottomB + (double)((color2.getBlue() - this.bottomB) / 5) + 0.1);
            this.topR = (int)((double)this.topR + (double)((color.getRed() - this.topR) / 5) + 0.1);
            this.topG = (int)((double)this.topG + (double)((color.getGreen() - this.topG) / 5) + 0.1);
            this.topB = (int)((double)this.topB + (double)((color.getBlue() - this.topB) / 5) + 0.1);
         }

         int n11 = this.lerpChannel((double)this.topR, (double)this.previousTopR, f);
         int n12 = this.lerpChannel((double)this.topG, (double)this.previousTopG, f);
         int n13 = this.lerpChannel((double)this.topB, (double)this.previousTopB, f);
         int n14 = this.lerpChannel((double)this.bottomR, (double)this.previousBottomR, f);
         int n15 = this.lerpChannel((double)this.bottomG, (double)this.previousBottomG, f);
         int n16 = this.lerpChannel((double)this.bottomB, (double)this.previousBottomB, f);
         instance.fillRectGradient(
            l,
            (float)this.posX,
            (float)this.posY,
            (float)this.width,
            (float)this.height,
            new Color(n11, n12, n13, 255).getRGB(),
            new Color(n14, n15, n16, 255).getRGB(),
            NanoVGRenderer.GradientDirection.DOWN
         );
      }
   }

   public static class TabGuiCategoryList extends java.util.ArrayList<TabGUI.TabGuiCategoryTab> {
      public final TabGUI.TabGuiState model;

      TabGuiCategoryList(TabGUI.TabGuiState tabGuiState) {
         this.model = tabGuiState;
         this.add(new TabGUI.TabGuiCategoryTab(Category.Combat, 0));
         this.add(new TabGUI.TabGuiCategoryTab(Category.Misc, 1));
         this.add(new TabGUI.TabGuiCategoryTab(Category.Movement, 2));
         this.add(new TabGUI.TabGuiCategoryTab(Category.Player, 3));
         this.add(new TabGUI.TabGuiCategoryTab(Category.World, 4));
      }
   }

   public static class TabGuiCategoryTab {
      public final Category category;
      public final int index;
      public float highlightProgress;
      public SmoothFloat tabAnimation = new SmoothFloat(0.0F);
      public int selectedModuleIndex;
      public SmoothFloat moduleListAnimation = new SmoothFloat(0.0F);

      public TabGuiCategoryTab(Category category, int n) {
         this.category = category;
         this.index = n;
      }
   }

   public static class TabGuiState {
      public int selectedCategory;
      public boolean active = true;
      public float selectorY = 0.0F;
      public boolean moduleListOpen;
      public SmoothFloat selectorAnim = new SmoothFloat(0.0F);
      public final TabGUI.BackdropSampler categoryPanel = new TabGUI.BackdropSampler();
      public final TabGUI.BackdropSampler modulePanel = new TabGUI.BackdropSampler();
      public List<TabGUI.TabGuiCategoryTab> categories = new TabGUI.TabGuiCategoryList(this);
      public Map<Module, TabGUI.TabModuleAnimation> moduleAnimations = new TabGUI.TabModuleAnimationMap(this);

      public void moveUp() {
         if (this.active) {
            if (!this.moduleListOpen) {
               if (this.selectedCategory > 0) {
                  this.selectedCategory--;
               } else {
                  this.selectedCategory = this.categories.size() - 1;
               }
            } else if (this.categories.get(this.selectedCategory).selectedModuleIndex > 0) {
               this.categories.get(this.selectedCategory).selectedModuleIndex--;
            } else {
               TabGUI.TabGuiCategoryTab tabGuiCategoryTab = this.categories.get(this.selectedCategory);
               ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
               Category category = this.categories.get(this.selectedCategory).category;
               ModuleManager moduleManager2 = moduleManager;
               Category category2 = category;
               tabGuiCategoryTab.selectedModuleIndex = moduleManager2.modules
                     .stream()
                     .filter(var1 -> ModuleManager.isInCategory(category2, var1))
                     .collect(Collectors.toCollection(java.util.ArrayList::new))
                     .size()
                  - 1;
            }
         }
      }

      public void moveRight() {
         if (this.active) {
            if (!this.moduleListOpen) {
               this.moduleListOpen = true;
               int selectedCategory = this.selectedCategory;
               TabGUI.TabGuiCategoryTab tabGuiCategoryTab = this.categories.get(selectedCategory);
               tabGuiCategoryTab.selectedModuleIndex = 0;
            } else {
               ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
               Category category = this.categories.get(this.selectedCategory).category;
               ModuleManager moduleManager2 = moduleManager;
               Category category2 = category;
               if (!moduleManager2.modules
                  .stream()
                  .filter(var1 -> ModuleManager.isInCategory(category2, var1))
                  .collect(Collectors.toCollection(java.util.ArrayList::new))
                  .isEmpty()) {
                  moduleManager = Southside.INSTANCE.getModuleManager();
                  Category category3 = this.categories.get(this.selectedCategory).category;
                  moduleManager2 = moduleManager;
                  Category category4 = category3;
                  Module module = moduleManager2.modules
                     .stream()
                     .filter(var1 -> ModuleManager.isInCategory(category4, var1))
                     .collect(Collectors.toCollection(java.util.ArrayList::new))
                     .get(this.categories.get(this.selectedCategory).selectedModuleIndex);
                  Module module2;
                  boolean flag;
                  if ((Boolean)module.enabledToggle.getValue()) {
                     flag = false;
                     module2 = module;
                  } else {
                     flag = true;
                     module2 = module;
                  }

                  module2.setEnabledSilently(flag);
               }
            }
         }
      }

      public void moveDown() {
         if (this.active) {
            if (!this.moduleListOpen) {
               if (this.selectedCategory < this.categories.size() - 1) {
                  this.selectedCategory++;
               } else {
                  this.selectedCategory = 0;
               }
            } else {
               int n = this.categories.get(this.selectedCategory).selectedModuleIndex;
               ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
               Category category = this.categories.get(this.selectedCategory).category;
               ModuleManager moduleManager2 = moduleManager;
               Category category2 = category;
               if (n
                  < moduleManager2.modules
                        .stream()
                        .filter(var1 -> ModuleManager.isInCategory(category2, var1))
                        .collect(Collectors.toCollection(java.util.ArrayList::new))
                        .size()
                     - 1) {
                  this.categories.get(this.selectedCategory).selectedModuleIndex++;
               } else {
                  this.categories.get(this.selectedCategory).selectedModuleIndex = 0;
               }
            }
         }
      }

      public void moveLeft() {
         if (this.active && this.moduleListOpen) {
            this.moduleListOpen = false;
         }
      }
   }

   public static class TabModuleAnimation {
      public SmoothFloat offsetAnim = new SmoothFloat(0.0F);
   }

   public static class TabModuleAnimationMap extends HashMap<Module, TabGUI.TabModuleAnimation> {
      public final TabGUI.TabGuiState state;

      TabModuleAnimationMap(TabGUI.TabGuiState tabGuiState) {
         this.state = tabGuiState;

         for (Module module : Southside.INSTANCE.getModuleManager().getConfigModules()) {
            this.put(module, new TabGUI.TabModuleAnimation());
         }
      }
   }
}
