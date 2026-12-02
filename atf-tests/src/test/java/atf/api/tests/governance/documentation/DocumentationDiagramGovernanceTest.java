package atf.api.tests.governance.documentation;

import atf.testkit.AtfComponentTest;
import atf.api.tests.governance.documentation.legend.DiagramLegendRules;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;

/** Checks the stable visual contract of Mermaid diagrams embedded in README files. */
@AtfComponentTest
public class DocumentationDiagramGovernanceTest {
    private static final Pattern FENCE = Pattern.compile("^\\s*(`{3,}|~{3,})(.*)$");
    private static final int ROOT_MODULE_MAP_MAX_NODE_LABEL_CHARS = 18;
    private static final int ROOT_MODULE_MAP_MAX_EDGE_LABEL_CHARS = 12;
    private static final Pattern NODE_LABEL = Pattern.compile("^\\w+\\[(.+)]$");
    private static final Pattern EDGE_LABEL = Pattern.compile("(?:-->|-\\.->)\\|([^|]+)\\|");

    @Test
    void nonRootReadmeDiagramsKeepTheDocumentedVisualContract() throws Exception {
        Path root = locateProjectRoot();
        List<DocumentationGovernanceSupport.Violation> violations = new java.util.ArrayList<>();
        try (var files = Files.walk(root)) {
            files.filter(Files::isRegularFile)
                    .filter(path -> DocumentationGovernanceSupport.isGovernedMarkdown(root, path))
                    .forEach(path -> validate(path, root, violations));
        }

        DocumentationGovernanceSupport.assertNoViolations("README diagram governance", violations);
    }

    @Test
    void bothFenceStylesRequireLabelsAndAnAdjacentLegend(@TempDir Path root) throws Exception {
        Path file = root.resolve("guide.md");
        for (String marker : List.of("```", "~~~", "````", "~~~~")) {
            Files.writeString(file, marker + "mermaid\nflowchart LR\n A --> B\n" + marker + "\n");
            var violations = new java.util.ArrayList<DocumentationGovernanceSupport.Violation>();
            validate(file, root, violations);
            assertTrue(violations.stream().anyMatch(v -> v.code().equals("DOC-DIAG-EDGE")), marker);
            assertTrue(violations.stream().anyMatch(v -> v.code().equals("DOC-DIAG-LEGEND")), marker);
            Files.writeString(file, marker + "mermaid\nflowchart LR\n A -->|checks| B\n" + marker + "\n\n"
                    + "<details>\n<summary>Legend — boundary</summary>\n\n- One observed contract.\n</details>\n");
            violations.clear();
            validate(file, root, violations);
            assertEquals(List.of(), violations, marker);
        }
    }

    @Test
    void literalNestedExamplesDoNotBecomeDiagramsAndShortClosuresDoNotTerminateThem(
            @TempDir Path root) throws Exception {
        Path file = root.resolve("guide.md");
        Files.writeString(file, "````text\n~~~mermaid\nA --> B\n~~~\n````\n");
        var violations = new java.util.ArrayList<DocumentationGovernanceSupport.Violation>();
        validate(file, root, violations);
        assertEquals(List.of(), violations);
        Files.writeString(file, "~~~~mermaid\nflowchart LR\n A -->|checks| B\n~~~\n");
        validate(file, root, violations);
        assertTrue(violations.stream().anyMatch(v -> v.code().equals("DOC-DIAG-FENCE")));
    }

    @Test
    void legendStructureRejectsIndependentInvalidFormsAndAdmitsRepairs(@TempDir Path root) throws Exception {
        String valid = "<details>\n<summary>Legend — boundary</summary>\n\n- The owner checks the boundary.\n\n</details>\n";
        for (String invalid : List.of(valid.replace("<details>", "<details open>"),
                valid.replace("- The owner checks the boundary.", "A free paragraph."),
                valid.replace("- The owner checks the boundary.", "| Owner | Boundary |\n|---|---|\n| A | B |"),
                valid.replace("- The owner checks the boundary.", "- A boundary.\n\nA detached paragraph."),
                valid.replace("- The owner checks the boundary.", "- A boundary.\n\n<details>\n<summary>More</summary>\nHidden prose.\n</details>"),
                valid.replace("- The owner checks the boundary.", "### Hidden heading\n- A boundary."),
                valid.replace("- The owner checks the boundary.", "```text\n- A fake bullet.\n```"),
                valid.replace("- The owner checks the boundary.", "1. An ordered item."),
                valid.replace("- The owner checks the boundary.", "- "),
                valid.replace("- The owner checks the boundary.", "- A boundary.\n  1. A nested procedure."),
                valid.replace("- The owner checks the boundary.", "- A boundary.\n".repeat(9)))) {
            Path file = root.resolve("README.md");
            Files.writeString(file, invalid);
            assertTrue(!DiagramLegendRules.validate(Files.readAllLines(file), root, file).isEmpty(), invalid);
            Files.writeString(file, valid);
            assertEquals(List.of(), DiagramLegendRules.validate(Files.readAllLines(file), root, file));
        }
    }

