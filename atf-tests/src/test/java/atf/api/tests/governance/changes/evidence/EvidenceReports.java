package atf.api.tests.governance.changes.evidence;

import org.w3c.dom.Document;
import atf.governance.reports.NativeTestDocument;
import atf.governance.reports.NativeXmlReports;
import atf.governance.xml.XmlDocuments;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Reads native JUnit counts and identities without trusting the declared totals alone. */
public final class EvidenceReports {
    private EvidenceReports() { }

    public record Report(String suite, int tests, int failures, int errors, int skipped,
                         Set<String> cases, Map<String, String> properties) { }

    public static Document xml(Path file) throws Exception {
        return xml(bytes(file));
    }

    public static byte[] bytes(Path file) throws IOException {
        if (!Files.isRegularFile(file) || Files.size(file) == 0 || Files.size(file) > 16L * 1024 * 1024)
            throw new IOException("TEST-PROOF-XML: require an existing native XML of at most 16 MiB: " + file);
        byte[] bytes = Files.readAllBytes(file);
        if (bytes.length == 0 || bytes.length > 16 * 1024 * 1024) throw new IOException("TEST-PROOF-XML: native bytes exceed the bound");
        return bytes;
    }

    public static Document xml(byte[] bytes) throws Exception {
        return XmlDocuments.parse(bytes, XmlDocuments.DtdPolicy.REJECT);
    }

    public static Report read(Path file, EvidenceSnapshot scope) throws Exception {
        return read(bytes(file), scope);
    }

    public static Report read(byte[] bytes, EvidenceSnapshot scope) throws Exception {
        NativeTestDocument report;
        try { report = NativeTestDocument.read(bytes); }
        catch (NativeXmlReports.InvalidReport invalid) {
            String message = switch (invalid.code()) {
                case "REPORT-NATIVE-CASE" -> "TEST-PROOF-CASE: missing, duplicate or conflicting native test identity";
                case "REPORT-NATIVE-COUNTS" -> "TEST-PROOF-COUNTS: native declarations do not match test outcomes";
                default -> "TEST-PROOF-XML: expected complete native testsuite";
            };
            throw new IOException(message, invalid);
        }
        if (!report.rootQualifiedName().equals("testsuite")) throw new IOException("TEST-PROOF-XML: expected native testsuite");
        var properties = new HashMap<String, String>();
        for (var value : report.allProperties()) {
            if (properties.put(value.name(), value.value()) != null)
                throw new IOException("TEST-PROOF-STAMP: duplicate native property");
        }
        for (var expected : Map.of("head", scope.head(), "runId", scope.runId(), "tree", scope.tree(), "diff", scope.diffSha256()).entrySet()) {
            if (!expected.getValue().equals(properties.get("atf.governance.evidence." + expected.getKey())))
                throw new IOException("TEST-PROOF-STAMP: foreign or missing " + expected.getKey());
        }
        if (report.suite().isBlank()) throw new IOException("TEST-PROOF-SUITE: missing native suite identity");
        return new Report(report.suite(), report.tests(), report.failures(), report.errors(), report.skipped(),
                report.identities(), Map.copyOf(properties));
    }
}
