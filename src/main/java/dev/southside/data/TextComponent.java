package dev.southside.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.southside.util.text.TextContentSource;
import dev.southside.util.text.TextStyleBuilder;
import java.net.URI;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class TextComponent {
   public final TextContentSource content;
   public final List<TextComponent> children;
   public TextStyleBuilder style;
   public static int[] intValueArray = null;

   public static TextComponent fromJson(JsonObject jsonObject) {
      TextContentSource textContentSource = TextContentSource.fromJson(jsonObject.get("1").getAsJsonObject());
      ArrayList<TextComponent> textComponents = new ArrayList<>();

      for (JsonElement jsonElement : jsonObject.get("2").getAsJsonArray()) {
         textComponents.add(fromJson(jsonElement.getAsJsonObject()));
      }

      TextStyleBuilder textStyleBuilder = TextStyleBuilder.fromJson(jsonObject.get("3").getAsJsonObject());
      return new TextComponent(textContentSource, textComponents, textStyleBuilder);
   }

   public static TextComponent ofDate(Date date) {
      return literal(date.toString());
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         TextComponent textComponent = (TextComponent)obj;
         boolean flag;
         if (Objects.equals(this.content, textComponent.content) && Objects.equals(this.children, textComponent.children) && Objects.equals(this.style, textComponent.style)) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      } else {
         return false;
      }
   }

   public TextComponent appendFormat(String str, Object... objs) {
      String str2 = setStyle(str, objs);
      TextComponent textComponent;
      if (str2.isEmpty()) {
         textComponent = this;
      } else {
         textComponent = this.appendChild(literal(str2));
      }

      return textComponent;
   }

   public static TextComponent empty() {
      return getContent(TextContentSource.empty);
   }

   public Text toText() {
      getFormattingOrdinals();
      MutableText mutableText = MutableText.of(this.content.toTextContent()).setStyle(this.style.toMinecraftStyle());

      for (TextComponent textComponent : this.children) {
         mutableText.append(textComponent.toText());
      }

      return mutableText;
   }

   public static TextComponent ofUuid(UUID uuid) {
      return literal(uuid.toString());
   }

   public static TextComponent literal(String str) {
      return getContent(TextContentSource.of(str));
   }

   public TextStyleBuilder getStyle() {
      return this.style;
   }

   TextComponent(TextContentSource textContentSource, List<TextComponent> textComponents, TextStyleBuilder textStyleBuilder) {
      this.content = textContentSource;
      this.children = textComponents;
      this.style = textStyleBuilder;
   }

   public static TextComponent ofUri(URI uri) {
      return literal(uri.toString());
   }

   public String getContent2() {
      StringBuilder stringBuilder = new StringBuilder(this.content.getText());

      for (TextComponent textComponent : this.children) {
         stringBuilder.append(textComponent.getContent2());
      }

      return stringBuilder.toString();
   }

   public TextContentSource getContent() {
      return this.content;
   }

   public TextComponent formatted(Formatting formatting) {
      this.setStyle(this.getStyle().applyFormatting(formatting));
      return this;
   }

   public TextComponent colorIndexed(long l, int n) {
      long l2 = 128084578869526L ^ l;
      long l3 = l2 ^ 34818084783717L;
      this.setStyle(this.getStyle().withColorValue(l3, n));
      return this;
   }

   public static TextComponent getContent(TextContentSource textContentSource) {
      return new TextComponent(textContentSource, new ArrayList<>(), TextStyleBuilder.empty());
   }

   public TextComponent setStyle(TextStyleBuilder textStyleBuilder) {
      this.style = textStyleBuilder;
      return this;
   }

   public TextComponent copy() {
      return new TextComponent(this.getContent(), new ArrayList<>(this.getChildren()), this.getStyle());
   }

   public static String setStyle(String str, Object... objs) {
      String str2 = str;

      for (Object obj : objs) {
         String str3;
         String str4;
         String str5;
         if (obj != null) {
            String str6 = "\\{}";
            str5 = obj.toString();
            str4 = str6;
            str3 = str2;
         } else {
            str5 = "null";
            str4 = "\\{}";
            str3 = str2;
         }

         str2 = str3.replaceFirst(str4, str5);
      }

      return str2;
   }

   public static int[] getFormattingOrdinals() {
      return intValueArray;
   }

   public static void getContent(int[] ns) {
      intValueArray = ns;
   }

   public TextComponent color(Formatting... formattings) {
      this.setStyle(this.getStyle().applyFormattings(formattings));
      return this;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.content, this.style, this.children);
   }

   public TextComponent appendChild(TextComponent textComponent) {
      this.children.add(textComponent);
      return this;
   }

   public TextComponent withStyle(TextStyleBuilder textStyleBuilder) {
      this.setStyle(textStyleBuilder.copyFrom(this.getStyle()));
      return this;
   }

   public List<TextComponent> getChildren() {
      return this.children;
   }

   public TextComponent shallowCopy() {
      return getContent(this.getContent());
   }

   public static TextComponent ofNullable(String str) {
      TextComponent textComponent;
      if (str != null) {
         textComponent = literal(str);
      } else {
         textComponent = empty();
      }

      return textComponent;
   }
}
