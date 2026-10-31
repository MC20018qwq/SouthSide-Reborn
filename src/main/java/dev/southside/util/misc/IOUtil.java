package dev.southside.util.misc;

import dev.southside.util.net.HttpUtil;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;
import org.jetbrains.annotations.NotNull;

public final class IOUtil {
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;

   @Deprecated
   @SneakyThrows
   public static ByteBuffer readByteBuffer(String str) throws IOException {
      return readResource(str, IOUtil.class);
   }

   public static void copyImageToClipboard(Image image) {
      IOUtil.ClipboardImageTransferable clipboardImageTransferable = new IOUtil.ClipboardImageTransferable(image);
      Toolkit.getDefaultToolkit().getSystemClipboard().setContents(clipboardImageTransferable, null);
   }

   @Deprecated
   public static ByteBuffer readByteBufferDeprecated(String str) {
      try {
         return readByteBuffer(str);
      } catch (Exception exception) {
         return null;
      }
   }

   @SneakyThrows
   public static String sha256Hex(File file, long l) {
      long l2 = 114895550383208L ^ l;
      long l3 = l2 ^ 98793768229592L;

      try (FileInputStream fileInputStream = new FileInputStream(file)) {
         MessageDigest instance = MessageDigest.getInstance("SHA-256");
         byte[] bs = new byte[decryptInt(30872, 7709896420153585295L ^ l2)];

         while (true) {
            int n = fileInputStream.read(bs);
            if (n == -1) {
               return toHex(instance.digest(), l3);
            }

            instance.update(bs, 0, n);
         }
      } catch (Exception exception) {
         exception.printStackTrace();
         return "";
      }
   }

   public static Image getClipboardImage() {
      try {
         return (Image)Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null).getTransferData(DataFlavor.imageFlavor);
      } catch (Exception exception) {
         return null;
      }
   }

   public static void copyTextToClipboard(String str) {
      StringSelection stringSelection = new StringSelection(str);
      Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
   }

   static {
      clinit$body();
   }

   public static String toHex(byte[] bs, long l) {
      long l2 = 114895550383208L ^ l;
      StringBuilder stringBuilder = new StringBuilder();

      for (byte b : bs) {
         stringBuilder.append(
            Integer.toString(
                  (b & decryptInt(19873, 5419162101035156737L ^ l2)) + decryptInt(28832, 3870732818336413701L ^ l2),
                  decryptInt(29067, 862417522909673773L ^ l2)
               )
               .substring(1)
         );
      }

      return stringBuilder.toString();
   }

   @SneakyThrows
   public static ByteBuffer readResource(String str, Class clazz) throws IOException {
      String str2 = str.trim();
      byte[] bs;
      if (str2.startsWith("http")) {
         try (InputStream inputStream = HttpUtil.openConnection(str2, "OneConfig", 5000, true)) {
            bs = IOUtils.toByteArray(inputStream);
         }
      } else {
         File file = new File(str2);
         InputStream inputStream2;
         if (file.exists() && file.isFile()) {
            inputStream2 = Files.newInputStream(file.toPath());
         } else {
            inputStream2 = clazz.getResourceAsStream(str2);
         }

         if (inputStream2 == null) {
            throw new FileNotFoundException(str2);
         }

         bs = IOUtils.toByteArray(inputStream2);
      }

      ByteBuffer byteBuffer = ByteBuffer.allocateDirect(bs.length).order(ByteOrder.nativeOrder()).put(bs);
      ((Buffer)byteBuffer).flip();
      return byteBuffer;
   }

   public static int decryptInt(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 30839;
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
            throw new RuntimeException("southside/tm/Bm", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public static String getClipboardText() {
      try {
         return Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null).getTransferData(DataFlavor.stringFlavor).toString();
      } catch (Exception exception) {
         return null;
      }
   }

   public static ByteBuffer readByteBuffer(String str, Class clazz) {
      try {
         return readResource(str, clazz);
      } catch (Exception exception) {
         return null;
      }
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{-434978461488001040L, 4751979211905053875L, 42551596424370542L, -8680343006853645344L, -3247478821822333330L};
      INTEGER_ARRAY = new Integer[5];
   }

   public static class ClipboardImageTransferable implements Transferable {
      public final Image image;

      @NotNull
      @SneakyThrows
      @Override
      public Object getTransferData(DataFlavor dataFlavor) throws UnsupportedFlavorException {
         if (!DataFlavor.imageFlavor.equals(dataFlavor)) {
            throw new UnsupportedFlavorException(dataFlavor);
         } else {
            return this.image;
         }
      }

      @Override
      public boolean isDataFlavorSupported(DataFlavor dataFlavor) {
         return DataFlavor.imageFlavor.equals(dataFlavor);
      }

      public ClipboardImageTransferable(Image image) {
         this.image = image;
      }

      @Override
      public DataFlavor[] getTransferDataFlavors() {
         return new DataFlavor[]{DataFlavor.imageFlavor};
      }
   }
}
