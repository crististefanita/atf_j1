# Shop and AutoEx test evidence

## At a glance

Use **Download raw** on the HTML and open it locally. In **Tests**, choose the scenario, open **TEST BODY** and follow the starting point in the table.

The governance archive holds reviewed test-change controls and their qualification receipts. [Governance evidence](governance-controls.md#governance-qualification)

## Practice Shop

| HTML report | Where to start | Result |
| --- | --- | --- |
| [Order evidence](shop-component/extent-1.html) | Simulated API observations. Open `Order evidence` for `/invoices/guest · OLD_THEN_500` to see why the current failure was selected. | 15 passed |
| [Guest purchase](shop-journey/extent-1.html) | Live store. In `UI validation`, find the `Order confirmation` comparison with the invoice number and open the capture. | 1 passed |

The full `ShopComponentSuite` has its own execution receipt and billing evidence. [Shop suite qualification](shop-component-suite.md)

## Automation Exercise

Find the original search controls and their evidence in the retained dossier. [Historical search controls](autoex-search.md)

| HTML report | Where to start | Result |
| --- | --- | --- |
| [Purchase rules](autoex-component/extent-1.html) | Controlled inputs and a local cart fixture. In `[3] Quantity`, open `Purchase evidence` to see the expected quantity, the observed quantity and the verdict. | 18 passed |
| [Cart confirmation in UI+API](autoex-cart-confirmation/extent-1.html) | Live guest cart. In each add step, expand `UI validation` and `API validation` to see the modal and GET response together. | 1 passed |
| [Cart recalculation and removal](autoex-cart/extent-1.html) | Live store. Follow `Quantity` and `Line total` before and after the second addition, then open the `Empty cart` check and its capture. | 1 passed |
| [Standard purchase and account cleanup](autoex-purchase-standard/extent-1.html) | Live store. In `TEST BODY`, follow the checkout confirmation and its UI validation. | 1 passed |
| [Purchase with one final screenshot](autoex-purchase/extent-1.html) | Live store. In `UI validation`, read `Order confirmation`, `Invoice amount` and `Account cleanup`. The capture shows the return to the store after cleanup. | 1 passed |
| [Catalog report inspection](autoex-report-inspection/extent-1.html) | Local report with controlled data. Open `GET /api/productsList — Exchange 2` and expand `API assertions` for the selected comparison. | 1 passed |

The [cart finding](../../docs/feedback/ATF_Consumer_Business_Test_Focus_Feedback.md#autoex-ui-cart-confirmation-2026-11-19) links the request-start check to its regression and live comparison.

The [local cart probes](autoex-cart-local.md#local-cart-probes) cover both missing cases independently in CI.

<details>
<summary><strong>Run files and reproduction</strong></summary>

| Selection | JUnit | Run receipt |
| --- | --- | --- |
| Order evidence | [XML](shop-component/junit.xml) | [JSON](shop-component/receipt.json) |
| Guest purchase | [XML](shop-journey/junit.xml) | [JSON](shop-journey/receipt.json) |
| Purchase rules | [XML](autoex-component/junit.xml) | [JSON](autoex-component/receipt.json) |
| Cart confirmation in UI+API | [XML](autoex-cart-confirmation/junit.xml) | [JSON](autoex-cart-confirmation/receipt.json) |
| Cart recalculation and removal | [XML](autoex-cart/junit.xml) | [JSON](autoex-cart/receipt.json) |
| Standard purchase and account cleanup | [XML](autoex-purchase-standard/junit.xml) | [JSON](autoex-purchase-standard/receipt.json) |
| Purchase with one final screenshot | [XML](autoex-purchase/junit.xml) | [JSON](autoex-purchase/receipt.json) |
| Catalog report inspection | [XML](autoex-report-inspection/junit.xml) | [JSON](autoex-report-inspection/receipt.json) |

- Check out the `source` in the run receipt and execute its reproduction command in clean staging with a short path and a fresh external `-Dossier`.
- Use JDK 21, Maven and PowerShell 7. Browser selections also require Playwright Chromium. [Shop execution](../../atf-test-practice-shop/docs/execution/README.md) · [AutoEx execution](../../atf-test-auto-ex/docs/execution/README.md) · [Publication and verification](../../docs/testing/ATF_Test_Evidence.md#consumer-publication)

</details>

<details>
<summary><strong>Earlier AutoEx evidence</strong></summary>

The [previous cart](autoex-cart.html) and [local disclosure](extent-disclosures.html) reports remain available with their [execution record](execution.json), [cart XML](autoex-cart-junit.xml) and [disclosure XML](extent-disclosures-junit.xml).

</details>
