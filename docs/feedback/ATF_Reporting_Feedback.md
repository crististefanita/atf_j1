# Reporting — consumer feedback

## At a glance

This register tracks open gaps and their closure criteria. Resolved links lead to the current checks and guides.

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

On 7 December 2026, `ShopBillingSynchronizationComponentTest` reported 8 failures in 13 invocations during the suite launch. The separate `refreshAndSecondDomWaitShareOneBudget` probe received `IllegalStateException: Action observation budget exhausted` where it expected `TimeoutError`. Keep the 1,100 ms limit and require a passing complete suite.

Close after page-free invariants, retained browser cases and the complete ShopComponentSuite pass with the original limits, then inspect the verdict and expanded evidence in that exact run’s Extent report. Keep exploratory output in TMP; do not publish an aggregate report as qualified before that proof.

<a id="j1-public-evidence-binding"></a>

## J1-PUBLIC-EVIDENCE-BINDING — resolved

The publication gate binds the reviewed run and tested revision to the native cases and checks the named evidence in TEST BODY. The refusal controls cover the six reported cases. New Shop reports use the observed confirmation and invoice from the order element. [Publication contract](../testing/ATF_Test_Evidence.md#consumer-publication) · [Refusal controls](../../atf-tests/tools/publication-evidence.tests.ps1)
