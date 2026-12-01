package atf.api.tests.governance.changes.evidence;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Properties;
import java.util.Set;

/** Content-addressed native proof; source authorization remains a separate policy. */
public final class TestChangeEvidence {
    private TestChangeEvidence() { }

    public static String record(Path executedScope, Path positives, Path negatives, Path archive) throws Exception {
        Properties bindings = EvidenceSnapshot.load(executedScope);
        EvidenceSnapshot scope = EvidenceSnapshot.read(bindings);
        String selection = bindings.getProperty("selection", "");
        if (selection.isBlank() || bindings.stringPropertyNames().stream().noneMatch(key -> key.startsWith("control.")))
            throw new IOException("TEST-PROOF-SCOPE: missing native selection or control bindings");
        Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element root = document.createElement("evidence"); document.appendChild(root);
        root.setAttribute("schema", "1");
        for (String key : scope.properties().stringPropertyNames()) root.setAttribute(key, scope.properties().getProperty(key));
        root.setAttribute("selection", selection);
        for (String key : bindings.stringPropertyNames().stream().filter(key -> key.startsWith("control.")).sorted().toList()) {
            Element control = document.createElement("control"); root.appendChild(control);
            control.setAttribute("id", key.substring("control.".length()));
            control.setAttribute("fingerprint", bindings.getProperty(key));
            control.setAttribute("selection", bindings.getProperty("selection." + key.substring("control.".length()), ""));
            control.setAttribute("required", bindings.getProperty("required." + key.substring("control.".length()), ""));
        }
        Path base = archive.toAbsolutePath().normalize(); Files.createDirectories(base);
        Path pending = Files.createTempDirectory(base, "pending-");
        addReports(document, root, scope, positives, pending, "positive");
        addReports(document, root, scope, negatives, pending, "negative");
        byte[] receipt = bytes(document);
        String digest = EvidenceSnapshot.sha256(receipt);
        Files.write(pending.resolve("receipt.xml"), receipt);
        verifyArchive(pending, digest, scope, null, null, null);
        Path destination = base.resolve(digest).normalize();
        if (!destination.getParent().equals(base)) throw new IOException("TEST-PROOF-PATH: unsafe archive destination");
        Files.move(pending, destination);
        var result = new Properties(); result.setProperty("evidenceSha256", digest);
        EvidenceSnapshot.store(base.resolve("recorded-proof.properties"), result);
        return digest;
    }

    public static void verify(Path archiveRoot, String digest, EvidenceSnapshot current,
                              String control, String fingerprint) throws Exception {
        verify(archiveRoot, digest, current, control, fingerprint, null);
    }

    public static void verify(Path archiveRoot, String digest, EvidenceSnapshot current,
                              String control, String fingerprint, Set<String> required) throws Exception {
        if (digest == null || !digest.matches("[a-f0-9]{64}")) throw new IOException("TEST-PROOF-REQUIRED: missing evidence SHA-256");
        if (archiveRoot == null) throw new IOException("TEST-PROOF-REQUIRED: supply atf.governance.testChanges.evidenceDirectory");
        Path root = archiveRoot.toAbsolutePath().normalize(), archive = root.resolve(digest).normalize();
        if (!archive.getParent().equals(root)) throw new IOException("TEST-PROOF-PATH: unsafe archive identity");
        verifyArchive(archive, digest, current, control, fingerprint, required);
    }

    private static void verifyArchive(Path archive, String digest, EvidenceSnapshot current,
                                      String controlId, String fingerprint, Set<String> required) throws Exception {
        Element root = receipt(archive, digest);
        Properties source = new Properties();
        for (String key : current.properties().stringPropertyNames()) source.setProperty(key, root.getAttribute(key));
        EvidenceSnapshot recorded = EvidenceSnapshot.read(source);
        if (!current.sameSources(recorded)) throw new IOException("TEST-PROOF-SOURCE: foreign base, proposed tree, diff or repository");
        validateControls(root, controlId, fingerprint, required);
        NativeInventory inventory = inspectReports(archive, root, recorded);
        var controls = root.getElementsByTagName("control");
        for (int i = 0; i < controls.getLength(); i++) {
            String selectedScope = ((Element) controls.item(i)).getAttribute("selection");
            if (selectedScope.isBlank() || !inventory.suites().containsKey(selectedScope))
                throw new IOException("TEST-PROOF-SELECTION: the required native invocation is missing");
            for (String selected : ((Element) controls.item(i)).getAttribute("required").split(",")) {
                if (selected.isBlank() || !inventory.suites().get(selectedScope).contains(selected))
                    throw new IOException("TEST-PROOF-SELECTION: omitted " + selected);
            }
        }
        if (inventory.positive() == 0 || inventory.negative() == 0 || !inventory.invocation())
            throw new IOException("TEST-PROOF-EMPTY: require stamped execution, positive and native rejection cases");
    }

    private static Element receipt(Path archive, String digest) throws Exception {
        Path receipt = archive.resolve("receipt.xml");
        if (!Files.isRegularFile(receipt) || !receipt.toRealPath().startsWith(archive.toRealPath()))
            throw new IOException("TEST-PROOF-RECEIPT: missing or escaped receipt");
        byte[] receiptBytes = EvidenceReports.bytes(receipt);
        if (!digest.equals(EvidenceSnapshot.sha256(receiptBytes)))
            throw new IOException("TEST-PROOF-RECEIPT: missing or changed receipt");
        Element root = EvidenceReports.xml(receiptBytes).getDocumentElement();
        if (!root.getTagName().equals("evidence") || !root.getAttribute("schema").equals("1"))
            throw new IOException("TEST-PROOF-SCHEMA: unsupported receipt");
        return root;
    }

