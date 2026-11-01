package dev.southside.utils;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class AsyncExecutor {
   public static final ExecutorService executorService;
   public static final ScheduledExecutorService scheduledExecutorService = new ScheduledThreadPoolExecutor(Runtime.getRuntime().availableProcessors() + 1);

   public static void execute(Runnable runnable) {
      submit(runnable);
   }

   static {
      String str = "OneConfig-%d";
      executorService = Executors.newCachedThreadPool(new ThreadFactoryBuilder().setNameFormat(str).build());
   }

   public static Future submit(Runnable runnable) {
      return executorService.submit(runnable);
   }

   public static void executeAll(Runnable... runnables) {
      for (Runnable runnable : runnables) {
         execute(runnable);
      }
   }

   public static ScheduledFuture submit(Runnable runnable, long l, TimeUnit timeUnit) {
      return scheduledExecutorService.schedule(runnable, l, timeUnit);
   }

   public static void schedule(Runnable runnable, long l, TimeUnit timeUnit) {
      submit(runnable, l, timeUnit);
   }
}
