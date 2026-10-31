package dev.southside.gui.animation;

import java.util.function.Function;
import lombok.Generated;

public enum Easing {
   LINEAR(Easing::linear),
   EASE_IN_QUAD(Easing::easeInQuad),
   EASE_OUT_QUAD(Easing::easeOutQuad),
   EASE_IN_OUT_QUAD(Easing::easeInOutQuad),
   EASE_IN_CUBIC(Easing::easeInCubic),
   EASE_OUT_CUBIC(Easing::easeOutCubic),
   EASE_IN_OUT_CUBIC(Easing::easeInOutCubic),
   EASE_IN_QUART(Easing::easeInQuart),
   EASE_OUT_QUART(Easing::easeOutQuart),
   EASE_IN_OUT_QUART(Easing::easeInOutQuart),
   EASE_IN_QUINT(Easing::easeInQuint),
   EASE_OUT_QUINT(Easing::easeOutQuint),
   EASE_IN_OUT_QUINT(Easing::easeInOutQuint),
   EASE_IN_SINE(Easing::easeInSine),
   EASE_OUT_SINE(Easing::easeOutSine),
   EASE_IN_OUT_SINE(Easing::easeInOutSine),
   EASE_IN_EXPO(Easing::easeInExpo),
   EASE_OUT_EXPO(Easing::easeOutExpo),
   EASE_IN_OUT_EXPO(Easing::easeInOutExpo),
   EASE_IN_CIRC(Easing::easeInCirc),
   EASE_OUT_CIRC(Easing::easeOutCirc),
   EASE_IN_OUT_CIRC(Easing::easeInOutCirc),
   SIGMOID(Easing::sigmoid),
   EASE_OUT_ELASTIC(Easing::easeOutElastic),
   EASE_IN_BACK(Easing::easeInBack),
   EASE_OUT_BACK(Easing::easeOutBack),
   EASE_IN_OUT_ELASTIC(Easing::easeInOutElastic),
   EASE_OUT_BOUNCE(Easing::easeOutBounce),
   EASE_IN_OUT_BOUNCE(Easing::easeInOutBounce),
   EASE_IN_OUT_BACK(Easing::easeInOutBack);

   public final Function<Double, Double> function;
   public static final Easing[] values = valuesArray();

   public static Double easeInOutCirc(Double doubleValue) {
      double d;
      if (doubleValue < 0.5) {
         d = (1.0 - Math.sqrt(1.0 - 4.0 * doubleValue * doubleValue)) / 2.0;
      } else {
         d = (Math.sqrt(1.0 - 4.0 * (doubleValue - 1.0) * doubleValue) + 1.0) / 2.0;
      }

      return d;
   }

   @Generated
   public Function<Double, Double> getFunction() {
      return this.function;
   }

   public static Double easeOutCubic(Double doubleValue) {
      doubleValue = doubleValue - 1.0;
      return doubleValue * doubleValue * doubleValue + 1.0;
   }

   public static Double easeInExpo(Double doubleValue) {
      double d;
      if (doubleValue == 0.0) {
         d = 0.0;
      } else {
         d = Math.pow(2.0, 10.0 * doubleValue - 10.0);
      }

      return d;
   }

   public static Easing[] valuesArray() {
      return new Easing[]{
         LINEAR,
         EASE_IN_QUAD,
         EASE_OUT_QUAD,
         EASE_IN_OUT_QUAD,
         EASE_IN_CUBIC,
         EASE_OUT_CUBIC,
         EASE_IN_OUT_CUBIC,
         EASE_IN_QUART,
         EASE_OUT_QUART,
         EASE_IN_OUT_QUART,
         EASE_IN_QUINT,
         EASE_OUT_QUINT,
         EASE_IN_OUT_QUINT,
         EASE_IN_SINE,
         EASE_OUT_SINE,
         EASE_IN_OUT_SINE,
         EASE_IN_EXPO,
         EASE_OUT_EXPO,
         EASE_IN_OUT_EXPO,
         EASE_IN_CIRC,
         EASE_OUT_CIRC,
         EASE_IN_OUT_CIRC,
         SIGMOID,
         EASE_OUT_ELASTIC,
         EASE_IN_BACK,
         EASE_OUT_BACK,
         EASE_IN_OUT_ELASTIC,
         EASE_OUT_BOUNCE,
         EASE_IN_OUT_BOUNCE,
         EASE_IN_OUT_BACK
      };
   }

