package dev.southside.event;

public class NoLambdaListenerException extends RuntimeException {
   public NoLambdaListenerException(Class<?> clazz) {
      super("No registered lambda listener for '" + clazz.getName() + "'.");
   }
}
