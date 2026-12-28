package atf.api.tests.governance.layers;

import atf.api.tests.governance.distribution.ReportingGovernanceSurface;
import atf.api.tests.governance.documentation.links.MarkdownAnchorIndex;

import atf.testkit.AtfIntegrationTest;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.layers.JavaLayerRules;
import atf.governance.maven.MavenProject;
import atf.api.tests.governance.AtfGovernanceTestSupport;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Enforces one executable test hierarchy across every ATF module. */
@AtfIntegrationTest
public class AtfTestLayerArchitectureTest {
    static final Set<String> LAYER_ANNOTATIONS = Set.of(
            "@AtfUnitTest", "@AtfComponentTest", "@AtfIntegrationTest", "@AtfE2eTest");
    static final JavaLayerRules.ExecutionProfile EXECUTION = new JavaLayerRules.ExecutionProfile(
            Set.of("Suite", "SelectPackages"), Set.of("Test", "ParameterizedTest", "TestFactory", "TestTemplate", "RepeatedTest"), "Nested");
    private static final String STANDALONE_REPORTING_LAYER = "standalone-independent";
    private static final String MATRIX_ANCHOR = "<a id=\"detailed-module--test-level-matrix\"></a>";
    private static final Pattern MATRIX_MODULE =
            Pattern.compile("\\[`([^`]+)`]\\(\\.\\./\\.\\./([^/]+)/README\\.md\\)");
    private static final List<String> MATRIX_COLUMNS =
            List.of("@AtfUnitTest", "@AtfComponentTest", "@AtfIntegrationTest", "@AtfE2eTest");
    private static final Set<String> STANDALONE_REPORTING_TEST_NAMES = Set.of(
            "ReportingStandaloneContractTest.java",
            "ReportingStandaloneDependencyTest.java",
            "ReportingStandaloneEvidenceLayoutTest.java",
            "ReportingStandaloneEnvironmentSnapshotTest.java",
            "ReportConfigurationLayoutTest.java",
            "ReportingStandaloneInspectionResultTest.java",
            "ReportingStandaloneArtifactProfileTest.java",
            "ReportingStandaloneTransportTimingTest.java",
            "ReportingStandaloneInlinePayloadTest.java",
            "ReportingStandaloneVerdictComponentTest.java",
            "ReportingStandaloneValidationDisclosureTest.java",
            "ReportingStandaloneObservationTest.java",
            "ReportingStandaloneJsonFidelityTest.java",
            "ReportingStandaloneResourceAutonomyTest.java",
            "ReportingStandaloneTagCompatibilityTest.java",
            "StandaloneBoundaryRulesTest.java",
            "ReportingSourceArchitectureTest.java",
            "ReportingAdapterCapabilitiesTest.java",
            "ReportingPublicApiContractTest.java",
            "UiUnifiedFlowProjectionTest.java");

    @Test
    void testInventoryUsesConfiguredAndDefaultMavenRoots(@TempDir Path root) throws Exception {
        Path customModule = root.resolve("custom-module");
        Path defaultModule = root.resolve("default-module");
        Path customTest = customModule.resolve("src/test/fixture/CustomRootTest.java");
        Path customLayer = customModule.resolve("src/test/fixture/CustomLayer.java");
        Path defaultTest = defaultModule.resolve("src/test/java/fixture/DefaultRootTest.java");
        Files.createDirectories(customTest.getParent());
        Files.createDirectories(defaultTest.getParent());
        Files.writeString(customModule.resolve("pom.xml"), """
                <project><build><testSourceDirectory>src/test</testSourceDirectory></build></project>
                """);
        Files.writeString(defaultModule.resolve("pom.xml"), "<project/>\n");
        Files.writeString(customTest, "package fixture; class CustomRootTest {}\n");
        Files.writeString(customLayer, """
                package fixture;
                import atf.testkit.AtfComponentTest;
                @AtfComponentTest
                public @interface CustomLayer { }
                """);
        Files.writeString(defaultTest, "package fixture; class DefaultRootTest {}\n");

        assertAll(
                () -> assertEquals(Set.of(customTest, customLayer, defaultTest),
                        Set.copyOf(testSources(root))),
                () -> assertEquals(List.of("@AtfComponentTest"), declaredLayers(
                        """
                        package fixture;
                        import fixture.CustomLayer;
                        @CustomLayer
                        class Example {}
                        """,
                        annotationSources(root))));
    }

