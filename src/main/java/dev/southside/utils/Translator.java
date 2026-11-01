package dev.southside.utils;

public interface Translator {
   String getKeyName(int n);

   String translate(String str, Object... objs);

   default String getKeyNameByCode(int n) {
      return this.getKeyName(n);
   }
}
