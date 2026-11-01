/*
 * This file is part of OneConfig.
 * OneConfig - Next Generation Config Library for Minecraft: Java Edition
 * Copyright (C) 2021~2023 Polyfrost.
 *   <https://polyfrost.cc> <https://github.com/Polyfrost/>
 *
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *   OneConfig is licensed under the terms of version 3 of the GNU Lesser
 * General Public License as published by the Free Software Foundation, AND
 * under the Additional Terms Applicable to OneConfig, as published by Polyfrost,
 * either version 1.0 of the Additional Terms, or (at your option) any later
 * version.
 *
 *   This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 *   You should have received a copy of the GNU Lesser General Public
 * License.  If not, see <https://www.gnu.org/licenses/>. You should
 * have also received a copy of the Additional Terms Applicable
 * to OneConfig, as published by Polyfrost. If not, see
 * <https://polyfrost.cc/legal/oneconfig/additional-terms>
 */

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
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;
import org.jetbrains.annotations.NotNull;

public final class IOUtil {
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

   public static String getFileChecksum(File file) {
      try (FileInputStream inputStream = new FileInputStream(file)) {
         MessageDigest digest = MessageDigest.getInstance("SHA-256");
         byte[] bytesBuffer = new byte[1024];
         int bytesRead;

         while ((bytesRead = inputStream.read(bytesBuffer)) != -1) {
            digest.update(bytesBuffer, 0, bytesRead);
         }

         return convertByteArrayToHexString(digest.digest());
      } catch (Exception e) {
         e.printStackTrace();
      }
      return "";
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

   private static String convertByteArrayToHexString(byte[] arrayBytes) {
      StringBuilder stringBuffer = new StringBuilder();
      for (byte arrayByte : arrayBytes) {
         stringBuffer.append(Integer.toString((arrayByte & 0xff) + 0x100, 16).substring(1));
      }
      return stringBuffer.toString();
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
