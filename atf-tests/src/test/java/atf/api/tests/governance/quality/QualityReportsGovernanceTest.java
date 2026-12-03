package atf.api.tests.governance.quality;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Element;
import atf.governance.xml.XmlDocuments;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.List;
import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Native analyzer completeness and compiled ownership are independent from warning triage. */
@AtfComponentTest
public class QualityReportsGovernanceTest {
    @Test
    void maintainedProfileRetainsPinnedEnginesAndBothSourceSets() throws Exception {
        String pom = Files.readString(locateProjectRoot().resolve("pom.xml"));
        var problems = profileProblems(pom);
        assertTrue(problems.isEmpty(), problems.toString());
        String mutant = pom.replace("<includeTests>true</includeTests>", "<includeTests>false</includeTests>");
        assertTrue(profileProblems(mutant).contains("both source sets"));
        assertTrue(profileProblems(pom.replace("<id>quality-verify</id>", "<id>omitted</id>")).contains("completion"));
        assertTrue(profileProblems(pom.replace("<argument>--class-path</argument>", "")).contains("shared parser classpath"));
        assertTrue(profileProblems(pom).isEmpty());
    }

    @Test
    void nativeReportsRejectMissingStaleMalformedAndForeignSchemas(@TempDir Path temp) throws Exception {
        Path report = temp.resolve("native.xml");
        long start = System.currentTimeMillis();
        assertThrows(IOException.class, () -> QualityReports.report(report, "pmd", start));
        Files.writeString(report, "<pmd/>");
        Files.setLastModifiedTime(report, FileTime.fromMillis(start - 1000));
        assertThrows(IOException.class, () -> QualityReports.report(report, "pmd", start));
        Files.writeString(report, "<pmd");
        assertThrows(Exception.class, () -> QualityReports.report(report, "pmd", 0));
        Files.writeString(report, "<BugCollection/>");
        assertThrows(IOException.class, () -> QualityReports.report(report, "pmd", 0));
        Files.writeString(report, "<!DOCTYPE pmd [<!ENTITY probe SYSTEM 'file:///unreadable'>]><pmd>&probe;</pmd>");
        assertThrows(IOException.class, () -> QualityReports.report(report, "pmd", 0));
        Files.writeString(report, "<pmd/>");
        assertEquals("pmd", QualityReports.report(report, "pmd", 0).getTagName());
    }

    @Test
    void realCompiledBoundaryRejectsConsumerDependencyAndAcceptsRepair(@TempDir Path temp) throws Exception {
        Path dependency = Files.createDirectories(temp.resolve("dependency"));
        Path other = source(temp, "other/atf/shop/Fixture.java", "package atf.shop; public final class Fixture {} ");
        compile(dependency, "", other);
        var input = new QualityReports.Input("atf-ui", temp, temp.resolve("main"), temp.resolve("test"),
                temp.resolve("classes"), temp.resolve("test-classes"), temp.resolve("target"));
        Path main = source(temp, "main/atf/ui/Fixture.java",
                "package atf.ui; public final class Fixture { public atf.shop.Fixture value() { return new atf.shop.Fixture(); } }");
        Path test = source(temp, "test/atf/ui/Probe.java", "package atf.ui; public final class Probe {} ");
        compile(input.mainClasses(), dependency.toString(), main);
        compile(input.testClasses(), "", test);
        QualityReports.start(input);
        fixtureReports(input, dependency);
        String rejection = assertThrows(IOException.class, () -> QualityReports.verify(input)).getMessage();
        assertTrue(rejection.contains("QUALITY-BOUNDARY"), rejection);
        Files.writeString(main, "package atf.ui; public final class Fixture { public Object value() { return new Object(); } }");
        compile(input.mainClasses(), "", main);
        QualityReports.start(input);
        fixtureReports(input, dependency);
        QualityReports.verify(input);
        assertTrue(Files.readString(input.target().resolve("quality-complete.properties")).contains("status=COMPLETE"));
        assertStandaloneParserBinding(input);
        assertNativeAnalyzerProfiles(input, dependency);
        Files.writeString(main, Files.readString(main) + "\n// Changed after admission\n");
        assertTrue(assertThrows(IOException.class, () -> QualityReports.verify(input)).getMessage().contains("QUALITY-DRIFT"));
    }

