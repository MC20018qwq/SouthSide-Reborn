package dev.southside.detector;

import com.mojang.logging.LogUtils;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.MessageToByteEncoder;
import io.netty.handler.flow.FlowControlHandler;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import io.netty.util.concurrent.Future;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.Generated;
import lombok.SneakyThrows;
import net.minecraft.network.NetworkState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.handler.NetworkStateTransitionHandler;
import net.minecraft.network.handler.SizePrepender;
import net.minecraft.network.handler.SplitterHandler;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.listener.ServerQueryPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;
import net.minecraft.network.packet.c2s.handshake.ConnectionIntent;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.query.QueryRequestC2SPacket;
import net.minecraft.network.state.HandshakeStates;
import net.minecraft.network.state.QueryStates;
import org.slf4j.Logger;

public class VetaScanner {
   public static final EventLoopGroup eventLoopGroup = new NioEventLoopGroup(1);
   public static final ExecutorService executorService = Executors.newFixedThreadPool(2);
   public static int defaultResult = 0;
   public static final long[] LONG_VALUE_ARRAY = new long[]{-1432071815043771526L, 2218122685242210815L, 8632147701184125745L};
   public static final Integer[] INTEGER_ARRAY = new Integer[3];
   public static final Map<Object, Object[]> cipherCache = new HashMap<>(13);

   public static CompletableFuture<Boolean> scanPorts(long l, int... ns) {
      long l2 = 104949532885738L ^ l;
      long l3 = (l2 ^ 3210268543587L) >>> 16;
      int n = (int)((l2 ^ 3210268543587L) << 48 >>> 48);
      CompletableFuture<Boolean> booleanFuture2 = new CompletableFuture<>();
      AtomicBoolean atomicBoolean = new AtomicBoolean(false);
      ArrayList arrayList = new ArrayList();

      for (int n2 : ns) {
         if (atomicBoolean.get()) {
            break;
         }

         CompletableFuture<Boolean> booleanFuture = new VetaScanner.ServerQueryClient("localhost", n2)
            .sendQuery(atomicBoolean, l3, (short)n)
            .exceptionally(VetaScanner::handleQueryFailure);
         arrayList.add(booleanFuture);
         booleanFuture.thenAccept(var4x -> onQueryFound(atomicBoolean, booleanFuture2, arrayList, booleanFuture, var4x));
      }

      CompletableFuture.allOf((CompletableFuture<?>[]) arrayList.toArray(new CompletableFuture[0])).whenComplete((var1, var2x) -> completeScanResult(booleanFuture2, var1, var2x));
      booleanFuture2.whenComplete((var3, var4x) -> onScanCancelled(booleanFuture2, atomicBoolean, arrayList, var3, var4x));
      return booleanFuture2;
   }

   public static void setDefaultResult(int n) {
      defaultResult = n;
   }

   public static void onQueryFound(AtomicBoolean atomicBoolean, CompletableFuture completableFuture, List<CompletableFuture> completableFutures, CompletableFuture completableFuture2, Boolean booleanValue) {
      if (booleanValue && atomicBoolean.compareAndSet(false, true)) {
         completableFuture.complete(true);

         for (CompletableFuture completableFuture3 : completableFutures) {
            if (completableFuture3 != completableFuture2) {
               completableFuture3.cancel(false);
            }
         }
      }
   }

   public static Boolean handleQueryFailure(Throwable throwable) {
      return false;
   }

   public static void onScanCancelled(CompletableFuture completableFuture, AtomicBoolean atomicBoolean, List<CompletableFuture> completableFutures, Boolean booleanValue, Throwable throwable) {
      if (throwable instanceof CancellationException || completableFuture.isCancelled()) {
         atomicBoolean.set(true);

         for (CompletableFuture completableFuture2 : completableFutures) {
            completableFuture2.cancel(false);
         }
      }
   }

   public static void completeScanResult(CompletableFuture completableFuture, Void voidValue, Throwable throwable) {
      if (!completableFuture.isDone()) {
         completableFuture.complete(false);
      }
   }

