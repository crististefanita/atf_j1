package atf.api.tests.governance.changes.evidence;

import atf.api.tests.governance.WholeAtfGovernanceSuiteTest;
import atf.api.tests.governance.quality.CodeGovernanceSuiteCoverageTest;
import org.junit.platform.suite.api.SelectClasses;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

/** Expands the owned suite into executable class owners; empty containers cannot qualify their leaves. */
public final class EvidenceSelections {
    private EvidenceSelections() { }

    public static Set<String> required(String selection) {
        var required = new TreeSet<String>();
        for (String name : selection.split(",")) {
            if (!name.matches("[A-Za-z_$][\\w.$]*")) throw new IllegalArgumentException("TEST-PROOF-SELECTION: select complete classes explicitly");
            if (name.equals(WholeAtfGovernanceSuiteTest.class.getSimpleName()) || name.equals(WholeAtfGovernanceSuiteTest.class.getName()))
                expandWholeSuite(required);
            else required.add(name);
        }
        return Set.copyOf(required);
    }

    private static void expandWholeSuite(Set<String> required) {
        expand(WholeAtfGovernanceSuiteTest.class, new HashSet<>(), required);
        required.add(CodeGovernanceSuiteCoverageTest.class.getName());
    }

    private static void expand(Class<?> type, Set<Class<?>> visiting, Set<String> required) {
        if (!visiting.add(type)) throw new IllegalArgumentException("TEST-PROOF-SELECTION: cyclic suite container");
        SelectClasses children = type.getAnnotation(SelectClasses.class);
        if (children == null) required.add(type.getName());
        else {
            if (children.value().length == 0) throw new IllegalArgumentException("TEST-PROOF-SELECTION: empty suite container");
            for (Class<?> child : children.value()) expand(child, visiting, required);
        }
        visiting.remove(type);
    }
}