    @Test
    void legendDensityHasExplicitBoundariesAndIndependentRepairs(@TempDir Path root) {
        Path file = root.resolve("README.md");
        for (String invalid : List.of("First. Second. Third.", "word ".repeat(51))) {
            var failures = DiagramLegendRules.validate(legend(invalid), root, file);
            assertTrue(failures.stream().anyMatch(v -> v.code().equals("DOC-LEGEND-DENSE")));
            assertTrue(failures.stream().allMatch(v -> v.line() > 0 && !v.fix().isBlank()));
            assertEquals(List.of(), DiagramLegendRules.validate(legend("First. Second."), root, file));
            assertEquals(List.of(), DiagramLegendRules.validate(legend("word ".repeat(50)), root, file));
        }
        assertEquals(List.of(), DiagramLegendRules.validate(legend("Use `a.b.C` with [the owner](https://example.test/a.b)."), root, file));
    }

    @Test
    void literalExamplesCannotHideOrSatisfyARealLegend(@TempDir Path root) {
        Path file = root.resolve("README.md");
        for (String marker : List.of("```", "~~~", "````", "~~~~")) {
            var literal = new java.util.ArrayList<>(List.of(marker + "text"));
            literal.addAll(legend("A literal boundary."));
            literal.add(marker);
            assertEquals(List.of(), DiagramLegendRules.validate(literal, root, file));
            literal.addAll(legend("A real boundary."));
            literal.addAll(legend("First. Second. Third."));
            assertTrue(DiagramLegendRules.validate(literal, root, file).stream().anyMatch(v -> v.code().equals("DOC-LEGEND-DENSE")));
            literal.set(literal.size() - 3, "- An independently repaired boundary.");
            assertEquals(List.of(), DiagramLegendRules.validate(literal, root, file));
        }
    }

    @Test
    void wrappedBulletsAndSupportingTablesKeepTheirBoundaries(@TempDir Path root) {
        Path file = root.resolve("README.md");
        var valid = legend("The owner checks\n  the boundary.\n\n  The reader checks the result.\n\n| Owner | Rule |\n|---|---|\n| A | B |");
        assertEquals(List.of(), DiagramLegendRules.validate(valid, root, file));
        var invalid = legend("The owner checks a boundary.\n\nA detached paragraph.");
        assertTrue(DiagramLegendRules.validate(invalid, root, file).stream().anyMatch(v -> v.code().equals("DOC-LEGEND-SCHEMATIC")));
        assertEquals(List.of(), DiagramLegendRules.validate(legend("The owner checks a boundary."), root, file));
    }

    @Test
    void nonLegendDisclosuresMayMentionLegendsWithoutBecomingOne(@TempDir Path root) throws Exception {
        Path file = root.resolve("README.md");
        for (String title : List.of("Verified control — schematic diagram legends", "Details about a legend", "Legendary examples")) {
            var technical = new java.util.ArrayList<>(List.of("<details>", "<summary>" + title + "</summary>",
                    "", "A technical explanation.", "", "</details>"));
            assertEquals(List.of(), DiagramLegendRules.validate(technical, root, file), title);
            String diagram = "```mermaid\nflowchart LR\n A -->|checks| B\n```\n\n";
            Files.writeString(file, diagram + String.join("\n", technical));
            var misplaced = new java.util.ArrayList<DocumentationGovernanceSupport.Violation>();
            validate(file, root, misplaced);
            assertTrue(misplaced.stream().anyMatch(v -> v.code().equals("DOC-DIAG-LEGEND")), title);
            Files.writeString(file, diagram + String.join("\n", legend("The owner checks its boundary.")));
            misplaced.clear();
            validate(file, root, misplaced);
            assertEquals(List.of(), misplaced, title);
            technical.addAll(legend("First. Second. Third."));
            assertTrue(DiagramLegendRules.validate(technical, root, file).stream().anyMatch(v -> v.code().equals("DOC-LEGEND-DENSE")));
            technical.set(technical.size() - 3, "- The real legend explains its boundary.");
            assertEquals(List.of(), DiagramLegendRules.validate(technical, root, file), title);
        }
        assertTrue(DiagramLegendRules.validate(legend("First. Second. Third.").stream()
                .map(line -> line.replace("Legend —", "Legendă —")).toList(), root, file).stream()
                .anyMatch(v -> v.code().equals("DOC-LEGEND-DENSE")));
    }

