package dev.southside.gui.widget;

import dev.southside.config.Configurable;
import dev.southside.event.EventManager;
import dev.southside.event.EventPhase;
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
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;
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
   public float id;
   public float selectionWidth;
   public int widgetHeight;
   public int selectionEndLine;
   public long nvgContext;
   public int selectionAnchor = 0;
   public boolean suppressDragSelect = false;
   public boolean numericOnly = false;
   public boolean focused = false;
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
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;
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
      if (this.password && n == 0) {
         if (this.pendingDoubleClick && !this.suppressDragSelect) {
            this.id = 0.0F;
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

   public void setFocused(boolean flag) {
      this.focused = flag;
   }

   public void setNumericOnly(boolean flag) {
      this.numericOnly = flag;
   }

   public TextInputWidget(int n, int n2, boolean flag, float f) {
      this(n, n2, "", false, false, null, f);
      this.setCentered(flag);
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

   public TextInputWidget(int n, int n2, String str, boolean flag, boolean flag2) {
      this(n, n2, str, flag, flag2, null, 12.0F);
   }

   public int getLineCount() {
      return this.lineCount;
   }

   public void charTyped(int n) {
      try {
         if (this.focused) {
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

            if (this.id != 0.0F) {
               float f;
               int n2 = (f = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f < 0.0F ? -1 : 1);
               if (n2 != 0) {
                  this.id = 0.0F;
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
      this.focused = true;
   }

   public void onClick(int n) {
      if (this.password && n == 0) {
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
      boolean flag;
      if (n != 167 && n >= 32 && n != 127) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public TextInputWidget(int n, int n2, String str, boolean flag, boolean flag2, SvgIcon svgIcon) {
      this(n, n2, str, flag, flag2, null, 12.0F);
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
   public String insertCharAt(int n, int n2) {
      return this.text.substring(0, n) + n2 + this.text.substring(n);
   }

   public void setPadding(float f) {
      this.padding = f;
   }

   public void setPassword(boolean flag) {
      this.password = flag;
   }

   static {
      clinit$body();
   }

   public void keyPressed(int n) {
      int n2 = n;

      try {
         if (this.focused) {
            boolean flag = Screen.isCopy(n2);
            if (flag) {
               if (this.selection != null && this.id != 0.0F) {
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
                     float f3 = this.contentX + (float)this.cursorIndex / 2.0F;
                     long l = 41833626265291L;
                     String text = this.text;
                     long nvgContext = this.nvgContext;
                     f2 = f3 - this.measureTextWidth(nvgContext, 41833626265291L, text) / 2.0F;
                  } else {
                     f2 = this.contentX + 12.0F;
                  }

                  this.id = f2;
                  this.selection = this.text;
                  System.out.println("ccc");
                  if (!this.multiline) {
                     long l2 = 41833626265291L;
                     String text2 = this.text;
                     long nvgContext2 = this.nvgContext;
                     this.selectionWidth = this.measureTextWidth(nvgContext2, 41833626265291L, text2);
                  }

                  boolean multiline = this.multiline;
                  if (multiline) {
                     this.selectionWidth = this.measureTextWidth(this.nvgContext, 41833626265291L, this.wrappedLines.get(this.wrappedLines.size() - 1));
                     this.widgetHeight = 0;
                     this.selectionEndLine = this.wrappedLines.size() - 1;
                  }

                  return;
               }

               if (Screen.isCut(n2)) {
                  if (this.selection == null || this.id == 0.0F) {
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
                  int n5 = (f5 = this.id - 0.0F) == 0.0F ? 0 : (f5 < 0.0F ? -1 : 1);
                  if (n5 != 0) {
                     float f6;
                     int n6 = (f6 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f6 < 0.0F ? -1 : 1);
                     if (n6 != 0) {
                        this.id = 0.0F;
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

               if (this.id != 0.0F) {
                  float f7;
                  int n7 = (f7 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f7 < 0.0F ? -1 : 1);
                  if (n7 != 0) {
                     this.id = 0.0F;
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

               if (this.id != 0.0F) {
                  float f8;
                  int n8 = (f8 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f8 < 0.0F ? -1 : 1);
                  if (n8 != 0) {
                     this.id = 0.0F;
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
                           this.focused = false;
                           float f9;
                           int n9 = (f9 = this.id - 0.0F) == 0.0F ? 0 : (f9 < 0.0F ? -1 : 1);
                           if (n9 != 0) {
                              float f10;
                              int n10 = (f10 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f10 < 0.0F ? -1 : 1);
                              if (n10 != 0) {
                                 this.id = 0.0F;
                                 this.selectionWidth = 0.0F;
                              }
                           }
                        }

                        if (n2 == 269) {
                           this.onSubmit();
                           this.focused = false;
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
                  int n11 = (f11 = this.id - 0.0F) == 0.0F ? 0 : (f11 < 0.0F ? -1 : 1);
                  if (n11 != 0) {
                     float f12;
                     int n12 = (f12 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f12 < 0.0F ? -1 : 1);
                     if (n12 != 0) {
                        this.id = 0.0F;
                        this.selectionWidth = 0.0F;
                     }
                  }

                  return;
               }
            }

            this.cursorIndex = 0;
            float f13;
            int n13 = (f13 = this.id - 0.0F) == 0.0F ? 0 : (f13 < 0.0F ? -1 : 1);
            if (n13 != 0) {
               float f14;
               int n14 = (f14 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f14 < 0.0F ? -1 : 1);
               if (n14 != 0) {
                  this.id = 0.0F;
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
         this.widgetHeight = n;
         this.selectionEndLine = n;
         float f = this.contentX + 12.0F;
         long nvgContext = this.nvgContext;
         String str = this.wrappedLines.get(n).substring(0, this.getCharOffsetInLine(8908185215812L, this.selectionAnchor));
         long l = 41833626265291L;
         String str2 = str;
         long l2 = nvgContext;
         this.id = f + this.measureTextWidth(l2, 41833626265291L, str2);
         long nvgContext2 = this.nvgContext;
         String str3 = this.wrappedLines
            .get(n)
            .substring(this.getCharOffsetInLine(8908185215812L, this.selectionAnchor), this.getCharOffsetInLine(8908185215812L, this.cursorIndex));
         nvgContext = 41833626265291L;
         String str4 = str3;
         long l3 = nvgContext2;
         this.selectionWidth = this.measureTextWidth(l3, 41833626265291L, str4);
      } else {
         float f2 = this.contentX + 12.0F;
         long nvgContext3 = this.nvgContext;
         String str5 = this.text.substring(0, this.selectionAnchor);
         long l4 = 41833626265291L;
         String str6 = str5;
         long l5 = nvgContext3;
         this.id = f2 + this.measureTextWidth(l5, 41833626265291L, str6);
         long nvgContext4 = this.nvgContext;
         String str7 = this.text.substring(this.selectionAnchor, this.cursorIndex);
         nvgContext3 = 41833626265291L;
         String str8 = str7;
         long l6 = nvgContext4;
         this.selectionWidth = this.measureTextWidth(l6, 41833626265291L, str8);
      }
   }

   public TextInputWidget(int n, int n2, boolean flag, String str) {
      this(n, n2, str, false, false, null, 12.0F);
      this.centered = flag;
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

   public boolean isFocused() {
      return this.focused;
   }

   public void setText(String str) {
      this.text = str;
   }

   public TextInputWidget(int n, int n2, String str, boolean flag, boolean flag2, SvgIcon svgIcon, float f) {
      super(n, 140555630669597L, n2, false);
      if (!focusTrackerRegistered) {
         focusTrackerRegistered = true;
         EventManager.instance.postArray(new TextInputWidget.TextInputFocusTracker());
      }

      this.multiline = flag;
      this.placeholder = str;
      this.password = flag2;
      this.text = "";
      this.leftIcon = svgIcon;
      this.cornerRadius = f;
   }

   public void setCentered(boolean flag) {
      this.centered = flag;
   }

   public void setFontSize(float f) {
      this.fontSize = f;
   }

   @Override
   public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
      float f3 = f;
      ScissorStack instance = ScissorStack.instance;
      NanoVGRenderer instance2 = NanoVGRenderer.instance;
      this.contentX = f;
      this.widgetY = f2;
      getConfigurables();
      this.nvgContext = l;

      try {
         this.renderContext = renderContext;
         instance2.drawRoundedRect(
            l,
            f3 + this.padding,
            f2 + this.padding,
            (float)this.cursorIndex - this.padding * 2.0F,
            51467338689617L,
            (float)this.widgetHeight - this.padding * 2.0F,
            -15395047,
            this.cornerRadius
         );
         int n;
         if (this.focused) {
            n = -4974568;
         } else {
            n = ThemeColors.INT_VALUE8;
         }

         if (!this.focused) {
            instance2.drawRoundedOutline(
               l, f3, f2, (float)this.cursorIndex - 0.5F, 82259409755868L, (float)this.widgetHeight - 0.5F, n, this.cornerRadius, this.padding
            );
         } else {
            float f4 = (float)this.cursorIndex - 0.5F;
            float f5 = (float)this.widgetHeight - 0.5F;
            boolean focused = this.focused;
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
               f9 = f2;
               f8 = f3;
               l3 = l;
               nanoVGRenderer = instance2;
            } else {
               n2 = -2547680;
               f11 = f6;
               f10 = f7;
               f9 = f2;
               f8 = f3;
               l3 = l;
               nanoVGRenderer = instance2;
            }

            float padding = this.padding;
            float cornerRadius = this.cornerRadius;
            nanoVGRenderer.drawRoundedOutline(l3, f8, f9, f10, 82259409755868L, f11, n2, cornerRadius, padding);
         }

         Rect rect = instance.pushScissor(l, f3, 123779087867067L, f2, (float)this.cursorIndex, (float)this.widgetHeight);
         super.updateMouseState(f3, 35760205524711L, f2, renderContext);
         if (ClientPlatform.getMouseInput().isLeftButtonDown()) {
            boolean password = this.password;
            if (!password) {
               this.onSubmit();
               this.focused = false;
            }
         }

         int n3;
         if (this.focused) {
            n3 = -1;
         } else {
            n3 = ThemeColors.INT_VALUE25;
         }

         int n4 = n3;
         if (!this.focused) {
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
            instance2.drawSvgIconTinted(l, this.leftIcon, f3 + 10.0F, f2 + (float)this.widgetHeight / 2.0F - 10.0F, 20.0F, 20.0F, n3);
            f3 += 36.0F;
            this.contentX = f3;
         }

         StringBuilder stringBuilder = new StringBuilder();
         float f12;
         if (this.multiline) {
            this.wrappedLines = TextWrapper.wrapText(l, this.text, (float)(this.cursorIndex - 24), this.fontSize, FontRegistry.interRegular);
            this.lineCount = this.wrappedLines.size();
            boolean focused2 = this.focused;
            if (!focused2) {
               this.cursorIndex = this.wrappedLines.get(this.wrappedLines.size() - 1).length();
            }

            float lineIndexForCaret = (float)this.getLineIndexForCaret(this.cursorIndex);
            long l4 = 1486185357L;
            float f13 = (float)(this.wrappedLines.size() - 1);
            float f14 = 0.0F;
            float f15 = lineIndexForCaret;
            int n7 = (int)InterpolationUtil.clamp(f15, f14, f13);
            f12 = instance2.getTextWidth(
               l,
               this.wrappedLines.get(n7).substring(0, this.getCharOffsetInLine(8908185215812L, this.cursorIndex)),
               this.fontSize,
               FontRegistry.interRegular
            );
         } else {
            boolean password2 = this.password;
            if (!password2) {
               f12 = instance2.getTextWidth(l, this.text.substring(0, this.cursorIndex), this.fontSize, FontRegistry.interRegular);
            } else {
               byte b = 0;

               for (int i = b; i < this.text.length(); i++) {
                  stringBuilder.append("*");
               }

               f12 = instance2.getTextWidth(l, stringBuilder.substring(0, this.cursorIndex), this.fontSize, FontRegistry.interRegular);
            }
         }

         long l5 = 41833626265291L;
         String text = this.text;
         float f16 = this.measureTextWidth(l, 41833626265291L, text) / 2.0F;
         if (this.id != 0.0F) {
            float f17;
            int n8 = (f17 = this.selectionWidth - 0.0F) == 0.0F ? 0 : (f17 < 0.0F ? -1 : 1);
            if (n8 != 0) {
               boolean focused3 = this.focused;
               if (focused3) {
                  boolean multiline = this.multiline;
                  if (!multiline) {
                     instance2.drawRect(l, this.id, 47859392016180L, f2 + (float)this.widgetHeight / 2.0F - 10.0F, this.selectionWidth, 20.0F, -11972772);
                  } else {
                     int widgetHeight = this.widgetHeight;
                     if (widgetHeight == this.selectionEndLine) {
                        instance2.drawRect(l, this.id, 47859392016180L, f2 + 10.0F + (float)(24 * this.widgetHeight), this.selectionWidth, 20.0F, -11972772);
                     } else {
                        instance2.drawRect(
                           l, this.id, 47859392016180L, f2 + 10.0F + (float)(24 * this.widgetHeight), (float)(this.cursorIndex - 24), 20.0F, -11972772
                        );
                        byte b2 = 1;
                        int widgetHeight2 = this.widgetHeight;

                        for (int j = widgetHeight2 + b2; j < this.selectionEndLine; j++) {
                           instance2.drawRect(
                              l, f3 + 12.0F, 47859392016180L, f2 + 10.0F + (float)(24 * j), (float)(this.cursorIndex - 24), 20.0F, -11972772
                           );
                        }

                        instance2.drawRect(
                           l, f3 + 12.0F, 47859392016180L, f2 + 10.0F + (float)(24 * this.selectionEndLine), this.selectionWidth, 20.0F, -11972772
                        );
                     }
                  }
               }
            }
         }

         if (this.password) {
            boolean flag = ClientPlatform.getMouseInput().isLeftButtonDown();
            if (flag) {
               boolean suppressDragSelect = this.suppressDragSelect;
               if (!suppressDragSelect) {
                  boolean multiline2 = this.multiline;
                  if (multiline2) {
                     int n9 = Math.max(0, Math.min(this.wrappedLines.size() - 1, (int)Math.floor((double)((renderContext.getMouseY() - f2 - 10.0F) / 24.0F))));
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
                        long l6 = 41833626265291L;
                        String str2 = str;
                        this.id = f18 + this.measureTextWidth(l, 41833626265291L, str2);
                     } else {
                        float f19 = f3 + (float)this.cursorIndex / 2.0F - f16;
                        String str3 = this.text.substring(0, this.selectionAnchor);
                        long l7 = 41833626265291L;
                        String str4 = str3;
                        this.id = f19 + this.measureTextWidth(l, 41833626265291L, str4);
                     }

                     String str5 = this.text.substring(this.selectionAnchor, this.cursorIndex);
                     long l8 = 41833626265291L;
                     String str6 = str5;
                     this.selectionWidth = this.measureTextWidth(l, 41833626265291L, str6);
                     this.selection = this.text.substring(this.selectionAnchor, this.cursorIndex);
                  } else {
                     boolean centered = this.centered;
                     if (!centered) {
                        float f20 = f3 + 12.0F;
                        String str7 = this.text.substring(0, this.selectionAnchor);
                        long l9 = 41833626265291L;
                        String str8 = str7;
                        this.id = f20 + this.measureTextWidth(l, 41833626265291L, str8);
                     } else {
                        float f21 = f3 + (float)this.cursorIndex / 2.0F - f16;
                        String str9 = this.text.substring(0, this.selectionAnchor);
                        long l10 = 41833626265291L;
                        String str10 = str9;
                        this.id = f21 + this.measureTextWidth(l, 41833626265291L, str10);
                     }

                     String str11 = this.text.substring(this.cursorIndex, this.selectionAnchor);
                     long l11 = 41833626265291L;
                     String str12 = str11;
                     this.selectionWidth = -this.measureTextWidth(l, 41833626265291L, str12);
                     this.selection = this.text.substring(this.cursorIndex, this.selectionAnchor);
                  }
               }
            }
         }

         float globalAlpha = instance2.getGlobalAlpha();
         if (this.centered) {
            instance2.setAlpha(l, 0.5F);
         }

         if (this.focused) {
            boolean multiline3 = this.multiline;
            if (multiline3) {
               float f22 = f2 + 20.0F + (float)(this.getLineIndexForCaret(this.cursorIndex) * 24);
               instance2.drawLine(l, f3 + f12 + 12.0F, f22 - 10.0F, f3 + f12 + 12.0F, f22 + 10.0F, 78467745110131L, 1.0F, -1);
            } else {
               boolean centered2 = this.centered;
               if (!centered2) {
                  instance2.drawLine(
                     l,
                     f3 + f12 + 12.0F,
                     f2 + (float)this.widgetHeight / 2.0F - 10.0F,
                     f3 + f12 + 12.0F,
                     f2 + (float)this.widgetHeight / 2.0F + 10.0F,
                     78467745110131L,
                     1.0F,
                     -1
                  );
               } else {
                  instance2.drawLine(
                     l,
                     f3 + (float)this.cursorIndex / 2.0F - f16 + f12,
                     f2 + (float)this.widgetHeight / 2.0F - 10.0F,
                     f3 + (float)this.cursorIndex / 2.0F - f16 + f12,
                     f2 + (float)this.widgetHeight / 2.0F + 10.0F,
                     78467745110131L,
                     1.0F,
                     -1
                  );
               }
            }
         }

         if (this.text.equals("")) {
            boolean multiline4 = this.multiline;
            if (multiline4) {
               instance2.drawTextLeftTop(l, this.placeholder, f3 + 12.0F, f2 + 16.0F, n3, this.fontSize, FontRegistry.interRegular);
            } else {
               boolean centered3 = this.centered;
               if (!centered3) {
                  instance2.drawTextLeftTop(
                     l, this.placeholder, f3 + 12.0F, f2 + (float)this.widgetHeight / 2.0F, n3, this.fontSize, FontRegistry.interRegular
                  );
               } else {
                  instance2.drawTextLeftTop(
                     l,
                     this.placeholder,
                     f3 + (float)this.cursorIndex / 2.0F - f16,
                     f2 + (float)this.widgetHeight / 2.0F,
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
               float f23 = f2 + 20.0F;

               for (String str13 : this.wrappedLines) {
                  instance2.drawTextLeftTop(l, str13, f3 + 12.0F, f23, n4, this.fontSize, FontRegistry.interRegular);
                  f23 += 24.0F;
               }
            } else {
               boolean centered4 = this.centered;
               if (!centered4) {
                  instance2.drawTextLeftTop(l, this.text, f3 + 12.0F, f2 + (float)this.widgetHeight / 2.0F, n3, this.fontSize, FontRegistry.interRegular);
               } else {
                  instance2.drawTextLeftTop(
                     l,
                     this.text,
                     f3 + (float)this.cursorIndex / 2.0F - f16,
                     f2 + (float)this.widgetHeight / 2.0F,
                     n3,
                     this.fontSize,
                     FontRegistry.interRegular
                  );
               }
            }
         } else {
            instance2.drawTextLeftTop(
               l, stringBuilder.toString(), f3 + 12.0F, f2 + (float)this.widgetHeight / 2.0F, n3, this.fontSize, FontRegistry.interRegular
            );
         }

         instance2.setAlpha(l, globalAlpha);
         instance.removeScissor(l, rect);
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      if (this.focused) {
         anyInputFocused = true;
      }
   }

   @SneakyThrows
   private static void clinit$body() {
      configurableArray = null;
      cipherCache = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{
         -7154206551402670297L,
         -5668631360687341189L,
         -6851607702947069082L,
         -6615414373280094144L,
         2471263009329856634L,
         -3050809407987158893L,
         1639977266781421733L,
         5832136315049577229L,
         -2493550642056693035L,
         5635812414674791232L,
         -2327018200374680167L,
         4801657420621835098L,
         4176214551694503986L,
         319387092947950533L,
         -6337145247809460614L,
         -9222862120917006253L,
         -647541035221448224L,
         7699115114807293648L,
         -5978712621674560593L,
         174109480188328431L,
         -963394598919538086L,
         3770997220432995976L,
         5356301484778084454L,
         3956925421320378047L,
         6982794202977886031L,
         -6015398117826469812L,
         -2025519920632574343L,
         3365499939242789898L,
         4214708213798521312L,
         -1440555791979752834L,
         -5085498128199494352L,
         -7057723641369266164L,
         -8296990929320845541L,
         -1106611393203701178L,
         -101146891157644948L
      };
      INTEGER_ARRAY = new Integer[35];
      Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
      SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
      byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
      int n = 1;
      byte[] bs2 = bs;
      SecretKeyFactory secretKeyFactory = instance2;
      byte b = 2;

      Cipher cipher;
      for (cipher = instance; n < 8; cipher = cipher) {
         bs2[n] = (byte)((int)(55242574447835L << n * 8 >>> 56));
         n++;
         bs2 = bs2;
         secretKeyFactory = secretKeyFactory;
         b = b;
      }

      cipher.init(b, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
      byte b2 = -1;
      long l = -3787065818376230326L;
      byte[] bs3 = instance.doFinal(new byte[]{-53, 113, -93, -77, -14, -87, 42, 74});
      long l2 = ((long)bs3[0] & 255L) << 56
         | ((long)bs3[1] & 255L) << 48
         | ((long)bs3[2] & 255L) << 40
         | ((long)bs3[3] & 255L) << 32
         | ((long)bs3[4] & 255L) << 24
         | ((long)bs3[5] & 255L) << 16
         | ((long)bs3[6] & 255L) << 8
         | (long)bs3[7] & 255L;
      LONG_VALUE = l2;
      focusTrackerRegistered = false;
      anyInputFocused = false;
   }

   public static class TextInputFocusTracker {
      @EventTarget
      public void onClientRender(ClientRenderEvent clientRenderEvent) {
         if (clientRenderEvent.fqf$0 == EventPhase.PRE) {
            TextInputWidget.anyInputFocused = false;
         }
      }

      private TextInputFocusTracker() {
      }
   }
}
