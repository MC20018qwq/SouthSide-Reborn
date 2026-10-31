package dev.southside.data;

public enum NoticeType {
   INFO,
   WARNING,
   ERROR,
   SUCCESS;

   public static final NoticeType[] VALUES = allValues();

   public static NoticeType[] allValues() {
      return new NoticeType[]{INFO, WARNING, ERROR, SUCCESS};
   }

   public static NoticeType fromName(String str) {
      return Enum.valueOf(NoticeType.class, str);
   }
}
