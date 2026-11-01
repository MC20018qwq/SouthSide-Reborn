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
      public static String[] HANDLER_NAMES = new String[]{"splitter","prepender","read-timeout","decoder","write-timeout","encoder","manager"};

      ServerQueryChannelInitializer(VetaScanner.ServerQueryClient serverQueryClient) {
         this.queryClient = serverQueryClient;
      }

      @Override
      protected void initChannel(Channel channel) {
         ChannelPipeline channelPipeline = channel.pipeline();
         String[] handlerNames = HANDLER_NAMES;
         channelPipeline.addLast(handlerNames[2], new ReadTimeoutHandler(1));
         channelPipeline.addLast(handlerNames[4], new WriteTimeoutHandler(1));
         channelPipeline.addLast(handlerNames[0], new SplitterHandler(null));
         channelPipeline.addLast(new FlowControlHandler());
         channelPipeline.addLast(handlerNames[3], new VetaScanner.NetworkStateDecoder<>(QueryStates.S2C));
         channelPipeline.addLast(handlerNames[1], new SizePrepender());
         channelPipeline.addLast(handlerNames[5], new VetaScanner.NetworkStateEncoder<>(HandshakeStates.C2S));
         channelPipeline.addLast(handlerNames[6], new VetaScanner.ServerQueryHandler(this.queryClient.targetHost, this.queryClient.targetPort, this.queryClient.responseConsumer));
      }
   }

   public static class ServerQueryClient {
      public final String targetHost;
      public final int targetPort;
      public Consumer<String> responseConsumer;
      public static long[] encryptedIntConstants;
      public static Integer[] decodedIntConstants;
      public static Map<Object, Object[]> cipherCache;

      public static void closeChannel(ChannelFuture channelFuture, Boolean booleanValue, Throwable throwable) {
         if (channelFuture.channel() != null && channelFuture.channel().isActive()) {
            channelFuture.channel().close();
         }
      }

      public static void completeIfVeta(CompletableFuture completableFuture, String str) {
         boolean flag = str != null && str.contains("Veta");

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

      public static int decodeOptionConstant(int encodedIndex, long decryptionKey) {
         int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 5376;
         if (decodedIntConstants[constantIndex] == null) {
            byte[] keyBytes = new byte[]{
               (byte)((int)(decryptionKey >>> 56)),
               (byte)((int)(decryptionKey >>> 48)),
               (byte)((int)(decryptionKey >>> 40)),
               (byte)((int)(decryptionKey >>> 32)),
               (byte)((int)(decryptionKey >>> 24)),
               (byte)((int)(decryptionKey >>> 16)),
               (byte)((int)(decryptionKey >>> 8)),
               (byte)((int)decryptionKey)
            };
            long encryptedBlock = encryptedIntConstants[constantIndex];
            byte[] encryptedBytes = new byte[]{
               (byte)((int)(encryptedBlock >>> 56)),
               (byte)((int)(encryptedBlock >>> 48)),
               (byte)((int)(encryptedBlock >>> 40)),
               (byte)((int)(encryptedBlock >>> 32)),
               (byte)((int)(encryptedBlock >>> 24)),
               (byte)((int)(encryptedBlock >>> 16)),
               (byte)((int)(encryptedBlock >>> 8)),
               (byte)((int)encryptedBlock)
            };
            Long threadId = Thread.currentThread().threadId();
            Object[] cipherContext = cipherCache.get(threadId);

            byte[] decryptedBytes;
            try {
               if (cipherContext == null) {
                  cipherContext = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
                  cipherCache.put(threadId, cipherContext);
               }

               DESKeySpec desKeySpec = new DESKeySpec(keyBytes);
               SecretKey secretKey = ((SecretKeyFactory)cipherContext[1]).generateSecret(desKeySpec);
               Cipher cipher = (Cipher)cipherContext[0];
               cipher.init(2, secretKey, (IvParameterSpec)cipherContext[2]);
               decryptedBytes = cipher.doFinal(encryptedBytes);
            } catch (Exception exception) {
               throw new RuntimeException("dev/southside/_V", exception);
            }

            int decodedValue = (decryptedBytes[4] & 255) << 24 | (decryptedBytes[5] & 255) << 16 | (decryptedBytes[6] & 255) << 8 | decryptedBytes[7] & 255;
            decodedIntConstants[constantIndex] = decodedValue;
         }

         return decodedIntConstants[constantIndex];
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

      private static void clinit$body() {
         cipherCache = new HashMap<>(13);
         encryptedIntConstants = new long[]{-5719944173076137733L, -3993674544691829797L};
         decodedIntConstants = new Integer[2];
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
