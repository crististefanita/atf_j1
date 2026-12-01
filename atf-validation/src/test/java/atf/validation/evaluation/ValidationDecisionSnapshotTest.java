package atf.validation.evaluation;

import atf.core.reporting.contract.AtfAssertion;
import atf.core.reporting.contract.AtfReportStatus;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Compatibility evidence is detached from the collector and cannot become publication state. */
@AtfUnitTest
class ValidationDecisionSnapshotTest {
    @Test
    @SuppressWarnings("deprecation")
    void legacyConstructorSnapshotsAnUnfinishedCollectorWithoutConsumingIt() {
        var source = new ValidationTable(120);
        source.add("first", "expected", "actual", false);
        var decision = new ValidationDecision(source.rows(), AtfReportStatus.FAIL, "failed", true, source);
        assertNotSame(source, decision.table());
        assertFalse(source.finished());
        source.add("later", "value", "value", true);
        assertEquals(1, decision.rows().size());
        assertEquals(decision.rows(), decision.table().rows());
        assertTrue(decision.table().finished());
        assertThrows(IllegalStateException.class, () -> decision.table().add("late", "x", "x", true));
        assertThrows(IllegalStateException.class, () -> decision.table().decide(false));
        assertEquals(source.preview("x".repeat(200)), decision.table().preview("x".repeat(200)));
    }

    @Test
    @SuppressWarnings("deprecation")
    void warningDecisionRetainsTheOriginalChecksInADetachedCompatibilityView() {
        var source = new ValidationTable();
        source.add("status", "200", "503", false);
        var decision = ValidationOutcomePolicy.warning().decide(source);
        assertNotSame(source, decision.table());
        assertEquals(AtfReportStatus.WARNING, decision.rows().getFirst().resultStatus());
        assertEquals(AtfReportStatus.FAIL, decision.table().rows().getFirst().resultStatus());
        assertEquals(source.rows(), decision.table().rows());
        assertTrue(source.finished());
        assertThrows(IllegalStateException.class, () -> ValidationOutcomePolicy.strict().decide(source));
        assertEquals(AtfReportStatus.WARNING, decision.status());
    }

    @Test
    @SuppressWarnings("deprecation")
    void valueConstructorCopiesRowsWithoutACollectionOrPublicationCapability() {
        var rows = new ArrayList<>(List.of(new AtfAssertion("check", "one", "one", true)));
        var decision = new ValidationDecision(rows, AtfReportStatus.PASS, "passed", false);
        rows.clear();
        assertEquals(1, decision.rows().size());
        assertNull(decision.table());
        assertThrows(UnsupportedOperationException.class, () -> decision.rows().clear());
    }
}
