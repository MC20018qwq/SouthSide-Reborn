package dev.southside.render;

import dev.southside.config.ClientPreferences;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientRenderEvent;
import dev.southside.event.impl.SetScreenEvent;
import dev.southside.gui.BlurScreen;
import dev.southside.mixin.GameRendererAccessor;
import dev.southside.util.MinecraftUtil;
import dev.southside.util.render.BlurRenderer;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BlurManager implements BlurRenderer {
   public static final Identifier identifier = Identifier.of("southside:blur");
   public static final float FLOAT_VALUE = 60.0F;
   public static final float FLOAT_VALUE2 = 0.25F;
   public static final float FLOAT_VALUE3 = 0.01F;
   public static final float FLOAT_VALUE4 = 0.005F;
   public static final float FLOAT_VALUE5 = 1.0F;
   public static final float FLOAT_VALUE6 = 0.01F;
   public static final float FLOAT_VALUE7 = 0.01F;
   public static final long LONG_VALUE = 1000000000L;
   public static final long LONG_VALUE2 = 3000L;
   public final Logger logger = LogManager.getLogger("OneConfig - Blur");
   public boolean blurRequested;
   public float currentRadius;
   public float appliedRadius = -1.0F;
   public float appliedSampleRate = -1.0F;
   public PostEffectProcessor postEffectProcessor;
   public long lastFrameNanos = Long.MIN_VALUE;
   public long nextLogMillis;
   public static final long[] LONG_VALUE_ARRAY = new long[]{
      2948461667474270121L, -6308346632924154144L, 7299826702714350835L, -5957990467285360726L, 966335645051237107L
   };
   public static final Long[] LONG_ARRAY = new Long[5];
   public static final Map<Object, Object[]> map = new HashMap<>(13);

   public float xw(long l) {
      if (this.lastFrameNanos == Long.MIN_VALUE) {
         this.lastFrameNanos = l;
         return 0.0F;
      } else {
         long lastFrameNanos = l - this.lastFrameNanos;
         this.lastFrameNanos = l;
         return lastFrameNanos <= 0L ? 0.0F : Math.min(0.25F, (float)lastFrameNanos / 1.0E9F);
      }
   }

   public void logThrottled(String str, Exception exception) {
      long l = System.currentTimeMillis();
      if (l >= this.nextLogMillis) {
         this.logger.error(str, (Throwable)exception);
         this.nextLogMillis = l + xw(871);
      }
   }

   public float approachValue(float f, float f2, float f3) {
      if (f3 <= 0.0F || f == f2) {
         return f;
      } else {
         return f < f2 ? Math.min(f2, f + f3) : Math.max(f2, f - f3);
      }
   }

   public void xw(String str) {
      if (this.isBlurActive()) {
         try {
            ((GameRendererAccessor)MinecraftUtil.getClient().gameRenderer).invokeClearPostProcessor();
            this.postEffectProcessor = null;
            this.appliedRadius = -1.0F;
            this.appliedSampleRate = -1.0F;
            this.lastFrameNanos = Long.MIN_VALUE;
            this.logger.info("Blur shader disabled ({})", str);
         } catch (Exception exception) {
            this.logThrottled("Error disabling blur shader (" + str + ")", exception);
         }
      }
   }

   @EventTarget
   public void onSetScreen(SetScreenEvent setScreenEvent) {
      this.setBlurScreen(setScreenEvent.screen);
   }

   public static long xw(int n) {
      int n2 = n ^ 8653 ^ 8875;
      if (LONG_ARRAY[n2] == null) {
         byte[] bs = new byte[]{94, 99, 79, 24, -88, -46, -95, -51};
         long l = LONG_VALUE_ARRAY[n2];
         byte[] bs2 = new byte[]{
            (byte)((int)(l >>> 56)),
            (byte)((int)(l >>> 48)),
            (byte)((int)(l >>> 40)),
            (byte)((int)(l >>> 32)),
            (byte)((int)(l >>> 24)),
            (byte)((int)(l >>> 16)),
            (byte)((int)(l >>> 8)),
            (byte)((int)l)
         };
         Long longValue = Thread.currentThread().threadId();
         Object[] objs = map.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               map.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("southside/tm/B2", exception);
         }

         long l2 = ((long)bs3[0] & 255L) << 56
            | ((long)bs3[1] & 255L) << 48
            | ((long)bs3[2] & 255L) << 40
            | ((long)bs3[3] & 255L) << 32
            | ((long)bs3[4] & 255L) << 24
            | ((long)bs3[5] & 255L) << 16
            | ((long)bs3[6] & 255L) << 8
            | (long)bs3[7] & 255L;
         LONG_ARRAY[n2] = l2;
      }

      return LONG_ARRAY[n2];
   }

   @Override
   public void setBlurScreen(Object obj) {
      if (MinecraftUtil.getWorld() == null) {
         this.blurRequested = false;
         this.currentRadius = 0.0F;
         this.appliedRadius = -1.0F;
         this.appliedSampleRate = -1.0F;
         this.postEffectProcessor = null;
         this.lastFrameNanos = Long.MIN_VALUE;
         this.xw("world not ready");
      } else {
         boolean flag;
         boolean flag2;
         label45: {
            this.appliedRadius = -1.0F;
            this.appliedSampleRate = -1.0F;
            flag = ClientPreferences.isSmartResetEnabled(57435922473901L).enableBlur.getValue();
            if (flag && obj instanceof BlurScreen blurScreen && blurScreen.shouldBlur()) {
               flag2 = true;
               break label45;
            }

            flag2 = false;
         }

         this.blurRequested = flag2;
         if (this.blurRequested) {
            if (!this.xw()) {
               try {
                  this.logger.info("Attempting to load blur shader: {}", identifier);
                  ((GameRendererAccessor)MinecraftUtil.getClient().gameRenderer).invokeSetPostProcessor(identifier);
                  this.postEffectProcessor = null;
                  this.appliedRadius = -1.0F;
                  this.appliedSampleRate = -1.0F;
                  this.lastFrameNanos = Long.MIN_VALUE;
                  boolean blurActive = this.isBlurActive();
                  if (blurActive) {
                     this.logger.info("Blur shader loaded successfully");
                  } else {
                     this.logger.warn("Blur shader failed to load - no active OneConfig blur detected");
                  }
               } catch (Exception exception) {
                  this.logThrottled("Failed to load blur shader: " + identifier, exception);
                  this.xw("failed to load");
               }
            }
         } else {
            if (!flag) {
               this.logger.info("Blur preference disabled, fading out");
            }
         }
      }
   }

   public void applyBlurUniforms(float f, float f2) {
      if (this.isBlurActive()) {
         try {
            PostEffectProcessor postEffectProcessor = this.postEffectProcessor;
            if (postEffectProcessor == null) {
               postEffectProcessor = MinecraftUtil.getClient().getShaderLoader().loadPostEffect(identifier, DefaultFramebufferSet.MAIN_ONLY);
               this.postEffectProcessor = postEffectProcessor;
            }

            if (postEffectProcessor != null) {
               postEffectProcessor.setUniforms("Radius", f);
               postEffectProcessor.setUniforms("SampleRate", f2);
               postEffectProcessor.setUniforms("DualSampleEnabled", 0.0F);
               this.appliedRadius = f;
               this.appliedSampleRate = f2;
            }
         } catch (Exception exception) {
            this.postEffectProcessor = null;
            this.logThrottled("Failed to update blur uniforms: radius=" + f + ", sampleRate=" + f2, exception);
         }
      }
   }

   public boolean isBlurActive() {
      Identifier postProcessorId = MinecraftUtil.getClient().gameRenderer.getPostProcessorId();
      boolean flag;
      if (postProcessorId != null && postProcessorId.equals(identifier)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onClientRender(ClientRenderEvent clientRenderEvent) {
      if (clientRenderEvent.fqf$0 == EventPhase.PRE) {
         long l = System.nanoTime();
         if (MinecraftUtil.getWorld() == null) {
            this.blurRequested = false;
            this.currentRadius = 0.0F;
            this.appliedRadius = -1.0F;
            this.appliedSampleRate = -1.0F;
            this.postEffectProcessor = null;
            this.lastFrameNanos = Long.MIN_VALUE;
            this.xw("world not ready");
         } else if (this.blurRequested || !(this.currentRadius <= 0.01F) || this.isBlurActive()) {
            ClientPreferences clientPreferences = ClientPreferences.isSmartResetEnabled(57435922473901L);
            float f = Math.max(0.0F, clientPreferences.blurMaxRadius.getValue().floatValue());
            float f2 = Math.max(0.005F, clientPreferences.blurFadeStep.getValue().floatValue()) * 60.0F;
            float f3 = Math.max(1.0F, clientPreferences.blurSampleRate.getValue().floatValue());
            float f4;
            if (this.blurRequested) {
               f4 = f;
            } else {
               f4 = 0.0F;
            }

            float f5 = this.xw(l);
            float f6 = f2 * f5;
            this.currentRadius = this.approachValue(this.currentRadius, f4, f6);
            if (this.currentRadius <= 0.01F) {
               this.currentRadius = 0.0F;
               if (!this.blurRequested) {
                  this.appliedRadius = -1.0F;
                  this.appliedSampleRate = -1.0F;
                  this.postEffectProcessor = null;
                  this.xw("fade finished");
               }
            } else {
               label49:
               if (this.isBlurActive()) {
                  float f7 = Math.max(this.currentRadius, 0.01F);
                  boolean flag;
                  if (Math.abs(f7 - this.appliedRadius) < 0.01F) {
                     flag = true;
                  } else {
                     flag = false;
                  }

                  boolean flag2;
                  if (Math.abs(f3 - this.appliedSampleRate) < 0.01F) {
                     flag2 = true;
                  } else {
                     flag2 = false;
                  }

                  if (!flag || !flag2) {
                     this.applyBlurUniforms(f7, f3);
                  }
               } else if (!this.xw()) {
                  try {
                     ((GameRendererAccessor)MinecraftUtil.getClient().gameRenderer).invokeSetPostProcessor(identifier);
                     this.postEffectProcessor = null;
                     this.appliedRadius = -1.0F;
                     this.appliedSampleRate = -1.0F;
                     break label49;
                  } catch (Exception exception) {
                     this.logThrottled("Failed to re-load blur shader during fade update", exception);
                  }
               }
            }
         }
      }
   }

   public boolean xw() {
      boolean flag;
      if (MinecraftUtil.getClient().gameRenderer.getPostProcessorId() != null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }
}
