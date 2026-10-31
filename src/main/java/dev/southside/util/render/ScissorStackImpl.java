package dev.southside.util.render;

import java.util.ArrayList;
import java.util.List;
import org.lwjgl.nanovg.NanoVG;

public class ScissorStackImpl implements ScissorStack {
   public final List<List<Rect>> savedScissorLists = new ArrayList<>();
   public List<Rect> activeScissorRects = new ArrayList<>();

   @Override
   public void push() {
      this.savedScissorLists.add(new ArrayList<>(this.activeScissorRects));
   }

   public Rect intersect(List list) {
      Rect rect = new Rect((Rect)list.get(0));

      for (int i = 1; i < list.size(); i++) {
         Rect rect2 = (Rect)list.get(i);
         float f = Math.min(rect2.x + rect2.width, rect.x + rect.width);
         float f2 = Math.min(rect2.y + rect2.height, rect.y + rect.height);
         rect.x = Math.max(rect.x, rect2.x);
         rect.y = Math.max(rect.y, rect2.y);
         rect.width = f - rect.x;
         rect.height = f2 - rect.y;
      }

      return rect;
   }

   @Override
   public void removeScissor(long l, Rect rect) {
      if (this.activeScissorRects.contains(rect)) {
         this.activeScissorRects.remove(rect);
         this.applyScissor(l);
      }
   }

   @Override
   public void pop(long l) {
      this.activeScissorRects = this.savedScissorLists.remove(0);
      this.applyScissor(l);
   }

   public void applyScissor(long l) {
      NanoVG.nvgResetScissor(l);
      if (!this.activeScissorRects.isEmpty()) {
         Rect rect = this.intersect(this.activeScissorRects);
         NanoVG.nvgScissor(l, rect.x, rect.y, rect.width, rect.height);
      }
   }

   @Override
   public Rect pushScissor(long l, float f, long l2, float f2, float f3, float f4) {
      Rect rect = new Rect(f, f2, f3, f4);
      if (this.activeScissorRects.contains(rect)) {
         return rect;
      } else {
         this.activeScissorRects.add(rect);
         this.applyScissor(l);
         return rect;
      }
   }

   @Override
   public void reset(long l) {
      this.activeScissorRects.clear();
      NanoVG.nvgResetScissor(l);
   }
}
