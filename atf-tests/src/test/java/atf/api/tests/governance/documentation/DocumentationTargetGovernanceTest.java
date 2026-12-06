package atf.api.tests.governance.documentation;

import atf.api.tests.governance.documentation.links.DocumentationLinkGovernanceTest;
import atf.api.tests.governance.documentation.structure.DocumentationReadmeStructureGovernanceTest;

import atf.governance.documentation.tables.EvidenceTableRules;
import atf.governance.documentation.profiled.TechnologyOverviewRules;
import atf.governance.markdown.MarkdownSource;
import atf.testkit.documentation.DocumentationTarget;
import atf.api.tests.governance.distribution.GovernanceDeployment;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Runs every documentation validator against the document selected by the annotation. */
@AtfComponentTest
@DocumentationTarget("README.md")
@DocumentationTarget("atf-console/README.md")
@DocumentationTarget("atf-core/README.md")
@DocumentationTarget("atf-debug-ui/README.md")
@DocumentationTarget("atf-mock/README.md")
@DocumentationTarget("atf-reporting-tests/README.md")
@DocumentationTarget("atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md")
@DocumentationTarget("atf-reporting/README.md")
@DocumentationTarget("atf-test-kit/README.md")
@DocumentationTarget("lib/README.DebugUi.md")
@DocumentationTarget("docs/execution/ATF_Api_Test_Guide.md")
@DocumentationTarget("docs/architecture/ATF_Architecture.md")
@DocumentationTarget("docs/execution/ATF_Build_And_Execution_Safety.md")
@DocumentationTarget("docs/reporting/ATF_Evidence_Capture_Contract.md")
@DocumentationTarget("docs/reporting/ATF_Reporting_Contract.md")
@DocumentationTarget("docs/execution/ATF_Testing_Guide.md")
@DocumentationTarget("docs/testing/README.md")
@DocumentationTarget("docs/testing/ATF_TestingStrategy.md")
@DocumentationTarget("docs/testing/ATF_TestingGuide.md")
@DocumentationTarget("docs/testing/ATF_Test_Evidence.md")
@DocumentationTarget("docs/governance/ATF_Test_Changes_Baseline.md")
@DocumentationTarget("docs/execution/ATF_Workspace_Synchronization.md")
@DocumentationTarget("docs/execution/ATF_Workspace_Rules.md")
@DocumentationTarget("docs/execution/ATF_Test_Infrastructure_Annotations.md")
@DocumentationTarget("docs/practices/README_Atf_BestPractices.md")
@DocumentationTarget("docs/practices/README_Atf_CodeBestPractices.md")
@DocumentationTarget("docs/practices/README_Atf_DocumentationBestPractices.md")
@DocumentationTarget("docs/README.md")
@DocumentationTarget("docs/feedback/ATF_Reporting_Feedback.md")
@DocumentationTarget("docs/feedback/README.md")
@DocumentationTarget("docs/feedback/README_AI_Evaluation.md")
@DocumentationTarget("atf-tests/README.md")
@DocumentationTarget("atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md")
@DocumentationTarget("atf-test-practice-shop/README.md")
@DocumentationTarget("atf-test-auto-ex/README.md")
@DocumentationTarget("atf-ui/README.md")
@DocumentationTarget("atf-validation/README.md")
public class DocumentationTargetGovernanceTest {
    @Test
    void testChangeReadersReachCurrentDecisionsAndOriginalEvidenceBeforeTheArchive() throws Exception {
        Path root = locateProjectRoot();
        String source = Files.readString(root.resolve("docs/governance/ATF_Test_Changes_Baseline.md"));
        var findings = baselineNavigationFindings(source);
        assertTrue(findings.isEmpty(), findings::toString);

        String redirected = source.replace("](#baseline-governance-adoption)", "](#baseline-evidence-index)");
        assertTrue(baselineNavigationFindings(redirected).stream().anyMatch(finding ->
                finding.contains("baseline-governance-adoption") && finding.contains("Repair hint:")));

        String earlyReceipt = "```yaml\ntestChanges:\n```\n\n" + source;
        assertTrue(baselineNavigationFindings(earlyReceipt).stream().anyMatch(finding ->
                finding.contains("DOC-BASELINE-ARCHIVE") && finding.contains("Repair hint:")));
    }

