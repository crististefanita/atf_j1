package atf.api.tests.governance.documentation.structure;

import atf.api.tests.governance.documentation.DocumentationGovernanceSupport;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Bounded Markdown projection for the root orientation and declared technology owners. */
final class RootReadmeSections {
    private static final Pattern FENCE = Pattern.compile("^\\s*(`{3,}|~{3,})(.*)$");
    private static final Pattern DETAILS = Pattern.compile("(?i)<(/?)details\\b[^>]*>");

    record Contract(String overview, String modules, String flow, String summary,
                    List<String> overviewTerms, Set<String> moduleNames) {
        Contract { overviewTerms = List.copyOf(overviewTerms); moduleNames = Set.copyOf(moduleNames); }
    }

    private record Line(int number, String text, int depth) { }
    private record Technology(String name, List<String> owners) { }

    private RootReadmeSections() { }

    static List<DocumentationGovernanceSupport.Violation> inspect(Path root, String markdown, Contract contract)
            throws IOException {
        var findings = new ArrayList<DocumentationGovernanceSupport.Violation>();
        List<Line> lines = project(markdown);
        List<Line> headings = lines.stream().filter(line -> line.depth() == 0 && line.text().startsWith("## ")).toList();
        long overviews = headings.stream().filter(line -> line.text().equals("## " + contract.overview())).count();
        int overview = heading(lines, contract.overview()), modules = heading(lines, contract.modules());
        int flow = heading(lines, contract.flow());
        List<Line> overviewTargets = lines.stream().filter(line -> line.depth() == 0
                && line.text().equals("<a id=\"at-a-glance\"></a>")).toList();
        if (headings.isEmpty() || overviews != 1 || overview != headings.getFirst().number() - 1
                || overviewTargets.size() != 1 || overviewTargets.getFirst().number() - 1 >= overview) {
            add(root, findings, "DOC-ROOT-ORIENTATION", 1,
                    "the first visible H2 must be one localized At a glance section",
                    "restore the visible overview before local modules; hidden, commented and fenced copies are data");
        }
        if (overview >= 0 && modules > overview) {
            String body = lines.subList(overview + 1, modules).stream().filter(line -> line.depth() == 0)
                    .map(Line::text).collect(java.util.stream.Collectors.joining(" ")).toLowerCase(java.util.Locale.ROOT);
            if (contract.overviewTerms().stream().anyMatch(term -> !body.contains(term.toLowerCase(java.util.Locale.ROOT))))
                add(root, findings, "DOC-ROOT-ORIENTATION", overview + 1,
                        "the visible overview must retain application ownership and auditable report boundaries",
                        "keep Shop/AutoEx ownership, Extent output, collapsible component assertions and the unit-test exemption visible");
        }
        List<Line> anchors = lines.stream().filter(line -> line.depth() == 0
                && line.text().equals("<a id=\"technology-stack\"></a>")).toList();
        if (anchors.size() != 1) {
            add(root, findings, "DOC-ROOT-TECHNOLOGY", 1, "expected one visible technology-stack target",
                    "keep one closed technology disclosure after local ownership and before the evidence flow");
            return List.copyOf(findings);
        }
        int anchor = anchors.getFirst().number() - 1, opening = next(lines, anchor + 1);
        // A second stable localized anchor may precede the disclosure.
        if (opening < lines.size() && lines.get(opening).text().equals("<a id=\"tehnologii-folosite\"></a>"))
            opening = next(lines, opening + 1);
        int closing = opening + 1;
        while (closing < lines.size() && !(lines.get(closing).depth() == 1
                && lines.get(closing).text().equals("</details>"))) closing++;
        if (opening >= lines.size() || !lines.get(opening).text().equals("<details>")
                || closing >= lines.size() || overview < 0 || modules <= overview || anchor <= modules
                || flow <= closing) {
            add(root, findings, "DOC-ROOT-TECHNOLOGY", anchor + 1,
                    "technology disclosure is open, hidden, incomplete or outside its ownership-to-flow position",
                    "place a complete default-closed disclosure after the local module table and before Local evidence flow");
            return List.copyOf(findings);
        }
        for (String module : contract.moduleNames()) {
            long rows = lines.subList(modules + 1, anchor).stream().filter(line -> line.depth() == 0
                    && line.text().startsWith("| " + module + " |")).count();
            if (rows != 1) add(root, findings, "DOC-ROOT-ORIENTATION", modules + 1,
                    "the visible ownership map needs exactly one row for " + module,
                    "restore the actual root-POM module map before technology details");
        }
        List<Line> body = lines.subList(opening + 1, closing);
        int summary = next(lines, opening + 1);
        if (summary >= closing || !lines.get(summary).text().equals(contract.summary())
                || body.stream().filter(line -> line.text().startsWith("<summary")).count() != 1
                || body.stream().anyMatch(line -> line.text().startsWith("<details") || line.text().startsWith("## "))) {
            add(root, findings, "DOC-ROOT-TECHNOLOGY", opening + 1,
                    "the disclosure needs its first bold localized runtime/reporting/verification summary",
                    "restore the exact localized summary and one unnested technology table");
        }
        List<Line> table = body.stream().filter(line -> line.text().startsWith("|")).toList();
        List<Technology> expected = technologies(root);
        if (table.size() != expected.size() + 2 || table.stream().anyMatch(line -> cells(line.text()).size() != 3)
                || table.size() < 2 || !table.get(1).text().matches("\\|[ :|\\-]+\\|")) {
            add(root, findings, "DOC-ROOT-TECHNOLOGY", opening + 1,
                    "the technology table must retain three columns and every declared role",
                    "restore technology, responsibility and usage rows; keep exact owner links and move detail to its guide");
            return List.copyOf(findings);
        }
        List<Line> rows = table.subList(2, table.size());
        for (Technology technology : expected) {
            List<Line> matches = rows.stream().filter(line -> cells(line.text()).get(1).contains(technology.name())).toList();
            if (matches.size() != 1 || matches.stream().anyMatch(line -> cells(line.text()).stream().anyMatch(String::isBlank)
                    || technology.owners().stream().anyMatch(owner -> !line.text().contains("](" + owner + ")")))) {
                add(root, findings, "DOC-ROOT-TECHNOLOGY", opening + 1,
                        technology.name() + " needs one complete role with its actual POM/tool owners",
                        "reconcile the row with the selected root-POM versions and local declarations; do not invent dependencies");
            }
        }
        return List.copyOf(findings);
    }

