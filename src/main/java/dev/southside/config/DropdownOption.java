package dev.southside.config;

import dev.southside.data.ColorPalette;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.EaseOutQuadAnimation;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import dev.southside.gui.widget.TextInputWidget;
import dev.southside.util.ClientPlatform;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import dev.southside.util.render.SvgIcons;
import java.awt.Color;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class DropdownOption extends Option {
   public final String[] options;
   public final List<String> filteredOptions;
   public final AnimatedPalette backgroundColor = new AnimatedPalette(61111935540575L, ColorPalette.secondary);
   public final AnimatedPalette expandButtonColor = new AnimatedPalette(61111935540575L, new ColorPalette(-15445300, -15112193, 30997326182528L, -15112193));
   public final AnimatedPalette scrollbarColor = new AnimatedPalette(new ColorPalette(-868795579, -13157563, 30997326182528L, -13157563), 200);
   public final TextInputWidget searchField;
   public boolean open = false;
   public Rect savedScissor = null;
   public Animation scrollAnimation = null;
   public float scrollOffset = 0.0F;
   public long lastScrollTime = 0L;
   public boolean mouseDown = false;
   public boolean draggingScrollbar = false;
   public float dragStartMouseY = 0.0F;
   public float animatedScrollOffset = 0.0F;
   public RenderContext graphics;

   public DropdownOption(Field field, Object obj, String str, String str2, String str3, String str4, int n, String[] strs) {
      super(field, obj, str, str2, str3, str4, n);
      this.options = strs;
      this.filteredOptions = new ArrayList<>(strs.length);
      this.filteredOptions.addAll(Arrays.asList(strs));
      short s;
      if (n != 1) {
         s = 640;
      } else {
         s = 256;
      }

      float f = 12.0F;
      SvgIcon searchIcon = SvgIcons.searchIcon;
      String str5 = "Search...";
      boolean flag = false;
      boolean flag2 = false;
      byte b = 32;
      this.searchField = new TextInputWidget(s, b, str5, flag2, flag, searchIcon, f);
   }

   @Override
   public void renderOverlay(long l, int n, int n2, RenderContext renderContext) {
      super.renderOverlay(l, n, n2, renderContext);
      if (!this.open) {
         this.resetState(false);
      } else {
         if (this.draggingScrollbar) {
            renderContext.pushFullScreenRegion();
         }

         NanoVGRenderer instance = NanoVGRenderer.instance;
         boolean flag;
         if (this.layoutColumn == 1) {
            flag = renderContext.isMouseOver((float)(n + 224), (float)n2, 256.0F, 32.0F, true);
         } else {
            flag = renderContext.isMouseOver((float)(n + 352), (float)n2, 640.0F, 32.0F, true);
         }

         this.searchField.setFocused(this.filteredOptions.isEmpty());
         if (flag && ClientPlatform.getMouseInput().isLeftButtonDown()) {
            instance.setAlpha(l, 0.8F);
         }

         if (this.layoutColumn == 1) {
            this.searchField.draw(l, 4616839855180L, (float)(n + 224), (float)n2, renderContext);
         } else {
            this.searchField.draw(l, 4616839855180L, (float)(n + 352), (float)n2, renderContext);
         }

         if (!this.filteredOptions.isEmpty()) {
            if (this.layoutColumn == 1) {
               instance.setAlpha(l, 1.0F);
               instance.drawRoundedRect(
                  l,
                  (float)(n + 224),
                  (float)(n2 + 40),
                  256.0F,
                  51467338689617L,
                  (float)(Math.min(this.filteredOptions.size(), 10) * 32 + 8),
                  -14539994,
                  12.0F
               );
               instance.drawRoundedOutline(
                  l,
                  (float)(n + 223),
                  (float)(n2 + 39),
                  258.0F,
                  82259409755868L,
                  (float)(Math.min(this.filteredOptions.size(), 10) * 32 + 10),
                  new Color(204, 204, 204, 77).getRGB(),
                  12.0F,
                  1.0F
               );
               ScissorStack instance2 = ScissorStack.instance;
               Rect rect = null;
               if (this.filteredOptions.size() > 10) {
                  rect = instance2.pushScissor(l, (float)(n + 224), 123779087867067L, (float)(n2 + 40), 256.0F, 328.0F);
               }

               float f = (float)(Math.min(this.filteredOptions.size(), 10) * 32 + 8);
               boolean flag2 = renderContext.isMouseOver((float)(n + 224), (float)(n2 + 40), 256.0F, f, true);
               if (this.open && flag2) {
                  renderContext.lockScroll();
               }

               float f2;
               if (this.scrollAnimation != null) {
                  f2 = this.scrollAnimation.getCurrentValue();
               } else {
                  f2 = this.scrollOffset;
               }

               this.animatedScrollOffset = f2;
               float f3 = (float)(this.filteredOptions.size() * 32 + 8);
               float f4 = f / f3 * f;
               float scrollDelta = (float)renderContext.getScrollDelta(true);
               if (scrollDelta != 0.0F) {
                  this.scrollOffset += scrollDelta;
                  if (this.scrollOffset > 0.0F) {
                     this.scrollOffset = 0.0F;
                  } else if (this.scrollOffset < -f3 + f) {
                     this.scrollOffset = -f3 + f;
                  }

                  this.scrollAnimation = new EaseOutQuadAnimation(150, this.animatedScrollOffset, 1063699738154L, this.scrollOffset, false);
                  this.lastScrollTime = System.currentTimeMillis();
               } else if (this.scrollAnimation != null && this.scrollAnimation.isFinished()) {
                  this.scrollAnimation = null;
               }

               float animatedScrollOffset = (float)(n2 + 44) + this.animatedScrollOffset;

               for (String str : this.filteredOptions) {
                  int n3 = -855638017;
                  boolean flag3 = renderContext.isMouseOver((float)(n + 224), animatedScrollOffset, 252.0F, 32.0F, true);
                  if (flag3 && ClientPlatform.getMouseInput().isLeftButtonDown()) {
                     instance.drawRoundedRect(l, (float)(n + 228), animatedScrollOffset + 2.0F, 248.0F, 51467338689617L, 28.0F, -871217230, 8.0F);
                  } else if (flag3) {
                     instance.drawRoundedRect(l, (float)(n + 228), animatedScrollOffset + 2.0F, 248.0F, 51467338689617L, 28.0F, -15579214, 8.0F);
                     n3 = -1;
                  }

                  if (flag3) {
                     RenderContext renderContext2;
                     boolean flag4;
                     if (this.draggingScrollbar) {
                        flag4 = false;
                        renderContext2 = renderContext;
                     } else {
                        flag4 = true;
                        renderContext2 = renderContext;
                     }

                     if (renderContext2.canClick(flag4)) {
                        try {
                           Integer integer = Arrays.asList(this.options).indexOf(str);
                           this.writeFieldValue(integer);
                        } catch (IllegalAccessException illegalAccessException) {
                        }

                        this.open = false;
                        this.backgroundColor.setPalette(ColorPalette.secondary);
                        renderContext.unlockScroll();
                        if (this.savedScissor != null && !this.draggingScrollbar) {
                           renderContext.popRegion(this.savedScissor);
                        }
                     }
                  }

                  instance.drawTextLeftTop(l, str, (float)(n + 240), animatedScrollOffset + 18.0F, n3, 14.0F, FontRegistry.defaultFont);
                  animatedScrollOffset += 32.0F;
               }

               if (rect != null) {
                  instance2.removeScissor(l, rect);
               }

               if (this.draggingScrollbar && renderContext.canClick(true)) {
                  this.draggingScrollbar = false;
                  renderContext.clearRegions();
               }

               if (!(f4 >= f)) {
                  float f5 = this.animatedScrollOffset / f3 * (f - 8.0F) - 45.0F;
                  boolean flag5 = ClientPlatform.getMouseInput().isLeftButtonDown();
                  boolean flag6 = renderContext.isMouseOver((float)(n + 476), (float)n2 - f5, 12.0F, (float)((int)f4 - 5), true);
                  boolean flag7;
                  if (System.currentTimeMillis() - this.lastScrollTime < 1000L) {
                     flag7 = true;
                  } else {
                     flag7 = false;
                  }

                  if (flag6 && flag5 && !this.mouseDown) {
                     this.dragStartMouseY = renderContext.getMouseY();
                     this.draggingScrollbar = true;
                  }

                  this.mouseDown = flag5;
                  if (this.draggingScrollbar) {
                     this.scrollOffset = -(renderContext.getMouseY() - this.dragStartMouseY) * f3 / f;
                     if (this.scrollOffset > 0.0F) {
                        this.scrollOffset = 0.0F;
                     } else if (this.scrollOffset < -f3 + f) {
                        this.scrollOffset = -f3 + f;
                     }

                     this.scrollAnimation = new EaseOutQuadAnimation(150, this.animatedScrollOffset, 1063699738154L, this.scrollOffset, false);
                  }

                  NanoVGRenderer nanoVGRenderer;
                  long l2;
                  float f6;
                  float f7;
                  float f8;
                  float f9;
                  AnimatedPalette animatedPalette;
                  boolean flag8;
                  label244: {
                     float f10 = (float)(n + 476);
                     float f11 = (float)n2 - f5;
                     float f12 = f4 - 5.0F;
                     NanoVGRenderer nanoVGRenderer2;
                     long l3;
                     float f13;
                     float f14;
                     float f15;
                     float f16;
                     AnimatedPalette animatedPalette2;
                     if (flag6) {
                        animatedPalette2 = this.scrollbarColor;
                        f16 = f12;
                        f15 = 4.0F;
                        f14 = f11;
                        f13 = f10;
                        l3 = l;
                        nanoVGRenderer2 = NanoVGRenderer.instance;
                     } else {
                        if (!flag7) {
                           AnimatedPalette scrollbarColor = this.scrollbarColor;
                           float f17 = f12;
                           float f18 = 4.0F;
                           float f19 = f11;
                           float f20 = f10;
                           NanoVGRenderer instance3 = NanoVGRenderer.instance;
                           flag8 = false;
                           animatedPalette = scrollbarColor;
                           f9 = f17;
                           f8 = f18;
                           f7 = f19;
                           f6 = f20;
                           l2 = l;
                           nanoVGRenderer = instance3;
                           break label244;
                        }

                        animatedPalette2 = this.scrollbarColor;
                        f16 = f12;
                        f15 = 4.0F;
                        f14 = f11;
                        f13 = f10;
                        l3 = l;
                        nanoVGRenderer2 = NanoVGRenderer.instance;
                     }

                     flag8 = true;
                     animatedPalette = animatedPalette2;
                     f9 = f16;
                     f8 = f15;
                     f7 = f14;
                     f6 = f13;
                     l2 = l3;
                     nanoVGRenderer = nanoVGRenderer2;
                  }

                  int stateColor = animatedPalette.getStateColor(flag8, this.draggingScrollbar);
                  float f21 = 4.0F;
                  int n4 = stateColor;
                  nanoVGRenderer.drawRoundedRect(l2, f6, f7, f8, 51467338689617L, f9, n4, f21);
               }

               if (flag2 && this.open) {
                  renderContext.lockScroll();
               }
            } else {
               instance.setAlpha(l, 1.0F);
               instance.drawRoundedRect(
                  l,
                  (float)(n + 352),
                  (float)(n2 + 40),
                  640.0F,
                  51467338689617L,
                  (float)(Math.min(this.filteredOptions.size(), 10) * 32 + 8),
                  -14539994,
                  12.0F
               );
               instance.drawRoundedOutline(
                  l,
                  (float)(n + 351),
                  (float)(n2 + 39),
                  642.0F,
                  82259409755868L,
                  (float)(Math.min(this.filteredOptions.size(), 10) * 32 + 10),
                  new Color(204, 204, 204, 77).getRGB(),
                  12.0F,
                  1.0F
               );
               ScissorStack instance4 = ScissorStack.instance;
               Rect rect2 = null;
               if (this.filteredOptions.size() > 10) {
                  rect2 = instance4.pushScissor(l, (float)(n + 352), 123779087867067L, (float)(n2 + 40), 640.0F, 328.0F);
               }

               float f22 = (float)(Math.min(this.filteredOptions.size(), 10) * 32 + 8);
               boolean flag9 = renderContext.isMouseOver((float)(n + 352), (float)(n2 + 40), 640.0F, f22, true);
               if (this.open && flag9) {
                  renderContext.lockScroll();
               }

               float f23;
               if (this.scrollAnimation != null) {
                  f23 = this.scrollAnimation.getCurrentValue();
               } else {
                  f23 = this.scrollOffset;
               }

               this.animatedScrollOffset = f23;
               float f24 = (float)(this.filteredOptions.size() * 32 + 8);
               float f25 = f22 / f24 * f22;
               float scrollDelta2 = (float)renderContext.getScrollDelta(true);
               if (scrollDelta2 != 0.0F) {
                  this.scrollOffset += scrollDelta2;
                  if (this.scrollOffset > 0.0F) {
                     this.scrollOffset = 0.0F;
                  } else if (this.scrollOffset < -f24 + f22) {
                     this.scrollOffset = -f24 + f22;
                  }

                  this.scrollAnimation = new EaseOutQuadAnimation(150, this.animatedScrollOffset, 1063699738154L, this.scrollOffset, false);
                  this.lastScrollTime = System.currentTimeMillis();
               } else if (this.scrollAnimation != null && this.scrollAnimation.isFinished()) {
                  this.scrollAnimation = null;
               }

               float animatedScrollOffset2 = (float)(n2 + 44) + this.animatedScrollOffset;

               for (String str2 : this.filteredOptions) {
                  int n5 = -855638017;
                  boolean flag10 = renderContext.isMouseOver((float)(n + 352), animatedScrollOffset2, 640.0F, 36.0F, true);
                  if (flag10 && ClientPlatform.getMouseInput().isLeftButtonDown()) {
                     instance.drawRoundedRect(l, (float)(n + 356), animatedScrollOffset2 + 2.0F, 632.0F, 51467338689617L, 28.0F, -871217230, 8.0F);
                  } else if (flag10) {
                     instance.drawRoundedRect(l, (float)(n + 356), animatedScrollOffset2 + 2.0F, 632.0F, 51467338689617L, 28.0F, -15579214, 8.0F);
                     n5 = -1;
                  }

                  instance.drawTextLeftTop(l, str2, (float)(n + 368), animatedScrollOffset2 + 18.0F, n5, 14.0F, FontRegistry.defaultFont);
                  if (flag10) {
                     RenderContext renderContext3;
                     boolean flag11;
                     if (this.draggingScrollbar) {
                        flag11 = false;
                        renderContext3 = renderContext;
                     } else {
                        flag11 = true;
                        renderContext3 = renderContext;
                     }

                     if (renderContext3.canClick(flag11)) {
                        try {
                           Integer integer2 = Arrays.asList(this.options).indexOf(str2);
                           this.writeFieldValue(integer2);
                        } catch (IllegalAccessException illegalAccessException2) {
                        }

                        this.open = false;
                        this.backgroundColor.setPalette(ColorPalette.secondary);
                        renderContext.unlockScroll();
                        if (this.savedScissor != null && !this.draggingScrollbar) {
                           renderContext.popRegion(this.savedScissor);
                        }
                     }
                  }

                  animatedScrollOffset2 += 32.0F;
               }

               if (rect2 != null) {
                  instance4.removeScissor(l, rect2);
               }

               if (this.draggingScrollbar && renderContext.canClick(true)) {
                  this.draggingScrollbar = false;
                  renderContext.clearRegions();
               }

               if (!(f25 >= f22)) {
                  float f26 = this.animatedScrollOffset / f24 * (f22 - 8.0F) - 45.0F;
                  boolean flag12 = ClientPlatform.getMouseInput().isLeftButtonDown();
                  boolean flag13 = renderContext.isMouseOver((float)(n + 988), (float)n2 - f26, 12.0F, (float)((int)f25 - 5), true);
                  boolean flag14;
                  if (System.currentTimeMillis() - this.lastScrollTime < 1000L) {
                     flag14 = true;
                  } else {
                     flag14 = false;
                  }

                  if (flag13 && flag12 && !this.mouseDown) {
                     this.dragStartMouseY = renderContext.getMouseY();
                     this.draggingScrollbar = true;
                  }

                  this.mouseDown = flag12;
                  if (this.draggingScrollbar) {
                     this.scrollOffset = -(renderContext.getMouseY() - this.dragStartMouseY) * f24 / f22;
                     if (this.scrollOffset > 0.0F) {
                        this.scrollOffset = 0.0F;
                     } else if (this.scrollOffset < -f24 + f22) {
                        this.scrollOffset = -f24 + f22;
                     }

                     this.scrollAnimation = new EaseOutQuadAnimation(150, this.animatedScrollOffset, 1063699738154L, this.scrollOffset, false);
                  }

                  NanoVGRenderer nanoVGRenderer3;
                  long l4;
                  float f27;
                  float f28;
                  float f29;
                  float f30;
                  AnimatedPalette animatedPalette3;
                  boolean flag15;
                  label273: {
                     float f31 = (float)(n + 988);
                     float f32 = (float)n2 - f26;
                     float f33 = f25 - 5.0F;
                     NanoVGRenderer nanoVGRenderer4;
                     long l5;
                     float f34;
                     float f35;
                     float f36;
                     float f37;
                     AnimatedPalette animatedPalette4;
                     if (flag13) {
                        animatedPalette4 = this.scrollbarColor;
                        f37 = f33;
                        f36 = 4.0F;
                        f35 = f32;
                        f34 = f31;
                        l5 = l;
                        nanoVGRenderer4 = NanoVGRenderer.instance;
                     } else {
                        if (!flag14) {
                           AnimatedPalette scrollbarColor2 = this.scrollbarColor;
                           float f38 = f33;
                           float f39 = 4.0F;
                           float f40 = f32;
                           float f41 = f31;
                           NanoVGRenderer instance5 = NanoVGRenderer.instance;
                           flag15 = false;
                           animatedPalette3 = scrollbarColor2;
                           f30 = f38;
                           f29 = f39;
                           f28 = f40;
                           f27 = f41;
                           l4 = l;
                           nanoVGRenderer3 = instance5;
                           break label273;
                        }

                        animatedPalette4 = this.scrollbarColor;
                        f37 = f33;
                        f36 = 4.0F;
                        f35 = f32;
                        f34 = f31;
                        l5 = l;
                        nanoVGRenderer4 = NanoVGRenderer.instance;
                     }

                     flag15 = true;
                     animatedPalette3 = animatedPalette4;
                     f30 = f37;
                     f29 = f36;
                     f28 = f35;
                     f27 = f34;
                     l4 = l5;
                     nanoVGRenderer3 = nanoVGRenderer4;
                  }

                  int stateColor2 = animatedPalette3.getStateColor(flag15, this.draggingScrollbar);
                  float f42 = 4.0F;
                  int n6 = stateColor2;
                  nanoVGRenderer3.drawRoundedRect(l4, f27, f28, f29, 51467338689617L, f30, n6, f42);
               }

               if (flag9 && this.open) {
                  renderContext.lockScroll();
               }
            }

            instance.setAlpha(l, 1.0F);
         }
      }
   }

   @Override
   public void renderWidget(long l, int n, int n2, RenderContext renderContext) {
      this.graphics = renderContext;
      NanoVGRenderer instance = NanoVGRenderer.instance;
      if (!this.isConditionMet()) {
         instance.setAlpha(l, 0.5F);
      }

      instance.drawTextLeftTop(l, this.displayName, (float)n, (float)(n2 + 16), this.textColor, 14.0F, FontRegistry.defaultFont);
      boolean flag;
      if (this.layoutColumn == 1) {
         boolean flag2;
         if (renderContext.isMouseOverDirect((float)(n + 224), (float)n2, 19324751501460L, 256.0F, 32.0F) && this.isConditionMet()) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         flag = flag2;
      } else {
         boolean flag3;
         if (renderContext.isMouseOverDirect((float)(n + 352), (float)n2, 19324751501460L, 640.0F, 32.0F) && this.isConditionMet()) {
            flag3 = true;
         } else {
            flag3 = false;
         }

         flag = flag3;
      }

      label155: {
         if (!flag || !renderContext.isClickReady()) {
            if (!this.open) {
               break label155;
            }

            RenderContext renderContext2;
            boolean flag4;
            if (this.draggingScrollbar) {
               flag4 = false;
               renderContext2 = renderContext;
            } else {
               flag4 = true;
               renderContext2 = renderContext;
            }

            if (!renderContext2.canClick(flag4)
               || (this.layoutColumn != 1 || renderContext.isMouseOver((float)(n + 224), (float)(n2 + 40), 256.0F, (float)(this.filteredOptions.size() * 32), true))
                  && (
                     this.layoutColumn != 2
                        || renderContext.isMouseOver((float)(n + 352), (float)(n2 + 40), 640.0F, (float)(this.filteredOptions.size() * 32), true)
                  )) {
               break label155;
            }
         }

         boolean flag5;
         if (this.open) {
            flag5 = false;
         } else {
            flag5 = true;
         }

         this.open = flag5;
         if (!this.open) {
            renderContext.unlockScroll();
            renderContext.clearRegions();
            if (this.savedScissor != null) {
               renderContext.popRegion(this.savedScissor);
            }
         } else {
            this.savedScissor = renderContext.pushFullScreenRegion();
            this.searchField.onClick(42436412329213L);
            this.filteredOptions.clear();

            for (String str : this.options) {
               if (str.toLowerCase(Locale.ENGLISH).contains(this.searchField.getText().toLowerCase(Locale.ENGLISH))) {
                  this.filteredOptions.add(str);
               }
            }
         }

         AnimatedPalette animatedPalette;
         ColorPalette colorPalette;
         if (!this.open) {
            AnimatedPalette backgroundColor = this.backgroundColor;
            colorPalette = ColorPalette.secondary;
            animatedPalette = backgroundColor;
         } else {
            colorPalette = ColorPalette.primary;
            animatedPalette = this.backgroundColor;
         }

         animatedPalette.setPalette(colorPalette);
      }

      if (!this.open) {
         int n3 = 0;

         try {
            n3 = (Integer)this.readFieldValue();
         } catch (IllegalAccessException illegalAccessException) {
         }

         if (flag && ClientPlatform.getMouseInput().isLeftButtonDown()) {
            instance.setAlpha(l, 0.8F);
         }

         if (this.layoutColumn == 1) {
            NanoVGRenderer nanoVGRenderer;
            long l2;
            float f;
            float f2;
            float f3;
            float f4;
            AnimatedPalette animatedPalette2;
            boolean flag6;
            boolean flag7;
            label96: {
               float f5 = (float)(n + 224);
               float f6 = (float)n2;
               AnimatedPalette backgroundColor2 = this.backgroundColor;
               NanoVGRenderer nanoVGRenderer2;
               long l3;
               float f7;
               float f8;
               float f9;
               float f10;
               AnimatedPalette animatedPalette3;
               boolean flag8;
               if (!flag) {
                  flag8 = flag;
                  animatedPalette3 = this.backgroundColor;
                  f10 = 32.0F;
                  f9 = 256.0F;
                  f8 = f6;
                  f7 = f5;
                  l3 = l;
                  nanoVGRenderer2 = instance;
               } else {
                  if (ClientPlatform.getMouseInput().isLeftButtonDown()) {
                     flag7 = true;
                     flag6 = flag;
                     animatedPalette2 = backgroundColor2;
                     f4 = 32.0F;
                     f3 = 256.0F;
                     f2 = f6;
                     f = f5;
                     l2 = l;
                     nanoVGRenderer = instance;
                     break label96;
                  }

                  flag8 = flag;
                  animatedPalette3 = backgroundColor2;
                  f10 = 32.0F;
                  f9 = 256.0F;
                  f8 = f6;
                  f7 = f5;
                  l3 = l;
                  nanoVGRenderer2 = instance;
               }

               flag7 = false;
               flag6 = flag8;
               animatedPalette2 = animatedPalette3;
               f4 = f10;
               f3 = f9;
               f2 = f8;
               f = f7;
               l2 = l3;
               nanoVGRenderer = nanoVGRenderer2;
            }

            int stateColor = animatedPalette2.getStateColor(flag6, flag7);
            float f11 = 12.0F;
            int n4 = stateColor;
            nanoVGRenderer.drawRoundedRect(l2, f, f2, f3, 51467338689617L, f4, n4, f11);
            instance.drawTextLeftTop(l, this.options[n3], (float)(n + 236), (float)(n2 + 16), -855638017, 14.0F, FontRegistry.defaultFont);
            instance.drawRoundedRect(
               l, (float)(n + 452), (float)(n2 + 4), 24.0F, 51467338689617L, 24.0F, this.expandButtonColor.getStateColor(flag, false), 8.0F
            );
            instance.drawSvgIcon(l, SvgIcons.alj, (float)(n + 452), (float)(n2 + 4), 24.0F, 24.0F);
         } else {
            NanoVGRenderer nanoVGRenderer3;
            long l4;
            float f12;
            float f13;
            float f14;
            float f15;
            AnimatedPalette animatedPalette4;
            boolean flag9;
            boolean flag10;
            label90: {
               float f16 = (float)(n + 352);
               float f17 = (float)n2;
               AnimatedPalette backgroundColor3 = this.backgroundColor;
               NanoVGRenderer nanoVGRenderer4;
               long l5;
               float f18;
               float f19;
               float f20;
               float f21;
               AnimatedPalette animatedPalette5;
               boolean flag11;
               if (!flag) {
                  flag11 = flag;
                  animatedPalette5 = this.backgroundColor;
                  f21 = 32.0F;
                  f20 = 640.0F;
                  f19 = f17;
                  f18 = f16;
                  l5 = l;
                  nanoVGRenderer4 = instance;
               } else {
                  if (ClientPlatform.getMouseInput().isLeftButtonDown()) {
                     flag10 = true;
                     flag9 = flag;
                     animatedPalette4 = backgroundColor3;
                     f15 = 32.0F;
                     f14 = 640.0F;
                     f13 = f17;
                     f12 = f16;
                     l4 = l;
                     nanoVGRenderer3 = instance;
                     break label90;
                  }

                  flag11 = flag;
                  animatedPalette5 = backgroundColor3;
                  f21 = 32.0F;
                  f20 = 640.0F;
                  f19 = f17;
                  f18 = f16;
                  l5 = l;
                  nanoVGRenderer4 = instance;
               }

               flag10 = false;
               flag9 = flag11;
               animatedPalette4 = animatedPalette5;
               f15 = f21;
               f14 = f20;
               f13 = f19;
               f12 = f18;
               l4 = l5;
               nanoVGRenderer3 = nanoVGRenderer4;
            }

            int stateColor2 = animatedPalette4.getStateColor(flag9, flag10);
            float f22 = 12.0F;
            int n5 = stateColor2;
            nanoVGRenderer3.drawRoundedRect(l4, f12, f13, f14, 51467338689617L, f15, n5, f22);
            instance.drawTextLeftTop(l, this.options[n3], (float)(n + 364), (float)(n2 + 16), -855638017, 14.0F, FontRegistry.defaultFont);
            instance.drawRoundedRect(
               l, (float)(n + 964), (float)(n2 + 4), 24.0F, 51467338689617L, 24.0F, this.expandButtonColor.getStateColor(flag, false), 8.0F
            );
            instance.drawSvgIcon(l, SvgIcons.alj, (float)(n + 964), (float)(n2 + 4), 24.0F, 24.0F);
         }

         instance.setAlpha(l, 1.0F);
      }
   }

   @Override
   public boolean isTooltipHoveredLong() {
      boolean flag;
      if (super.isTooltipHoveredLong() && !this.open) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void onCharTyped(int n) {
      super.onCharTyped(n);
      this.searchField.charTyped(n);
   }

   public void resetState(boolean flag) {
      super.onFocusLost();
      this.searchField.setText("");
      this.animatedScrollOffset = 0.0F;
      this.scrollOffset = 0.0F;
      this.lastScrollTime = 0L;
      this.scrollAnimation = null;
      if (flag && this.graphics != null) {
         this.graphics.unlockScroll();
         this.graphics.clearRegions();
      }
   }

   @Override
   public void onFocusLost() {
      super.onFocusLost();
      this.resetState(true);
   }

   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public void onKeyPressed(int n) {
      super.onKeyPressed(n);
      this.searchField.keyPressed(n);
      if (this.open) {
         this.filteredOptions.clear();

         for (String str : this.options) {
            if (str.toLowerCase(Locale.ENGLISH).contains(this.searchField.getText().toLowerCase(Locale.ENGLISH))) {
               this.filteredOptions.add(str);
            }
         }
      }
   }
}
