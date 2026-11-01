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

   public Rect intersect(List rectangles) {
      Rect intersection = new Rect((Rect)rectangles.get(0));

      for (int index = 1; index < rectangles.size(); index++) {
         Rect nextRect = (Rect)rectangles.get(index);
         float right = Math.min(nextRect.x + nextRect.width, intersection.x + intersection.width);
         float bottom = Math.min(nextRect.y + nextRect.height, intersection.y + intersection.height);
         intersection.x = Math.max(intersection.x, nextRect.x);
         intersection.y = Math.max(intersection.y, nextRect.y);
         intersection.width = right - intersection.x;
         intersection.height = bottom - intersection.y;
      }

      return intersection;
   }

   @Override
   public void removeScissor(long nvgContext, Rect scissor) {
      if (this.activeScissorRects.contains(scissor)) {
         this.activeScissorRects.remove(scissor);
         this.applyScissor(nvgContext);
      }
   }

   @Override
   public void pop(long nvgContext) {
      this.activeScissorRects = this.savedScissorLists.remove(0);
      this.applyScissor(nvgContext);
   }

   public void applyScissor(long nvgContext) {
      NanoVG.nvgResetScissor(nvgContext);
      if (!this.activeScissorRects.isEmpty()) {
         Rect intersection = this.intersect(this.activeScissorRects);
         NanoVG.nvgScissor(nvgContext, intersection.x, intersection.y, intersection.width, intersection.height);
      }
   }

   @Override
   public Rect pushScissor(long nvgContext, float x, float y, float width, float height) {
      Rect scissor = new Rect(x, y, width, height);
      if (this.activeScissorRects.contains(scissor)) {
         return scissor;
      } else {
         this.activeScissorRects.add(scissor);
         this.applyScissor(nvgContext);
         return scissor;
      }
   }

   @Override
   public void reset(long nvgContext) {
      this.activeScissorRects.clear();
      NanoVG.nvgResetScissor(nvgContext);
   }
}
