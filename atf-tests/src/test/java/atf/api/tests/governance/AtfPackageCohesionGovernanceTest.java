package atf.api.tests.governance;

import atf.core.config.module.AtfModuleIds;
import atf.core.files.AtfPathLocator;
import atf.governance.packages.PackageCohesionRules;
import atf.testkit.AtfComponentTest;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.ArrayList;
import atf.reporting.model.ReportTagNormalizer;

import static atf.api.tests.governance.AtfGovernanceTestSupport.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Guards package size and keeps cohesion exceptions explicit. */
@AtfComponentTest
public class AtfPackageCohesionGovernanceTest {
    /** Eight model contracts and one frozen legacy binary bridge; never a package-size waiver. */
    private static final Set<String> REPORTING_MODEL_WITH_LEGACY_BRIDGE = Set.of(
            "ReportCheck.java", "ReportExecutionEvidence.java", "ReportExecutionModel.java", "ReportField.java",
            "ReportJsonBody.java", "ReportJsonBodyFormatter.java", "ReportObservation.java", "ReportScreenshot.java",
            "ReportTagNormalizer.java");

    private static final Set<String> REVIEWED_PLAYWRIGHT_BOUNDARY = Set.of(
            "AtfLocator.java", "PlaywrightActionSequence.java", "PlaywrightBrowserActions.java",
            "PlaywrightLocatorActions.java", "PlaywrightPagePreparation.java", "PlaywrightUiSession.java",
            "UiActionRecorder.java", "UiActionTrace.java", "UiScreenValidation.java");
    private static final String PLAYWRIGHT_PACKAGE = "atf.ui.playwright";
    private static final String MODEL_PACKAGE = "atf.reporting.model";
    private static final PackageCohesionRules.Review PLAYWRIGHT_REVIEW = new PackageCohesionRules.Review(
            REVIEWED_PLAYWRIGHT_BOUNDARY.stream().sorted().toList(),
            REVIEWED_COHESION_EXCEPTIONS.get(PLAYWRIGHT_PACKAGE),
            "Remove the review when action or audit ownership can move without a new cross-package API.");

    @Test
    void productionPackageCohesionUsesAnExplicitReviewedExceptionList() throws Exception {
        Path root = locateProjectRoot();
        Map<String, List<String>> inventory = productionPackageClassInventory(root);
        assertFalse(inventory.isEmpty(), "Production package inventory must not be empty");
        Map<String, PackageCohesionRules.Review> reviews = new TreeMap<>();
        reviews.put(PLAYWRIGHT_PACKAGE, PLAYWRIGHT_REVIEW);
        if (inventory.containsKey(MODEL_PACKAGE)) {
            reviews.put(MODEL_PACKAGE, new PackageCohesionRules.Review(
                    REPORTING_MODEL_WITH_LEGACY_BRIDGE.stream().sorted().toList(),
                    "The published reporting model retains one deprecated binary bridge.",
                    "Remove this review when the bridge retires with its binary consumers."));
        }
        var findings = PackageCohesionRules.check(inventory, PACKAGE_COHESION_LIMIT, reviews);
        assertTrue(findings.isEmpty(), () -> "GOV-COHESION: " + findings);
    }

    @Test
    void theLegacyModelBridgeCannotHideGrowthOrAReplacedModelContract() {
        var inventory = new ArrayList<>(REPORTING_MODEL_WITH_LEGACY_BRIDGE);
        assertEquals(PACKAGE_COHESION_LIMIT + 1, inventory.size());
        assertTrue(reviewedModelBridge(inventory));
        inventory.add("UnreviewedModel.java");
        assertFalse(reviewedModelBridge(inventory), "a tenth class requires structural review");
        inventory.remove("ReportField.java");
        assertFalse(reviewedModelBridge(inventory), "the same physical count cannot hide a different contract");
        var marker = ReportTagNormalizer.class.getAnnotation(Deprecated.class);
        assertTrue(marker != null && !marker.forRemoval(), "the sole extra type is an explicit retained binary bridge");
    }

    @Test
    void reviewedPlaywrightBoundaryCannotSilentlyGrowOrSwapAClass() {
        var inventory = new ArrayList<>(REVIEWED_PLAYWRIGHT_BOUNDARY);
        assertEquals(PACKAGE_COHESION_LIMIT + 1, inventory.size());
        assertTrue(reviewedPlaywrightBoundary(inventory));
        inventory.add("UnrelatedAction.java");
        assertFalse(reviewedPlaywrightBoundary(inventory));
        inventory.remove("UiActionRecorder.java");
        assertFalse(reviewedPlaywrightBoundary(inventory), "same-size substitution needs a boundary review");
        inventory.remove("UnrelatedAction.java");
        inventory.add("UiActionRecorder.java");
        assertTrue(reviewedPlaywrightBoundary(inventory), "restoring the exact reviewed boundary repairs the violation");
    }

    private static boolean reviewedPlaywrightBoundary(List<String> inventory) {
        return PackageCohesionRules.check(Map.of(PLAYWRIGHT_PACKAGE, inventory), PACKAGE_COHESION_LIMIT,
                Map.of(PLAYWRIGHT_PACKAGE, PLAYWRIGHT_REVIEW)).isEmpty();
    }

    private static boolean reviewedModelBridge(List<String> inventory) {
        return inventory.size() == PACKAGE_COHESION_LIMIT + 1
                && Set.copyOf(inventory).equals(REPORTING_MODEL_WITH_LEGACY_BRIDGE);
    }

