package dev.southside.util;

import dev.southside.util.render.RenderServiceProvider;
import java.io.File;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface FileDialogService {
   FileDialogService instance = RenderServiceProvider.instance.getFileDialogs();

   File selectFolder(@Nullable String str, @Nullable String str2);

   File saveFile(@Nullable String str, @Nullable String str2, @Nullable String[] strs, @Nullable String str3, long l);

   @Nullable
   File openFile(@Nullable String str, @Nullable long l, @Nullable String str2, @Nullable String[] strs, @Nullable String str3);

   File[] openFiles(@Nullable long l, @Nullable String str, @Nullable String str2, @Nullable String[] strs, @Nullable String str3);

   int notify(String str, String str2, String str3);

   boolean showMessageBox(String str, String str2, @NotNull String str3, String str4, boolean flag);
}
