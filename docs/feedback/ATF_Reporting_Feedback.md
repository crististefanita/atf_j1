# Reporting — consumer feedback

## At a glance

This register keeps only open gaps and their closure criteria. Stable contracts belong to the local guides and tests.

<a id="j1-recovery-ide-report-parity-2026-11-22"></a>
## J1-RECOVERY-IDE-REPORT-PARITY-2026-11-22 — IntelliJ report parity

**Status: Open; deferred at the user's request. Owner:** consumer launch configuration.
Maven reports passed the browser oracles; an actual IntelliJ-generated report
has not passed those same checks for both consumers.

- Run each recovery component from IntelliJ and preserve the emitted report path.
- Supply that path to ShopRecoveryActualReportAcceptanceTest or AutoExRecoveryActualReportAcceptanceTest.
- Verify assertion/trace separation, expansion, ordered typed fields, redaction, verdict and output-root handling.

Keep this finding open until both IDE-generated artifacts pass.

<a id="j1-shop-component-suite-browser-budget-2026-11-25"></a>
## J1-SHOP-COMPONENT-SUITE-BROWSER-BUDGET-2026-11-25 — browser-backed case in the fast gate

**Status: Open. Owner:** the Shop suite boundary and its local browser fixture.

- ShopComponentSuite includes the 13 ShopBillingSynchronizationComponentTest variants. The recorded selection had nine failures in 339.4 s; an unchanged repeat had eight failures in 375.3 s. Failures differ: actionability, observation budget, lost cause and missing expected exception; a single timing explanation is unproven.
- Session-reuse experiments and a temporary ledger extraction are unqualified. Four deterministic cases, lookup tests or a mocked-Page cleanup check do not replace browser or suite acceptance.
- Separate request identity, current/stale ordering, duplicates and cleanup only against the same oracles. Keep parsing and DOM application in the smallest cases requiring a real browser, the 1,100 ms observation limit and every negative check.

Close after page-free invariants, retained browser cases and the complete ShopComponentSuite pass with the original limits, then inspect the verdict and expanded evidence in that exact run’s Extent report. Keep exploratory output in TMP; do not publish an aggregate report as qualified before that proof.

## UI-RUNTIME-PREPARATION — bound native SDK acquisition

**Status: Open. Priority: P1. Owner:** the atf-ui runtime boundary and consumer composition.

- `com.microsoft.playwright:playwright:1.49.0` can leave Node and transport threads active after its initialization wait is interrupted; no public instance exists yet for `close()`. The current inline `Page` contract cannot supply process cancellation.
- The native fixture proves interruption is insufficient and releases its isolated worker/Node before browser launch. Its fixed topology does not qualify atomic containment for production or a remote browser adapter.
- Close after a worker owns the entire browser task, an atomic process group contains children created during cancellation, and a typed result/failure bridge lets the host publish the original cause facts and Extent preparation failure. Verify stalls, crashes, late results and healthy Shop/AutoEx behavior with unchanged SDK Node selection and action/navigation budgets.

[Isolation contract](../../atf-ui/src/main/java/atf/ui/playwright/README.md#initialization-cancellation-boundary) · [Native fixture](../../atf-ui/src/test/java/atf/ui/playwright/preparation/PlaywrightInitializationIsolationComponentTest.java)
