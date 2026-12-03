package atf.api.tests.governance.quality;

import org.w3c.dom.Element;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.reports.NativeAnalyzerDocument;
import atf.governance.reports.NativeXmlReports;
import atf.governance.xml.XmlDocuments;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/** Local completeness and boundary policy using the pinned shared XML and file-identity mechanisms. */
public final class QualityReports {
    private QualityReports() { }

    public record Input(String module, Path directory, Path mainSource, Path testSource,
                        Path mainClasses, Path testClasses, Path target) { }

    public static void start(Input input) throws Exception {
        Files.deleteIfExists(input.target().resolve("quality-complete.properties"));
        int main = files(input.mainSource(), ".java").size(), tests = files(input.testSource(), ".java").size();
        if ((!input.module().equals("atf-tests") && main == 0) || tests == 0)
            throw new IOException("QUALITY-INPUT: required authored source set is empty: " + input.module());
        if ((main > 0 && files(input.mainClasses(), ".class").isEmpty()) || files(input.testClasses(), ".class").isEmpty())
            throw new IOException("QUALITY-INPUT: required compiled source set is empty: " + input.module());
        var scope = new Properties();
        scope.setProperty("runId", UUID.randomUUID().toString());
        scope.setProperty("started", Long.toString(System.currentTimeMillis()));
        scope.setProperty("sourceSha256", digest(input.mainSource(), ".java") + ":" + digest(input.testSource(), ".java"));
        scope.setProperty("bytecodeSha256", digest(input.mainClasses(), ".class") + ":" + digest(input.testClasses(), ".class"));
        scope.setProperty("mainSources", Integer.toString(main)); scope.setProperty("testSources", Integer.toString(tests));
        Files.createDirectories(input.target());
        try (var output = Files.newOutputStream(input.target().resolve("quality-input.properties"))) { scope.store(output, "Compiled analysis input"); }
    }

    public static void verify(Input input) throws Exception {
        var scope = new Properties();
        try (var stream = Files.newInputStream(input.target().resolve("quality-input.properties"))) { scope.load(stream); }
        if (!scope.getProperty("sourceSha256").equals(digest(input.mainSource(), ".java") + ":" + digest(input.testSource(), ".java"))
                || !scope.getProperty("bytecodeSha256").equals(digest(input.mainClasses(), ".class") + ":" + digest(input.testClasses(), ".class")))
            throw new IOException("QUALITY-DRIFT: inputs changed during native analysis");
        long started = Long.parseLong(scope.getProperty("started"));
        var bugs = analyzer(input.target().resolve("spotbugsXml.xml"), "spotbugs", started);
        var pmd = analyzer(input.target().resolve("pmd.xml"), "pmd", started);
        var cpd = analyzer(input.target().resolve("cpd.xml"), "cpd", started);
        var expected = new TreeSet<String>();
        expected.addAll(classes(input.mainClasses())); expected.addAll(classes(input.testClasses()));
        var observed = new TreeSet<>(bugs.analyzedClasses());
        if (!observed.containsAll(expected)) {
            expected.removeAll(observed); throw new IOException("QUALITY-SCOPE: compiled classes omitted by the analyzer: " + expected);
        }
        String classpath = Files.readString(input.target().resolve("quality-classpath.txt")).strip();
        int edges = dependencies(input, input.mainClasses(), "main", classpath)
                + dependencies(input, input.testClasses(), "test", classpath);
        scope.setProperty("compiledEdges", Integer.toString(edges));
        scope.setProperty("spotbugsVersion", bugs.engineVersion()); scope.setProperty("pmdVersion", pmd.engineVersion());
        scope.setProperty("bugs", Integer.toString(bugs.observations().size()));
        scope.setProperty("pmdCandidates", Integer.toString(pmd.observations().size()));
        scope.setProperty("duplicationGroups", Integer.toString(cpd.duplications().size()));
        for (String file : List.of("spotbugsXml.xml", "pmd.xml", "cpd.xml"))
            scope.setProperty(file + ".sha256", CanonicalFiles.digest(input.target().resolve(file)));
        scope.setProperty("status", "COMPLETE");
        try (var output = Files.newOutputStream(input.target().resolve("quality-complete.properties"))) { scope.store(output, "Complete analysis; findings require source review"); }
    }

    static Element report(Path file, String name, long started) throws Exception {
        freshReport(file, started);
        Element root = XmlDocuments.parse(file, XmlDocuments.DtdPolicy.REJECT).getDocumentElement();
        if (!root.getTagName().equals(name)) throw new IOException("QUALITY-REPORT: wrong native schema " + file);
        return root;
    }

    private static void freshReport(Path file, long started) throws IOException {
        if (!Files.isRegularFile(file) || Files.size(file) == 0 || Files.getLastModifiedTime(file).toMillis() < started)
            throw new IOException("QUALITY-REPORT: missing, empty or stale " + file);
        if (Files.size(file) > 64L * 1024 * 1024) throw new IOException("QUALITY-REPORT: report exceeds 64 MiB: " + file);
    }

