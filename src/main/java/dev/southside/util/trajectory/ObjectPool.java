package dev.southside.util.trajectory;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Queue;

public class ObjectPool<T> {
   public final Queue<T> queue = new ArrayDeque<>();
   public final InstanceFactory<T> factory;

   public ObjectPool(InstanceFactory<T> instanceFactory) {
      this.factory = instanceFactory;
   }

   public synchronized Object acquire() {
      return !this.queue.isEmpty() ? this.queue.poll() : this.factory.create();
   }

   public synchronized void recycleAll(Iterable<T> ts) {
      if (ts instanceof Collection collection) {
         this.queue.addAll(collection);
      } else {
         ts.forEach(this.queue::add);
      }
   }

   public synchronized void recycle(Object obj) {
      this.queue.offer((T)obj);
   }
}
