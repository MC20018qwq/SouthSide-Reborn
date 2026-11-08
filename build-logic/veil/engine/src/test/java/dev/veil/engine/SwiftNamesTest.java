package dev.veil.engine;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SwiftNamesTest {
    @Test void largeNativePayloadAndExportLiteralsSurviveIdentifierRenaming() {
        String literal="\""+"ab12".repeat(250_000)+"\\\" vm \\\\"+"\"";
        String source="@_cdecl(\"Java_example_vm\")\npublic func vm() { let vmPayload = "+literal+"; _ = vmPayload }\n// vm\n/* vm /* field */ vm */";
        String output=SwiftNames.scramble(source,17L);
        assertTrue(output.contains(literal));assertTrue(output.contains("@_cdecl(\"Java_example_vm\")"));
        assertFalse(output.contains("func vm("));assertFalse(output.contains("let vmPayload"));assertTrue(output.contains("/* vm /* field */ vm */"));
        assertEquals(output,SwiftNames.scramble(source,17L));assertNotEquals(output,SwiftNames.scramble(source,18L));
    }
}
