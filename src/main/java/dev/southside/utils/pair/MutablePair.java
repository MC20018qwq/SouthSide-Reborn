package dev.southside.utils.pair;

public class MutablePair<A, B> {
   public A first;
   public B second;

   public MutablePair(Object obj, Object obj2) {
      this.first = (A)obj;
      this.second = (B)obj2;
   }

   public void setFirst(Object obj) {
      this.first = (A)obj;
   }

   public void setSecond(Object obj) {
      this.second = (B)obj;
   }

   public Object getFirst() {
      return this.first;
   }

   public Object getSecond() {
      return this.second;
   }
}
