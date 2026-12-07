# Shop and AutoEx test evidence

## At a glance

Each row links one qualified Surefire selection to its original Extent HTML and public JUnit projection. EN and RO publish identical artifacts. The receipt pins the tested commit, launch ID, selector and SHA-256 digests.

## Practice Shop

| Selection | Channel and environment | Native result | Evidence |
| --- | --- | --- | --- |
| Order evidence | Component · simulated API observations | 15 passed | [Extent](shop-component/extent-1.html) · [JUnit](shop-component/junit.xml) · [Receipt](shop-component/receipt.json) |
| Guest purchase | UI · public demo store, Chromium headed | 1 passed | [Extent](shop-journey/extent-1.html) · [JUnit](shop-journey/junit.xml) · [Receipt](shop-journey/receipt.json) |

The complete `ShopComponentSuite` requires its own passing run with the original 1,100 ms observation limit. Follow the [open suite finding](../../docs/feedback/ATF_Reporting_Feedback.md#j1-shop-component-suite-browser-budget-2026-11-25) for the diagnostic and closure criteria.

## Automation Exercise

| Selection | Channel and environment | Native result | Evidence |
| --- | --- | --- | --- |
| Purchase business assertions | Component · controlled data and one local Chromium fixture | 18 passed | [Extent](autoex-component/extent-1.html) · [JUnit](autoex-component/junit.xml) · [Receipt](autoex-component/receipt.json) |
| Cart recalculation and removal | UI · public demo store, Chromium headless | 1 passed | [Extent](autoex-cart/extent-1.html) · [JUnit](autoex-cart/junit.xml) · [Receipt](autoex-cart/receipt.json) |
| Purchase and account cleanup | UI · public demo store, Chromium headless | 1 passed | [Extent](autoex-purchase/extent-1.html) · [JUnit](autoex-purchase/junit.xml) · [Receipt](autoex-purchase/receipt.json) |
| Catalog report inspection | Local report UI · controlled catalog data, Chromium headless | 1 passed | [Extent](autoex-report-inspection/extent-1.html) · [JUnit](autoex-report-inspection/junit.xml) · [Receipt](autoex-report-inspection/receipt.json) |

The [cart incident](../../docs/feedback/ATF_Consumer_Business_Test_Focus_Feedback.md#autoex-ui-cart-confirmation-2026-11-19) remains under monitoring.

## Read and reproduce

- Use **Download raw** on the Extent HTML and open it locally. Select the scenario, open its steps and compare expected and actual values.
- Browser journeys retain the captures published by the selected case. Local report inspection uses controlled catalog data.
- Under TEST BODY, open **Order evidence** for Shop or **Purchase evidence** for AutoEx. The disclosure shows the controlled input, the expected comparison, the observed result and the business verdict.

For each selection, check out the receipt's `source` in clean staging with a short path. Run its reproduction command with a fresh external `-Dossier` path. Use JDK 21, Maven and PowerShell 7. Browser selections also require Playwright Chromium. [Shop execution](../../atf-test-practice-shop/docs/execution/README.md) · [AutoEx execution](../../atf-test-auto-ex/docs/execution/README.md) · [Publication and verification](../../docs/testing/ATF_Test_Evidence.md#consumer-publication)

<details>
<summary><strong>Earlier AutoEx evidence</strong></summary>

The [previous cart](autoex-cart.html) and [local disclosure](extent-disclosures.html) reports remain available with their [execution record](execution.json), [cart XML](autoex-cart-junit.xml) and [disclosure XML](extent-disclosures-junit.xml).

</details>
