# J1 test evidence

## At a glance

Two E2E checks ran with JUnit 5 and headless Playwright Chromium. Both passed with zero errors and zero skipped tests. The EN and RO editions mirror the same evidence from the [tested revision](https://github.com/crististefanita/atf_j1/commit/97bcb69ebe0c889ea86256a6af95ff1cd3c345a3).

| Check | Scope | Extent | JUnit receipt |
|---|---|---|---|
| AutoEx cart | Public store, recalculation and product removal | [HTML](autoex-cart.html) | [XML](autoex-cart-junit.xml) |
| Extent assertions | Local browser, controlled catalog data | [HTML](extent-disclosures.html) | [XML](extent-disclosures-junit.xml) |

Use **Download raw** on the HTML file and open it in a browser. The report embeds its images and presentation assets.

The [execution record](execution.json) binds the native selection, reports and hashes. The public JUnit XML retains test identities and outcomes. Host properties and console streams are omitted.

## Reproduce

Run from the repository root with JDK 21, Maven and Playwright Chromium installed. The cart uses a guest session and needs access to the Automation Exercise store. The [testing strategy](../../docs/testing/ATF_TestingStrategy.md) lists the other selections.

~~~powershell
mvn -B -ntp -pl atf-test-auto-ex -am "-Dtest=AutoExCartUiE2eTest#recalculatesAndRemovesCartProduct,AutoExCatalogReportPresentationE2eTest" "-Datf.autoex.e2e.enabled=true" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~
