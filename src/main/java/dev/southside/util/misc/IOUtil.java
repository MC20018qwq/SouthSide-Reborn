package dev.southside.util.misc;

import cc.polyfrost.oneconfig.utils.NetworkUtils;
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
   public static long[] encryptedIntConstants;
   public static Integer[] decodedIntConstants;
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
         try (InputStream inputStream = NetworkUtils.openConnection(str2, "OneConfig", 5000, true)) {
            bs = IOUtils.toByteArray(inputStream);
         }
      } else {
         File file = new File(str2);
         InputStream inputStream2 = file.exists() && file.isFile() ? Files.newInputStream(file.toPath()) : clazz.getResourceAsStream(str2);

         if (inputStream2 == null) {
            throw new FileNotFoundException(str2);
         }

         bs = IOUtils.toByteArray(inputStream2);
      }

      ByteBuffer byteBuffer = ByteBuffer.allocateDirect(bs.length).order(ByteOrder.nativeOrder()).put(bs);
      ((Buffer)byteBuffer).flip();
      return byteBuffer;
   }

   public static int decryptInt(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 30839;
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
            throw new RuntimeException("southside/tm/Bm", exception);
         }

         int decodedValue = (decryptedBytes[4] & 255) << 24 | (decryptedBytes[5] & 255) << 16 | (decryptedBytes[6] & 255) << 8 | decryptedBytes[7] & 255;
         decodedIntConstants[constantIndex] = decodedValue;
      }

      return decodedIntConstants[constantIndex];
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
      encryptedIntConstants = new long[]{-434978461488001040L, 4751979211905053875L, 42551596424370542L, -8680343006853645344L, -3247478821822333330L};
      decodedIntConstants = new Integer[5];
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