    private static NativeAnalyzerDocument analyzer(Path file, String tool, long started) throws IOException {
        freshReport(file, started);
        try {
            var report = NativeAnalyzerDocument.read(tool, file);
            String expected = switch (tool) {
                case "spotbugs" -> "BugCollection";
                case "pmd" -> "pmd";
                case "cpd" -> "pmd-cpd";
                default -> throw new IllegalArgumentException("Unknown native analyzer: " + tool);
            };
            if (!report.rootQualifiedName().equals(expected)) throw new IOException("QUALITY-REPORT: wrong native schema " + file);
            return report;
        }
        catch (NativeXmlReports.InvalidReport invalid) {
            if (invalid.code().equals("REPORT-PROCESSING"))
                throw new IOException("QUALITY-PROCESSING: native analysis is incomplete; retain original diagnostics", invalid);
            throw new IOException("QUALITY-REPORT: invalid native " + tool + " evidence: " + file, invalid);
        }
    }

    public static List<String> boundaryViolations(String module, String kind, List<String> nativeLines) {
        var violations = new ArrayList<String>();
        var edge = Pattern.compile("^\\s+(\\S+)\\s+->\\s+(\\S+)\\s+(.+)$");
        for (String line : nativeLines) {
            var match = edge.matcher(line); if (!match.matches()) continue;
            String target = match.group(2);
            boolean consumer = target.startsWith("atf.shop.") || target.startsWith("atf.autoex.");
            boolean governance = target.startsWith("atf.api.tests.") || target.startsWith("atf.libraries.");
            boolean forbidden = kind.equals("main") && (target.startsWith("org.junit.") || target.startsWith("org.testng.") || governance);
            forbidden |= Set.of("atf-ui", "atf-validation").contains(module) && (consumer || governance);
            forbidden |= module.equals("atf-validation") && target.startsWith("atf.ui.");
            forbidden |= module.equals("atf-test-practice-shop") && target.startsWith("atf.autoex.");
            forbidden |= module.equals("atf-test-auto-ex") && target.startsWith("atf.shop.");
            if (forbidden) violations.add(match.group(1) + " -> " + target);
        }
        return List.copyOf(violations);
    }

    private static int dependencies(Input input, Path classes, String kind, String classpath) throws Exception {
        if (files(classes, ".class").isEmpty()) return 0;
        Path arguments = input.target().resolve("quality-jdeps-" + kind + ".args");
        String full = input.mainClasses() + java.io.File.pathSeparator + input.testClasses() + java.io.File.pathSeparator + classpath;
        Files.writeString(arguments, "-m\njdk.jdeps/com.sun.tools.jdeps.Main\n--multi-release\n21\n-verbose:class\n-filter:none\n--class-path\n" + quote(full) + "\n" + quote(classes.toString()) + "\n");
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        Path output = input.target().resolve("quality-jdeps-" + kind + ".txt");
        Process child = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", executable).toString(),
                "-Djava.io.tmpdir=" + System.getProperty("java.io.tmpdir"), "@" + arguments)
                .directory(input.directory().toFile()).redirectErrorStream(true).redirectOutput(output.toFile()).start();
        try {
            if (!child.waitFor(120, TimeUnit.SECONDS)) throw new IOException("QUALITY-JDEPS: exceeded 120 s");
            List<String> lines = Files.readAllLines(output);
            if (child.exitValue() != 0 || lines.stream().anyMatch(line -> line.contains("not found")))
                throw new IOException("QUALITY-JDEPS: unresolved compiled inputs; inspect " + output);
            var violations = boundaryViolations(input.module(), kind, lines);
            if (!violations.isEmpty()) throw new IOException("QUALITY-BOUNDARY: " + violations);
            int edges = (int) lines.stream().filter(line -> line.matches("^\\s+\\S+\\s+->.*")).count();
            if (edges == 0) throw new IOException("QUALITY-JDEPS: empty compiled graph");
            return edges;
        } finally { if (child.isAlive()) child.destroyForcibly().waitFor(10, TimeUnit.SECONDS); }
    }

    private static Set<String> classes(Path root) throws Exception {
        var result = new TreeSet<String>();
        for (Path file : files(root, ".class")) {
            String name = root.relativize(file).toString().replace('\\', '/').replace('/', '.').replaceFirst("\\.class$", "");
            if (!name.endsWith("module-info") && !name.endsWith("package-info")) result.add(name);
        }
        return result;
    }

    private static List<Path> files(Path root, String suffix) throws IOException {
        if (!Files.isDirectory(root)) return List.of();
        try (var paths = Files.walk(root)) { return paths.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(suffix)).sorted().toList(); }
    }

    private static String digest(Path root, String suffix) throws Exception {
        var digest = MessageDigest.getInstance("SHA-256");
        for (Path file : files(root, suffix)) {
            if (!file.toRealPath().startsWith(root.toRealPath())) throw new IOException("QUALITY-INPUT: escaped file " + file);
            digest.update(root.relativize(file).toString().replace('\\', '/').getBytes(StandardCharsets.UTF_8));
            digest.update((byte) 0); digest.update(Files.readAllBytes(file)); digest.update((byte) 0);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private static String quote(String value) { return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""; }

    public static void main(String[] args) throws Exception {
        if (args.length != 9) throw new IllegalArgumentException("Use <start|verify> <module> <packaging> <module directory> <main sources> <test sources> <main classes> <test classes> <target>");
        if (args[2].equals("pom")) return;
        Input input = new Input(args[1], Path.of(args[3]), Path.of(args[4]), Path.of(args[5]), Path.of(args[6]), Path.of(args[7]), Path.of(args[8]));
        if (args[0].equals("start")) start(input);
        else if (args[0].equals("verify")) verify(input);
        else throw new IllegalArgumentException("Unknown quality operation: " + args[0]);
    }
}
