package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.event.events.Render2DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.EnchantmentUtil;
import dev.southside.utils.render.WorldToScreen;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class ItemTag extends Module {
   public final Slider scale = new Slider("Scale", 0.8F, 0.2F, 3.0F, 0.1F);
   public final Slider mergeRadius = new Slider("Merge Radius", 1.0F, 0.0F, 5.0F, 0.5F);
   public final Slider backgroundAlpha = new Slider("Background Alpha", 0.15F, 0.05F, 1.0F, 0.05F);

   public ItemTag() {
      super(Category.Render, "ItemTag", "Display dropped item name tags");
   }

   @EventHandler
   public void onRender(Render2DEvent event) {
      if (mc.world == null || mc.player == null) {
         return;
      }
      for (DroppedItemGroup group : groupDroppedItems(event.getTickDelta())) {
         Vec3d position = group.averagePosition().add(0.0, 0.5, 0.0);
         Vec2f screen = WorldToScreen.getBoxScreenCenter(position.x, position.y, position.z, 0.0, 0.0);
         if (screen != null) {
            drawGroupTag(event.getDrawContext(), screen, group);
         }
      }
   }

   private List<DroppedItemGroup> groupDroppedItems(float tickDelta) {
      List<DroppedItemGroup> groups = new ArrayList<>();
      double radius = mergeRadius.getValue().doubleValue();
      for (Entity entity : mc.world.getEntities()) {
         if (!(entity instanceof ItemEntity item) || item.isRemoved() || item.getStack().isEmpty()) {
            continue;
         }
         Vec3d position = item.getLerpedPos(tickDelta);
         DroppedItemGroup group = null;
         if (radius > 0.0) {
            for (DroppedItemGroup candidate : groups) {
               if (candidate.averagePosition().squaredDistanceTo(position) <= radius * radius) {
                  group = candidate;
                  break;
               }
            }
         }
         if (group == null) {
            group = new DroppedItemGroup();
            groups.add(group);
         }
         group.add(item.getStack(), position);
      }
      return groups;
   }

   private void drawGroupTag(DrawContext context, Vec2f position, DroppedItemGroup group) {
      List<TagLine> lines = group.buildLines();
      int textWidth = 0;
      for (TagLine line : lines) {
         textWidth = Math.max(textWidth, mc.textRenderer.getWidth(line.text()));
      }
      if (textWidth <= 0) {
         return;
      }
      int width = textWidth + 8;
      int height = 11 * lines.size() + 4;
      int left = -width / 2;
      int top = -(height + 2);
      MatrixStack matrices = context.getMatrices();
      matrices.push();
      try {
         matrices.translate(position.x, position.y, 0.0F);
         float tagScale = scale.getValue().floatValue();
         matrices.scale(tagScale, tagScale, 1.0F);
         int alpha = (int)(MathHelper.clamp(backgroundAlpha.getValue().floatValue(), 0.0F, 1.0F) * 255.0F);
         context.fill(left, top, left + width, top + height, alpha << 24);
         int y = top + 2;
         for (TagLine line : lines) {
            int x = left + (width - mc.textRenderer.getWidth(line.text())) / 2;
            context.drawText(mc.textRenderer, line.text(), x, y, line.color(), true);
            y += 11;
         }
      } finally {
         matrices.pop();
      }
   }

   private static int getItemColor(ItemStack stack) {
      if (stack.isOf(Items.DIAMOND)) {
         return -10308865;
      }
      if (stack.isOf(Items.EMERALD) || stack.isOf(Items.SLIME_BALL)) {
         return -10099826;
      }
      boolean godWeapon = stack.getName().getString().contains("一刀")
         || stack.getComponents().toString().contains("一刀")
         || stack.isOf(Items.GOLDEN_AXE) && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack) > 100;
      if (godWeapon || stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
         return -9101;
      }
      return stack.isOf(Items.END_CRYSTAL) ? -4027393 : -1;
   }

   private static final class DroppedItemGroup {
      private double sumX;
      private double sumY;
      private double sumZ;
      private int sampleCount;
      private final Map<String, ItemCount> entries = new LinkedHashMap<>();

      void add(ItemStack stack, Vec3d position) {
         sumX += position.x;
         sumY += position.y;
         sumZ += position.z;
         sampleCount++;
         String name = stack.getName().getString();
         int color = getItemColor(stack);
         ItemCount entry = entries.computeIfAbsent(name, ignored -> new ItemCount(name, color));
         entry.count += stack.getCount();
         if (entry.color == -1 && color != -1) {
            entry.color = color;
         }
      }

      Vec3d averagePosition() {
         return sampleCount == 0 ? Vec3d.ZERO : new Vec3d(sumX / sampleCount, sumY / sampleCount, sumZ / sampleCount);
      }

      List<TagLine> buildLines() {
         List<TagLine> lines = new ArrayList<>();
         for (ItemCount entry : entries.values()) {
            lines.add(new TagLine(entry.count + "x " + entry.name, entry.color));
         }
         return lines;
      }
   }

   private static final class ItemCount {
      private final String name;
      private int count;
      private int color;

      ItemCount(String name, int color) {
         this.name = name;
         this.color = color;
      }
   }

   private record TagLine(String text, int color) {}
}
