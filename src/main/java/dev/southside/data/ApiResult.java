package dev.southside.data;

public record ApiResult<T>(String error, T value) {
   public static boolean isSuccess;

   public T getValue() {
      return this.value;
   }

   public static void setSuccess(boolean flag) {
      isSuccess = flag;
   }

   public String getError() {
      return this.error;
   }
}
