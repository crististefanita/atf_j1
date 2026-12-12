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
## J1-SHOP-COMPONENT-SUITE-BROWSER-BUDGET-2026-11-25 — resolved

The billing checks keep the 1,100 ms deadline and preserve one native selection, the current lookup response and the original failure cause. The full suite includes the billing browser cases and the recovery report inspection. [Shop suite qualification](../../release/test-evidence/shop-component-suite.md)

<a id="j1-public-evidence-binding"></a>

## J1-PUBLIC-EVIDENCE-BINDING — resolved

The publication gate binds the reviewed run and tested revision to the native cases and checks the named evidence in TEST BODY. The refusal controls cover the six reported cases. New Shop reports use the observed confirmation and invoice from the order element. [Publication contract](../testing/ATF_Test_Evidence.md#consumer-publication) · [Refusal controls](../../atf-tests/tools/publication-evidence.tests.ps1)