    @Test
    void everyConcreteExecutableTestDeclaresExactlyOneLayer() throws Exception {
        Path projectRoot = locateProjectRoot();
        try (var context = sourceContext(projectRoot)) {
            var model = JavaLayerRules.from(context);
            for (Path file : testSources(projectRoot)) {
                String relative = projectRoot.relativize(file).toString().replace('\\', '/');
                if (isStandaloneReportingTest(file, projectRoot)) continue;
                if (!model.concreteExecutable(relative, EXECUTION)) continue;
                List<String> declared = model.declaredAnnotations(relative, LAYER_ANNOTATIONS);
                assertEquals(1, declared.size(), () -> "Executable test must declare exactly one layer: " + file);
                assertNoForbiddenImports(file, projectRoot, context.source(file).text(), declared.getFirst());
            }
            assertEquals(1, context.taskCount(), "Layer ownership must use one admitted syntax batch");
        }
    }

    @Test
    void supportDoesNotBecomeAHiddenExecutionLayer() throws Exception {
        Path projectRoot = locateProjectRoot();
        try (var context = sourceContext(projectRoot)) {
            var model = JavaLayerRules.from(context);
            for (Path file : testSources(projectRoot)) {
                String relative = projectRoot.relativize(file).toString().replace('\\', '/');
                if (!relative.contains("/support/") || !model.concreteExecutable(relative, EXECUTION)) continue;
                assertTrue(model.declaredAnnotations(relative, Set.of("@AtfE2eTest", "@AtfIntegrationTest")).isEmpty(),
                        () -> "Support must not own browser/module execution: " + file);
            }
        }
    }

    @Test
    void standaloneReportingUsesAFormalIndependentPolicy() throws Exception {
        Path projectRoot = locateProjectRoot();
        var surface = ReportingGovernanceSurface.read(projectRoot);
        String pom = surface.pom();
        List<Path> standaloneTests = testSources(projectRoot).stream()
                .filter(file -> isStandaloneReportingTest(file, projectRoot))
                .toList();

        assertAll(
                () -> assertFalse(pom.contains("<parent>"),
                        "standalone reporting must not inherit the whole reactor"),
                () -> assertFalse(pom.matches("(?s).*<artifactId>atf-(core|mock|execution|validation|console|ui|debug-ui|test-kit)</artifactId>.*"),
                        "standalone reporting must not depend on an ATF module"),
                () -> assertEquals(STANDALONE_REPORTING_TEST_NAMES,
                        surface.source() ? standaloneTests.stream().map(path -> path.getFileName().toString())
                                .collect(java.util.stream.Collectors.toSet()) : surface.nativeTestManifest(),
                        "standalone reporting tests must remain an explicit, finite exception"));

        if (!surface.source()) {
            surface.assertBinaryLayout();
            assertTrue(surface.forbiddenReferences(List.of("atf.core", "atf.validation", "atf.testkit", "org.junit")).isEmpty(),
                    "The loaded library must retain the standalone binary boundary");
        }
        for (Path file : standaloneTests) {
            String source = Files.readString(file);
            assertFalse(LAYER_ANNOTATIONS.stream().anyMatch(source::contains),
                    () -> "standalone reporting exception must not silently claim a reactor layer: " + file);
            assertTrue(source.contains("atf.reporting"),
                    () -> "standalone reporting test must stay within the reporting boundary: " + file);
            assertFalse(source.lines().anyMatch(line -> line.matches(
                            "\\s*import\\s+atf\\.api\\.(core|execution|validation|mock|console|ui|debugui|testkit)\\..*")),
                    () -> "Standalone reporting test imports another ATF module: " + file);
        }
    }

