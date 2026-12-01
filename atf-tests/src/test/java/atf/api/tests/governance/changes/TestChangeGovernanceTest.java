package atf.api.tests.governance.changes;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import atf.api.tests.governance.changes.evidence.EvidenceSnapshot;
import atf.api.tests.governance.changes.evidence.EvidenceSelections;
import atf.api.tests.governance.changes.evidence.TestChangeEvidence;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfComponentTest
public class TestChangeGovernanceTest {
    @Test
    void moduleTestChangesRequireAnExplicitControlRecord() throws Exception {
        var root = locateProjectRoot();
        var snapshot = GitTestChanges.read(root, GitTestChanges.baseRef(
                System.getProperty(GitTestChanges.BASE_PROPERTY), System.getenv()));
        var requests = FeedbackTestChangeRequests.read(root.resolve("docs/feedback"));
        var violations = TestChangePolicy.validate(snapshot.changes(), requests, snapshot.base(), LocalDate.now());
        assertTrue(violations.isEmpty(), () -> "Test-change governance failed:\n" + String.join("\n", violations));
        var changed = snapshot.changes().stream().filter(change -> TestChangePolicy.protectedPath(change.path()))
                .map(GitTestChanges.Change::path).toList();
        var relevant = requests.stream().filter(request -> request.base().equals(snapshot.base()))
                .filter(request -> List.of("ACTIVE", "VERIFIED").contains(request.status()))
                .filter(request -> request.paths().stream().anyMatch(changed::contains)).toList();
        verifyExecutedEvidence(root, snapshot.base(), relevant);
    }

    private static void verifyExecutedEvidence(Path root, String base, List<TestChangeRequest> controls) throws Exception {
        String scopeOutput = System.getProperty("atf.governance.evidence.recordScope", "");
        if (scopeOutput.isBlank() && controls.stream().noneMatch(row -> row.status().equals("VERIFIED"))) return;
        String runId = System.getProperty("atf.governance.evidence.runId", UUID.randomUUID().toString());
        EvidenceSnapshot source = EvidenceSnapshot.capture(root, base, runId);
        String archive = System.getProperty("atf.governance.testChanges.evidenceDirectory");
        for (var control : controls) {
            if (control.status().equals("VERIFIED")) TestChangeEvidence.verify(archive == null ? null : Path.of(archive),
                    control.evidenceSha256(), source, control.id(), fingerprint(control), EvidenceSelections.required(selector(control)));
        }
        if (scopeOutput.isBlank()) return;
        for (var expected : java.util.Map.of("head", source.head(), "tree", source.tree(), "diff", source.diffSha256()).entrySet()) {
            if (!expected.getValue().equals(System.getProperty("atf.governance.evidence." + expected.getKey())))
                throw new IllegalStateException("TEST-PROOF-SOURCE-DRIFT: changed " + expected.getKey());
        }
        Path output = Path.of(scopeOutput).toAbsolutePath().normalize();
        if (output.startsWith(root.toAbsolutePath().normalize()))
            throw new IllegalArgumentException("TEST-PROOF-OUTPUT: keep execution scope outside the checkout");
        var bindings = source.properties();
        bindings.setProperty("selection", System.getProperty("test", ""));
        for (var control : controls) {
            bindings.setProperty("control." + control.id(), fingerprint(control));
            String selected = selector(control);
            bindings.setProperty("selection." + control.id(), selected);
            bindings.setProperty("required." + control.id(), String.join(",", EvidenceSelections.required(selected).stream().sorted().toList()));
        }
        try (var stream = Files.newOutputStream(output, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            bindings.store(stream, "Executed governance controls; qualification requires the original native reports");
        }
    }

    private static String selector(TestChangeRequest control) {
        var selector = Pattern.compile("-Dtest=([^\\s\"']+)").matcher(control.proof());
        if (!selector.find()) throw new IllegalArgumentException("TEST-PROOF-SELECTION: missing native selector for " + control.id());
        return selector.group(1);
    }

    private static String fingerprint(TestChangeRequest control) throws Exception {
        return EvidenceSnapshot.sha256(String.join("\n", control.id(), control.base(), control.expires().toString(),
                control.reason(), control.proof(), String.join("\n", control.paths().stream().sorted().toList()),
                Boolean.toString(control.allowDelete())).getBytes(StandardCharsets.UTF_8));
    }
}
