# Local AutoEx cart probes

<a id="local-cart-probes"></a>
## At a glance

Chromium uses a local page and controlled network observations. The fixture blocks browser requests and checks that none were made.

| Fixture | Cart step | UI validation | API validation |
|---|---|---|---|
| Current response missing while an earlier request settles | FAIL | PASS | FAIL |
| HTTP 200 without a visible confirmation | FAIL | FAIL | PASS |

When the response is missing, UI PASS means that the page correctly withheld the success message.

In Extent, follow **Tests → CartMutationCorrelation → TEST BODY**. Expand `UI validation` and `API validation` under the cart step. JUnit passes when the fixture produces the expected verdicts.

The archive contains both Extent views and the two native JUnit projections. The portable copy omits local Playwright paths. The receipt records the fingerprints of the original and portable reports.

[Qualification receipt](autoex-cart-local.json) · [Extent and JUnit archive](autoex-cart-local-reports.zip) · [AutoEx Cart Quick in Actions](https://github.com/crististefanita/atf_j1/actions/workflows/j1-autoex-cart-quick.yml)
