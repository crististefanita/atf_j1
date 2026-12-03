package atf.api.tests.governance.changes.evidence;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Counterexamples for native execution identity, complete outcomes and exact retained bytes. */
@AtfComponentTest
public class TestChangeEvidenceTest {
    @Test
    void sourceTreeIncludesUntrackedInputsWithoutChangingTheRealIndex(@TempDir Path temp) throws Exception {
        Path project = Files.createDirectory(temp.resolve("project"));
        Files.writeString(project.resolve("Example.java"), "class Example {}");
        git(project, "init", "-q"); git(project, "add", "."); git(project, "-c", "user.name=Fixture", "-c", "user.email=fixture@example.invalid", "commit", "-qm", "Initial source");
        git(project, "remote", "add", "origin", "https://example.invalid/native-proof.git");
        String base = git(project, "rev-parse", "HEAD").strip();
        Files.writeString(project.resolve("Added.java"), "class Added {}");
        byte[] index = Files.readAllBytes(project.resolve(".git/index"));
        var proposed = EvidenceSnapshot.capture(project, base, UUID.randomUUID().toString());
        assertArrayEquals(index, Files.readAllBytes(project.resolve(".git/index")), "Qualification uses its own index");
        git(project, "add", "."); git(project, "-c", "user.name=Fixture", "-c", "user.email=fixture@example.invalid", "commit", "-qm", "Commit proposed source");
        var committed = EvidenceSnapshot.capture(project, base, UUID.randomUUID().toString());
        assertTrue(proposed.sameSources(committed), "The same source tree qualifies before and after the content commit");
        Files.writeString(project.resolve("Added.java"), "class Added { int changed; }");
        assertTrue(!proposed.sameSources(EvidenceSnapshot.capture(project, base, UUID.randomUUID().toString())));
    }

    @Test
    void archiveAcceptsTheBoundExecutionRejectsModifiedBytesAndAcceptsTheirRealRestoration(@TempDir Path temp) throws Exception {
        var fixture = new Fixture(temp); String digest = fixture.record();
        fixture.verify(digest);
        Path nativeReport = fixture.archive.resolve(digest).resolve("positive/positive.xml");
        byte[] original = Files.readAllBytes(nativeReport);
        Files.writeString(nativeReport, "changed native bytes");
        assertTrue(assertThrows(IOException.class, () -> fixture.verify(digest)).getMessage().contains("TEST-PROOF-REPORT"));
        Files.write(nativeReport, original); fixture.verify(digest);
        Files.delete(nativeReport);
        assertThrows(IOException.class, () -> fixture.verify(digest));
    }

    @Test
    void missingEvidenceForeignSourcesAndChangedControlIdentitiesAreRejected(@TempDir Path temp) throws Exception {
        var fixture = new Fixture(temp); String digest = fixture.record();
        assertThrows(IOException.class, () -> TestChangeEvidence.verify(null, digest, fixture.scope, "J1-EXAMPLE-CONTROL", Fixture.FINGERPRINT));
        assertThrows(IOException.class, () -> TestChangeEvidence.verify(fixture.archive, null, fixture.scope, "J1-EXAMPLE-CONTROL", Fixture.FINGERPRINT));
        assertThrows(IOException.class, () -> TestChangeEvidence.verify(fixture.archive, digest, fixture.scope, "J1-FOREIGN-CONTROL", Fixture.FINGERPRINT));
        assertThrows(IOException.class, () -> TestChangeEvidence.verify(fixture.archive, digest, fixture.scope, "J1-EXAMPLE-CONTROL", "d".repeat(64)));
        var foreign = new EvidenceSnapshot(fixture.scope.base(), fixture.scope.head(), "c".repeat(40), fixture.scope.diffSha256(), fixture.scope.originSha256(), fixture.scope.runId());
        assertThrows(IOException.class, () -> TestChangeEvidence.verify(fixture.archive, digest, foreign, "J1-EXAMPLE-CONTROL", Fixture.FINGERPRINT));
    }

