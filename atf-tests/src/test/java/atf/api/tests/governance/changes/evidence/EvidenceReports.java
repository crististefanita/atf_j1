package atf.api.tests.governance.changes.evidence;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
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
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        return factory.newDocumentBuilder().parse(new ByteArrayInputStream(bytes));
    }

    public static Report read(Path file, EvidenceSnapshot scope) throws Exception {
        return read(bytes(file), scope);
    }

    public static Report read(byte[] bytes, EvidenceSnapshot scope) throws Exception {
        Element root = xml(bytes).getDocumentElement();
        if (!root.getTagName().equals("testsuite")) throw new IOException("TEST-PROOF-XML: expected native testsuite");
        var properties = new HashMap<String, String>();
        var values = root.getElementsByTagName("property");
        for (int i = 0; i < values.getLength(); i++) {
            Element value = (Element) values.item(i);
            if (properties.put(value.getAttribute("name"), value.getAttribute("value")) != null)
                throw new IOException("TEST-PROOF-STAMP: duplicate native property");
        }
        for (var expected : Map.of("head", scope.head(), "runId", scope.runId(), "tree", scope.tree(), "diff", scope.diffSha256()).entrySet()) {
            if (!expected.getValue().equals(properties.get("atf.governance.evidence." + expected.getKey())))
                throw new IOException("TEST-PROOF-STAMP: foreign or missing " + expected.getKey());
        }
        int failures = 0, errors = 0, skipped = 0;
        var cases = new HashSet<String>();
        var nodes = root.getElementsByTagName("testcase");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element test = (Element) nodes.item(i);
            String owner = test.getAttribute("classname"), name = test.getAttribute("name");
            if (owner.isBlank() || name.isBlank() || !cases.add(owner + "#" + name))
                throw new IOException("TEST-PROOF-CASE: missing or duplicate native test identity");
            failures += test.getElementsByTagName("failure").getLength();
            errors += test.getElementsByTagName("error").getLength();
            skipped += test.getElementsByTagName("skipped").getLength();
        }
        if (number(root, "tests") != nodes.getLength() || number(root, "failures") != failures
                || number(root, "errors") != errors || number(root, "skipped") != skipped
                || failures + errors + skipped > nodes.getLength())
            throw new IOException("TEST-PROOF-COUNTS: native declarations do not match test outcomes");
        if (root.getAttribute("name").isBlank()) throw new IOException("TEST-PROOF-SUITE: missing native suite identity");
        return new Report(root.getAttribute("name"), nodes.getLength(), failures, errors, skipped,
                Set.copyOf(cases), Map.copyOf(properties));
    }

    private static int number(Element root, String name) throws IOException {
        try {
            int value = Integer.parseInt(root.getAttribute(name));
            if (value < 0) throw new NumberFormatException();
            return value;
        } catch (NumberFormatException invalid) { throw new IOException("TEST-PROOF-COUNTS: invalid " + name, invalid); }
    }
}
