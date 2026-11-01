package dev.southside.gui.widget;

import dev.southside.config.Configurable;
import dev.southside.event.EventManager;
import dev.southside.event.Stage;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientRenderEvent;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import dev.southside.gui.render.ThemeColors;
import dev.southside.util.ClientPlatform;
import dev.southside.util.KeyUtil;
import dev.southside.util.math.InterpolationUtil;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import dev.southside.util.text.TextWrapper;
import java.util.ArrayList;
import java.util.Objects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.jetbrains.annotations.NotNull;

public class TextInputWidget extends GuiWidget {
   public final String placeholder;
   public final boolean multiline;
   public float cornerRadius;
   public float padding = 1.0F;
   public float fontSize = 12.0F;
   public String text;
   public String selection;
   public boolean password;
   public int cursorIndex;
   public float contentX;
   public float widgetY;
   public float selectionStartX;
   public float selectionWidth;
   public int selectionStartLine;
   public int selectionEndLine;
   public long nvgContext;
   public int selectionAnchor = 0;
   public boolean suppressDragSelect = false;
   public boolean numericOnly = false;
   public boolean validationError = false;
   public boolean centered = false;
   public SvgIcon leftIcon;
   public ArrayList<String> wrappedLines = null;
   public long longValue2;
   public int lineCount = 1;
   public static boolean focusTrackerRegistered;
   public static boolean anyInputFocused;
   public long lastClickMillis = 0L;
   public boolean pendingDoubleClick = false;
   public RenderContext renderContext;
   public static Configurable[] configurableArray;
   public static long LONG_VALUE;

   public float measurePrefixWidth(int n) {
      int n2 = 0;
      getConfigurables();
      NanoVGRenderer instance = NanoVGRenderer.instance;

      for (String str : this.wrappedLines) {
         float textWidth = instance.getTextWidth(this.nvgContext, str, this.fontSize, FontRegistry.interRegular);
         if (!((float)n2 + textWidth < (float)n)) {
            return instance.getTextWidth(this.nvgContext, str.substring(0, n - n2), this.fontSize, FontRegistry.interRegular);
         }

         n2 = (int)((float)n2 + textWidth);
      }

      return 0.0F;
   }

   public int getCaretIndexAtX(long l, float f, String str) {
      float f2 = f;
      getConfigurables();
      if (this.centered) {
         f2 = f - 12.0F;
      }

      String str2 = "";

      for (char c : str.toCharArray()) {
         if (f2 - this.contentX - 12.0F < 0.0F) {
            return 0;
         }

         if (f2 - this.contentX - 12.0F > this.measureTextWidth(this.nvgContext, 41833626265291L, str)) {
            return str.length();
         }

         str2 = str2 + c;
         int n = (int)this.measureTextWidth(this.nvgContext, 41833626265291L, str2);
         if ((float)n >= f2 - this.contentX - 16.0F) {
            return str2.length();
         }
      }

      return 0;
   }

   public void onMouseReleased(int n) {
      if (this.hovered && n == 0) {
         if (this.pendingDoubleClick && !this.suppressDragSelect) {
            this.selectionStartX = 0.0F;
            this.selectionWidth = 0.0F;
            this.selectionAnchor = this.cursorIndex;
         }

         this.suppressDragSelect = false;
         this.pendingDoubleClick = false;
      }
   }

   public static Configurable[] getConfigurables() {
      return configurableArray;
   }

   public void setValidationError(boolean error) {
      this.validationError = error;
   }

   public void setNumericOnly(boolean flag) {
      this.numericOnly = flag;
   }

   public TextInputWidget(int width, int height, boolean centered, float cornerRadius) {
      this(width, height, "", false, false, null, cornerRadius);
      this.setCentered(centered);
   }

   public static void setConfigurables(Configurable[] configurables) {
      configurableArray = configurables;
   }

   public int getLineIndexForCaret(int n) {
      getConfigurables();
      int n2 = 0;

      for (int i = 0; i < this.wrappedLines.size(); i++) {
         n2 += this.wrappedLines.get(i).length();
         if (n2 >= n - 1) {
            return i;
         }
      }

      return 0;
   }