    private static List<String> legend(String bullet) {
        return ("<details>\n<summary>Legend — boundary</summary>\n\n- " + bullet + "\n\n</details>\n").lines().toList();
    }

    static void validate(Path path, Path root,
                         List<DocumentationGovernanceSupport.Violation> violations) {
        try {
            List<String> lines = Files.readAllLines(path);
            violations.addAll(DiagramLegendRules.validate(lines, root, path));
            for (int index = 0; index < lines.size(); index++) {
                Matcher fence = FENCE.matcher(lines.get(index));
                if (!fence.matches()) continue;
                int closing = findClosingFence(lines, index + 1, fence.group(1));
                if (!fence.group(2).trim().equals("mermaid")) {
                    index = closing < 0 ? lines.size() : closing;
                    continue;
                }

                if (closing < 0) {
                    violations.add(DocumentationGovernanceSupport.violation(
                            "DOC-DIAG-FENCE", root, path, index + 1,
                            "Mermaid fence is not closed",
                            "Every Mermaid block closes with the same marker and at least the opening length",
                            "close the diagram before the next Markdown section"));
                    break;
                }

                inspectDiagram(lines, index, closing, root, path, violations);
                inspectImmediateLegend(lines, closing, root, path, violations);
                index = closing;
            }
        } catch (Exception error) {
            violations.add(DocumentationGovernanceSupport.violation(
                    "DOC-READ", root, path, 1,
                    "README could not be read: " + error.getMessage(),
                    "every owner README must be readable by the governance scan",
                    "fix the file encoding or filesystem access before changing content"));
        }
    }

    private static int findClosingFence(List<String> lines, int start, String marker) {
        for (int index = start; index < lines.size(); index++) {
            Matcher fence = FENCE.matcher(lines.get(index));
            if (fence.matches() && fence.group(1).charAt(0) == marker.charAt(0)
                    && fence.group(1).length() >= marker.length() && fence.group(2).isBlank()) return index;
        }
        return -1;
    }

    private static void inspectDiagram(List<String> lines, int opening, int closing,
                                       Path root, Path path,
                                       List<DocumentationGovernanceSupport.Violation> violations) {
        String firstStatement = firstExecutableStatement(lines, opening + 1, closing);
        if (firstStatement == null || !firstStatement.matches("(?:flowchart\\s+LR|sequenceDiagram|stateDiagram-v2|classDiagram).*")) {
            violations.add(DocumentationGovernanceSupport.violation(
                    "DOC-DIAG-SYNTAX", root, path, opening + 1,
                    "Mermaid diagram has no supported type",
                    "start with flowchart LR, sequenceDiagram, stateDiagram-v2 or classDiagram",
                    "put the Mermaid diagram type on the first executable line"));
            return;
        }
        if (!firstStatement.startsWith("flowchart")) return;
        if (!firstStatement.matches("flowchart\\s+LR.*")) {
            violations.add(DocumentationGovernanceSupport.violation(
                    "DOC-DIAG-ORIENTATION", root, path, opening + 2,
                    "flowchart uses a non-approved orientation",
                    "use flowchart LR for non-root README diagrams",
                    "reorder the nodes left-to-right; keep TB only when the approved root baseline requires it"));
        }

        List<String> unlabeledEdges = new java.util.ArrayList<>();
        for (int index = opening + 2; index < closing; index++) {
            String line = lines.get(index).trim();
            if (isRelationshipLine(line)) {
                if (!line.contains("-->|")
                        && !line.contains("-.->|")
                        && !line.matches(".*-\\.\\s+.+\\s+\\.->.*")) {
                    unlabeledEdges.add(line);
                }
            }
        }
        if (!unlabeledEdges.isEmpty()) {
            violations.add(DocumentationGovernanceSupport.violation(
                    "DOC-DIAG-EDGE", root, path, opening + 1,
                    unlabeledEdges.size() + " flowchart relationship(s) have no semantic edge label; examples: "
                            + unlabeledEdges.stream().limit(2).toList(),
                    "ownership, consumption and flow relations use one short verb on every edge",
                    "change `A --> B` to `A -->|consumă| B` or use an equivalent concise verb"));
        }

        if (isRootModuleMap(path, root, lines, opening)) {
            inspectRootModuleMapCompactness(lines, opening, closing, root, path, violations);
        }
    }