    private static void assertNativeAnalyzerProfiles(QualityReports.Input input, Path dependency) throws Exception {
        for (String replacement : List.of("", "<ClassStats class=\"atf.ui.Fixture\"/>", "<ClassStats class=\"foreign.Unselected\"/>")) {
            QualityReports.start(input);
            fixtureReports(input, dependency);
            Path report = input.target().resolve("spotbugsXml.xml");
            Files.writeString(report, Files.readString(report).replace("<ClassStats class=\"atf.ui.Probe\"/>", replacement));
            String missing = assertThrows(IOException.class, () -> QualityReports.verify(input)).getMessage();
            assertTrue(missing.contains("QUALITY-SCOPE"), "Omission, duplicate or foreign class cannot replace the selected class: " + missing);
        }
        QualityReports.start(input);
        fixtureReports(input, dependency);
        Path processing = input.target().resolve("spotbugsXml.xml");
        Files.writeString(processing, Files.readString(processing).replace("missingClasses=\"0\"", "missingClasses=\"1\""));
        assertTrue(assertThrows(IOException.class, () -> QualityReports.verify(input)).getMessage().contains("QUALITY-PROCESSING"));
        QualityReports.start(input);
        fixtureReports(input, dependency);
        Path orphan = input.target().resolve("pmd.xml");
        Files.writeString(orphan, Files.readString(orphan).replace("/>", "><wrapper><violation rule=\"Unassigned\" beginline=\"1\">Finding without its source context</violation></wrapper></pmd>"));
        assertTrue(assertThrows(IOException.class, () -> QualityReports.verify(input)).getMessage().contains("QUALITY-REPORT"), "An unassigned finding cannot disappear from the accepted totals");
        for (var entry : java.util.Map.of("pmd.xml", "pmd", "cpd.xml", "pmd-cpd", "spotbugsXml.xml", "BugCollection").entrySet()) {
            QualityReports.start(input);
            fixtureReports(input, dependency);
            Path file = input.target().resolve(entry.getKey());
            String namespace = entry.getValue().equals("pmd") ? "http://pmd.sourceforge.net/report/2.0.0"
                    : entry.getValue().equals("pmd-cpd") ? "https://pmd-code.org/schema/cpd-report" : "urn:foreign";
            String prefixed = Files.readString(file).replace("<" + entry.getValue(), "<x:" + entry.getValue() + " xmlns:x=\"" + namespace + "\"")
                    .replace("</" + entry.getValue() + ">", "</x:" + entry.getValue() + ">");
            Files.writeString(file, prefixed);
            assertTrue(assertThrows(IOException.class, () -> QualityReports.verify(input)).getMessage().contains("QUALITY-REPORT"), "Native local names cannot replace the original root QName");
        }
        QualityReports.start(input);
        fixtureReports(input, dependency);
        QualityReports.verify(input);
    }

    @Test
    void emptySourceSetsCannotProduceACompleteReview(@TempDir Path temp) throws Exception {
        var empty = new QualityReports.Input("atf-ui", temp, temp.resolve("main"), temp.resolve("test"),
                temp.resolve("classes"), temp.resolve("test-classes"), temp.resolve("target"));
        Files.createDirectories(empty.target());
        Path stale = empty.target().resolve("quality-complete.properties");
        Files.writeString(stale, "status=COMPLETE\n");
        assertTrue(assertThrows(IOException.class, () -> QualityReports.start(empty)).getMessage().contains("QUALITY-INPUT"));
        assertFalse(Files.exists(stale), "An invalid new scope must invalidate the previous completion");
    }

    private static List<String> profileProblems(String pom) throws Exception {
        var issues = new java.util.ArrayList<String>();
        var document = XmlDocuments.parse(pom, XmlDocuments.DtdPolicy.REJECT);
        var profiles = document.getElementsByTagName("profile");
        Element profile = null;
        for (int i = 0; i < profiles.getLength(); i++) {
            var candidate = (Element) profiles.item(i);
            if (value(candidate, "id").equals("quality-review")) profile = candidate;
        }
        if (profile == null) return List.of("profile");
        var pins = java.util.Map.of("spotbugs-maven-plugin", "4.10.5.0", "maven-pmd-plugin", "3.28.0");
        var found = new java.util.HashSet<String>();
        var executions = new java.util.HashSet<String>();
        var plugins = profile.getElementsByTagName("plugin");
        for (int i = 0; i < plugins.getLength(); i++) {
            var plugin = (Element) plugins.item(i);
            String artifact = value(plugin, "artifactId");
            if (pins.containsKey(artifact)) {
                found.add(artifact);
                if (!pins.get(artifact).equals(value(plugin, "version"))) issues.add("pinned engines");
                if (!value(plugin, "includeTests").equals("true")) issues.add("both source sets");
            }
            var selected = plugin.getElementsByTagName("execution");
            for (int j = 0; j < selected.getLength(); j++) {
                Element execution = (Element) selected.item(j);
                String id = value(execution, "id");
                executions.add(id);
                if (List.of("quality-start", "quality-verify").contains(id)) {
                    var arguments = execution.getElementsByTagName("argument");
                    String expected = "${maven.multiModuleProjectDirectory}/lib/atf-governance-kit-${atf.governancekit.version}.jar"
                            + "${path.separator}${maven.multiModuleProjectDirectory}/lib/atf-core-${atf.core.version}.jar";
                    if (arguments.getLength() < 3 || !"--class-path".equals(arguments.item(0).getTextContent())
                            || !expected.equals(arguments.item(1).getTextContent())) issues.add("shared parser classpath");
                }
            }
        }
        if (!found.equals(pins.keySet())) issues.add("pinned engines");
        if (!executions.containsAll(List.of("quality-start", "quality-verify", "quality-classpath"))) issues.add("completion");
        return List.copyOf(issues);
    }

