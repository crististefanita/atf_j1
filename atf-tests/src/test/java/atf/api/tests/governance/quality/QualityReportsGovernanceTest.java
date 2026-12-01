package atf.api.tests.governance.quality;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Element;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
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
        Files.writeString(main, Files.readString(main) + "\n// Changed after admission\n");
        assertTrue(assertThrows(IOException.class, () -> QualityReports.verify(input)).getMessage().contains("QUALITY-DRIFT"));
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
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        var document = factory.newDocumentBuilder().parse(new ByteArrayInputStream(pom.getBytes(StandardCharsets.UTF_8)));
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
            for (int j = 0; j < selected.getLength(); j++) executions.add(value((Element) selected.item(j), "id"));
        }
        if (!found.equals(pins.keySet())) issues.add("pinned engines");
        if (!executions.containsAll(List.of("quality-start", "quality-verify", "quality-classpath"))) issues.add("completion");
        return List.copyOf(issues);
    }

    private static String value(Element owner, String name) {
        var nodes = owner.getElementsByTagName(name);
        return nodes.getLength() == 0 ? "" : nodes.item(0).getTextContent().strip();
    }

    /** Schema fixtures isolate the admission contract; the optional profile runs the actual analyzers. */
    private static void fixtureReports(QualityReports.Input input, Path dependency) throws Exception {
        Files.writeString(input.target().resolve("quality-classpath.txt"), dependency.toString());
        Files.writeString(input.target().resolve("spotbugsXml.xml"), """
                <BugCollection version="fixture"><FindBugsSummary>
                <ClassStats class="atf.ui.Fixture"/><ClassStats class="atf.ui.Probe"/>
                </FindBugsSummary></BugCollection>
                """);
        Files.writeString(input.target().resolve("pmd.xml"), "<pmd version=\"fixture\"/>");
        Files.writeString(input.target().resolve("cpd.xml"), "<pmd-cpd/>");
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
