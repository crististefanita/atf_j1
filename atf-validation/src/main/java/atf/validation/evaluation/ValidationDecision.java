package atf.validation.evaluation;
import atf.core.reporting.contract.AtfAssertion;
import atf.core.reporting.contract.AtfReportStatus;

import java.util.List;

/** Immutable outcome; the legacy table accessor exposes detached, sealed collection evidence only. */
public record ValidationDecision(
        List<AtfAssertion> rows,
        AtfReportStatus status,
        String message,
        boolean shouldThrow,
        ValidationTable table) {
    public ValidationDecision(List<AtfAssertion> rows, AtfReportStatus status, String message, boolean shouldThrow) {
        this(rows, status, message, shouldThrow, null);
    }

    public ValidationDecision {
        rows = List.copyOf(rows);
        table = table == null ? null : table.snapshot();
    }

    /** Compatibility view of collected checks; publication belongs to the reporting port. */
    @Deprecated(forRemoval = false)
    public ValidationTable table() { return table; }

    /** Returns the compact explanation for the failed contract rows. */
    public ValidationFailureEvidence failureEvidence() {
        if (status != AtfReportStatus.FAIL) {
            throw new IllegalStateException("failure evidence is available only for failed decisions");
        }
        return ValidationFailureEvidence.from(rows);
    }
}
