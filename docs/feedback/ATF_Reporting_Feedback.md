# Reporting feedback

## At a glance

The Shop and AutoEx launch configurations own report parity for recovery tests.

<a id="j1-recovery-ide-report-parity-2026-11-22"></a>
<a id="intellij-report-parity"></a>

## IntelliJ report parity

**Deferred · Priority 47/100** (impact 20 · gap 18 · feasibility 9 · documentation debt 0).

Run each recovery component from IntelliJ and validate its emitted Extent report with the existing browser check.

| Consumer | Browser check |
|---|---|
| Shop | [Shop recovery report](../../atf-test-practice-shop/src/test/atf/shop/tests/component/recovery/ShopRecoveryActualReportAcceptanceTest.java) |
| AutoEx | [AutoEx recovery report](../../atf-test-auto-ex/src/test/java/atf/autoex/tests/component/recovery/AutoExRecoveryActualReportAcceptanceTest.java) |

Both reports must pass the checks for expandable sections, separation of assertions and traces, typed field order, masking, verdict and output path.

<a id="j1-public-evidence-binding"></a>

See the [public evidence publication contract](../testing/ATF_Test_Evidence.md#consumer-publication).
