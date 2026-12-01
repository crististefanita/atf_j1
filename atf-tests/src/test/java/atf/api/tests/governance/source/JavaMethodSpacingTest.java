package atf.api.tests.governance.source;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Invalid and repaired declarations exercise the same parser as the live readability gate. */
@AtfComponentTest
public class JavaMethodSpacingTest {
    @Test
    void commentsAndAnnotationsDoNotReplaceARealBlankLine() throws Exception {
        String source = "class Example {\n void first() {}\n /** owner */\n @Deprecated\n void second() {}\n}";
        var findings = JavaMethodSpacing.inspect(source);
        assertEquals(1, findings.size());
        assertEquals(4, findings.getFirst().line());
        int offset = findings.getFirst().insertionOffset();
        assertEquals(List.of(), JavaMethodSpacing.inspect(source.substring(0, offset) + "\n" + source.substring(offset)));
    }

    @Test
    void constructorsInterfacesRecordsAndAnonymousTypesHaveTheirOwnDeclarationBoundaries() throws Exception {
        for (String source : List.of("class C { C() {} void next() {} }",
                "interface C { void first(); void next(); }",
                "record C(int value) { C {} int next() { return value; } }",
                "class C { Object value = new Object() { void first() {} void next() {} }; }")) {
            assertEquals(1, JavaMethodSpacing.inspect(source).size(), source);
        }
    }

    @Test
    void bodiesCommentsAndTextBlocksCannotInventDeclarationsOrBlankSeparators() throws Exception {
        String source = "class C {\n void first() { if (true) { Runnable r = () -> {}; } }\n"
                + " /* a comment\n\n with whitespace */\n void next() {}\n}";
        // A blank line inside a comment is not a readable separation between declarations.
        assertEquals(1, JavaMethodSpacing.inspect(source).size());
        String valid = "class C {\n void first() { String s = \"\"\"\nvoid fake() {} void other() {}\n\"\"\"; }\n\n"
                + " void next() { /* void fake() {} */ }\n}";
        assertEquals(List.of(), JavaMethodSpacing.inspect(valid));
    }

    @Test
    void whitespaceAndBothLineEndingsAreAcceptedAndMalformedSourceFailsClosed() throws Exception {
        for (String newline : List.of("\n", "\r\n")) {
            assertEquals(List.of(), JavaMethodSpacing.inspect("class C {" + newline + " void a() {}"
                    + newline + " \t" + newline + " void b() {}" + newline + "}"));
        }
        assertTrue(assertThrows(IOException.class, () -> JavaMethodSpacing.inspect("class C { void broken( }")).getMessage()
                .contains("Cannot parse Java"));
    }
}