    private static String value(Element owner, String name) {
        var nodes = owner.getElementsByTagName(name);
        return nodes.getLength() == 0 ? "" : nodes.item(0).getTextContent().strip();
    }

    private static void assertStandaloneParserBinding(QualityReports.Input input) throws Exception {
        Path root = locateProjectRoot();
        var properties = atf.governance.maven.MavenProject.read(root.resolve("pom.xml")).properties();
        Path governance = root.resolve("lib/atf-governance-kit-" + properties.get("atf.governancekit.version") + ".jar");
        Path core = root.resolve("lib/atf-core-" + properties.get("atf.core.version") + ".jar");
        Path source = root.resolve("atf-tests/src/test/java/atf/api/tests/governance/quality/QualityReports.java");
        Path complete = input.target().resolve("quality-complete.properties");
        Files.delete(complete);
        String pinned = governance + java.io.File.pathSeparator + core;
        assertEquals(0, standalone(input, source, pinned), "The actual source-file launcher loads the pinned shared mechanisms");
        assertTrue(Files.readString(complete).contains("status=COMPLETE"));
        Files.delete(complete);
        assertTrue(standalone(input, source, core.toString()) != 0, "A missing Governance Kit cannot compile or admit native evidence");
        assertFalse(Files.exists(complete), "Failed class loading cannot publish completeness");
        assertEquals(0, standalone(input, source, pinned), "Repair restores the same standalone admission");
    }

    private static int standalone(QualityReports.Input input, Path source, String classpath) throws Exception {
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        Path log = input.target().resolve("quality-standalone.log");
        var command = List.of(Path.of(System.getProperty("java.home"), "bin", executable).toString(),
                "-Djava.io.tmpdir=" + System.getProperty("java.io.tmpdir"), "--class-path", classpath,
                source.toString(), "verify", input.module(), "jar", input.directory().toString(),
                input.mainSource().toString(), input.testSource().toString(), input.mainClasses().toString(),
                input.testClasses().toString(), input.target().toString());
        Process child = new ProcessBuilder(command).directory(input.directory().toFile()).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        try {
            assertTrue(child.waitFor(120, java.util.concurrent.TimeUnit.SECONDS), "Standalone native admission must finish within its original jdeps budget");
            return child.exitValue();
        } finally { if (child.isAlive()) child.destroyForcibly().waitFor(10, java.util.concurrent.TimeUnit.SECONDS); }
    }

    /** Schema fixtures isolate the admission contract; the optional profile runs the actual analyzers. */
    private static void fixtureReports(QualityReports.Input input, Path dependency) throws Exception {
        Files.writeString(input.target().resolve("quality-classpath.txt"), dependency.toString());
        Files.writeString(input.target().resolve("spotbugsXml.xml"), """
                <BugCollection version="4.10.5"><Project>
                <Jar>%s</Jar><Jar>%s</Jar></Project><Errors errors="0" missingClasses="0"/>
                <FindBugsSummary total_bugs="0">
                <ClassStats class="atf.ui.Fixture"/><ClassStats class="atf.ui.Probe"/>
                </FindBugsSummary></BugCollection>
                """.formatted(xmlPath(input.mainClasses()), xmlPath(input.testClasses())));
        Files.writeString(input.target().resolve("pmd.xml"), "<pmd xmlns=\"http://pmd.sourceforge.net/report/2.0.0\" version=\"7.17.0\" timestamp=\"2026-12-03T00:00:00Z\"/>");
        Files.writeString(input.target().resolve("cpd.xml"), "<pmd-cpd xmlns=\"https://pmd-code.org/schema/cpd-report\" pmdVersion=\"7.17.0\"><file path=\""
                + xmlPath(input.mainSource().resolve("atf/ui/Fixture.java")) + "\"/><file path=\""
                + xmlPath(input.testSource().resolve("atf/ui/Probe.java")) + "\"/></pmd-cpd>");
    }

    private static String xmlPath(Path path) {
        return path.toString().replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;");
    }

    private static Path source(Path root, String relative, String text) throws Exception {
        Path file = root.resolve(relative); Files.createDirectories(file.getParent()); Files.writeString(file, text); return file;
    }

    private static void compile(Path output, String classpath, Path source) throws Exception {
        Files.createDirectories(output);
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null,
                "-proc:none", "-classpath", classpath, "-d", output.toString(), source.toString()));
    }
}
