package dev.southside.setting;

import cc.polyfrost.oneconfig.config.options.Option;

import dev.southside.data.NoticeType;
import org.jetbrains.annotations.NotNull;

public class EnumSetting extends Option<String> {
   public final NoticeType statusIcon;
   public final int columnSpan;

   public EnumSetting(@NotNull String str, NoticeType noticeType, int n, @NotNull String str2) {
      super(str, str2);
      this.statusIcon = noticeType;
      this.columnSpan = n;
   }

   public int getColumnSpan() {
      return this.columnSpan;
   }

   @Override
   public SettingType widgetType() {
      return SettingType.INFO;
   }

   public NoticeType getStatusIcon() {
      return this.statusIcon;
   }
}
