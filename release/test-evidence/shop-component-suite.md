# Shop component suite qualification

## At a glance

The suite passed on Windows with the pinned Playwright Chromium driver. Expand **TEST BODY** and **Component assertions** in the billing result to inspect the evaluated comparisons.

| Scope | Qualified result |
| --- | --- |
| `ShopComponentSuite` | 510 passed, with zero failures, errors or skips |
| `ShopBillingSynchronizationComponentTest` | All 13 browser cases passed with the 1,100 ms observation deadline |
| Actual recovery report | The `RECOVERED` and `EXHAUSTED` views passed against a report produced from the same revision |
| Shared select adapter | All 23 native selection continuity cases passed |

The [qualification record](shop-component-suite.json) identifies the tested revision, run, recovery report hash and execution receipt hash. The [billing JUnit projection](shop-component-suite-billing.xml) keeps the 13 native identities and verdicts. The SHA-256 of the original billing XML is `99a707aec6780ee39bb7c3db646081460c56fa3d39c6435cbbe70fbeeab7809c`.

The archive contains both original launch receipts, Surefire XML and Extent HTML. Open `component-atf-practice-shop_2026-12-12T21-34-35.040242300Z_b0130ace.html` under the suite's `extent` directory and select **ShopBillingSynchronizationComponentTest**. [Qualification run](https://github.com/crististefanita/atf_j1/actions/runs/49028978951) · [Original evidence archive](https://github.com/crististefanita/atf_j1/actions/runs/49028978951/artifacts/16640122373)
