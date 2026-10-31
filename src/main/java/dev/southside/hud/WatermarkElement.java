package dev.southside.hud;

import dev.southside.Southside;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.SvgIcon;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Theme;
import dev.southside.module.impl.client.Watermark;
import dev.southside.render.FontManager;
import dev.southside.render.FontRenderer2;
import dev.southside.render.nanovg.NanoVgCleanup;
import dev.southside.render.nanovg.NanoVgPainter;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.util.AsyncExecutor;
import dev.southside.util.http.HttpRequestFactory;
import dev.southside.util.render.MatrixStackWrapper;
import dev.southside.util.render.SvgIcons;
import dev.southside.util.render.TextureCache;
import java.awt.Color;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.SneakyThrows;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;

public class WatermarkElement extends HudElement {
   public final ModeSetting subtitleContent;
   public BooleanSetting backgroundGlow;
   public float targetPanelWidth;
   public float animatedPanelWidth;
   public float panelWidth;
   public float panelHeight;
   public static final int INT_VALUE = 6;
   public static final int INT_VALUE2 = 0;
   public static final int INT_VALUE3 = 5;
   public int subtitleIndex;
   public long lastSubtitleSwitch;
   public float subtitleFade;
   public String previousSubtitle;
   public boolean fading;
   public final long startTime;
   public volatile String hitokotoText;
   public volatile long lastHitokotoFetch;
   public final AtomicBoolean hitokotoFetching;
   public Watermark watermarkModule;
   public static final String[] STRING_ARRAY = new String[]{
      "https://v1.hitokoto.cn/?encode=text&charset=utf-8",
      "Auto Switch",
      "Background Glow",
      "https://v1.hitokoto.cn/?encode=text&charset=utf-8",
      "Hitokoto",
      "曹家豪130185200910260034",
      "Player",
      "   ",
      "None",
      "Player Role name",
      "FPS",
      "曹家豪130185200910260034",
      "/assets/southside/textures/gui/hud/watermark/watermark.png",
      "SigmaJello",
      "Southside",
      "Ping",
      "Playtime",
      " ms",
      "Ping",
      "nextgen",
      "Subtitle Content",
      "Retro",
      " FPS",
      " NextGen",
      "Next Generation",
      " NextGen · ",
      "Choose the watermark subtitle",
      "%02d:%02d:%02d"
   };

