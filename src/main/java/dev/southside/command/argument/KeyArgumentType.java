package dev.southside.command.argument;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import lombok.SneakyThrows;
import net.minecraft.client.util.InputUtil;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class KeyArgumentType implements ArgumentType<KeyArgumentType.KeyInput> {
   public static final DynamicCommandExceptionType dynamicCommandExceptionType = new DynamicCommandExceptionType(KeyArgumentType::parseKey);
   public static final String[] STRING_ARRAY;
   public static final Collection<String> collection;
   public static final String[] STRING_ARRAY2 = new String[]{
      "escape",
      "kp_2",
      "tab",
      "kp_1",
      "kp_divide",
      "world_2",
      "right_bracket",
      "kp_6",
      "pause",
      "f12",
      "backspace",
      "kp_5",
      "kp_multiply",
      "kp_enter",
      "delete",
      "space",
      "f10",
      "f17",
      "equal",
      "f3",
      "print_screen",
      "kp_0",
      "kp_8",
      "right_shift",
      "f2",
      "left_super",
      "f4",
      "left_bracket",
      "home",
      "world_1",
      "Invalid key: ",
      "left_control",
      "right_shift",
      "f9",
      "last",
      "caps_lock",
      "f15",
      "f23",
      "minus",
      "period",
      "f13",
      "f16",
      "kp_equal",
      "f19",
      "left_alt",
      "enter",
      "page_down",
      "GLFW_KEY_",
      "right_super",
      "f21",
      "comma",
      "f7",
      "kp_decimal",
      "f6",
      "f22",
      "backslash",
      "f11",
      "none",
      "f1",
      "none",
      "kp_add",
      "right_control",
      "num_lock",
      "f8",
      "page_up",
      "end",
      "f5",
      "f25",
      "kp_9",
      "kp_3",
      "menu",
      "kp_4",
      "kp_7",
      "apostrophe",
      "grave_accent",
      "semicolon",
      "scroll_lock",
      "slash",
      "right",
      "left",
      "f14",
      "f24",
      "up",
      "space",
      "down",
      "right_alt",
      "insert",
      "left_shift",
      "f20",
      "f18",
      "kp_subtract"
   };

   @Override
   public Collection<String> getExamples() {
      return collection;
   }

   @SneakyThrows
   public KeyArgumentType.KeyInput parse(StringReader stringReader) throws CommandSyntaxException {
      String str;
      if (stringReader.canRead()) {
         str = stringReader.readString();
      } else {
         str = "";
      }

      String str2 = str;
      if (str.equalsIgnoreCase("none")) {
         return new KeyArgumentType.KeyInput(-1, "none");
      } else {
         try {
            MethodHandle methodHandle = MethodHandles.publicLookup().findStaticGetter(GLFW.class, "GLFW_KEY_" + str2.toUpperCase(Locale.ENGLISH), int.class);
            int n = (int)methodHandle.invoke();
            return new KeyArgumentType.KeyInput(n, InputUtil.fromKeyCode(n, 0).getLocalizedText().getString());
         } catch (Throwable throwable) {
            throw dynamicCommandExceptionType.createWithContext(stringReader, str);
         }
      }
   }

   public static KeyArgumentType.KeyInput getKey(CommandContext<?> commandContext, String str) {
      return commandContext.getArgument(str, KeyArgumentType.KeyInput.class);
   }

   public static Message parseKey(Object obj) {
      return Text.literal("Invalid key: " + obj);
   }

   public static KeyArgumentType parseKey() {
      return new KeyArgumentType();
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
      return CommandSource.suggestMatching(STRING_ARRAY, suggestionsBuilder);
   }

   static {
      String[] strs = new String[122];
      String[] strs2 = STRING_ARRAY2;
      strs[0] = strs2[15];
      strs[1] = strs2[73];
      strs[2] = strs2[50];
      strs[3] = strs2[38];
      strs[4] = strs2[39];
      strs[5] = strs2[77];
      strs[6] = "0";
      strs[7] = "1";
      strs[8] = "2";
      strs[9] = "3";
      strs[10] = "4";
      strs[11] = "5";
      strs[12] = "6";
      strs[13] = "7";
      strs[14] = "8";
      strs[15] = "9";
      strs[16] = strs2[75];
      strs[17] = strs2[18];
      strs[18] = "a";
      strs[19] = "b";
      strs[20] = "c";
      strs[21] = "d";
      strs[22] = "e";
      strs[23] = "f";
      strs[24] = "g";
      strs[25] = "h";
      strs[26] = "i";
      strs[27] = "j";
      strs[28] = "k";
      strs[29] = "l";
      strs[30] = "m";
      strs[31] = "n";
      strs[32] = "o";
      strs[33] = "p";
      strs[34] = "q";
      strs[35] = "r";
      strs[36] = "s";
      strs[37] = "t";
      strs[38] = "u";
      strs[39] = "v";
      strs[40] = "w";
      strs[41] = "x";
      strs[42] = "y";
      strs[43] = "z";
      strs[44] = strs2[27];
      strs[45] = strs2[55];
      strs[46] = strs2[6];
      strs[47] = strs2[74];
      strs[48] = strs2[29];
      strs[49] = strs2[5];
      strs[50] = strs2[0];
      strs[51] = strs2[45];
      strs[52] = strs2[2];
      strs[53] = strs2[10];
      strs[54] = strs2[86];
      strs[55] = strs2[14];
      strs[56] = strs2[78];
      strs[57] = strs2[79];
      strs[58] = strs2[84];
      strs[59] = strs2[82];
      strs[60] = strs2[64];
      strs[61] = strs2[46];
      strs[62] = strs2[28];
      strs[63] = strs2[65];
      strs[64] = strs2[35];
      strs[65] = strs2[76];
      strs[66] = strs2[62];
      strs[67] = strs2[20];
      strs[68] = strs2[8];
      strs[69] = strs2[58];
      strs[70] = strs2[24];
      strs[71] = strs2[19];
      strs[72] = strs2[26];
      strs[73] = strs2[66];
      strs[74] = strs2[53];
      strs[75] = strs2[51];
      strs[76] = strs2[63];
      strs[77] = strs2[33];
      strs[78] = strs2[16];
      strs[79] = strs2[56];
      strs[80] = strs2[9];
      strs[81] = strs2[40];
      strs[82] = strs2[80];
      strs[83] = strs2[36];
      strs[84] = strs2[41];
      strs[85] = strs2[17];
      strs[86] = strs2[89];
      strs[87] = strs2[43];
      strs[88] = strs2[88];
      strs[89] = strs2[49];
      strs[90] = strs2[54];
      strs[91] = strs2[37];
      strs[92] = strs2[81];
      strs[93] = strs2[67];
      strs[94] = strs2[21];
      strs[95] = strs2[3];
      strs[96] = strs2[1];
      strs[97] = strs2[69];
      strs[98] = strs2[71];
      strs[99] = strs2[11];
      strs[100] = strs2[7];
      strs[101] = strs2[72];
      strs[102] = strs2[22];
      strs[103] = strs2[68];
      strs[104] = strs2[52];
      strs[105] = strs2[4];
      strs[106] = strs2[12];
      strs[107] = strs2[90];
      strs[108] = strs2[60];
      strs[109] = strs2[13];
      strs[110] = strs2[42];
      strs[111] = strs2[87];
      strs[112] = strs2[31];
      strs[113] = strs2[44];
      strs[114] = strs2[25];
      strs[115] = strs2[32];
      strs[116] = strs2[61];
      strs[117] = strs2[85];
      strs[118] = strs2[48];
      strs[119] = strs2[70];
      strs[120] = strs2[34];
      strs[121] = strs2[57];
      STRING_ARRAY = strs;
      collection = Arrays.asList(strs2[83], strs2[23], "a", "b", "1", "2");
   }

   public static record KeyInput(int keyCode, String keyName) {

      public String getKeyName() {
         return this.keyName;
      }

      public int getKeyCode() {
         return this.keyCode;
      }
   }
}