   public void onSubmit() {
   }

   public static boolean hasFocusedInput() {
      return anyInputFocused;
   }

   public boolean isPassword() {
      return this.password;
   }

   public TextInputWidget(int width, int height, String placeholder, boolean multiline, boolean password) {
      this(width, height, placeholder, multiline, password, null, 12.0F);
   }

   public int getLineCount() {
      return this.lineCount;
   }

   public void charTyped(int n) {
      try {
         if (this.selected) {
            boolean numericOnly = this.numericOnly;
            if (numericOnly) {
               boolean flag = Character.isDigit((char)n);
               if (!flag) {
                  return;
               }
            }

            if (!Character.isDefined((char)n)) {
               return;
            }

            if (KeyUtil.isControlDown()) {
               return;
            }

            if (setCentered(n)) {
               if (this.selection != null) {
                  int cursorIndex = this.cursorIndex;
                  if (cursorIndex > this.selectionAnchor) {
                     this.cursorIndex = this.selectionAnchor;
                  }

                  boolean flag2 = this.selection.equals(this.text);
                  if (flag2) {
                     this.text = "";
                     this.cursorIndex = 0;
                  }

                  this.selection = null;
               }

               this.text = this.insertCharAt(this.cursorIndex, n);
               this.cursorIndex++;
            }

            if (this.selectionStartX != 0.0F) {
               float f;
               int n2 = (f = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f < 0.0F ? -1 : 1);
               if (n2 != 0) {
                  this.selectionStartX = 0.0F;
                  this.selectionWidth = 0.0F;
               }
            }
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @Override
   public void onClick(long l) {
      this.selected = true;
   }

   public void onClick(int n) {
      if (this.hovered && n == 0) {
         long l = System.currentTimeMillis();
         if (l - this.lastClickMillis < 300L) {
            this.selectWordAtCursor(this.renderContext);
            this.suppressDragSelect = true;
            this.pendingDoubleClick = false;
         } else {
            this.pendingDoubleClick = true;
         }

         this.lastClickMillis = l;
      }
   }

   public static boolean setCentered(int n) {
      return n != 167 && n >= 32 && n != 127;
   }

   public TextInputWidget(int width, int height, String placeholder, boolean multiline, boolean password, SvgIcon svgIcon) {
      this(width, height, placeholder, multiline, password, null, 12.0F);
   }

   public float measureTextWidth(long l, long l2, String str) {
      String str2 = str;
      getConfigurables();
      if (this.password) {
         StringBuilder stringBuilder = new StringBuilder();

         while (stringBuilder.length() < str2.length()) {
            stringBuilder.append('*');
         }

         str2 = stringBuilder.toString();
      }

      return NanoVGRenderer.instance.getTextWidth(l, str2, this.fontSize, FontRegistry.interRegular);
   }

   public String getText() {
      return this.text;
   }

   @NotNull
   public String insertCharAt(int index, int character) {
      return this.text.substring(0, index) + (char)character + this.text.substring(index);
   }

   public void setPadding(float padding) {
      this.padding = padding;
   }

   public void setPassword(boolean password) {
      this.password = password;
   }

   static {
      clinit$body();
   }

   public void keyPressed(int n) {
      int n2 = n;

      try {
         if (this.selected) {
            boolean flag = Screen.isCopy(n2);
            if (flag) {
               if (this.selection != null && this.selectionStartX != 0.0F) {
                  float f;
                  int n3 = (f = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f < 0.0F ? -1 : 1);
                  if (n3 != 0) {
                     MinecraftClient.getInstance().keyboard.setClipboard(this.selection);
                  }
               }

               return;
            }

            if (Screen.isPaste(n2)) {
               try {
                  String clipboard = MinecraftClient.getInstance().keyboard.getClipboard();
                  this.text = this.text.substring(0, this.cursorIndex) + clipboard + this.text.substring(this.cursorIndex);
                  this.cursorIndex = this.cursorIndex + Objects.requireNonNull(clipboard).length();
                  return;
               } catch (Exception exception) {
                  exception.printStackTrace();
               }
            }

            if (n2 == 261) {
               this.text = "";
            }

            if (KeyUtil.isControlDown()) {
               if (n2 == 259) {
                  boolean flag2 = KeyUtil.isXPressedWithControl(n2);
                  if (!flag2) {
                     try {
                        this.text = this.text.substring(0, this.text.lastIndexOf(" "));
                        this.cursorIndex = this.text.length();
                     } catch (Exception exception2) {
                        this.text = "";
                        this.cursorIndex = 0;
                     }

                     return;
                  }
               }

               if (Screen.isSelectAll(n2)) {
                  this.selectionAnchor = 0;
                  this.cursorIndex = this.text.length();
                  float f2;
                  if (this.centered) {
                     float f3 = this.contentX + (float)this.width / 2.0F;
                     String text = this.text;
                     long nvgContext = this.nvgContext;
                     f2 = f3 - this.measureTextWidth(nvgContext, 41833626265291L, text) / 2.0F;
                  } else {
                     f2 = this.contentX + 12.0F;
                  }

                  this.selectionStartX = f2;
                  this.selection = this.text;
                  System.out.println("ccc");
                  if (!this.multiline) {
                     String text2 = this.text;
                     long nvgContext2 = this.nvgContext;
                     this.selectionWidth = this.measureTextWidth(nvgContext2, 41833626265291L, text2);
                  }

                  boolean multiline = this.multiline;
                  if (multiline) {
                     this.selectionWidth = this.measureTextWidth(this.nvgContext, 41833626265291L, this.wrappedLines.get(this.wrappedLines.size() - 1));
                     this.selectionStartLine = 0;
                     this.selectionEndLine = this.wrappedLines.size() - 1;
                  }

                  return;
               }

               if (Screen.isCut(n2)) {
                  if (this.selection == null || this.selectionStartX == 0.0F) {
                     return;
                  }

                  float f4;
                  int n4 = (f4 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f4 < 0.0F ? -1 : 1);
                  if (n4 == 0) {
                     return;
                  }

                  MinecraftClient.getInstance().keyboard.setClipboard(this.selection);
                  short s = 259;
                  n2 = s;
               }

               if (n2 == 263) {
                  this.cursorIndex = this.text.substring(0, this.cursorIndex).lastIndexOf(32) + 1;
               }

               if (n2 == 262) {
                  this.cursorIndex = this.text.indexOf(32, this.cursorIndex);
                  byte b = -1;
                  int cursorIndex = this.cursorIndex;
                  if (cursorIndex == b) {
                     this.cursorIndex = this.text.length();
                  }
               }
            }

            if (n2 == 259) {
               boolean empty = this.text.isEmpty();
               if (!empty) {
                  float f5;
                  int n5 = (f5 = this.selectionStartX - 0.0F) == 0.0F ? 0 : (f5 < 0.0F ? -1 : 1);
                  if (n5 != 0) {
                     float f6;
                     int n6 = (f6 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f6 < 0.0F ? -1 : 1);
                     if (n6 != 0) {
                        this.selectionStartX = 0.0F;
                        this.selectionWidth = 0.0F;
                        int selectionAnchor = this.selectionAnchor;
                        int cursorIndex2 = this.cursorIndex;
                        if (cursorIndex2 > selectionAnchor) {
                           this.text = this.text.substring(0, this.selectionAnchor) + this.text.substring(this.cursorIndex);
                           this.cursorIndex = this.selectionAnchor;
                        }

                        int selectionAnchor2 = this.selectionAnchor;
                        int cursorIndex3 = this.cursorIndex;
                        if (cursorIndex3 < selectionAnchor2) {
                           this.text = this.text.substring(0, this.cursorIndex) + this.text.substring(this.selectionAnchor);
                        }

                        return;
                     }
                  }

                  int cursorIndex4 = this.cursorIndex;
                  if (cursorIndex4 == this.text.length()) {
                     this.text = this.text.substring(0, this.text.length() - 1);
                  } else {
                     this.text = this.text.substring(0, this.cursorIndex - 1) + this.text.substring(this.cursorIndex);
                  }

                  this.cursorIndex--;
               }

               return;
            }

            if (n2 == 258) {
               if (this.numericOnly) {
                  return;
               }

               this.text = this.text + "    ";
               this.cursorIndex += 4;
               return;
            }

            if (n2 == 262) {
               this.cursorIndex++;
               int cursorIndex5 = this.cursorIndex;
               if (cursorIndex5 > this.text.length()) {
                  this.cursorIndex = this.text.length();
               }

               if (this.selectionStartX != 0.0F) {
                  float f7;
                  int n7 = (f7 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f7 < 0.0F ? -1 : 1);
                  if (n7 != 0) {
                     this.selectionStartX = 0.0F;
                     this.selectionWidth = 0.0F;
                  }
               }

               return;
            }

            if (n2 == 263) {
               this.cursorIndex--;
               int cursorIndex6 = this.cursorIndex;
               if (cursorIndex6 < 0) {
                  this.cursorIndex = 0;
               }

               if (this.selectionStartX != 0.0F) {
                  float f8;
                  int n8 = (f8 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f8 < 0.0F ? -1 : 1);
                  if (n8 != 0) {
                     this.selectionStartX = 0.0F;
                     this.selectionWidth = 0.0F;
                  }
               }

               return;
            }

            short s2 = 265;
            if (n2 != s2) {
               short s3 = 201;
               if (n2 != s3) {
                  short s4 = 264;
                  if (n2 != s4) {
                     short s5 = 209;
                     if (n2 != s5) {
                        if (n2 == 257) {
                           this.onSubmit();
                           this.selected = false;
                           float f9;
                           int n9 = (f9 = this.selectionStartX - 0.0F) == 0.0F ? 0 : (f9 < 0.0F ? -1 : 1);
                           if (n9 != 0) {
                              float f10;
                              int n10 = (f10 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f10 < 0.0F ? -1 : 1);
                              if (n10 != 0) {
                                 this.selectionStartX = 0.0F;
                                 this.selectionWidth = 0.0F;
                              }
                           }
                        }

                        if (n2 == 269) {
                           this.onSubmit();
                           this.selected = false;
                        }

                        if (n2 != 341) {
                           short s6 = 345;
                           if (n2 != s6) {
                              short s7 = 342;
                              if (n2 != s7) {
                                 short s8 = 346;
                                 if (n2 != s8) {
                                    short s9 = 343;
                                    if (n2 != s9) {
                                       short s10 = 347;
                                       if (n2 != s10) {
                                          short s11 = 340;
                                          if (n2 != s11) {
                                             short s12 = 344;
                                             if (n2 != s12) {
                                                short s13 = 257;
                                                if (n2 != s13) {
                                                   short s14 = 280;
                                                   if (n2 != s14) {
                                                      short s15 = 221;
                                                      if (n2 != s15) {
                                                         short s16 = 268;
                                                         if (n2 != s16) {
                                                            return;
                                                         }
                                                      }
                                                   }
                                                }
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        return;
                     }
                  }

                  this.cursorIndex = this.text.length();
                  float f11;
                  int n11 = (f11 = this.selectionStartX - 0.0F) == 0.0F ? 0 : (f11 < 0.0F ? -1 : 1);
                  if (n11 != 0) {
                     float f12;
                     int n12 = (f12 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f12 < 0.0F ? -1 : 1);
                     if (n12 != 0) {
                        this.selectionStartX = 0.0F;
                        this.selectionWidth = 0.0F;
                     }
                  }

                  return;
               }
            }

            this.cursorIndex = 0;
            float f13;
            int n13 = (f13 = this.selectionStartX - 0.0F) == 0.0F ? 0 : (f13 < 0.0F ? -1 : 1);
            if (n13 != 0) {
               float f14;
               int n14 = (f14 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f14 < 0.0F ? -1 : 1);
               if (n14 != 0) {
                  this.selectionStartX = 0.0F;
                  this.selectionWidth = 0.0F;
               }
            }

            return;
         }
      } catch (Exception exception3) {
         exception3.printStackTrace();
      }
   }

   public void selectWordAtCursor(RenderContext renderContext) {
      this.selectionAnchor = this.text.substring(0, this.cursorIndex).lastIndexOf(32) + 1;
      this.cursorIndex = this.text.indexOf(32, this.cursorIndex);
      if (this.cursorIndex == -1) {
         this.cursorIndex = this.text.length();
      }

      this.selection = this.text.substring(this.selectionAnchor, this.cursorIndex);
      System.out.println("aa");
      if (this.multiline) {
         int n = Math.max(0, Math.min(this.wrappedLines.size() - 1, (int)Math.floor((double)((renderContext.getMouseY() - this.widgetY - 10.0F) / 24.0F))));
         this.selectionStartLine = n;
         this.selectionEndLine = n;
         float f = this.contentX + 12.0F;
         long nvgContext = this.nvgContext;
         String str = this.wrappedLines.get(n).substring(0, this.getCharOffsetInLine(8908185215812L, this.selectionAnchor));
         long l2 = nvgContext;
         this.selectionStartX = f + this.measureTextWidth(l2, 41833626265291L, str);
         long nvgContext2 = this.nvgContext;
         String str3 = this.wrappedLines
            .get(n)
            .substring(this.getCharOffsetInLine(8908185215812L, this.selectionAnchor), this.getCharOffsetInLine(8908185215812L, this.cursorIndex));
         nvgContext = 41833626265291L;
         long l3 = nvgContext2;
         this.selectionWidth = this.measureTextWidth(l3, 41833626265291L, str3);
      } else {
         float f2 = this.contentX + 12.0F;
         long nvgContext3 = this.nvgContext;
         String str5 = this.text.substring(0, this.selectionAnchor);
         long l5 = nvgContext3;
         this.selectionStartX = f2 + this.measureTextWidth(l5, 41833626265291L, str5);
         long nvgContext4 = this.nvgContext;
         String str7 = this.text.substring(this.selectionAnchor, this.cursorIndex);
         nvgContext3 = 41833626265291L;
         long l6 = nvgContext4;
         this.selectionWidth = this.measureTextWidth(l6, 41833626265291L, str7);
      }
   }

   public TextInputWidget(int width, int height, boolean centered, String placeholder) {
      this(width, height, placeholder, false, false, null, 12.0F);
      this.centered = centered;
   }

   public int getCharOffsetInLine(long l, int n) {
      int n2 = 0;

      for (String str : this.wrappedLines) {
         int n3 = str.length();
         if (n2 + n3 >= n - 1) {
            return n - n2;
         }

         n2 += n3;
      }

      return 0;
   }

   public boolean hasValidationError() {
      return this.validationError;
   }

   public void setText(String text) {
      this.text = text;
   }

   public TextInputWidget(int width, int height, String placeholder, boolean multiline, boolean password, SvgIcon leftIcon, float cornerRadius) {
      super(width, height, false);
      if (!focusTrackerRegistered) {
         focusTrackerRegistered = true;
         EventManager.instance.register(new TextInputWidget.TextInputFocusTracker());
      }

      this.multiline = multiline;
      this.placeholder = placeholder;
      this.password = password;
      this.text = "";
      this.leftIcon = leftIcon;
      this.cornerRadius = cornerRadius;
   }

   public void setCentered(boolean centered) {
      this.centered = centered;
   }

   public void setFontSize(float fontSize) {
      this.fontSize = fontSize;
   }

   @Override
   public void draw(long nvgContext, float x, float y, RenderContext renderContext) {
      float f3 = x;
      ScissorStack instance = ScissorStack.instance;
      NanoVGRenderer instance2 = NanoVGRenderer.instance;
      this.contentX = x;
      this.widgetY = y;
      getConfigurables();
      this.nvgContext = nvgContext;

      try {
         this.renderContext = renderContext;
         instance2.drawRoundedRect(
            nvgContext,
            f3 + this.padding,
            y + this.padding,
            (float)this.width - this.padding * 2.0F,
            (float)this.height - this.padding * 2.0F,
            -15395047,
            this.cornerRadius
         );
         int n = this.validationError ? -4974568 : ThemeColors.INT_VALUE8;

         if (!this.validationError) {
            instance2.drawRoundedOutline(
               nvgContext, f3, y, (float)this.width - 0.5F, (float)this.height - 0.5F, n, this.cornerRadius, this.padding
            );
         } else {
            float f4 = (float)this.width - 0.5F;
            float f5 = (float)this.height - 0.5F;
            boolean focused = this.selected;
            float f6 = f5;
            float f7 = f4;
            NanoVGRenderer nanoVGRenderer;
            long l3;
            float f8;
            float f9;
            float f10;
            float f11;
            int n2;
            if (!focused) {
               n2 = ThemeColors.INT_VALUE21;
               f11 = f6;
               f10 = f7;
               f9 = y;
               f8 = f3;
               l3 = nvgContext;
               nanoVGRenderer = instance2;
            } else {
               n2 = -2547680;
               f11 = f6;
               f10 = f7;
               f9 = y;
               f8 = f3;
               l3 = nvgContext;
               nanoVGRenderer = instance2;
            }

            float padding = this.padding;
            float cornerRadius = this.cornerRadius;
            nanoVGRenderer.drawRoundedOutline(l3, f8, f9, f10, f11, n2, cornerRadius, padding);
         }

         Rect rect = instance.pushScissor(nvgContext, f3, y, (float)this.width, (float)this.height);
         super.updateMouseState(f3, y, renderContext);
         if (ClientPlatform.getMouseInput().isLeftButtonDown()) {
            boolean password = this.hovered;
            if (!password) {
               this.onSubmit();
               this.selected = false;
            }
         }

         int n3 = this.selected ? -1 : ThemeColors.INT_VALUE25;

         int n4 = n3;
         if (!this.selected) {
            this.cursorIndex = this.text.length();
         }

         if (this.cursorIndex > this.text.length()) {
            this.cursorIndex = this.text.length();
         }

         int selectionAnchor = this.selectionAnchor;
         int n5 = this.text.length();
         int n6 = selectionAnchor;
         if (n6 > n5) {
            this.selectionAnchor = this.text.length();
         }

         if (this.cursorIndex < 0) {
            this.cursorIndex = 0;
         }

         int selectionAnchor2 = this.selectionAnchor;
         if (selectionAnchor2 < 0) {
            this.selectionAnchor = 0;
         }

         if (this.leftIcon != null) {
            instance2.drawSvgIconTinted(nvgContext, this.leftIcon, f3 + 10.0F, y + (float)this.height / 2.0F - 10.0F, 20.0F, 20.0F, n3);
            f3 += 36.0F;
            this.contentX = f3;
         }

         StringBuilder stringBuilder = new StringBuilder();
         float f12;
         if (this.multiline) {
            this.wrappedLines = TextWrapper.wrapText(nvgContext, this.text, (float)(this.width - 24), this.fontSize, FontRegistry.interRegular);
            this.lineCount = this.wrappedLines.size();
            boolean focused2 = this.selected;
            if (!focused2) {
               this.cursorIndex = this.wrappedLines.get(this.wrappedLines.size() - 1).length();
            }

            float lineIndexForCaret = (float)this.getLineIndexForCaret(this.cursorIndex);
            float f13 = (float)(this.wrappedLines.size() - 1);
            float f14 = 0.0F;
            float f15 = lineIndexForCaret;
            int n7 = (int)InterpolationUtil.clamp(f15, f14, f13);
            f12 = instance2.getTextWidth(
               nvgContext,
               this.wrappedLines.get(n7).substring(0, this.getCharOffsetInLine(8908185215812L, this.cursorIndex)),
               this.fontSize,
               FontRegistry.interRegular
            );
         } else {
            boolean password2 = this.password;
            if (!password2) {
               f12 = instance2.getTextWidth(nvgContext, this.text.substring(0, this.cursorIndex), this.fontSize, FontRegistry.interRegular);
            } else {
               byte b = 0;

               for (int i = b; i < this.text.length(); i++) {
                  stringBuilder.append("*");
               }

               f12 = instance2.getTextWidth(nvgContext, stringBuilder.substring(0, this.cursorIndex), this.fontSize, FontRegistry.interRegular);
            }
         }

         String text = this.text;
         float f16 = this.measureTextWidth(nvgContext, 41833626265291L, text) / 2.0F;
         if (this.selectionStartX != 0.0F) {
            float f17;
            int n8 = (f17 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f17 < 0.0F ? -1 : 1);
            if (n8 != 0) {
               boolean focused3 = this.selected;
               if (focused3) {
                  boolean multiline = this.multiline;
                  if (!multiline) {
                     instance2.drawRect(nvgContext, this.selectionStartX, y + (float)this.height / 2.0F - 10.0F, this.selectionWidth, 20.0F, -11972772);
                  } else {
                     int selectionStartLine = this.selectionStartLine;
                     if (selectionStartLine == this.selectionEndLine) {
                        instance2.drawRect(nvgContext, this.selectionStartX, y + 10.0F + (float)(24 * this.selectionStartLine), this.selectionWidth, 20.0F, -11972772);
                     } else {
                        instance2.drawRect(
                           nvgContext, this.selectionStartX, y + 10.0F + (float)(24 * this.selectionStartLine), (float)(this.width - 24), 20.0F, -11972772
                        );
                        byte b2 = 1;
                        int firstSelectedLine = this.selectionStartLine;

                        for (int j = firstSelectedLine + b2; j < this.selectionEndLine; j++) {
                           instance2.drawRect(
                              nvgContext, f3 + 12.0F, y + 10.0F + (float)(24 * j), (float)(this.width - 24), 20.0F, -11972772
                           );
                        }

                        instance2.drawRect(
                           nvgContext, f3 + 12.0F, y + 10.0F + (float)(24 * this.selectionEndLine), this.selectionWidth, 20.0F, -11972772
                        );
                     }
                  }
               }
            }
         }

         if (this.hovered) {
            boolean flag = ClientPlatform.getMouseInput().isLeftButtonDown();
            if (flag) {
               boolean suppressDragSelect = this.suppressDragSelect;
               if (!suppressDragSelect) {
                  boolean multiline2 = this.multiline;
                  if (multiline2) {
                     int n9 = Math.max(0, Math.min(this.wrappedLines.size() - 1, (int)Math.floor((double)((renderContext.getMouseY() - y - 10.0F) / 24.0F))));
                     this.cursorIndex = this.getCaretIndexAtX(108172630094367L, renderContext.getMouseX(), this.wrappedLines.get(n9));

                     for (int k = 0; k < n9; k++) {
                        this.cursorIndex = this.cursorIndex + this.wrappedLines.get(k).length();
                     }
                  } else {
                     this.cursorIndex = this.getCaretIndexAtX(108172630094367L, renderContext.getMouseX(), this.text);
                  }

                  if (this.cursorIndex > this.selectionAnchor) {
                     if (!this.centered) {
                        float f18 = f3 + 12.0F;
                        String str = this.text.substring(0, this.selectionAnchor);
                        this.selectionStartX = f18 + this.measureTextWidth(nvgContext, 41833626265291L, str);
                     } else {
                        float f19 = f3 + (float)this.width / 2.0F - f16;
                        String str3 = this.text.substring(0, this.selectionAnchor);
                        this.selectionStartX = f19 + this.measureTextWidth(nvgContext, 41833626265291L, str3);
                     }

                     String str5 = this.text.substring(this.selectionAnchor, this.cursorIndex);
                     this.selectionWidth = this.measureTextWidth(nvgContext, 41833626265291L, str5);
                     this.selection = this.text.substring(this.selectionAnchor, this.cursorIndex);
                  } else {
                     boolean centered = this.centered;
                     if (!centered) {
                        float f20 = f3 + 12.0F;
                        String str7 = this.text.substring(0, this.selectionAnchor);
                        this.selectionStartX = f20 + this.measureTextWidth(nvgContext, 41833626265291L, str7);
                     } else {
                        float f21 = f3 + (float)this.width / 2.0F - f16;
                        String str9 = this.text.substring(0, this.selectionAnchor);
                        this.selectionStartX = f21 + this.measureTextWidth(nvgContext, 41833626265291L, str9);
                     }

                     String str11 = this.text.substring(this.cursorIndex, this.selectionAnchor);
                     this.selectionWidth = -this.measureTextWidth(nvgContext, 41833626265291L, str11);
                     this.selection = this.text.substring(this.cursorIndex, this.selectionAnchor);
                  }
               }
            }
         }

         float globalAlpha = instance2.getGlobalAlpha();
         if (this.disabled) {
            instance2.setAlpha(nvgContext, 0.5F);
         }

         if (this.selected) {
            boolean multiline3 = this.multiline;
            if (multiline3) {
               float f22 = y + 20.0F + (float)(this.getLineIndexForCaret(this.cursorIndex) * 24);
               instance2.drawLine(nvgContext, f3 + f12 + 12.0F, f22 - 10.0F, f3 + f12 + 12.0F, f22 + 10.0F, 1.0F, -1);
            } else {
               boolean centered2 = this.centered;
               if (!centered2) {
                  instance2.drawLine(
                     nvgContext,
                     f3 + f12 + 12.0F,
                     y + (float)this.height / 2.0F - 10.0F,
                     f3 + f12 + 12.0F,
                     y + (float)this.height / 2.0F + 10.0F,
                     1.0F,
                     -1
                  );
               } else {
                  instance2.drawLine(
                     nvgContext,
                     f3 + (float)this.width / 2.0F - f16 + f12,
                     y + (float)this.height / 2.0F - 10.0F,
                     f3 + (float)this.width / 2.0F - f16 + f12,
                     y + (float)this.height / 2.0F + 10.0F,
                     1.0F,
                     -1
                  );
               }
            }
         }

         if (this.text.equals("")) {
            boolean multiline4 = this.multiline;
            if (multiline4) {
               instance2.drawTextLeftTop(nvgContext, this.placeholder, f3 + 12.0F, y + 16.0F, n3, this.fontSize, FontRegistry.interRegular);
            } else {
               boolean centered3 = this.centered;
               if (!centered3) {
                  instance2.drawTextLeftTop(
                     nvgContext, this.placeholder, f3 + 12.0F, y + (float)this.height / 2.0F, n3, this.fontSize, FontRegistry.interRegular
                  );
               } else {
                  instance2.drawTextLeftTop(
                     nvgContext,
                     this.placeholder,
                     f3 + (float)this.width / 2.0F - f16,
                     y + (float)this.height / 2.0F,
                     n3,
                     this.fontSize,
                     FontRegistry.interRegular
                  );
               }
            }
         }

         if (!this.password) {
            boolean multiline5 = this.multiline;
            if (multiline5) {
               float f23 = y + 20.0F;

               for (String str13 : this.wrappedLines) {
                  instance2.drawTextLeftTop(nvgContext, str13, f3 + 12.0F, f23, n4, this.fontSize, FontRegistry.interRegular);
                  f23 += 24.0F;
               }
            } else {
               boolean centered4 = this.centered;
               if (!centered4) {
                  instance2.drawTextLeftTop(nvgContext, this.text, f3 + 12.0F, y + (float)this.height / 2.0F, n3, this.fontSize, FontRegistry.interRegular);
               } else {
                  instance2.drawTextLeftTop(
                     nvgContext,
                     this.text,
                     f3 + (float)this.width / 2.0F - f16,
                     y + (float)this.height / 2.0F,
                     n3,
                     this.fontSize,
                     FontRegistry.interRegular
                  );
               }
            }
         } else {
            instance2.drawTextLeftTop(
               nvgContext, stringBuilder.toString(), f3 + 12.0F, y + (float)this.height / 2.0F, n3, this.fontSize, FontRegistry.interRegular
            );
         }

         instance2.setAlpha(nvgContext, globalAlpha);
         instance.removeScissor(nvgContext, rect);
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      if (this.selected) {
         anyInputFocused = true;
      }
   }

   private static void clinit$body() {
      configurableArray = null;
      LONG_VALUE = 300L;
      focusTrackerRegistered = false;
      anyInputFocused = false;
   }

   public static class TextInputFocusTracker {
      @EventTarget
      public void onClientRender(ClientRenderEvent clientRenderEvent) {
         if (clientRenderEvent.phase == Stage.PRE) {
            TextInputWidget.anyInputFocused = false;
         }
      }

      private TextInputFocusTracker() {
      }
   }
}
