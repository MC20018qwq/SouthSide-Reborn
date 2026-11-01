package dev.southside.utils.misc;

public class Pair<K, V> {
   public K first;
   public V second;

   public Object getFirst() {
      return this.first;
   }

   public void setFirst(Object obj) {
      this.first = (K)obj;
   }

   public void setSecond(Object obj) {
      this.second = (V)obj;
   }

   public Pair(K k, V v) {
      this.first = (K)k;
      this.second = (V)v;
   }

   public V getSecond() {
      return this.second;
   }
}
