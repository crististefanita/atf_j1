package atf.api.tests.governance.source;

import atf.governance.jvm.JavaDeclarationSpacing;
import atf.governance.jvm.JavaSourceFacts;
import java.io.IOException;
import java.util.List;

/** Local DTO and gap-policy adapter; declaration parsing and spacing are shared library mechanisms. */
public final class JavaMethodSpacing {
    private JavaMethodSpacing() { }

    /** A zero-based insertion offset follows the preceding declaration, before comments or annotations. */
    public record Finding(int line, int insertionOffset, String method) { }

    public static List<Finding> inspect(String source) throws IOException {
        JavaSourceFacts facts;
        try { facts = JavaSourceFacts.parse(source); }
        catch (RuntimeException failure) { throw new IOException("Cannot parse Java source for spacing: " + failure.getMessage(), failure); }
        return inspect(facts, source);
    }

    public static List<Finding> inspect(JavaSourceFacts facts, String source) {
        return JavaDeclarationSpacing.inspect(facts, source, JavaDeclarationSpacing.GapPolicy.ANY_REAL_BLANK).stream()
                .map(finding -> new Finding(finding.line(), finding.insertionOffset(), finding.method())).toList();
    }
}
