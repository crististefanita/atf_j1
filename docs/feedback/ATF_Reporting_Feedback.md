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

| Where to verify | Criterion |
|---|---|
| Unit or component without a browser | Check request identity, current and stale responses, duplicates and cleanup against the existing expectations. |
| Browser component | Check actionability, response application and the original timeout cause. Keep the 1,100 ms observation limit and the negative cases. |
| Complete `ShopComponentSuite` | Require a passing run and inspect the verdict and expanded evidence in that execution's Extent report. |

<a id="j1-public-evidence-binding"></a>

## J1-PUBLIC-EVIDENCE-BINDING — resolved

The publication gate binds the reviewed run and tested revision to the native cases and checks the named evidence in TEST BODY. The refusal controls cover the six reported cases. New Shop reports use the observed confirmation and invoice from the order element. [Publication contract](../testing/ATF_Test_Evidence.md#consumer-publication) · [Refusal controls](../../atf-tests/tools/publication-evidence.tests.ps1)