   public static Double easeInCubic(Double doubleValue) {
      return doubleValue * doubleValue * doubleValue;
   }

   public static Easing fromName(String str) {
      return Enum.valueOf(Easing.class, str);
   }

   public static Double easeInOutExpo(Double doubleValue) {
      double d;
      if (doubleValue == 0.0) {
         d = 0.0;
      } else if (doubleValue == 1.0) {
         d = 1.0;
      } else if (doubleValue < 0.5) {
         d = Math.pow(2.0, 20.0 * doubleValue - 10.0) / 2.0;
      } else {
         d = (2.0 - Math.pow(2.0, -20.0 * doubleValue + 10.0)) / 2.0;
      }

      return d;
   }

   public static Double linear(Double doubleValue) {
      return doubleValue;
   }

   public static Double easeInSine(Double doubleValue) {
      return 1.0 - Math.cos(doubleValue * Math.PI / 2.0);
   }

   public static Double easeInOutCubic(Double doubleValue) {
      double d;
      if (doubleValue < 0.5) {
         d = 4.0 * doubleValue * doubleValue * doubleValue;
      } else {
         d = (doubleValue - 1.0) * (2.0 * doubleValue - 2.0) * (2.0 * doubleValue - 2.0) + 1.0;
      }

      return d;
   }

   public static Double easeInOutBack(Double doubleValue) {
      double d = 1.70158;
      double d2 = d * 1.525;
      double d3;
      if (doubleValue < 0.5) {
         d3 = Math.pow(2.0 * doubleValue, 2.0) * ((d2 + 1.0) * 2.0 * doubleValue - d2) / 2.0;
      } else {
         d3 = (Math.pow(2.0 * doubleValue - 2.0, 2.0) * ((d2 + 1.0) * (doubleValue * 2.0 - 2.0) + d2) + 2.0) / 2.0;
      }

      return d3;
   }

   public static Double easeOutBack(Double doubleValue) {
      return 1.0 + 2.70158 * Math.pow(doubleValue - 1.0, 3.0) + 1.70158 * Math.pow(doubleValue - 1.0, 2.0);
   }

   public static Double easeInQuint(Double doubleValue) {
      return doubleValue * doubleValue * doubleValue * doubleValue * doubleValue;
   }

   public static Double easeInOutQuint(Double doubleValue) {
      double d;
      if (doubleValue < 0.5) {
         d = 16.0 * doubleValue * doubleValue * doubleValue * doubleValue * doubleValue;
      } else {
         doubleValue = doubleValue - 1.0;
         d = 1.0 + 16.0 * doubleValue * doubleValue * doubleValue * doubleValue * doubleValue;
      }

      return d;
   }

   public static Double easeOutQuad(Double doubleValue) {
      return doubleValue * (2.0 - doubleValue);
   }

   public static Double easeInOutElastic(Double doubleValue) {
      double d = Math.PI * 4.0 / 9.0;
      double d2 = Math.sin((20.0 * doubleValue - 11.125) * d);
      double d3;
      if (doubleValue == 0.0) {
         d3 = 0.0;
      } else if (doubleValue == 1.0) {
         d3 = 1.0;
      } else if (doubleValue < 0.5) {
         d3 = -(Math.pow(2.0, 20.0 * doubleValue - 10.0) * d2) / 2.0;
      } else {
         d3 = Math.pow(2.0, -20.0 * doubleValue + 10.0) * d2 / 2.0 + 1.0;
      }

      return d3;
   }

   public static Double easeInQuad(Double doubleValue) {
      return doubleValue * doubleValue;
   }