   public static class NetworkStateDecoder<T extends PacketListener> extends ByteToMessageDecoder implements NetworkStateTransitionHandler {
      public static final Logger logger = LogUtils.getLogger();
      public final NetworkState<T> networkState;

      public NetworkStateDecoder(NetworkState<T> networkState) {
         this.networkState = networkState;
      }

      @Override
      public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) {
         channelHandlerContext.close();
      }

      @Override
      protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) {
         try {
            int n = byteBuf.readableBytes();
            if (n == 0) {
               return;
            }

            PacketByteBuf packetByteBuf = new PacketByteBuf(byteBuf);
            int varInt = packetByteBuf.readVarInt();
            if (this.networkState.equals(QueryStates.S2C) && varInt == 0) {
               boolean flag = list.add(new VetaScanner.ServerQueryResponsePacket(packetByteBuf.readString()));
               channelHandlerContext.close();
            }
         } catch (Throwable throwable) {
            channelHandlerContext.close();
         }
      }
   }

   public static class NetworkStateEncoder<T extends PacketListener> extends MessageToByteEncoder<Packet<T>> {
      public static final Logger logger = LogUtils.getLogger();
      public final NetworkState<T> networkState;

      public NetworkStateEncoder(NetworkState<T> networkState) {
         this.networkState = networkState;
      }

      public void encode(ChannelHandlerContext channelHandlerContext, Packet packet, ByteBuf byteBuf) {
         try {
            this.networkState.codec().encode(byteBuf, packet);
         } catch (Throwable throwable) {
            channelHandlerContext.close();
         }
      }

      @Override
      public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) {
         channelHandlerContext.close();
      }
   }

   public static class ServerQueryChannelInitializer extends ChannelInitializer<Channel> {
      public final VetaScanner.ServerQueryClient queryClient;
      public static String[] STRING_ARRAY;

      ServerQueryChannelInitializer(VetaScanner.ServerQueryClient serverQueryClient) {
         this.queryClient = serverQueryClient;
      }

      @Override
      protected void initChannel(Channel channel) {
         ChannelPipeline channelPipeline = channel.pipeline();
         String[] strs = STRING_ARRAY;
         channelPipeline.addLast(strs[2], new ReadTimeoutHandler(1));
         channelPipeline.addLast(strs[4], new WriteTimeoutHandler(1));
         channelPipeline.addLast(strs[0], new SplitterHandler(null));
         channelPipeline.addLast(new FlowControlHandler());
         channelPipeline.addLast(strs[3], new VetaScanner.NetworkStateDecoder<>(QueryStates.S2C));
         channelPipeline.addLast(strs[1], new SizePrepender());
         channelPipeline.addLast(strs[5], new VetaScanner.NetworkStateEncoder<>(HandshakeStates.C2S));
         channelPipeline.addLast(strs[6], new VetaScanner.ServerQueryHandler(this.queryClient.targetHost, this.queryClient.targetPort, this.queryClient.responseConsumer));
      }

      static {
         clinit$body();
      }

      public static String decodeUtf8(byte[] bs) {
         int n = 0;
         int length = bs.length;
         char[] cs = new char[length];

         for (int i = 0; i < length; i++) {
            int n2 = 255 & bs[i];
            if (n2 < 192) {
               cs[n++] = (char)n2;
            } else if (n2 < 224) {
               char c = (char)((char)(n2 & 31) << 6);
               byte b = bs[++i];
               c = (char)(c | (char)(b & 63));
               cs[n++] = c;
            } else if (i < length - 2) {
               char c2 = (char)((char)(n2 & 15) << '\f');
               byte b2 = bs[++i];
               c2 = (char)(c2 | (char)(b2 & 63) << 6);
               b2 = bs[++i];
               c2 = (char)(c2 | (char)(b2 & 63));
               cs[n++] = c2;
            }
         }

         return new String(cs, 0, n);
      }

      @SneakyThrows
      private static void clinit$body() {
         Cipher instance = Cipher.getInstance("DES/CBC/PKCS5Padding");
         SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
         byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
         int n2 = 1;
         byte[] bs2 = bs;
         SecretKeyFactory secretKeyFactory = instance2;
         byte b2 = 2;

         Cipher cipher;
         for (cipher = instance; n2 < 8; cipher = cipher) {
            bs2[n2] = (byte)((int)(12058202345857L << n2 * 8 >>> 56));
            n2++;
            bs2 = bs2;
            secretKeyFactory = secretKeyFactory;
            b2 = b2;
         }

         cipher.init(b2, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
         String[] strs = new String[7];
         int n3 = 0;
         String str = "`£o\u0012Â\u0016\u0017(\n\u0016óy\u0086k\u0085e\u0010¥\u0016JËöeQ^Ìn¡}·Ë26\u0010ÜQ0{8\\8çm}v\u009b\u009eÃ¶\u0097\bWóç\u0016©Á\u000e\u0080\u0010®ô×\u008c\u0098\u008esª\u0096M\u001c\u0095JÖù\u0087";
         int n4 = str.length();
         char c = 16;
         int n5 = -1;

         label30:
         while (true) {
            String str2 = str.substring(++n5, n5 + c);
            byte b3 = -1;
            String str3 = str2;

            while (true) {
               byte[] bs3 = instance.doFinal(str3.getBytes("ISO-8859-1"));
               String str4 = decodeUtf8(bs3).intern();
               switch (b3) {
                  case 0:
                     String str5 = str4;
                     strs[n3++] = str5;
                     n5 += c;
                     if (n5 >= n4) {
                        STRING_ARRAY = strs;
                        return;
                     }

                     c = str.charAt(n5);
                     break;
                  default:
                     String str6 = str4;
                     strs[n3++] = str6;
                     n5 += c;
                     if (n5 < n4) {
                        c = str.charAt(n5);
                        continue label30;
                     }

                     str = "\u001d\u0003\b¤\u009a\u0090\u0097\u001d\b@Åê\u0092¢\u0087$\b";
                     n4 = str.length();
                     c = '\b';
                     n5 = -1;
               }

               str2 = str.substring(++n5, n5 + c);
               b3 = 0;
               str3 = str2;
            }
         }
      }
   }

   public static class ServerQueryClient {
      public final String targetHost;
      public final int targetPort;
      public Consumer<String> responseConsumer;
      public static long[] LONG_VALUE_ARRAY;
      public static Integer[] INTEGER_ARRAY;
      public static Map<Object, Object[]> cipherCache;

      public static void closeChannel(ChannelFuture channelFuture, Boolean booleanValue, Throwable throwable) {
         if (channelFuture.channel() != null && channelFuture.channel().isActive()) {
            channelFuture.channel().close();
         }
      }

      public static void completeIfVeta(CompletableFuture completableFuture, String str) {
         boolean flag;
         if (str != null && str.contains("Veta")) {
            flag = true;
         } else {
            flag = false;
         }

         completableFuture.complete(flag);
      }

      @Generated
      public void setResponseConsumer(Consumer consumer) {
         this.responseConsumer = consumer;
      }

      ServerQueryClient(String str, int n) {
         this.targetHost = str;
         this.targetPort = n;
      }

      public CompletableFuture<Boolean> sendQuery(AtomicBoolean atomicBoolean, long l, int n) {
         long l2 = (l << 16 | (long)n << 48 >>> 48) ^ 111262434979935L;
         int n2 = (int)((l2 ^ 43398895368391L) >>> 32);
         long l3 = (l2 ^ 43398895368391L) << 32 >>> 32;
         CompletableFuture<Boolean> booleanFuture = new CompletableFuture<>();
         Bootstrap bootstrap = this.buildBootstrap(n2, l3);
         if (atomicBoolean.get()) {
            booleanFuture.complete(false);
            return booleanFuture;
         } else {
            ChannelFuture channelFuture = bootstrap.connect();
            booleanFuture.whenComplete((var1x, var2x) -> closeChannel(channelFuture, var1x, var2x));
            channelFuture.addListener(var4x -> this.onConnectComplete(booleanFuture, atomicBoolean, channelFuture, var4x));
            return booleanFuture;
         }
      }

      public void onConnectComplete(CompletableFuture completableFuture, AtomicBoolean atomicBoolean, ChannelFuture channelFuture, Future future) throws Exception {
         if (!future.isSuccess()) {
            completableFuture.complete(false);
         } else if (atomicBoolean.get()) {
            channelFuture.channel().close();
            completableFuture.complete(false);
         } else {
            this.responseConsumer = var1x -> completeIfVeta(completableFuture, var1x);
            Channel channel = channelFuture.channel();
            channel.pipeline().fireChannelActive();
         }
      }

      public static int decodeOptionConstant(int n, long l) {
         int n2 = n ^ (int)(l & 32767L) ^ 5376;
         if (INTEGER_ARRAY[n2] == null) {
            byte[] bs = new byte[]{
               (byte)((int)(l >>> 56)),
               (byte)((int)(l >>> 48)),
               (byte)((int)(l >>> 40)),
               (byte)((int)(l >>> 32)),
               (byte)((int)(l >>> 24)),
               (byte)((int)(l >>> 16)),
               (byte)((int)(l >>> 8)),
               (byte)((int)l)
            };
            long l2 = LONG_VALUE_ARRAY[n2];
            byte[] bs2 = new byte[]{
               (byte)((int)(l2 >>> 56)),
               (byte)((int)(l2 >>> 48)),
               (byte)((int)(l2 >>> 40)),
               (byte)((int)(l2 >>> 32)),
               (byte)((int)(l2 >>> 24)),
               (byte)((int)(l2 >>> 16)),
               (byte)((int)(l2 >>> 8)),
               (byte)((int)l2)
            };
            Long longValue = Thread.currentThread().threadId();
            Object[] objs = cipherCache.get(longValue);

            byte[] bs3;
            try {
               if (objs == null) {
                  objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
                  cipherCache.put(longValue, objs);
               }

               DESKeySpec desKeySpec = new DESKeySpec(bs);
               SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
               Cipher cipher = (Cipher)objs[0];
               cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
               bs3 = cipher.doFinal(bs2);
            } catch (Exception exception) {
               throw new RuntimeException("dev/southside/_V", exception);
            }

            int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
            INTEGER_ARRAY[n2] = n3;
         }

         return INTEGER_ARRAY[n2];
      }

      static {
         clinit$body();
      }

      public Bootstrap buildBootstrap(int n, long l) {
         long l2 = ((long)n << 32 | l << 32 >>> 32) ^ 111262434979935L;
         return new Bootstrap()
            .channel(NioSocketChannel.class)
            .group(VetaScanner.eventLoopGroup)
            .remoteAddress(this.targetHost, this.targetPort)
            .option(ChannelOption.TCP_NODELAY, Boolean.valueOf(true))
            .option(ChannelOption.IP_TOS, Integer.valueOf(decodeOptionConstant(30442, 2488518443145910902L ^ l2)))
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, Integer.valueOf(decodeOptionConstant(2986, 3427103755332364087L ^ l2)))
            .handler(new VetaScanner.ServerQueryChannelInitializer(this));
      }

      @SneakyThrows
      private static void clinit$body() {
         cipherCache = new HashMap<>(13);
         Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
         SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
         byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
         int n = 1;
         byte[] bs2 = bs;
         SecretKeyFactory secretKeyFactory = instance2;
         byte b2 = 2;

         Cipher cipher;
         for (cipher = instance; n < 8; cipher = cipher) {
            bs2[n] = (byte)((int)(91670440368465L << n * 8 >>> 56));
            n++;
            bs2 = bs2;
            secretKeyFactory = secretKeyFactory;
            b2 = b2;
         }

         cipher.init(b2, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
         long[] ls = new long[2];
         int n2 = 0;
         String str = "\u0010PçR\b@¢\u0002\b\u0089V\u0096~\u0018\u0007<";
         int n3 = str.length();
         byte b3 = 0;

         do {
            int n4 = b3;
            b3 += 8;
            byte[] bytes = str.substring(n4, b3).getBytes("ISO-8859-1");
            n4 = n2++;
            long l = ((long)bytes[0] & 255L) << 56
               | ((long)bytes[1] & 255L) << 48
               | ((long)bytes[2] & 255L) << 40
               | ((long)bytes[3] & 255L) << 32
               | ((long)bytes[4] & 255L) << 24
               | ((long)bytes[5] & 255L) << 16
               | ((long)bytes[6] & 255L) << 8
               | (long)bytes[7] & 255L;
            byte b4 = -1;
            long l2 = l;
            int n5 = n4;
            byte[] bs3 = instance.doFinal(
               new byte[]{
                  (byte)((int)(l2 >>> 56)),
                  (byte)((int)(l2 >>> 48)),
                  (byte)((int)(l2 >>> 40)),
                  (byte)((int)(l2 >>> 32)),
                  (byte)((int)(l2 >>> 24)),
                  (byte)((int)(l2 >>> 16)),
                  (byte)((int)(l2 >>> 8)),
                  (byte)((int)l2)
               }
            );
            long l3 = ((long)bs3[0] & 255L) << 56
               | ((long)bs3[1] & 255L) << 48
               | ((long)bs3[2] & 255L) << 40
               | ((long)bs3[3] & 255L) << 32
               | ((long)bs3[4] & 255L) << 24
               | ((long)bs3[5] & 255L) << 16
               | ((long)bs3[6] & 255L) << 8
               | (long)bs3[7] & 255L;
            ls[n5] = l3;
         } while (b3 < n3);

         LONG_VALUE_ARRAY = ls;
         INTEGER_ARRAY = new Integer[2];
      }
   }

   public static class ServerQueryHandler extends SimpleChannelInboundHandler<Packet> {
      public final String targetHost;
      public final int targetPort;
      public final Consumer<String> responseConsumer;

      @Generated
      public ServerQueryHandler(String str, int n, Consumer<String> consumer) {
         this.targetHost = str;
         this.targetPort = n;
         this.responseConsumer = consumer;
      }

      @Override
      public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) {
         channelHandlerContext.close();
      }

      public void channelRead0(ChannelHandlerContext channelHandlerContext, Packet packet) {
         try {
            if (packet instanceof VetaScanner.ServerQueryResponsePacket serverQueryResponsePacket && this.responseConsumer != null) {
               this.responseConsumer.accept(serverQueryResponsePacket.responseJson);
            }
         } catch (Throwable throwable) {
            channelHandlerContext.close();
            return;
         }

         channelHandlerContext.close();
      }

      @Override
      public void channelActive(ChannelHandlerContext channelHandlerContext) {
         try {
            channelHandlerContext.channel().config().setAutoRead(false);
            HandshakeC2SPacket handshakeC2SPacket = new HandshakeC2SPacket(766, this.targetHost, this.targetPort, ConnectionIntent.STATUS);
            channelHandlerContext.write(handshakeC2SPacket);
            ChannelPipeline channelPipeline = channelHandlerContext.pipeline();
            if (channelPipeline.get("encoder") != null) {
               channelPipeline.remove("encoder");
            }

            channelPipeline.addBefore("manager", "encoder", new VetaScanner.NetworkStateEncoder<>(QueryStates.C2S));
            channelHandlerContext.writeAndFlush(QueryRequestC2SPacket.INSTANCE, channelHandlerContext.voidPromise());
            channelHandlerContext.channel().config().setAutoRead(true);
         } catch (Throwable throwable) {
            channelHandlerContext.close();
         }
      }
   }

   public static record ServerQueryResponsePacket(String responseJson) implements Packet<ServerQueryPacketListener> {

      public String getResponse() {
         return this.responseJson;
      }

      @Override
      public void apply(ServerQueryPacketListener serverQueryPacketListener) {
         this.applyToQueryListener(serverQueryPacketListener);
      }

      public void applyToQueryListener(ServerQueryPacketListener serverQueryPacketListener) {
      }

      @Override
      public PacketType<? extends Packet<ServerQueryPacketListener>> getPacketType() {
         return null;
      }
   }
}