    @Test
    void moduleLayerMatrixIsDerivedFromDeclaredAnnotations() throws Exception {
        Path projectRoot = locateProjectRoot();
        Map<String, Set<String>> matrix = new TreeMap<>();
        try (var context = sourceContext(projectRoot)) {
            var model = JavaLayerRules.from(context);
            for (Path file : testSources(projectRoot)) {
                String relative = projectRoot.relativize(file).toString().replace('\\', '/');
                if (!model.concreteExecutable(relative, EXECUTION)) continue;
                String module = relative.substring(0, relative.indexOf('/'));
                List<String> declared = isStandaloneReportingTest(file, projectRoot)
                        ? List.of(STANDALONE_REPORTING_LAYER)
                        : model.declaredAnnotations(relative, LAYER_ANNOTATIONS);
                assertEquals(1, declared.size(),
                        () -> "Executable test must declare exactly one layer: " + file);
                String layer = declared.getFirst();
                matrix.computeIfAbsent(module, ignored -> new TreeSet<>()).add(layer);
            }

        }
        assertFalse(matrix.isEmpty(), "the live reactor must expose an executable test matrix");
        var reporting = ReportingGovernanceSurface.read(projectRoot);
        if (reporting.source()) assertEquals(Set.of(STANDALONE_REPORTING_LAYER), matrix.get("atf-reporting"),
                () -> "atf-reporting must be represented as an independent test surface: " + matrix);
        else {
            reporting.assertBinaryLayout();
            assertFalse(matrix.containsKey("atf-reporting"), "A binary dependency cannot masquerade as a local test source");
        }
        assertTrue(matrix.values().stream().allMatch(layers -> !layers.isEmpty()),
                () -> "matrix contains an empty module layer: " + matrix);

        var modules = MavenProject.read(projectRoot.resolve("pom.xml")).modules();
        var nonReactor = new TreeSet<>(matrix.keySet());
        nonReactor.removeAll(modules);
        if (reporting.source()) nonReactor.remove("atf-reporting");
        assertTrue(nonReactor.isEmpty(), () -> "Test matrix contains an unexpected owner: " + nonReactor);

        Map<String, Set<String>> reactor = new TreeMap<>();
        modules.forEach(module -> reactor.put(module, matrix.getOrDefault(module, Set.of())));
        assertEquals(reactor, documentedLevels(projectRoot.resolve("docs/testing/ATF_TestingStrategy.md")),
                "The testing strategy matrix must match the executable layers in the Maven reactor");
    }

    private static Map<String, Set<String>> documentedLevels(Path guide) throws Exception {
        var lines = MarkdownAnchorIndex.withoutFences(Files.readAllLines(guide));
        int anchor = lines.indexOf(MATRIX_ANCHOR);
        assertTrue(anchor >= 0 && anchor == lines.lastIndexOf(MATRIX_ANCHOR)
                        && anchor + 1 < lines.size() && lines.get(anchor + 1).startsWith("## "),
                "Declare the testing matrix anchor once, immediately before its section heading");

        var table = lines.stream().skip(anchor + 2L)
                .takeWhile(line -> !line.startsWith("## "))
                .dropWhile(line -> !line.startsWith("|"))
                .takeWhile(line -> line.startsWith("|")).toList();
        assertTrue(table.size() > 2, "The testing matrix section must contain module rows");

        Map<String, Set<String>> documented = new TreeMap<>();
        for (String row : table.subList(2, table.size())) {
            var cells = row.split("(?<!\\\\)\\|", -1);
            assertEquals(8, cells.length, "Document all four levels and the proof boundary: " + row);
            var module = MATRIX_MODULE.matcher(cells[1].strip());
            assertTrue(module.matches(), "Each module row must link its README: " + row);
            assertEquals(module.group(1), module.group(2), "The README must belong to the named module");
            assertFalse(cells[6].isBlank(), "Describe the observable verification boundary: " + row);
            Set<String> levels = new TreeSet<>();
            for (int column = 0; column < MATRIX_COLUMNS.size(); column++) {
                String marker = cells[column + 2].strip();
                assertTrue(Set.of("✅", "—").contains(marker), "Use explicit coverage markers: " + row);
                if (marker.equals("✅")) levels.add(MATRIX_COLUMNS.get(column));
            }
            assertFalse(documented.containsKey(module.group(1)), "Duplicate module row: " + module.group(1));
            documented.put(module.group(1), levels);
        }
        return documented;
    }