    @Test
    void emptySkippedFailingPositiveOrUnrejectedNegativeInputsCannotQualify(@TempDir Path temp) throws Exception {
        var fixture = new Fixture(temp);
        for (String invalid : List.of(fixture.report(false, 0), fixture.report(true, 1))) {
            Files.writeString(fixture.positive, invalid);
            assertThrows(IOException.class, fixture::record);
        }
        Files.writeString(fixture.positive, fixture.report(false, 1));
        Files.writeString(fixture.negative, fixture.report(false, 1));
        assertThrows(IOException.class, fixture::record);
        Files.writeString(fixture.negative, fixture.report(true, 1));
        String skipped = fixture.report(false, 1).replace("skipped=\"0\"", "skipped=\"1\"").replace("</testcase>", "<skipped/></testcase>");
        Files.writeString(fixture.positive, skipped);
        assertThrows(IOException.class, fixture::record);
        Files.writeString(fixture.positive, fixture.report(false, 1)); fixture.verify(fixture.record());
    }

    @Test
    void foreignRunMissingSelectorsAndDishonestNativeTotalsAreRejected(@TempDir Path temp) throws Exception {
        var fixture = new Fixture(temp);
        Files.writeString(fixture.positive, fixture.report(false, 1).replace(fixture.scope.runId(), UUID.randomUUID().toString()));
        assertThrows(IOException.class, fixture::record);
        Files.writeString(fixture.positive, fixture.report(false, 1).replace("tests=\"1\"", "tests=\"2\""));
        assertThrows(IOException.class, fixture::record);
        Files.writeString(fixture.positive, fixture.report(false, 1).replace("name=\"ExampleGuard\"", "name=\"UnselectedGuard\""));
        assertThrows(IOException.class, fixture::record);
    }

    @Test
    void malformedXmlAndChangedReceiptsAreRejected(@TempDir Path temp) throws Exception {
        var fixture = new Fixture(temp);
        Files.writeString(fixture.positive, "<!DOCTYPE testsuite [<!ENTITY x SYSTEM 'file:///unavailable-proof'>]><testsuite>&x;</testsuite>");
        assertThrows(Exception.class, fixture::record);
        byte[] encoded = ("<?xml version=\"1.0\" encoding=\"UTF-16\"?>" + fixture.report(false, 1))
                .getBytes(StandardCharsets.UTF_16);
        assertEquals(1, EvidenceReports.read(encoded, fixture.scope).tests(), "Shared byte parsing preserves native XML encoding and BOM");
        String prefixed = fixture.report(false, 1)
                .replace("<testsuite ", "<x:testsuite xmlns:x=\"urn:foreign\" xmlns=\"urn:foreign\" ")
                .replace("</testsuite>", "</x:testsuite>");
        var invalidRoot = assertThrows(IOException.class, () -> EvidenceReports.read(prefixed.getBytes(StandardCharsets.UTF_8), fixture.scope));
        assertTrue(invalidRoot.getMessage().contains("TEST-PROOF-XML"), "A matching local name cannot replace the original native QName");
        String nested = fixture.report(false, 1).replace("</testcase>",
                "<properties><property name=\"atf.governance.evidence.head\" value=\"" + fixture.scope.head() + "\"/></properties></testcase>");
        var duplicate = assertThrows(IOException.class, () -> EvidenceReports.read(nested.getBytes(StandardCharsets.UTF_8), fixture.scope));
        assertTrue(duplicate.getMessage().contains("TEST-PROOF-STAMP"), "A nested duplicate cannot disappear from the original property population");
        Files.writeString(fixture.positive, fixture.report(false, 1)); String digest = fixture.record();
        Path receipt = fixture.archive.resolve(digest).resolve("receipt.xml");
        Files.writeString(receipt, Files.readString(receipt).replace("schema=\"1\"", "schema=\"2\""));
        assertThrows(IOException.class, () -> fixture.verify(digest));
    }