    private static boolean isRootModuleMap(Path path, Path root, List<String> lines, int opening) {
        if (!path.normalize().equals(root.resolve("README.md").normalize())) return false;
        for (int index = opening - 1; index >= 0; index--) {
            String line = lines.get(index).trim();
            if (line.startsWith("## ")) return line.equals("## Harta modulelor");
        }
        return false;
    }

    private static void inspectRootModuleMapCompactness(List<String> lines, int opening, int closing,
                                                        Path root, Path path,
                                                        List<DocumentationGovernanceSupport.Violation> violations) {
        for (int index = opening + 1; index < closing; index++) {
            String line = lines.get(index).trim();
            Matcher node = NODE_LABEL.matcher(line);
            if (node.matches()) {
                String label = node.group(1).replaceAll("<br\\s*/?>", " ")
                        .replace("\"", "").trim();
                if (label.length() > ROOT_MODULE_MAP_MAX_NODE_LABEL_CHARS || node.group(1).contains("<br")) {
                    violations.add(DocumentationGovernanceSupport.violation(
                            "DOC-DIAG-COMPACT", root, path, index + 1,
                            "root module-map node label is too large: " + node.group(1),
                            "module-map nodes use one short concept (max "
                                    + ROOT_MODULE_MAP_MAX_NODE_LABEL_CHARS + " visible characters, no forced line break)",
                            "shorten the node label and move the full module name to the collapsed legend/table"));
                }
            }

            Matcher edge = EDGE_LABEL.matcher(line);
            if (edge.find() && edge.group(1).trim().length() > ROOT_MODULE_MAP_MAX_EDGE_LABEL_CHARS) {
                violations.add(DocumentationGovernanceSupport.violation(
                        "DOC-DIAG-COMPACT", root, path, index + 1,
                        "root module-map edge label is too large: " + edge.group(1).trim(),
                        "edge labels use one short verb (max " + ROOT_MODULE_MAP_MAX_EDGE_LABEL_CHARS + " characters)",
                        "replace the phrase with a short verb and move the explanation to the collapsed legend"));
            }
        }
    }

    private static boolean isRelationshipLine(String line) {
        return line.contains("-->") || line.matches(".*\\.->.*");
    }

    private static void inspectImmediateLegend(List<String> lines, int closing,
                                               Path root, Path path,
                                               List<DocumentationGovernanceSupport.Violation> violations) {
        int next = closing + 1;
        while (next < lines.size() && lines.get(next).isBlank()) next++;
        if (next >= lines.size() || !lines.get(next).trim().equals("<details>")) {
            violations.add(DocumentationGovernanceSupport.violation(
                    "DOC-DIAG-LEGEND", root, path, closing + 1,
                    "diagram is not followed by one collapsed legend",
                    "the next non-empty block must be <details> with a Legendă summary",
                    "move the diagram legend directly below the closing Mermaid fence"));
            return;
        }
        boolean hasLegendSummary = DiagramLegendRules.isLegendSummary(
                lines, next, Math.min(lines.size() - 1, next + 3));
        if (!hasLegendSummary) {
            violations.add(DocumentationGovernanceSupport.violation(
                    "DOC-DIAG-LEGEND", root, path, next + 1,
                    "collapsed details does not identify a diagram legend",
                    "the summary must say Legendă and explain the diagram boundary",
                    "rename the summary and keep secondary tables inside the same details block"));
        }
    }

    private static String firstExecutableStatement(List<String> lines, int start, int end) {
        for (int index = start; index < end; index++) {
            String line = lines.get(index).trim();
            if (line.isBlank() || line.startsWith("%%")) continue;
            return line;
        }
        return null;
    }

}
