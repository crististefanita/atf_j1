package atf.api.tests.governance.release;

import atf.api.tests.governance.AtfGovernanceTestSupport;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Keeps generated release evidence out of language statistics without hiding project sources. */
@AtfComponentTest
public class ReleaseLinguistGovernanceTest {
    private static final String ATTRIBUTE = "linguist-detectable";
    private static final String RULE = "release/** -linguist-detectable";
    private static final List<String> RELEASE_PROBES = List.of("release/future-report.html",
            "release/nested/reports/future-report.html", "release/nested/qualification.json",
            "release/nested/image.png", "release/README.md");
    private static final List<String> SOURCE_PROBES = List.of("pom.xml",
            "atf-validation/src/main/java/SourceProbe.java",
            "atf-tests/src/test/java/atf/api/tests/governance/release/SourceProbe.java");
    @TempDir Path temporary;

    @Test
    void releaseEvidenceRemainsExcludedFromLanguageDetection() throws Exception {
        assertAdmitted(AtfGovernanceTestSupport.locateProjectRoot());
    }

    @Test
    void missingAndNarrowDeclarationsAreRejectedUntilRepaired() throws Exception {
        Path root = repository("declaration");
        Files.delete(root.resolve(".gitattributes"));
        assertTrue(inspect(root).stream().anyMatch(issue -> issue.contains("RELEASE-LINGUIST-RULE")));
        for (String invalid : List.of("", "# " + RULE, "release/*.html -linguist-detectable",
                "releases/** -linguist-detectable", "release/** linguist-detectable",
                "release/** linguist-generated")) {
            Files.writeString(root.resolve(".gitattributes"), invalid + "\n");
            assertTrue(inspect(root).stream().anyMatch(issue -> issue.contains("RELEASE-LINGUIST-RULE")), invalid);
            Files.writeString(root.resolve(".gitattributes"), "/lib/*.pom -text\r\n\r\n" + RULE + "\r\n");
            assertAdmitted(root);
        }
    }

    @Test
    void overridesAndSourceExclusionsAreRejectedUntilRepaired() throws Exception {
        var cases = List.of(
                new OverrideCase("release/** linguist-detectable", "", "", RELEASE_PROBES.getFirst()),
                new OverrideCase("** -linguist-detectable", "", "", "pom.xml"),
                new OverrideCase("", "*.html linguist-detectable", "", RELEASE_PROBES.get(1)),
                new OverrideCase("release/special.bin linguist-detectable", "", "release/special.bin", "release/special.bin"));
        for (int index = 0; index < cases.size(); index++) {
            var mutation = cases.get(index);
            Path root = repository("override-" + index);
            Files.writeString(root.resolve(".gitattributes"), RULE + "\n" + mutation.rootRule() + "\n");
            Path nested = root.resolve("release/nested/.gitattributes");
            if (!mutation.nestedRule().isEmpty()) {
                Files.createDirectories(nested.getParent());
                Files.writeString(nested, mutation.nestedRule() + "\n");
            }
            if (!mutation.artifact().isEmpty()) {
                Path artifact = root.resolve(mutation.artifact());
                Files.createDirectories(artifact.getParent());
                Files.writeString(artifact, "retained evidence");
            }
            assertTrue(inspect(root).stream().anyMatch(issue -> issue.contains("RELEASE-LINGUIST-SCOPE")
                    && issue.contains(mutation.expectedPath())), mutation.toString());
            Files.writeString(root.resolve(".gitattributes"), RULE + "\n");
            if (Files.exists(nested)) Files.writeString(nested, "");
            assertAdmitted(root);
        }
    }

    private void assertAdmitted(Path root) throws Exception {
        List<String> violations = inspect(root);
        assertTrue(violations.isEmpty(), () -> String.join("\n", violations));
    }

