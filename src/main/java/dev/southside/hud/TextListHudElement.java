package dev.southside.hud;

import dev.southside.data.OneColor;
import dev.southside.event.EventManager;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.util.ClientPlatform;
import dev.southside.util.render.MatrixStackWrapper;
import dev.southside.util.render.TextRenderUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.client.gui.DrawContext;

public abstract class TextListHudElement extends BackgroundHudElement {
   public transient List<String> entries;
   public ColorSetting textColor;
   public ModeSetting textType;
   public static long[] encryptedIntConstants;
   public static Integer[] decodedIntConstants;
   public static Map<Object, Object[]> cipherCache;

   public void drawText(String str, float f, float f2, float f3) {
      TextRenderUtil.drawString(
         str, f, f2, this.textColor.getValue().getArgb(), TextRenderUtil.TextShadowType.fromOrdinal(this.textType.getValue()), f3
      );
   }

   public abstract void collectEntries(List list, boolean flag);

   public TextListHudElement(long l, int n, int n2) {
      super(109847073444536L ^ l ^ 35015924325828L, (float)0, (float)0);
      l = 109847073444536L ^ l;
      this.entries = new ArrayList<>();
      this.textColor = new ColorSetting(
         "Text Color",
         new OneColor(
            decryptInt2(49, 919369087945117784L ^ l), decryptInt2(30057, 2218787428384400642L ^ l), decryptInt2(30057, 2218787428384400642L ^ l)
         )
      );
      String[] strs = new String[]{"No Shadow", "Shadow", "Full Shadow"};
      Integer integer = 0;
      String str = "";
      this.textType = new ModeSetting("Text Type", strs, str, 1, integer);
      EventManager.instance.register(new TextListHudElement.HudListRefresher());
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      if (this.entries == null) {
         return 0.0F;
      } else {
         float f2 = 0.0F;

         for (String str : this.entries) {
            f2 = Math.max(f2, this.measureTextWidth(str, f));
         }

         return f2;
      }
   }

   public TextListHudElement(
      float f,
      float f2,
      float f3,
      boolean flag,
      boolean flag2,
      float f4,
      float f5,
      long l,
      float f6,
      OneColor oneColor,
      boolean flag3,
      float f7,
      OneColor oneColor2
   ) {
      super(f, f2, f3, flag, flag2, f4, f5, 109847073444536L ^ l ^ 138862690636742L, f6, oneColor, flag3, f7, oneColor2);
      l = 109847073444536L ^ l;
      this.entries = new ArrayList<>();
      this.textColor = new ColorSetting(
         "Text Color",
         new OneColor(
            decryptInt2(30057, 2218833477465932288L ^ l), decryptInt2(30057, 2218833477465932288L ^ l), decryptInt2(30057, 2218833477465932288L ^ l)
         )
      );
      String[] strs = new String[]{"No Shadow", "Shadow", "Full Shadow"};
      Integer integer = 0;
      String str = "";
      this.textType = new ModeSetting("Text Type", strs, str, 1, integer);
      EventManager.instance.register(new TextListHudElement.HudListRefresher());
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      return this.entries == null ? 0.0F : (float)(this.entries.size() * 12 - 4) * f;
   }

   public static int decryptInt2(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 10716;
      if (decodedIntConstants[constantIndex] == null) {
         byte[] keyBytes = new byte[]{
            (byte)((int)(decryptionKey >>> 56)),
            (byte)((int)(decryptionKey >>> 48)),
            (byte)((int)(decryptionKey >>> 40)),
            (byte)((int)(decryptionKey >>> 32)),
            (byte)((int)(decryptionKey >>> 24)),
            (byte)((int)(decryptionKey >>> 16)),
            (byte)((int)(decryptionKey >>> 8)),
            (byte)((int)decryptionKey)
         };
         long encryptedBlock = encryptedIntConstants[constantIndex];
         byte[] encryptedBytes = new byte[]{
            (byte)((int)(encryptedBlock >>> 56)),
            (byte)((int)(encryptedBlock >>> 48)),
            (byte)((int)(encryptedBlock >>> 40)),
            (byte)((int)(encryptedBlock >>> 32)),
            (byte)((int)(encryptedBlock >>> 24)),
            (byte)((int)(encryptedBlock >>> 16)),
            (byte)((int)(encryptedBlock >>> 8)),
            (byte)((int)encryptedBlock)
         };
         Long threadId = Thread.currentThread().threadId();
         Object[] cipherContext = cipherCache.get(threadId);

         byte[] decryptedBytes;
         try {
            if (cipherContext == null) {
               cipherContext = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(threadId, cipherContext);
            }

            DESKeySpec desKeySpec = new DESKeySpec(keyBytes);
            SecretKey secretKey = ((SecretKeyFactory)cipherContext[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)cipherContext[0];
            cipher.init(2, secretKey, (IvParameterSpec)cipherContext[2]);
            decryptedBytes = cipher.doFinal(encryptedBytes);
         } catch (Exception exception) {
            throw new RuntimeException("southside/tm/fT", exception);
         }

         int decodedValue = (decryptedBytes[4] & 255) << 24 | (decryptedBytes[5] & 255) << 16 | (decryptedBytes[6] & 255) << 8 | decryptedBytes[7] & 255;
         decodedIntConstants[constantIndex] = decodedValue;
      }

      return decodedIntConstants[constantIndex];
   }

   public TextListHudElement(long l) {
      this(109847073444536L ^ l ^ 94131767833212L, 0, 0);
   }

   public void onListUpdated(List list, boolean flag) {
   }

   public float measureTextWidth(String str, float f) {
      return (float)ClientPlatform.getRenderer().getTextWidth(str) * f;
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
      if (this.entries != null && this.entries.size() != 0) {
         float f4 = f2;

         for (String str : this.entries) {
            this.drawText(str, f, f4, f3);
            f4 += 12.0F * f3;
         }
      }
   }

   @Override
   public boolean canRenderBgLayer() {
      return super.canRenderBgLayer() && this.entries != null && this.entries.size() > 0;
   }

   static {
      clinit$body();
   }

   @Override
   public void refreshContent(boolean flag) {
      this.onListUpdated(this.entries, flag);
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      encryptedIntConstants = new long[]{8309588662272456582L, -4052172730129239378L, 6451184769928097442L};
      decodedIntConstants = new Integer[3];
   }

   public class HudListRefresher {
      @EventTarget
      public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
         if (clientTickPostEvent.getPhase() == EventPhase.PRE && TextListHudElement.this.shouldDisplay()) {
            TextListHudElement.this.entries.clear();
            TextListHudElement.this.collectEntries(TextListHudElement.this.entries, HudManager.renderingDisabled);
         }
      }

      private HudListRefresher() {
      }
   }
}
