package dev.southside.utils.render;

import net.minecraft.entity.Entity;

public interface EntityRenderStateAccessor {
   void setEntity(Entity entity);

   Entity getEntity();
}
