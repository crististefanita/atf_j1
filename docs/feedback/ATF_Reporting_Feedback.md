# Reporting — consumer feedback

## At a glance

This register tracks open gaps and their closure criteria. Resolved links lead to the current checks and guides.

<a id="j1-recovery-ide-report-parity-2026-11-22"></a>
## J1-RECOVERY-IDE-REPORT-PARITY-2026-11-22 — IntelliJ report parity

The IntelliJ check is deferred. The consumer launch configuration owns the two report proofs.

| Consumer | Evidence required to close |
| --- | --- |
| Shop | Run the recovery component in IntelliJ and pass its emitted Extent report to the [Shop browser check](../../atf-test-practice-shop/src/test/atf/shop/tests/component/recovery/ShopRecoveryActualReportAcceptanceTest.java). |
| AutoEx | Run the recovery component in IntelliJ and pass its emitted Extent report to the [AutoEx browser check](../../atf-test-auto-ex/src/test/java/atf/autoex/tests/component/recovery/AutoExRecoveryActualReportAcceptanceTest.java). |

Both reports must pass the existing checks for expansion, assertion and trace separation, ordered typed fields, redaction, verdict and output path.

<a id="j1-public-evidence-binding"></a>

## J1-PUBLIC-EVIDENCE-BINDING — resolved

The publication gate binds the reviewed run and tested revision to the native cases and checks the named evidence in TEST BODY. The refusal controls cover the six reported cases. New Shop reports use the observed confirmation and invoice from the order element. [Publication contract](../testing/ATF_Test_Evidence.md#consumer-publication) · [Refusal controls](../../atf-tests/tools/publication-evidence.tests.ps1)