    private static void validateControls(Element root, String controlId, String fingerprint, Set<String> required) throws Exception {
        var ids = new HashSet<String>(); boolean controlled = controlId == null;
        var controls = root.getElementsByTagName("control");
        for (int i = 0; i < controls.getLength(); i++) {
            Element row = (Element) controls.item(i);
            String id = row.getAttribute("id"), bound = row.getAttribute("fingerprint");
            if (!ids.add(id) || !id.matches("[A-Z][A-Z0-9-]{3,79}") || !bound.matches("[a-f0-9]{64}"))
                throw new IOException("TEST-PROOF-CONTROL: invalid or duplicate control binding");
            if (id.equals(controlId) && bound.equals(fingerprint)) {
                if (required != null && !Set.copyOf(List.of(row.getAttribute("required").split(","))).equals(required))
                    throw new IOException("TEST-PROOF-CONTROL: changed source-derived suite membership");
                controlled = true;
            }
        }
        if (ids.isEmpty() || !controlled) throw new IOException("TEST-PROOF-CONTROL: missing or changed authorization identity");
    }

    private record NativeInventory(int positive, int negative, boolean invocation, Map<String, Set<String>> suites) { }

    private static NativeInventory inspectReports(Path archive, Element root, EvidenceSnapshot recorded) throws Exception {
        int positive = 0, negative = 0; boolean invocation = false;
        Set<String> paths = new HashSet<>();
        Map<String, Set<String>> suites = new HashMap<>();
        var reports = root.getElementsByTagName("report");
        for (int i = 0; i < reports.getLength(); i++) {
            Element row = (Element) reports.item(i);
            var report = nativeReport(archive, row, paths, recorded);
            if (report.skipped() != 0) throw new IOException("TEST-PROOF-COUNTS: skipped native cases do not qualify");
            if (row.getAttribute("kind").equals("positive")) {
                if (report.failures() + report.errors() != 0) throw new IOException("TEST-PROOF-POSITIVE: failing positive selection");
                positive += report.tests();
                var owners = suites.computeIfAbsent(report.properties().getOrDefault("test", ""), key -> new HashSet<>());
                if (report.tests() > 0) { owners.add(report.suite()); owners.add(simple(report.suite())); }
                if (root.getAttribute("selection").equals(report.properties().get("test"))) invocation = true;
            } else {
                if (report.tests() == 0 || report.failures() + report.errors() != report.tests())
                    throw new IOException("TEST-PROOF-NEGATIVE: require actual native rejection outcomes");
                negative += report.tests();
            }
        }
        suites.replaceAll((key, owners) -> Set.copyOf(owners));
        return new NativeInventory(positive, negative, invocation, Map.copyOf(suites));
    }

    private static EvidenceReports.Report nativeReport(Path archive, Element row, Set<String> paths,
                                                       EvidenceSnapshot recorded) throws Exception {
        String relative = row.getAttribute("path"), kind = row.getAttribute("kind");
        if (!List.of("positive", "negative").contains(kind) || !relative.startsWith(kind + "/")
                || relative.contains("\\") || relative.contains(":") || !relative.endsWith(".xml")
                || Path.of(relative).isAbsolute() || !Path.of(relative).normalize().toString().replace('\\', '/').equals(relative)
                || !paths.add(relative)) throw new IOException("TEST-PROOF-PATH: invalid or duplicate native report");
        Path file = archive.resolve(relative).normalize();
        if (!Files.isRegularFile(file) || !file.toRealPath().startsWith(archive.toRealPath()))
            throw new IOException("TEST-PROOF-REPORT: missing, escaped or changed native bytes");
        byte[] nativeBytes = EvidenceReports.bytes(file);
        if (!EvidenceSnapshot.sha256(nativeBytes).equals(row.getAttribute("sha256")))
            throw new IOException("TEST-PROOF-REPORT: missing, escaped or changed native bytes");
        return EvidenceReports.read(nativeBytes, recorded);
    }

    private static String simple(String name) { return name.substring(name.lastIndexOf('.') + 1); }

    private static void addReports(Document document, Element root, EvidenceSnapshot scope,
                                    Path source, Path destination, String kind) throws Exception {
        Path target = Files.createDirectory(destination.resolve(kind));
        try (var files = Files.walk(source)) {
            for (Path original : files.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".xml")).sorted().toList()) {
                byte[] bytes = EvidenceReports.bytes(original);
                EvidenceReports.read(bytes, scope);
                Path relative = source.relativize(original);
                Path copy = target.resolve(relative); Files.createDirectories(copy.getParent()); Files.write(copy, bytes);
                Element report = document.createElement("report"); root.appendChild(report);
                report.setAttribute("path", kind + "/" + relative.toString().replace('\\', '/')); report.setAttribute("kind", kind);
                report.setAttribute("sha256", EvidenceSnapshot.sha256(bytes));
            }
        }
    }

    static byte[] bytes(Document document) throws Exception {
        var factory = TransformerFactory.newInstance();
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
        var output = new ByteArrayOutputStream();
        factory.newTransformer().transform(new DOMSource(document), new StreamResult(output));
        return output.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 5 || !args[0].equals("record"))
            throw new IllegalArgumentException("Use record <executed scope properties> <positive XML directory> <negative XML directory> <archive root>");
        record(Path.of(args[1]), Path.of(args[2]), Path.of(args[3]), Path.of(args[4]));
    }
}