    @Test
    void automationExerciseProductionPackagesAreInTheGovernedInventory() throws Exception {
        if (!AtfGovernanceTestSupport.consumerDeclared(locateProjectRoot(), "atf-test-auto-ex")) return;
        assertTrue(AtfModuleIds.SOURCE_GOVERNED_MODULES.contains(AtfModuleIds.AUTOMATION_EXERCISE),
                "AutoEx has production sources and must participate in whole-ATF package governance");
        assertFalse(AtfModuleIds.TEST_ONLY_COMPOSITION_MODULES.contains(AtfModuleIds.AUTOMATION_EXERCISE),
                "AutoEx is not a test-only composition module");

        Map<String, List<String>> inventory = productionPackageClassInventory(locateProjectRoot());
        assertEquals(Set.of("AutoExCatalogApiPrecondition.java", "AutoExPurchaseJourney.java",
                        "AutoExAccountJourney.java", "AutoExAccountJourneyPort.java",
                        "AutoExCatalogSearchPort.java", "AutoExPurchaseSession.java",
                        "AutoExPurchaseTraceStep.java"),
                Set.copyOf(inventory.getOrDefault("atf.autoex.support.journey", List.of())));
        assertEquals(Set.of("AutoExCartJourney.java", "AutoExCartJourneyPort.java"),
                Set.copyOf(inventory.getOrDefault("atf.autoex.support.cart", List.of())));
        assertEquals(Set.of("AutoExAccountCleanupAction.java", "AutoExAccountCleanupDecision.java",
                        "AutoExAccountDeletionAttempt.java", "AutoExAccountDeletionProgress.java",
                        "AutoExAccountLifecycle.java",
                        "AutoExTestAccount.java"),
                Set.copyOf(inventory.getOrDefault("atf.autoex.support.account", List.of())));
        assertEquals(Set.of("AutoExCatalogAssertions.java", "AutoExCatalogSnapshot.java"),
                Set.copyOf(inventory.getOrDefault("atf.autoex.support.catalog", List.of())));
        assertEquals(Set.of("AutoExPrivacyConsentHandler.java", "AutoExVignetteHandler.java"),
                Set.copyOf(inventory.getOrDefault("atf.autoex.support.browser", List.of())));
    }

    @Test
    void aiValidationUsesSemanticSubpackagesWithoutAnAllowListException() throws Exception {
        Map<String, List<String>> inventory = productionPackageClassInventory(locateProjectRoot());

        assertEquals(Set.of(
                        "AiEvaluationCase.java",
                        "AiEvaluationEvaluator.java",
                        "AiEvaluationPolicy.java",
                        "AiEvaluationSnapshot.java",
                        "AiEvaluationValues.java",
                        "AiFieldComparison.java",
                        "AiFieldExpectation.java"),
                Set.copyOf(inventory.getOrDefault("atf.validation.ai", List.of())));
        assertEquals(Set.of("AiGroundingObservation.java", "AiGroundingRequirement.java",
                        "AiSourceReference.java"),
                Set.copyOf(inventory.getOrDefault("atf.validation.ai.grounding", List.of())));
        assertEquals(List.of("AiInvocationEvidence.java"),
                inventory.getOrDefault("atf.validation.ai.invocation", List.of()));
        assertFalse(inventory.containsKey("atf.validation.ai.support"),
                "internal AI defensive-copy helpers must not become a public support package");
    }

    @Test
    void reportingTestPackagesKeepCohesionBoundaries() throws Exception {
        Path tests = AtfPathLocator.resolveModuleSourceRoot(
                locateProjectRoot(), AtfModuleIds.REPORTING_TESTS, true);
        Map<String, Integer> counts = testPackageCounts(tests);
        Map<String, List<String>> inventory = packageClassInventory(tests);
        var findings = PackageCohesionRules.check(inventory, PACKAGE_COHESION_LIMIT, Map.of());
        assertTrue(findings.isEmpty(), () -> "GOV-COHESION reporting tests: " + findings);
        assertFalse(counts.containsKey("atf.ui.tests.extent.support.section"),
                "section root must not become a mixed test package again");
        assertTrue(counts.getOrDefault("atf.ui.tests.extent.e2e.section", 0) <= 6);
        assertTrue(counts.getOrDefault("atf.ui.tests.extent.component.section.contract", 0) <= 6);
        assertTrue(counts.getOrDefault("atf.ui.tests.extent.support.section.validation", 0) <= 6);
        assertTrue(counts.getOrDefault("atf.ui.tests.extent.component.section.architecture", 0) <= 6);
    }

    @Test
    void everyReactorModuleTestSourceSetRespectsTheEightClassCohesionLimit()
            throws Exception {
        Path root = locateProjectRoot();
        Map<String, List<String>> inventory = new TreeMap<>();
        for (String module : AtfModuleIds.REACTOR_MODULES) {
            Path sourceRoot = AtfPathLocator.resolveModuleSourceRoot(root, module, true);
            packageClassInventory(sourceRoot).forEach((packageName, classes) ->
                    inventory.put(module + ":" + packageName, classes));
        }
        var findings = PackageCohesionRules.check(inventory, PACKAGE_COHESION_LIMIT, Map.of());
        assertTrue(findings.isEmpty(), () -> "GOV-COHESION test packages: " + findings);
    }
}
