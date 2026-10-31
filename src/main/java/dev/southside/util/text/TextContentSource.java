package dev.southside.util.text;

import com.google.gson.JsonObject;
import net.minecraft.text.TextContent;
import net.minecraft.text.PlainTextContent.Literal;

public interface TextContentSource {
   TextContentSource empty = new TextContentSource.EmptyTextNode();

   String getText();

   static TextContentSource of(String str) {
      return (TextContentSource)(str.isEmpty() ? empty : new TextContentSource.LiteralTextNode(str));
   }

   default TextContent toTextContent() {
      return new Literal(this.getText());
   }

   static TextContentSource fromJson(JsonObject jsonObject) {
      String asString = jsonObject.get("1").getAsString();
      return (TextContentSource)(asString.isEmpty() ? empty : new TextContentSource.LiteralTextNode(asString));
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
