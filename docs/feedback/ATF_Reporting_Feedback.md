# Reporting — consumer feedback

## At a glance

This register keeps only open gaps and their closure criteria. Stable contracts belong to the local guides and tests.

<a id="j1-shop-autoex-evidence-publication"></a>

## J1-SHOP-AUTOEX-EVIDENCE-PUBLICATION — P1

**Owner:** J1 consumer evidence and publication. The [public dossier](../../release/test-evidence/README.md) contains one live AutoEx cart case and one local report presentation check. It has no Shop selection and makes no full purchase claim. The [selection receipt](../testing/ATF_Test_Evidence.md#selection-receipt) already stamps the native run. Reuse it for admission. Take the separation between original run, published copy and receipt from [ATF AI](https://github.com/crististefanita/ATF_AI/blob/main/artifacts/reports/README.md#publish-local-extent).

| Consumer | Evidence required to close |
| --- | --- |
| Practice Shop | Qualify a component selection with business assertions and an existing browser journey on its declared environment. Keep the 1,100 ms observation limit and the full suite closure under [the existing Shop finding](#j1-shop-component-suite-browser-budget-2026-11-25). One native test can emit two HTML views and counts once. |
| Automation Exercise | Qualify a component selection separately. Keep the live cart, purchase journey and local report presentation as distinct scopes. The existing cart report covers recalculation and removal. A purchase claim needs its own native execution and business assertions. |

1. **One public index.** Group entries by Shop and AutoEx and show component, direct API, UI or UI_API according to the actual selection. Show the real browser only where used. Give each entry a reproducible command, environment, source revision, native outcome and Extent link. Preserve the existing dossier route when consolidating the catalog.
2. **Qualify the original run.** Match launch ID, tested commit, module, selector and native case outcomes, including parametrized invocations. Keep original Surefire XML, logs and HTML in staging. Reconcile native outcomes with the exact report before publishing the original Extent, a compact receipt and only the resources the report needs. If the public native receipt is a redacted projection, keep identities and verdicts and disclose the projection.
3. **Inspect the published copy.** Check actual versus expected values, the last expandable assertion and the original failure cause when present. Where the scenario emits UI evidence, verify the full-frame capture belongs to that case and step. Open the downloaded HTML, verify its assets, and compare the downloaded bytes with the receipt. Keep fixture evidence, unavailable preconditions and results from different commits visible as distinct entries or states.
4. **Exercise publication refusal.** Add a valid dossier per consumer. Reject a report swapped between consumers or launches, missing or skipped native cases presented as a qualified suite, a lost FAIL or assertion, a foreign or missing required attachment, altered download bytes and unredacted private metadata. Preserve the current public pointer when qualification fails.

Close when both consumers have a browsable, downloadable path from the same index to the exact report and receipt. Keep application, report audit and publication outcomes separate. Reporting internals and generic renderer regressions stay with J0.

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