    private List<String> inspect(Path root) throws Exception {
        Path attributes = root.resolve(".gitattributes");
        if (!Files.isRegularFile(attributes) || Files.readAllLines(attributes).stream()
                .map(line -> List.of(line.strip().split("\\s+")))
                .noneMatch(fields -> fields.getFirst().equals("release/**") && fields.contains("-" + ATTRIBUTE))) {
            return List.of("RELEASE-LINGUIST-RULE .gitattributes: require the canonical root rule: " + RULE);
        }
        var release = new LinkedHashSet<>(RELEASE_PROBES);
        if (Files.isDirectory(root.resolve("release"))) {
            try (var files = Files.walk(root.resolve("release"))) {
                files.filter(Files::isRegularFile).map(root::relativize)
                        .map(path -> path.toString().replace('\\', '/')).forEach(release::add);
            }
        }
        var probes = new ArrayList<>(release);
        probes.addAll(SOURCE_PROBES);
        String output = git(root, List.of("check-attr", "-z", "--stdin", ATTRIBUTE),
                String.join("\0", probes) + "\0");
        String[] fields = output.split(String.valueOf((char) 0), -1);
        if ((fields.length - 1) % 3 != 0) throw new IOException("RELEASE-LINGUIST-GIT: invalid attribute protocol");
        Map<String, String> effective = new HashMap<>();
        for (int index = 0; index < fields.length - 1; index += 3) {
            if (!fields[index + 1].equals(ATTRIBUTE)) throw new IOException("RELEASE-LINGUIST-GIT: unexpected attribute");
            effective.put(fields[index], fields[index + 2]);
        }
        if (!effective.keySet().containsAll(probes)) throw new IOException("RELEASE-LINGUIST-GIT: incomplete attribute results");
        var violations = new ArrayList<String>();
        for (String path : probes) {
            boolean excluded = List.of("unset", "false").contains(effective.get(path));
            if (excluded != release.contains(path)) violations.add("RELEASE-LINGUIST-SCOPE .gitattributes: " + path
                    + " has " + ATTRIBUTE + "=" + effective.get(path) + "; keep release evidence excluded and source paths detectable");
        }
        return List.copyOf(violations);
    }

    private Path repository(String name) throws Exception {
        Path root = Files.createDirectory(temporary.resolve(name));
        git(root, List.of("init", "--quiet"), null);
        Files.writeString(root.resolve(".gitattributes"), RULE + "\n");
        return root;
    }

    private String git(Path root, List<String> arguments, String input) throws Exception {
        var command = new ArrayList<>(List.of("git", "-c", "core.attributesFile=", "-C", root.toString()));
        command.addAll(arguments);
        Path output = Files.createTempFile(temporary, "git-", ".out");
        Path errors = Files.createTempFile(temporary, "git-", ".err");
        var builder = new ProcessBuilder(command).redirectOutput(output.toFile()).redirectError(errors.toFile());
        for (String name : List.of("GIT_DIR", "GIT_WORK_TREE", "GIT_COMMON_DIR", "GIT_INDEX_FILE")) builder.environment().remove(name);
        builder.environment().put("GIT_ATTR_NOSYSTEM", "1");
        builder.environment().put("GIT_OPTIONAL_LOCKS", "0");
        if (input != null) {
            Path request = Files.createTempFile(temporary, "git-", ".in");
            Files.writeString(request, input);
            builder.redirectInput(request.toFile());
        }
        Process child = builder.start();
        child.getOutputStream().close();
        try {
            if (!child.waitFor(30, TimeUnit.SECONDS)) throw new IOException("RELEASE-LINGUIST-GIT: Git exceeded 30 seconds");
            if (child.exitValue() != 0) throw new IOException("RELEASE-LINGUIST-GIT: " + Files.readString(errors));
            return Files.readString(output);
        } finally {
            if (child.isAlive()) child.destroyForcibly().waitFor(10, TimeUnit.SECONDS);
        }
    }

    private record OverrideCase(String rootRule, String nestedRule, String artifact, String expectedPath) { }
}
