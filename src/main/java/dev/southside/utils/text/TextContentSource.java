package dev.southside.utils.text;

import com.google.gson.JsonObject;
import net.minecraft.text.TextContent;
import net.minecraft.text.PlainTextContent.Literal;

public interface TextContentSource {
   TextContentSource EMPTY = new TextContentSource.EmptyTextNode();

   String getText();

   static TextContentSource of(String text) {
      return text.isEmpty() ? EMPTY : new TextContentSource.LiteralTextNode(text);
   }

   default TextContent toTextContent() {
      return new Literal(this.getText());
   }

   static TextContentSource fromJson(JsonObject jsonObject) {
      return of(jsonObject.get("1").getAsString());
   }

   public static class EmptyTextNode implements TextContentSource {
      @Override
      public String toString() {
         return "empty";
      }

      EmptyTextNode() {
      }

      @Override
      public String getText() {
         return "";
      }
   }

   public static record LiteralTextNode(String text) implements TextContentSource {

      @Override
      public String getText() {
         return this.text;
      }

      @Override
      public String toString() {
         return "literal{" + this.text + "}";
      }
   }
}
