package dev.southside.utils.text;

import cc.polyfrost.oneconfig.renderer.font.Font;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import java.util.ArrayList;

@Deprecated
public final class TextWrapper {
   @Deprecated
   public static ArrayList<String> wrapText(long context, String text, float maxWidth, float fontSize, Font font) {
      ArrayList<String> lines = new ArrayList<>();
      String textWithTrailingSpace = text + " ";
      int lastSpaceIndex = 0;

      for (int spaceIndex = textWithTrailingSpace.indexOf(" "); spaceIndex >= 0; spaceIndex = textWithTrailingSpace.indexOf(" ", spaceIndex + 1)) {
         String candidateLine = textWithTrailingSpace.substring(0, spaceIndex);
         float textWidth = NanoVGHelper.INSTANCE.getTextWidth(context, candidateLine, fontSize, font);
         if (!(textWidth < maxWidth)) {
            lines.add(textWithTrailingSpace.substring(0, lastSpaceIndex) + " ");
            lines.addAll(wrapText(context, textWithTrailingSpace.substring(lastSpaceIndex + 1), maxWidth, fontSize, font));
            break;
         }

         lastSpaceIndex = spaceIndex;
      }

      if (lines.size() == 0) {
         lines.add(textWithTrailingSpace);
      }

      String lastLine = lines.get(lines.size() - 1);
      if (lastLine.length() != 0) {
         lines.remove(lines.size() - 1);
         lines.add(lastLine.substring(0, lastLine.length() - 1));
      }

      return lines;
   }
}
