# Code clarity — active gaps

## At a glance

This register keeps concrete model and ownership improvements with their next regression.

## VAL-DECISION-PUBLICATION — separate the value from publication state

**Status: Open. Priority: P2. Owner:** validation evaluation and publication.

- `ValidationDecision` carries immutable rows/status alongside a mutable `ValidationTable`; clarify the internal boundary between the evaluated value and its publication capability while preserving the public contract.
- Close with regressions for mutation between evaluation/publication, one-time publication and unchanged report verdicts; keep this refactoring at the validation owner.

[Decision](../../atf-validation/src/main/java/atf/validation/evaluation/ValidationDecision.java) · [Publication owner](../../atf-validation/src/main/java/atf/validation/evaluation/ValidationTable.java) · [Code practices](../practices/README_Atf_CodeBestPractices.md)