    private static List<Technology> technologies(Path root) throws IOException {
        String pom = Files.readString(root.resolve("pom.xml"));
        return List.of(new Technology("Java 21", List.of("pom.xml")),
                new Technology("JUnit 5", List.of("atf-tests/pom.xml")),
                new Technology("Playwright", List.of("atf-ui/pom.xml")),
                new Technology("JNA", List.of("atf-ui/pom.xml")),
                new Technology("ATF Core", List.of(library(pom, "core", "atf-core"))),
                new Technology("Jackson", List.of(library(pom, "core", "atf-core"))),
                new Technology("ATF Test Kit", List.of(library(pom, "testkit", "atf-test-kit"))),
                new Technology("ExtentReports", List.of(library(pom, "reporting", "atf-reporting"))),
                new Technology("ATF Debug UI", List.of(library(pom, "debugui", "atf-debug-ui"))),
                new Technology("Markdown", List.of("docs/practices/README_Atf_DocumentationBestPractices.md")),
                new Technology("Node.js", List.of("atf-tests/tools/documentation-editions.mjs",
                        "atf-tests/tools/documentation-editions.test.mjs")));
    }

    private static String library(String pom, String property, String artifact) {
        String name = "atf." + property + ".version";
        var matcher = Pattern.compile("<" + Pattern.quote(name) + ">\\s*([^<]+)\\s*</" + Pattern.quote(name) + ">").matcher(pom);
        if (!matcher.find()) throw new IllegalArgumentException("Missing selected library property: " + name);
        return "lib/" + artifact + '-' + matcher.group(1).strip() + ".pom";
    }

    private static List<String> cells(String line) {
        return java.util.Arrays.stream(line.split("\\|", -1)).skip(1).limit(Math.max(0, line.split("\\|", -1).length - 2))
                .map(String::strip).toList();
    }

    private static int heading(List<Line> lines, String name) {
        return lines.stream().filter(line -> line.depth() == 0 && line.text().equals("## " + name))
                .mapToInt(line -> line.number() - 1).findFirst().orElse(-1);
    }

    private static int next(List<Line> lines, int start) {
        while (start < lines.size() && lines.get(start).text().isBlank()) start++;
        return start;
    }

    private static List<Line> project(String markdown) {
        var comments = Pattern.compile("(?s)<!--.*?(?:-->|\\z)").matcher(markdown);
        String visible = comments.replaceAll(match -> match.group().replaceAll("[^\\r\\n]", " "));
        List<String> raw = visible.lines().toList();
        var result = new ArrayList<Line>();
        String fence = null;
        int depth = 0;
        for (int index = 0; index < raw.size(); index++) {
            String text = raw.get(index).strip();
            var marker = FENCE.matcher(text);
            if (fence != null) {
                if (marker.matches() && marker.group(1).charAt(0) == fence.charAt(0)
                        && marker.group(1).length() >= fence.length() && marker.group(2).isBlank()) fence = null;
                text = "";
            } else if (marker.matches()) { fence = marker.group(1); text = ""; }
            result.add(new Line(index + 1, text, depth));
            var tags = DETAILS.matcher(text.replaceAll("`[^`]*`", ""));
            while (tags.find()) depth = tags.group(1).isEmpty() ? depth + 1 : Math.max(0, depth - 1);
        }
        return List.copyOf(result);
    }

    private static void add(Path root, List<DocumentationGovernanceSupport.Violation> findings,
                            String code, int line, String finding, String repair) {
        findings.add(DocumentationGovernanceSupport.violation(code, root, root.resolve("README.md"), line,
                finding, "the root README introduces local ownership before secondary technologies", repair));
    }
}