   @Override
   public float getContentHeight(float param1, boolean param2) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IndexOutOfBoundsException: Index 0 out of bounds for length 0
      //   at java.base/jdk.internal.util.Preconditions.outOfBounds(Preconditions.java:100)
      //   at java.base/jdk.internal.util.Preconditions.outOfBoundsCheckIndex(Preconditions.java:106)
      //   at java.base/jdk.internal.util.Preconditions.checkIndex(Preconditions.java:302)
      //   at java.base/java.util.Objects.checkIndex(Objects.java:365)
      //   at java.base/java.util.ArrayList.get(ArrayList.java:428)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchPatternMatchProcessor.processStatement(SwitchPatternMatchProcessor.java:90)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchPatternMatchProcessor.processPatternMatchingRec(SwitchPatternMatchProcessor.java:40)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchPatternMatchProcessor.processPatternMatchingRec(SwitchPatternMatchProcessor.java:35)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchPatternMatchProcessor.processPatternMatchingRec(SwitchPatternMatchProcessor.java:35)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchPatternMatchProcessor.processPatternMatching(SwitchPatternMatchProcessor.java:21)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:318)
      //
      // Bytecode:
      // 00: aload 0
      // 01: getfield dev/southside/hud/WatermarkElement.watermarkModule Ldev/southside/module/impl/client/Watermark;
      // 04: ifnull 7f
      // 07: aload 0
      // 08: getfield dev/southside/hud/WatermarkElement.watermarkModule Ldev/southside/module/impl/client/Watermark;
      // 0b: invokevirtual dev/southside/module/impl/client/Watermark.getStyle ()Ldev/southside/setting/ModeSetting;
      // 0e: invokevirtual dev/southside/setting/ModeSetting.getCurrentValue ()Ljava/lang/String;
      // 11: astore 8
      // 13: aload 8
      // 15: astore 9
      // 17: aload 9
      // 19: bipush 0
      // 1a: invokedynamic typeSwitch (Ljava/lang/Object;I)I bsm=java/lang/runtime/SwitchBootstraps.typeSwitch (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Old", "SigmaJello", "Southside", "Retro" ]
      // 1f: tableswitch 89 -1 3 89 33 47 52 84
      // 40: ldc 28.0
      // 42: fload 1
      // 43: fmul
      // 44: ldc 16.0
      // 46: fload 1
      // 47: fmul
      // 48: fadd
      // 49: fstore 11
      // 4b: fload 11
      // 4d: freturn
      // 4e: ldc 104.0
      // 50: fload 1
      // 51: fmul
      // 52: freturn
      // 53: aload 0
      // 54: getfield dev/southside/hud/WatermarkElement.panelHeight F
      // 57: ldc 0.0
      // 59: fcmpl
      // 5a: ifle 66
      // 5d: aload 0
      // 5e: getfield dev/southside/hud/WatermarkElement.panelHeight F
      // 61: fstore 12
      // 63: goto 6a
      // 66: ldc 50.0
      // 68: fstore 12
      // 6a: fload 12
      // 6c: fstore 11
      // 6e: fload 11
      // 70: fload 1
      // 71: fmul
      // 72: freturn
      // 73: ldc 75.0
      // 75: fload 1
      // 76: fmul
      // 77: freturn
      // 78: aload 0
      // 79: getfield dev/southside/hud/WatermarkElement.panelHeight F
      // 7c: fload 1
      // 7d: fmul
      // 7e: freturn
      // 7f: ldc 50.0
      // 81: fload 1
      // 82: fmul
      // 83: freturn
      return 50.0F * param1;
   }

   public WatermarkElement() {
      String[] strs = new String[]{"None", "FPS", "Player Role name", "Playtime", "Ping", "Hitokoto", "Auto Switch"};
      Integer integer = 1;
      String str = "Choose the watermark subtitle";
      String[] strs2 = strs;
      this.subtitleContent = new ModeSetting("Subtitle Content", strs2, str, 6, integer);
      this.backgroundGlow = new BooleanSetting("Background Glow", false);
      this.targetPanelWidth = 0.0F;
      this.animatedPanelWidth = 0.0F;
      this.panelWidth = 0.0F;
      this.panelHeight = 0.0F;
      this.subtitleIndex = 1;
      this.lastSubtitleSwitch = 0L;
      this.subtitleFade = 1.0F;
      this.previousSubtitle = "";
      this.fading = false;
      this.startTime = System.currentTimeMillis();
      this.hitokotoText = "曹家豪130185200910260034";
      this.lastHitokotoFetch = 0L;
      this.hitokotoFetching = new AtomicBoolean(false);
      this.watermarkModule = null;
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
      if (this.watermarkModule == null) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Watermark> clazz = Watermark.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         this.watermarkModule = (Watermark)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      }

      if (client.getNetworkHandler() != null) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         instance.beginFrame(74081765030516L, true, var6x -> this.drawPanel(instance, f3, flag, f, f2, var6x));
      }
   }

   public String getSubtitle() {
      if (this.subtitleContent.getValue() == 6) {
         long l = System.currentTimeMillis();
         if (l - this.lastSubtitleSwitch > 3000L && !this.fading) {
            this.previousSubtitle = this.getSubtitleText(this.subtitleIndex);
            int n;
            if (this.subtitleIndex < 5) {
               n = this.subtitleIndex + 1;
            } else {
               n = 1;
            }

            this.subtitleIndex = n;
            String subtitleText = this.getSubtitleText(this.subtitleIndex);
            if (!this.previousSubtitle.equals(subtitleText)) {
               this.fading = true;
               this.lastSubtitleSwitch = l;
            }
         }

         String str;
         if (this.fading) {
            long lastSubtitleSwitch = l - this.lastSubtitleSwitch;
            if (lastSubtitleSwitch < 300L) {
               this.subtitleFade = 1.0F - this.easeInOutCubic((float)lastSubtitleSwitch / 300.0F);
               str = this.previousSubtitle;
            } else if (lastSubtitleSwitch < 600L) {
               this.subtitleFade = this.easeInOutCubic((float)(lastSubtitleSwitch - 300L) / 300.0F);
               str = this.getSubtitleText(this.subtitleIndex);
            } else {
               this.fading = false;
               this.subtitleFade = 1.0F;
               str = this.getSubtitleText(this.subtitleIndex);
               this.lastSubtitleSwitch = l;
            }
         } else {
            str = this.getSubtitleText(this.subtitleIndex);
         }

         return str;
      } else {
         this.subtitleFade = 1.0F;
         return this.getSubtitleText(this.subtitleContent.getValue());
      }
   }

   public static void loadTexture(AtomicBoolean atomicBoolean, TextureCache textureCache, String str, long l) {
      atomicBoolean.set(textureCache.loadImage(l, str, Watermark.class));
   }

   public float lerp(float f, float f2, float f3) {
      return f + (f2 - f) * f3;
   }

   public String getHitokotoText() {
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      this.bob$p();
      String str;
      if (this.hitokotoText != null && !this.hitokotoText.isBlank()) {
         str = this.hitokotoText;
      } else {
         str = "曹家豪130185200910260034";
      }

      return str;
   }

   @SneakyThrows
   public void fetchHitokoto() {
      try {
         String body = HttpRequestFactory.createGet("https://v1.hitokoto.cn/?encode=text&charset=utf-8").acceptAll().getBody();
         if (body != null) {
            body = body.trim();
         }

         if (body != null && !body.isEmpty()) {
            this.hitokotoText = body;
         } else {
            this.hitokotoText = "曹家豪130185200910260034";
         }

         this.lastHitokotoFetch = System.currentTimeMillis();
      } catch (Exception exception) {
         this.hitokotoText = "曹家豪130185200910260034";
         this.lastHitokotoFetch = System.currentTimeMillis();
      } finally {
         this.hitokotoFetching.set(false);
      }
   }

   public void bob$p() {
      long l = System.currentTimeMillis();
      boolean flag;
      if (l - this.lastHitokotoFetch < 20000L && !"曹家豪130185200910260034".equals(this.hitokotoText)) {
         flag = false;
      } else {
         flag = true;
      }

      if (flag && this.hitokotoFetching.compareAndSet(false, true)) {
         AsyncExecutor.execute(this::fetchHitokoto);
      }
   }

   @Override
   public float getContentWidth(float param1, boolean param2) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IndexOutOfBoundsException: Index 0 out of bounds for length 0
      //   at java.base/jdk.internal.util.Preconditions.outOfBounds(Preconditions.java:100)
      //   at java.base/jdk.internal.util.Preconditions.outOfBoundsCheckIndex(Preconditions.java:106)
      //   at java.base/jdk.internal.util.Preconditions.checkIndex(Preconditions.java:302)
      //   at java.base/java.util.Objects.checkIndex(Objects.java:365)
      //   at java.base/java.util.ArrayList.get(ArrayList.java:428)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchPatternMatchProcessor.processStatement(SwitchPatternMatchProcessor.java:90)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchPatternMatchProcessor.processPatternMatchingRec(SwitchPatternMatchProcessor.java:40)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchPatternMatchProcessor.processPatternMatchingRec(SwitchPatternMatchProcessor.java:35)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchPatternMatchProcessor.processPatternMatchingRec(SwitchPatternMatchProcessor.java:35)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchPatternMatchProcessor.processPatternMatchingRec(SwitchPatternMatchProcessor.java:35)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchPatternMatchProcessor.processPatternMatching(SwitchPatternMatchProcessor.java:21)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:318)
      //
      // Bytecode:
      // 00: aload 0
      // 01: getfield dev/southside/hud/WatermarkElement.watermarkModule Ldev/southside/module/impl/client/Watermark;
      // 04: ifnull 83
      // 07: aload 0
      // 08: getfield dev/southside/hud/WatermarkElement.watermarkModule Ldev/southside/module/impl/client/Watermark;
      // 0b: invokevirtual dev/southside/module/impl/client/Watermark.getStyle ()Ldev/southside/setting/ModeSetting;
      // 0e: invokevirtual dev/southside/setting/ModeSetting.getCurrentValue ()Ljava/lang/String;
      // 11: astore 8
      // 13: aload 8
      // 15: astore 9
      // 17: aload 9
      // 19: bipush 0
      // 1a: invokedynamic typeSwitch (Ljava/lang/Object;I)I bsm=java/lang/runtime/SwitchBootstraps.typeSwitch (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Old", "Southside", "Retro" ]
      // 1f: tableswitch 100 -1 2 100 29 40 87
      // 3c: ldc_w 350.0
      // 3f: fload 1
      // 40: fmul
      // 41: ldc 16.0
      // 43: fload 1
      // 44: fmul
      // 45: fadd
      // 46: freturn
      // 47: aload 0
      // 48: getfield dev/southside/hud/WatermarkElement.animatedPanelWidth F
      // 4b: ldc 0.0
      // 4d: fcmpl
      // 4e: ifle 5a
      // 51: aload 0
      // 52: getfield dev/southside/hud/WatermarkElement.animatedPanelWidth F
      // 55: fstore 12
      // 57: goto 60
      // 5a: aload 0
      // 5b: getfield dev/southside/hud/WatermarkElement.targetPanelWidth F
      // 5e: fstore 12
      // 60: fload 12
      // 62: fstore 11
      // 64: fload 11
      // 66: ldc 0.0
      // 68: fcmpg
      // 69: ifgt 71
      // 6c: ldc_w 200.0
      // 6f: fstore 11
      // 71: fload 11
      // 73: fload 1
      // 74: fmul
      // 75: freturn
      // 76: ldc_w 240.0
      // 79: aload 0
      // 7a: getfield dev/southside/hud/WatermarkElement.panelWidth F
      // 7d: invokestatic java/lang/Math.max (FF)F
      // 80: fload 1
      // 81: fmul
      // 82: freturn
      // 83: ldc_w 200.0
      // 86: fload 1
      // 87: fmul
      // 88: freturn
      return 200.0F * param1;
   }

   public void drawPanel(NanoVGRenderer nanoVGRenderer, float f, boolean flag, float f2, float f3, long l) {
      String currentValue = this.watermarkModule.getStyle().getCurrentValue();
      switch (currentValue) {
         case "Southside":
            Watermark watermarkModule = this.watermarkModule;
            String clientName = watermarkModule.clientName.getValue();
            String str;
            if (clientName != null && !clientName.isBlank()) {
               str = clientName.trim();
            } else {
               str = "Southside";
            }

            String subtitle = this.getSubtitle();
            String str2;
            if (subtitle.isEmpty()) {
               str2 = str + " NextGen";
            } else {
               str2 = str + " NextGen · " + subtitle;
            }

            SvgIcon brandLogoIcon = SvgIcons.brandLogoIcon;
            this.targetPanelWidth = nanoVGRenderer.getTextWidth(l, str2, 10.0F, FontRegistry.interSemiBold) + 6.0F + 22.0F;
            this.panelHeight = nanoVGRenderer.getLineHeight(l, 10.0F, FontRegistry.interSemiBold) * 2.0F;
            float f4 = 0.15F;
            this.animatedPanelWidth = this.lerp(this.animatedPanelWidth, this.targetPanelWidth, f4);
            float contentWidth = this.getContentWidth(f, flag);
            float contentHeight = this.getContentHeight(f, flag);
            nanoVGRenderer.drawRoundedRect(l, f2, f3, contentWidth, 51467338689617L, contentHeight, new Color(129, 129, 129, 180).getRGB(), 5.0F * f);
            if (this.backgroundGlow.getValue()) {
               nanoVGRenderer.drawRoundedGlowShadow(l, f2, f3, contentWidth, contentHeight, 10.0F * f, 0.0F, 5.0F * f, new Color(167, 166, 166, 180));
            }

            nanoVGRenderer.drawSvgIconTinted(l, brandLogoIcon, f2 + 5.0F * f, f3 + 2.0F * f, 14158315226253L, 15.0F * f, 15.0F * f, Color.WHITE.getRGB(), 3.0F);
            int n = new Color(255, 255, 255, (int)(255.0F * this.subtitleFade)).getRGB();
            nanoVGRenderer.drawTextLeftTop(l, str2, f2 + 22.0F * f, f3 + 10.5F * f, n, 10.0F * f, FontRegistry.interSemiBold);
            break;
         case "SigmaJello":
            TextureCache textureCache = TextureCache.ge;
            AtomicBoolean atomicBoolean = new AtomicBoolean(false);
            String str3 = "/assets/southside/textures/gui/hud/watermark/watermark.png";
            float f5 = 1.0F;
            nanoVGRenderer.renderFrame(var2x -> loadTexture(atomicBoolean, textureCache, "/assets/southside/textures/gui/hud/watermark/watermark.png", var2x));
            if (!atomicBoolean.get()) {
               return;
            }

            nanoVGRenderer.drawImage(l, str3, 0.0F, 0.0F, 170.0F * f5, 104.0F * f5, Watermark.class);
            break;
         case "Retro":
            NanoVGRenderer instance = NanoVGRenderer.instance;
            Watermark watermarkModule2 = this.watermarkModule;
            String clientName2 = watermarkModule2.clientName.getValue();
            String str4;
            if (clientName2 != null && !clientName2.isBlank()) {
               str4 = clientName2.trim();
            } else {
               str4 = "Southside";
            }

            float textWidth = instance.getTextWidth(l, str4, 25.0F * f, FontRegistry.interSemiBold);
            float f6 = Math.max(240.0F * f, 89.0F * f + textWidth);
            float f7 = 75.0F * f;
            this.panelWidth = f6 / f;
            this.panelHeight = f7 / f;
            float f8 = 12.0F * f;
            float f9 = 65.0F * f;
            SvgIcon brandLogoIcon2 = SvgIcons.brandLogoIcon;
            instance.drawRoundedRectVarying(l, f2 + f9, f3, f6 - f9, f7, new Color(0, 0, 0, 127).getRGB(), 0.0F, f8, f8, 0.0F);
            instance.drawRoundedRectVarying(l, f2, f3, f9, f7, Color.WHITE.getRGB(), f8, 0.0F, 0.0F, f8);
            instance.drawTextLeftTop(
               l, str4, f2 + f9 + 12.0F * f, f3 + 31.0F * f, Color.WHITE.getRGB(), 25.0F * f, FontRegistry.interSemiBold
            );
            instance.drawTextLeftTop(
               l,
               "Next Generation",
               f2 + f9 + 12.0F * f,
               f3 + 53.0F * f,
               new Color(200, 200, 200).getRGB(),
               18.0F * f,
               FontRegistry.interRegular
            );
            float f10 = 50.0F * f;
            float f11 = f2 + (f9 - f10) / 2.0F;
            float f12 = f3 + (f7 - f10) / 2.0F;
            instance.drawSvgIconTinted(l, brandLogoIcon2, f11, f12, 14158315226253L, f10, f10, new Color(0, 0, 0).getRGB(), 30.0F);
            break;
         default:
            Watermark watermarkModule3 = this.watermarkModule;
            String clientName3 = watermarkModule3.clientName.getValue();
            String str5;
            if (clientName3 != null && !clientName3.isBlank()) {
               str5 = clientName3.trim();
            } else {
               str5 = "Southside";
            }

            String str6 = str5 + "   ";
            String str7 = "nextgen";
            float f13 = 28.0F * f;
            float f14 = 20.0F * f;
            float textWidth2 = FontManager.defaultFont.getTextWidth(str6, f13) + FontManager.defaultFont.getTextWidth(str7, f14);
            float textWidth3 = FontManager.defaultFont.getTextWidth(str6, f13);
            float f15 = 8.0F * f;
            float f16 = f15 * 2.0F + textWidth2;
            float f17 = FontManager.defaultFont.getFontHeight(f13) + f15 * 2.0F;
            float f18 = 8.0F * f;
            Color color = new Color(0, 0, 0, 100);
            float f19 = f18;
            float f20 = f17;
            float f21 = f16;
            NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
            NanoVG.nvgRoundedRect(NanoVgCleanup.nvgContextHandle, f2, f3, f21, f20, f19);
            NVGColor nvgColor = NVGColor.calloc();
            nvgColor.r((float)color.getRed() / 255.0F)
               .g((float)color.getGreen() / 255.0F)
               .b((float)color.getBlue() / 255.0F)
               .a((float)color.getAlpha() / 255.0F);
            NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
            nvgColor.free();
            NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
            NanoVgPainter.closePath();
            f16 = f15 * 2.0F + textWidth2;
            f17 = FontManager.defaultFont.getFontHeight(f13) + f15 * 2.0F;
            float f22 = 8.0F * f;
            f19 = 10.0F;
            f20 = f17;
            f21 = f16;
            NVGPaint nvgPaint = NVGPaint.calloc();
            long nvgContextHandle = NanoVgCleanup.nvgContextHandle;
            Color color2 = new Color(0, 0, 0, 80);
            NVGColor nvgColor2 = NVGColor.calloc();
            nvgColor2.r((float)color2.getRed() / 255.0F).g((float)color2.getGreen() / 255.0F).b((float)color2.getBlue() / 255.0F).a((float)color2.getAlpha() / 255.0F);
            color2 = new Color(0, 0, 0, 0);
            NVGColor nvgColor3 = NVGColor.calloc();
            nvgColor3.r((float)color2.getRed() / 255.0F).g((float)color2.getGreen() / 255.0F).b((float)color2.getBlue() / 255.0F).a((float)color2.getAlpha() / 255.0F);
            NanoVG.nvgBoxGradient(nvgContextHandle, f2, f3, f21, f20, f22, f19, nvgColor2, nvgColor3, nvgPaint);
            NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
            NanoVG.nvgRect(NanoVgCleanup.nvgContextHandle, f2 - f19, f3 - f19, f21 + f19 * 2.0F, f20 + f19 * 2.0F);
            NanoVG.nvgRoundedRect(NanoVgCleanup.nvgContextHandle, f2, f3, f21, f20, f22);
            NanoVG.nvgPathWinding(NanoVgCleanup.nvgContextHandle, 2);
            NanoVG.nvgFillPaint(NanoVgCleanup.nvgContextHandle, nvgPaint);
            NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
            nvgPaint.free();
            FontRenderer2 defaultFont = FontManager.defaultFont;
            f16 = f2 + f15;
            f17 = f3 + f15;
            new Object[]{null, 0}[0] = 100853705404629L;
            Float floatValue = f13;
            Float floatValue2 = f17;
            Float floatValue3 = f16;
            FontRenderer2 fontRenderer2 = defaultFont;
            String currentValue2 = Theme.modeSetting.getCurrentValue();
            byte b = -1;
            switch (currentValue2.hashCode()) {
               case 83201:
                  if (currentValue2.equals("Sky")) {
                     b = 0;
                  }
               default:
                  fontRenderer2.drawTextLeftAligned(str6, floatValue3, floatValue2, floatValue, switch (b) {
                     case 0 -> {
                        int n2 = Theme.numberSetting.getValue().intValue();
                        boolean flag2 = false;
                        nvgContextHandle = 76251396676858L;
                        int n3 = n2;
                        int n4 = (int)((System.currentTimeMillis() / (long)n3 + 0L) % 360L);
                        n4 %= 360;
                        float f23;
                        if ((double)((float)((double)n4 / 360.0)) < 0.5) {
                           f23 = -((float)((double)n4 / 360.0));
                        } else {
                           f23 = (float)((double)n4 / 360.0);
                        }

                        yield Color.getHSBColor(f23, 0.5F, 1.0F);
                     }
                     default -> Color.WHITE;
                  });
                  FontRenderer2 defaultFont2 = FontManager.defaultFont;
                  f16 = f2 + f15 + textWidth3;
                  f17 = f3 + FontManager.defaultFont.getFontHeight(f13) / 2.0F + f15 - FontManager.defaultFont.getFontHeight(f14) / 2.0F;
                  Color color3 = Color.WHITE;
                  f20 = f17;
                  f21 = f16;
                  FontRenderer2 fontRenderer22 = defaultFont2;
                  int rgb = color3.getRGB();
                  int n5 = (rgb & 16579836) >> 2 | rgb & 0xFF000000;
                  fontRenderer22.ala$k(str7, f21 + 0.5F, f20 + 0.5F, f14, new Color(n5));
                  fontRenderer22.ala$k(str7, f21, f20, f14, color3);
                  this.panelWidth = f15 * 2.0F + textWidth2;
                  this.panelHeight = FontManager.defaultFont.getFontHeight(f13) + f15 * 2.0F;
            }
      }
   }

   public String getSubtitleText(int n) {
      switch (n) {
         case 0:
         default:
            return "";
         case 1:
            int currentFps = client.getCurrentFps();
            return currentFps + " FPS";
         case 2:
            String str;
            if (client.player != null) {
               str = client.player.getName().getString();
            } else {
               String[] strs = STRING_ARRAY;
               str = strs[6];
            }

            return str;
         case 3:
            long l = (System.currentTimeMillis() - this.startTime) / 1000L;
            long l2 = l / 3600L;
            long l3 = l % 3600L / 60L;
            long l4 = l % 60L;
            return String.format("%02d:%02d:%02d", l2, l3, l4);
         case 4:
            String str2;
            if (client.player != null) {
               str2 = client.player.getPlayerListEntry().getLatency() + " ms";
            } else {
               str2 = STRING_ARRAY[15];
            }

            return str2;
         case 5:
         case 6:
            return this.getHitokotoText();
      }
   }

   public float easeInOutCubic(float f) {
      float f2;
      if (f < 0.5F) {
         f2 = 4.0F * f * f * f;
      } else {
         f2 = 1.0F - (float)Math.pow((double)(-2.0F * f + 2.0F), 3.0) / 2.0F;
      }

      return f2;
   }
}