    @Test
    void suiteLeavesMustPassInTheSameInvocationAndEmptyContainersDoNotSubstitute(@TempDir Path temp) throws Exception {
        var fixture = new Fixture(temp);
        var bindings = EvidenceSnapshot.load(fixture.bindings);
        bindings.setProperty("required.J1-EXAMPLE-CONTROL", "ExampleGuard,MissingLeaf");
        EvidenceSnapshot.store(fixture.bindings, bindings);
        Path leaf = fixture.positive.resolveSibling("leaf.xml");
        String report = fixture.report(false, 1).replace("name=\"ExampleGuard\"", "name=\"MissingLeaf\"")
                .replace("classname=\"ExampleGuard\"", "classname=\"MissingLeaf\"");
        Files.writeString(leaf, fixture.report(false, 0).replace("name=\"ExampleGuard\"", "name=\"MissingLeaf\""));
        assertThrows(IOException.class, fixture::record);
        Files.writeString(leaf, report.replace("value=\"ExampleGuard\"", "value=\"OtherInvocation\""));
        assertThrows(IOException.class, fixture::record);
        Files.writeString(leaf, report);
        fixture.verify(fixture.record());
        var required = EvidenceSelections.required("WholeAtfGovernanceSuiteTest");
        assertTrue(required.contains("atf.api.tests.governance.quality.CodeGovernanceSuiteCoverageTest"));
        assertTrue(!required.contains("WholeAtfGovernanceSuiteTest"));
    }

    private static String git(Path root, String... arguments) throws Exception {
        var command = new ArrayList<>(List.of("git")); command.addAll(List.of(arguments));
        Process child = new ProcessBuilder(command).directory(root.toFile()).redirectErrorStream(true).start();
        try {
            assertTrue(child.waitFor(30, TimeUnit.SECONDS));
            String result = new String(child.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertEquals(0, child.exitValue(), result); return result;
        } finally { if (child.isAlive()) child.destroyForcibly().waitFor(10, TimeUnit.SECONDS); }
    }

    private static final class Fixture {
        static final String FINGERPRINT = "a".repeat(64);
        final EvidenceSnapshot scope = new EvidenceSnapshot("1".repeat(40), "2".repeat(40), "3".repeat(40), "4".repeat(64), "5".repeat(64), UUID.randomUUID().toString());
        final Path root, positive, negative, archive, bindings;

        Fixture(Path root) throws Exception {
            this.root = root;
            positive = Files.createDirectories(root.resolve("original-positive")).resolve("positive.xml");
            negative = Files.createDirectories(root.resolve("original-negative")).resolve("negative.xml");
            archive = root.resolve("archive"); bindings = root.resolve("executed-scope.properties");
            var properties = scope.properties(); properties.setProperty("selection", "ExampleGuard");
            properties.setProperty("control.J1-EXAMPLE-CONTROL", FINGERPRINT);
            properties.setProperty("selection.J1-EXAMPLE-CONTROL", "ExampleGuard");
            properties.setProperty("required.J1-EXAMPLE-CONTROL", "ExampleGuard");
            EvidenceSnapshot.store(bindings, properties);
            Files.writeString(positive, report(false, 1)); Files.writeString(negative, report(true, 1));
        }

        String record() throws Exception { return TestChangeEvidence.record(bindings, positive.getParent(), negative.getParent(), archive); }

        void verify(String digest) throws Exception { TestChangeEvidence.verify(archive, digest, scope, "J1-EXAMPLE-CONTROL", FINGERPRINT); }

        String report(boolean failing, int tests) {
            String properties = "<properties><property name=\"test\" value=\"ExampleGuard\"/>";
            for (var entry : Map.of("head", scope.head(), "runId", scope.runId(), "tree", scope.tree(), "diff", scope.diffSha256()).entrySet())
                properties += "<property name=\"atf.governance.evidence." + entry.getKey() + "\" value=\"" + entry.getValue() + "\"/>";
            return "<testsuite name=\"ExampleGuard\" tests=\"" + tests + "\" failures=\"" + (failing ? tests : 0)
                    + "\" errors=\"0\" skipped=\"0\">" + properties + "</properties>"
                    + (tests == 0 ? "" : "<testcase classname=\"ExampleGuard\" name=\"nativeFixture\">"
                    + (failing ? "<failure>Rejected fixture</failure>" : "") + "</testcase>") + "</testsuite>";
        }
    }
}
