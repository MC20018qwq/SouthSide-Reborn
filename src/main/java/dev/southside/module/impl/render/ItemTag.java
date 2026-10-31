package dev.southside.module.impl.render;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;
import dev.southside.util.EnchantmentUtil;
import dev.southside.util.render.WorldToScreen;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class ItemTag extends Module {
   public final NumberSetting scale = new NumberSetting("Scale", 0.8F, 0.2F, 20288, 6821, 10986, 3.0F, 0.1F);
   public final NumberSetting mergeRadius = new NumberSetting("Merge Radius", 1.0F, 0.0F, 20288, 6821, 10986, 5.0F, 0.5F);
   public final NumberSetting backgroundAlpha = new NumberSetting("Background Alpha", 0.15F, 0.05F, 20288, 6821, 10986, 1.0F, 0.05F);

   public void drawGroupTag(DrawContext drawContext, Vec2f vec2f, ItemTag.DroppedItemGroup droppedItemGroup) {
      NoRender.getConfigurables();
      List<ItemTag.ItemTagLine> itemTagLines = droppedItemGroup.buildLines();
      if (!itemTagLines.isEmpty()) {
         TextRenderer textRenderer = Module.minecraftClient.textRenderer;
         int n = 0;

         for (ItemTag.ItemTagLine itemTagLine : itemTagLines) {
            n = Math.max(n, textRenderer.getWidth(itemTagLine.text()));
         }

         if (n > 0) {
            int n2 = 11 * itemTagLines.size();
            int n3 = n + 8;
            int n4 = n2 + 4;
            int n5 = -n3 / 2;
            int n6 = -(n4 + 2);
            int n7 = n5 + n3;
            int n8 = n6 + n4;
            MatrixStack matrices = drawContext.getMatrices();
            matrices.push();
            matrices.translate(vec2f.x, vec2f.y, 0.0F);
            float f = this.scale.getValue().floatValue();
            matrices.scale(f, f, 1.0F);
            float f2 = MathHelper.clamp(this.backgroundAlpha.getValue().floatValue(), 0.0F, 1.0F);
            int n9 = ((int)(f2 * 255.0F) & 0xFF) << 24;
            drawContext.fill(n5, n6, n7, n8, n9);
            int n10 = n6 + 2;

            for (ItemTag.ItemTagLine itemTagLine2 : itemTagLines) {
               int n11 = textRenderer.getWidth(itemTagLine2.text());
               int n12 = n5 + (n3 - n11) / 2;
               drawContext.drawText(textRenderer, Text.literal(itemTagLine2.text()), n12, n10, itemTagLine2.itemValue(), true);
               n10 += 11;
            }

            matrices.pop();
         }
      }
   }

   public ItemTag() {
      super(Category.Render, "ItemTag", "Display dropped item name tags");
   }

   public List<ItemTag.DroppedItemGroup> groupDroppedItems(float f) {
      ArrayList<ItemTag.DroppedItemGroup> droppedItemGroups = new ArrayList<>();
      double d = this.mergeRadius.getValue().doubleValue();
      double d2 = d * d;
      boolean flag;
      if (d > 0.0) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag2 = flag;

      for (Entity entity : Module.minecraftClient.world.getEntities()) {
         if (entity instanceof ItemEntity) {
            ItemEntity itemEntity = (ItemEntity)entity;
            if (!itemEntity.isRemoved() && !itemEntity.getStack().isEmpty()) {
               Vec3d lerpedPos = itemEntity.getLerpedPos(f);
               ItemTag.DroppedItemGroup droppedItemGroup = null;
               if (flag2) {
                  for (ItemTag.DroppedItemGroup droppedItemGroup2 : droppedItemGroups) {
                     if (droppedItemGroup2.distanceSquaredTo(lerpedPos) <= d2) {
                        droppedItemGroup = droppedItemGroup2;
                        break;
                     }
                  }
               }

               if (droppedItemGroup == null) {
                  droppedItemGroup = new ItemTag.DroppedItemGroup();
                  droppedItemGroups.add(droppedItemGroup);
               }

               droppedItemGroup.addItem(itemEntity, lerpedPos);
            }
         }
      }

      return droppedItemGroups;
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         List<ItemTag.DroppedItemGroup> droppedItemGroups = this.groupDroppedItems(gameRendererRenderEvent.getTickDelta());
         if (!droppedItemGroups.isEmpty()) {
            for (ItemTag.DroppedItemGroup droppedItemGroup : droppedItemGroups) {
               Vec3d vec3d = droppedItemGroup.getAveragePosition().add(0.0, 0.5, 0.0);
               double d = vec3d.x;
               double d2 = vec3d.y;
               double d3 = vec3d.z;
               Vec2f boxScreenCenter = WorldToScreen.getBoxScreenCenter(d, d2, d3, 0.0, 0.0);
               if (boxScreenCenter != null) {
                  this.drawGroupTag(gameRendererRenderEvent.getDrawContext(), boxScreenCenter, droppedItemGroup);
               }
            }
         }
      }
   }

   public static class DroppedItemGroup {
      public static final int INT_VALUE = -1;
      public static final int INT_VALUE2 = -10308865;
      public static final int INT_VALUE3 = -10099826;
      public static final int INT_VALUE4 = -9101;
      public static final int INT_VALUE5 = -4027393;
      public double sumX;
      public double sumY;
      public double sumZ;
      public int sampleCount;
      public final Map<String, ItemTag.ItemTagEntry> entries = new LinkedHashMap<>();
      public static Map ITEM_TAG_COLORS;

      public List<ItemTag.ItemTagLine> buildLines() {
         ArrayList<ItemTag.ItemTagLine> itemTagLines = new ArrayList<>();

         for (ItemTag.ItemTagEntry itemTagEntry : this.entries.values()) {
            itemTagLines.add(new ItemTag.ItemTagLine(itemTagEntry.count + "x " + itemTagEntry.name, itemTagEntry.itemValue));
         }

         return itemTagLines;
      }

      public void addItem(ItemEntity itemEntity, Vec3d vec3d) {
         this.sumX = this.sumX + vec3d.x;
         this.sumY = this.sumY + vec3d.y;
         this.sumZ = this.sumZ + vec3d.z;
         this.sampleCount++;
         ItemStack stack = itemEntity.getStack();
         String string = stack.getName().getString();
         int count = stack.getCount();
         int itemValue = getItemValue(stack);
         ItemTag.ItemTagEntry itemTagEntry = this.entries.get(string);
         if (itemTagEntry == null) {
            itemTagEntry = new ItemTag.ItemTagEntry(string, itemValue);
            this.entries.put(string, itemTagEntry);
         } else {
            itemTagEntry.setItemValue(itemValue);
         }

         itemTagEntry.addCount(count);
      }

      static {
         clinit$body();
      }

      private DroppedItemGroup() {
      }

      public Vec3d getAveragePosition() {
         return this.sampleCount == 0
            ? Vec3d.ZERO
            : new Vec3d(this.sumX / (double)this.sampleCount, this.sumY / (double)this.sampleCount, this.sumZ / (double)this.sampleCount);
      }

      public static int getItemValue(ItemStack itemStack) {
         NoRender.getConfigurables();
         if (itemStack != null && !itemStack.isEmpty()) {
            if (itemStack.getItem() == Items.DIAMOND) {
               return -10308865;
            } else if (itemStack.getItem() != Items.EMERALD && itemStack.getItem() != Items.SLIME_BALL) {
               ItemStack itemStack2 = itemStack;
               boolean flag;
               if (itemStack2.isEmpty()) {
                  flag = false;
               } else {
                  String string = itemStack2.getName().getString();
                  if (string.contains("一刀")) {
                     flag = true;
                  } else if (itemStack2.getComponents() != null && itemStack2.getComponents().toString().contains("一刀")) {
                     flag = true;
                  } else if (itemStack2.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2) > 100) {
                     flag = true;
                  } else {
                     flag = false;
                  }
               }

               if (flag || itemStack.getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
                  return -9101;
               } else {
                  return itemStack.getItem() == Items.END_CRYSTAL ? -4027393 : -1;
               }
            } else {
               return -10099826;
            }
         } else {
            return -1;
         }
      }

      public double distanceSquaredTo(Vec3d vec3d) {
         if (this.sampleCount == 0) {
            return Double.MAX_VALUE;
         } else {
            double sampleCount = this.sumX / (double)this.sampleCount;
            double sampleCount2 = this.sumY / (double)this.sampleCount;
            double sampleCount3 = this.sumZ / (double)this.sampleCount;
            double d = sampleCount - vec3d.x;
            double d2 = sampleCount2 - vec3d.y;
            double d3 = sampleCount3 - vec3d.z;
            return d * d + d2 * d2 + d3 * d3;
         }
      }

      private static void clinit$body() {
         ITEM_TAG_COLORS = new HashMap(13);
      }
   }

   public static class ItemTagEntry {
      public final String name;
      public int count;
      public int itemValue;

      public void setItemValue(int n) {
         if (this.itemValue == -1 && n != -1) {
            this.itemValue = n;
         }
      }

      public void addCount(int n) {
         this.count += n;
      }

      ItemTagEntry(String str, int n) {
         this.name = str;
         this.itemValue = n;
      }
   }

   public static record ItemTagLine(String text, int itemValue) {
   }
}