   public static Double easeInBack(Double doubleValue) {
      return 2.70158 * doubleValue * doubleValue * doubleValue - 1.70158 * doubleValue * doubleValue;
   }

   public static Double easeInCirc(Double doubleValue) {
      return 1.0 - Math.sqrt(1.0 - doubleValue * doubleValue);
   }

   public static Double easeInOutQuart(Double doubleValue) {
      double d;
      if (doubleValue < 0.5) {
         d = 8.0 * doubleValue * doubleValue * doubleValue * doubleValue;
      } else {
         doubleValue = doubleValue - 1.0;
         d = 1.0 - 8.0 * doubleValue * doubleValue * doubleValue * doubleValue;
      }

      return d;
   }

   public static Double easeInOutQuad(Double doubleValue) {
      double d;
      if (doubleValue < 0.5) {
         d = 2.0 * doubleValue * doubleValue;
      } else {
         d = -1.0 + (4.0 - 2.0 * doubleValue) * doubleValue;
      }

      return d;
   }

   public static Double easeInOutSine(Double doubleValue) {
      return 1.0 - Math.cos(Math.PI * doubleValue / 2.0);
   }

   public static Double easeOutElastic(Double doubleValue) {
      double d;
      if (doubleValue == 0.0) {
         d = 0.0;
      } else if (doubleValue == 1.0) {
         d = 1.0;
      } else {
         d = Math.pow(2.0, -10.0 * doubleValue) * Math.sin((doubleValue * 10.0 - 0.75) * (Math.PI * 2.0 / 3.0)) * 0.5 + 1.0;
      }

      return d;
   }

   public static Double easeInOutBounce(Double doubleValue) {
      double d;
      if (doubleValue < 0.5) {
         d = (1.0 - EASE_OUT_BOUNCE.getFunction().apply(1.0 - 2.0 * doubleValue)) / 2.0;
      } else {
         d = (1.0 + EASE_OUT_BOUNCE.getFunction().apply(2.0 * doubleValue - 1.0)) / 2.0;
      }

      return d;
   }

   public static Double easeOutQuart(Double doubleValue) {
      doubleValue = doubleValue - 1.0;
      return 1.0 - doubleValue * doubleValue * doubleValue * doubleValue;
   }

   public static Double easeInQuart(Double doubleValue) {
      return doubleValue * doubleValue * doubleValue * doubleValue;
   }

   private Easing(Function<Double, Double> function) {
      this.function = function;
   }

   public static Double easeOutSine(Double doubleValue) {
      return Math.sin(doubleValue * Math.PI / 2.0);
   }

   public static Double easeOutCirc(Double doubleValue) {
      doubleValue = doubleValue - 1.0;
      return Math.sqrt(1.0 - doubleValue * doubleValue);
   }

   public static Double sigmoid(Double doubleValue) {
      return 1.0 / (1.0 + Math.exp(-doubleValue));
   }

   public static Double easeOutQuint(Double doubleValue) {
      doubleValue = doubleValue - 1.0;
      return 1.0 + doubleValue * doubleValue * doubleValue * doubleValue * doubleValue;
   }

   public static Double easeOutExpo(Double doubleValue) {
      double d;
      if (doubleValue == 1.0) {
         d = 1.0;
      } else {
         d = 1.0 - Math.pow(2.0, -10.0 * doubleValue);
      }

      return d;
   }

   public static Double easeOutBounce(Double doubleValue) {
      double d = 7.5625;
      double d2 = 2.75;
      if (doubleValue < 1.0 / d2) {
         return d * doubleValue * doubleValue;
      } else if (doubleValue < 2.0 / d2) {
         doubleValue = doubleValue - 1.5 / d2;
         return d * doubleValue * doubleValue + 0.75;
      } else if (doubleValue < 2.5 / d2) {
         doubleValue = doubleValue - 2.25 / d2;
         return d * doubleValue * doubleValue + 0.9375;
      } else {
         doubleValue = doubleValue - 2.625 / d2;
         return d * doubleValue * doubleValue + 0.984375;
      }
   }
}
