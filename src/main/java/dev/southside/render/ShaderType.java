package dev.southside.render;

import lombok.Generated;

public enum ShaderType {
   VERTEX("Vertex", 35633),
   FRAGMENT("Fragment", 35632);

   public final String displayName;
   public final int glShaderType;

   public static ShaderType byName(String str) {
      return Enum.valueOf(ShaderType.class, str);
   }

   @Generated
   private ShaderType(String str, int n) {
      this.displayName = str;
      this.glShaderType = n;
   }

   static {
      values();
   }
}
