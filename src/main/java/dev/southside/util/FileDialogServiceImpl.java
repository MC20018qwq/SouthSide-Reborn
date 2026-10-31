package dev.southside.util;

import java.io.File;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

public class FileDialogServiceImpl implements FileDialogService {
   @Override
   public File selectFolder(String str, @Nullable String str2) {
      String str3;
      if (str == null) {
         str3 = "Select folder";
      } else {
         str3 = str;
      }

      String str4 = TinyFileDialogs.tinyfd_selectFolderDialog(str3, str2);
      return str4 == null ? null : new File(str4);
   }

   @Override
   public boolean showMessageBox(String str, String str2, @NotNull String str3, String str4, boolean flag) {
      return TinyFileDialogs.tinyfd_messageBox(str, str2, str3, str4, flag);
   }

   @Override
   public File[] openFiles(long l, @Nullable String str, @Nullable String str2, String[] strs, String str3) {
      PointerBuffer pointerBuffer;
      long l2 = l ^ 99056080038780L;
      pointerBuffer = null;
      label37:
      if (strs != null) {
         Object obj;
         if (l <= 0L) {
            obj = strs;
         } else {
            if (strs.length == 0) {
               break label37;
            }

            obj = new Object[]{strs, l2};
         }

         pointerBuffer = allocateUtf8PointerBuffer((String[])((Object[])obj)[0]);
      }

      String str4;
      if (str == null) {
         str4 = "Open files";
      } else {
         str4 = str;
      }

      String str5 = TinyFileDialogs.tinyfd_openFileDialog(str4, str2, pointerBuffer, str3, true);
      if (str5 == null) {
         return null;
      } else {
         String[] strs2 = str5.split("\\|");
         File[] files2 = new File[strs2.length];

         for (int i = 0; i < strs2.length; i++) {
            File[] files3;
            int n;
            if (l < 0L) {
               n = 60;
               files3 = files2;
            } else {
               n = i;
               files3 = files2;
            }

            files3[n] = new File(strs2[i]);
         }

         return files2;
      }
   }

   @SneakyThrows
   public static PointerBuffer allocateUtf8PointerBuffer(String[] strs) {
      PointerBuffer pointerBuffer;
      try (MemoryStack memoryStack = MemoryStack.stackPush()) {
         PointerBuffer pointerBuffer2 = memoryStack.mallocPointer(strs.length);

         for (int i = 0; i < strs.length; i++) {
            pointerBuffer2.put(i, memoryStack.UTF8(strs[i]));
         }

         pointerBuffer = pointerBuffer2.flip();
      }

      return pointerBuffer;
   }

   @Override
   public int notify(String str, String str2, String str3) {
      return TinyFileDialogs.tinyfd_notifyPopup(str, str2, str3);
   }

   @Override
   public File saveFile(String str, @Nullable String str2, String[] strs, String str3, long l) {
      PointerBuffer pointerBuffer;
      long l2 = l ^ 59911952413540L;
      pointerBuffer = null;
      label26:
      if (strs != null) {
         Object obj;
         if (l <= 0L) {
            obj = strs;
         } else {
            if (strs.length == 0) {
               break label26;
            }

            obj = new Object[]{strs, l2};
         }

         pointerBuffer = allocateUtf8PointerBuffer((String[])((Object[])obj)[0]);
      }

      String str4;
      if (str == null) {
         str4 = "Save";
      } else {
         str4 = str;
      }

      String str5 = TinyFileDialogs.tinyfd_saveFileDialog(str4, str2, pointerBuffer, str3);
      return str5 == null ? null : new File(str5);
   }

   @Override
   public File openFile(String str, @Nullable long l, @Nullable String str2, String[] strs, String str3) {
      PointerBuffer pointerBuffer;
      long l2 = l ^ 3537373620100L;
      pointerBuffer = null;
      label26:
      if (strs != null) {
         Object obj;
         if (l < 0L) {
            obj = strs;
         } else {
            if (strs.length == 0) {
               break label26;
            }

            obj = new Object[]{strs, l2};
         }

         pointerBuffer = allocateUtf8PointerBuffer((String[])((Object[])obj)[0]);
      }

      String str4;
      if (str == null) {
         str4 = "Open file";
      } else {
         str4 = str;
      }

      String str5 = TinyFileDialogs.tinyfd_openFileDialog(str4, str2, pointerBuffer, str3, false);
      return str5 == null ? null : new File(str5);
   }
}