    public static boolean isConcreteExecutable(String source) {
        return JavaLayerRules.concreteExecutable(source, EXECUTION);
    }

    @Test
    void composedLayerPreservesTheCanonicalLayerAndRejectsAmbiguousDeclarations() {
        var annotations = Map.of("fixture.Component", "@AtfComponentTest\npublic @interface Component {}");
        assertAll(
                () -> assertEquals(List.of("@AtfComponentTest"), declaredLayers(
                        "import fixture.Component;\n@Component\nclass Example {}", annotations)),
                () -> assertEquals(List.of("@AtfUnitTest", "@AtfComponentTest"), declaredLayers(
                        "import fixture.Component;\n@AtfUnitTest\n@Component\nclass Example {}", annotations)),
                () -> assertTrue(declaredLayers("@Unknown\nclass Example {}", annotations).isEmpty()));
    }

    @Test
    void nestedAnnotationResolutionTerminatesCyclesWithoutInventingALayer() {
        var annotations = Map.of(
                "fixture.Outer", "import fixture.Inner;\n@Inner\npublic @interface Outer {}",
                "fixture.Inner", "@AtfComponentTest\npublic @interface Inner {}",
                "fixture.Loop", "import fixture.Loop;\n@Loop\npublic @interface Loop {}");
        assertAll(
                () -> assertEquals(List.of("@AtfComponentTest"), declaredLayers(
                        "import fixture.Outer;\n@Outer\nclass Example {}", annotations)),
                () -> assertTrue(declaredLayers(
                        "import fixture.Loop;\n@Loop\nclass Example {}", annotations).isEmpty()));
    }

    @Test
    void nestedFixtureAnnotationsDoNotChangeTheEnclosingExecutableLayer() {
        assertEquals(List.of("@AtfComponentTest"), declaredLayers("""
                @AtfComponentTest
                class Executable {
                    @AtfUnitTest
                    static class Fixture { }
                }
                """, Map.of()));
    }

    public static List<String> declaredLayers(String source, Map<String, String> annotations) {
        return declaredAnnotations(source, annotations, LAYER_ANNOTATIONS);
    }

    /** Shared annotation graph for layer, reporting-marker and suite governance. */
    public static List<String> declaredAnnotations(String source, Map<String, String> annotations, Set<String> terminals) {
        return JavaLayerRules.declaredAnnotations(source, annotations, terminals);
    }



    public static Map<String, String> annotationSources(Path root) throws Exception {
        try (var context = sourceContext(root)) { return JavaLayerRules.from(context).annotationSources(); }
    }

    private static void assertNoForbiddenImports(Path file, Path projectRoot,
                                                  String source, String layer) {
        if ("@AtfUnitTest".equals(layer)) {
            assertFalse(source.lines().anyMatch(line -> line.matches(
                            "\\s*import\\s+com\\.microsoft\\.playwright\\..*")),
                    () -> "Unit test imports Playwright: " + file);
        }
        if ("@AtfComponentTest".equals(layer)) {
            String relative = projectRoot.relativize(file).toString().replace('\\', '/');
            boolean browserOwner = relative.startsWith("atf-ui/")
                    || relative.startsWith("atf-test-practice-shop/")
                    || relative.contains("/atf/ui/tests/extent/");
            if (!browserOwner) {
                assertFalse(source.lines().anyMatch(line -> line.matches(
                                "\\s*import\\s+com\\.microsoft\\.playwright\\..*")),
                        () -> "Non-UI component test imports Playwright: " + file);
            }
        }
    }

    static List<Path> testSources(Path projectRoot) throws Exception {
        return AtfJavaSourceInventory.testSources(projectRoot);
    }

    private static boolean isStandaloneReportingTest(Path file, Path projectRoot) {
        String relative = projectRoot.relativize(file).toString().replace('\\', '/');
        return relative.startsWith("atf-reporting/src/test/java/atf/reporting/standalone/");
    }

    private static JavaSourceContext sourceContext(Path root) throws Exception {
        return JavaSourceContext.analyze(root, AtfJavaSourceInventory.requireAllSources(root));
    }

    private static Path locateProjectRoot() {
        return AtfGovernanceTestSupport.locateProjectRoot();
    }
}
