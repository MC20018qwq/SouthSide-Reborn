package dev.southside.render;

import lombok.Generated;

public enum ShaderType {
   VERTEX("Vertex", 35633),
   FRAGMENT("Fragment", 35632);

   public final String displayName;
   public final int glShaderType;

   public static ShaderType byName(String name) {
      return Enum.valueOf(ShaderType.class, name);
   }

   @Generated
   private ShaderType(String displayName, int glShaderType) {
      this.displayName = displayName;
      this.glShaderType = glShaderType;
   }

}