    private static List<String> baselineNavigationFindings(String source) {
        String archive = "<a id=\"baseline-archive\"></a>";
        int archiveStart = source.indexOf(archive);
        if (archiveStart < 0) return List.of("DOC-BASELINE-ARCHIVE: Repair hint: restore the historical controls boundary.");

        var opening = MarkdownSource.parse(source.substring(0, archiveStart));
        var findings = new ArrayList<String>();
        if (opening.blocks().stream().anyMatch(block -> block.language().equals("yaml") && block.body().contains("testChanges:"))) {
            findings.add("DOC-BASELINE-ARCHIVE: Repair hint: move retained controls below the operating guide and evidence index.");
        }
        var routes = List.of("../feedback/README.md#current-feedback", "#baseline-scope-rules",
                "#baseline-lifecycle", "#baseline-evidence-index", "#baseline-governance-adoption").stream()
                .map(target -> new TechnologyOverviewRules.Route(target, null, "DOC-BASELINE-ROUTE", target,
                        "Restore the visible route before the archived controls.")).toList();
        TechnologyOverviewRules.routes(opening, routes).forEach(check ->
                findings.add(check.code() + ": Repair hint: " + check.hint() + " Target: " + check.observed()));
        return List.copyOf(findings);
    }

    @Test
    void annotatedDocumentsPassAllDocumentationGovernanceModules() throws Exception {
        Path root = locateProjectRoot();
        List<DocumentationGovernanceSupport.Violation> violations = new ArrayList<>();

        for (DocumentationTarget annotation : getClass().getAnnotationsByType(DocumentationTarget.class)) {
            for (String configuredPath : GovernanceDeployment.read(root).documentationTargets(annotation.value())) {
            Path target = root.resolve(configuredPath).normalize();
            if (!target.startsWith(root) || !Files.isRegularFile(target)) {
                violations.add(DocumentationGovernanceSupport.violation(
                        "DOC-TARGET-PATH", root, target, 1,
                        "configured documentation target does not resolve to a file: " + configuredPath,
                        "DocumentationTarget values are project-relative and must point to a governed document",
                        "set @DocumentationTarget to an existing README.md or governed Markdown path"));
                continue;
            }
            if (!DocumentationGovernanceSupport.isGovernedMarkdown(root, target)) {
                violations.add(DocumentationGovernanceSupport.violation(
                        "DOC-TARGET-SCOPE", root, target, 1,
                        "configured target is outside the governed documentation scope",
                        "the target smoke test must exercise the same document population as the whole-ATF suite",
                        "target an owner README or a designated normative Markdown document"));
                continue;
            }
            DocumentationDiagramGovernanceTest.validate(target, root, violations);
            if (DocumentationGovernanceSupport.isReadme(target)) {
                DocumentationReadmeStructureGovernanceTest.validate(target, root, violations);
            } else {
                DocumentationLinkGovernanceTest.validate(target, root, violations);
            }
            DocumentationStyleGovernanceTest.validate(target, root, violations);
            DocumentationProseGovernanceTest.validate(target, root, violations);
            DynamicPathDocumentationArchitectureTest.validatePaths(target, root, violations);
            DynamicPathDocumentationArchitectureTest.validateGeneratedReportNames(
                    target, root, violations);
            }
        }

        validateSelectionEvidence(root, violations);
        DocumentationGovernanceSupport.assertNoViolations(
                "targeted documentation governance [all @DocumentationTarget paths]", violations);
    }

    private static void validateSelectionEvidence(Path root, List<DocumentationGovernanceSupport.Violation> violations)
            throws java.io.IOException {
        String guide = "docs/testing/ATF_Test_Evidence.md";
        Path evidence = root.resolve(guide);
        var collector = Path.of("atf-tests/tools/selection-evidence.ps1");
        var profile = new EvidenceTableRules.Profile(List.of(
                List.of("Artifact", "Identity and verification", "Collector"),
                List.of("Artefact", "Identitate și verificare", "Colector")),
                0, List.of(new EvidenceTableRules.LinkColumn(2, collector::equals)), List.of(1));
        var findings = EvidenceTableRules.inspect(root, guide, MarkdownSource.parse(Files.readString(evidence)), profile,
                java.util.Set.of("selection.properties", "junit/", "extent/", "execution.properties"));
        for (var finding : findings) {
            violations.add(DocumentationGovernanceSupport.violation("DOC-SELECTION-EVIDENCE", root, evidence,
                    finding.line(), finding.kind() + " " + finding.keys(),
                    "the visible artifact table names each required receipt input and points to its collector",
                    "restore the missing artifact, its meaning and the working collector link"));
        }
    }
}
