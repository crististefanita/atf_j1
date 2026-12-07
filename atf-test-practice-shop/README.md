# ATF Test Practice Shop — UI/API Consumer


`atf-test-practice-shop` verifies Practice Shop through application-owned API contracts, browser journeys and controlled component checks. Shop owns configuration, fixtures, page models, expected results and evidence selection; the shared runtime supplies transport, browser mechanics and report publication.

## At a glance

**Local guide:** [support](src/main/atf/shop/support/README.md).

<details>
<summary>Diagnostics and publication ownership</summary>

`ShopApiRunReport` owns the lifecycle and business verdict. Safe exception
summarization is delegated to
[Reporting](../docs/reporting/ATF_Reporting_Library_Atlas.md#diagnostics-and-navigation),
with [Reporting library contract](../docs/reporting/ATF_Reporting_Library_Atlas.md).
Shop proofs continue to verify configuration, exchange selection, and the real adapter.

</details>

**Quick links:** [Purchase journey](docs/journeys/README.md#purchase-journey) · [Fixture and billing](docs/execution/README.md#module-configuration) · [Order proof](docs/api/README.md#current-order-proof) · [Suite report](docs/journeys/README.md#shared-report--consumer-state) · [Component or E2E](docs/api/README.md#quick-verification) · [Published evidence](../release/test-evidence/README.md#practice-shop)

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Inputs["Shop<br/>configuration"] -->|configures| Flow["Shop scenario"]
    Flow -->|drives| UI["atf-ui"]
    Flow -->|calls| API["Shop API"]
    UI -->|observations| Checks["Shop checks"]
    API -->|responses| Checks
    Checks -->|assertions| Adapter["Shop report<br/>adapter"]
    Adapter -->|publishes| Extent["Extent HTML"]
```

<details>
<summary>Legend — application checks and publication</summary>

- This map describes execution and evidence. Direct API execution and browser journeys have separate entry points and share Shop-owned expectations.
- UI_API adds selected traffic evidence to a browser journey. The journal retains observations; Shop selects checkpoint exchanges and verifies their request identity and payload.
- The Shop adapter supplies explicit comparisons and the business outcome. Reporting renders those supplied results and closes the artifact at the owning run boundary.
- [Shop support](src/main/atf/shop/support/README.md) owns causal evidence; [configuration](src/test/resources/atf-practice-shop.yaml) and the [testing guide](../docs/execution/ATF_Testing_Guide.md) define selection and prerequisites.

</details>

<details>
<summary><strong>Reading map</strong></summary>

- [ownership and source roots](docs/execution/README.md#module-ownership) — what stays in Shop;
- [journey and vocabulary](docs/journeys/README.md#purchase-journey) — checkpoints, Gherkin, and locators;
- [E2E variants](docs/journeys/README.md#e2e-variants) and [configuration](docs/execution/README.md#module-configuration);
- [evidence](docs/reporting/README.md#evidence-and-visible-behavior),
  [verification](docs/api/README.md#quick-verification), and maintenance.

</details>

## Choose the proof and owner

| Question | Entry point | Boundary |
|---|---|---|
| why did the catalog or cart stop? | [gates](docs/journeys/README.md#checkout-gates) and [local support](src/main/atf/shop/support/README.md) | expected values and evidence selection remain in Shop |
| what can I run offline? | [component or E2E](docs/api/README.md#quick-verification) | local fixture; does not certify site availability |
| what can I run on the site? | [E2E variants](docs/journeys/README.md#e2e-variants) | account, profile, and browser follow the annotations |
| how do I verify failure → success? | [business acceptance](docs/execution/README.md#business-failure-acceptance) | explicit negative case and opposite-profile neighbor |

Run commands from [external staging](../docs/execution/ATF_Build_And_Execution_Safety.md),
with JDK 21 and Maven. The [shared guide](../docs/execution/ATF_Testing_Guide.md#individual-and-suite-business-acceptance)
defines acceptance; this README retains only application policy.

## Contract guides

<a id="module-ownership"></a>
<a id="purchase-journey"></a>
<a id="checkout-gates"></a>
<a id="initial-catalog-loading"></a>
<a id="catalog-gates"></a>
<a id="screen-and-locator-contracts"></a>
<a id="gherkin-vocabulary-and-journey-cardinality"></a>
<a id="e2e-variants"></a>
<a id="flow-separation-baseline"></a>
<a id="authenticated-accounts"></a>
<a id="shared-report--consumer-state"></a>
<a id="catalog-be-policy"></a>
<a id="junit-launch-identity"></a>
<a id="module-configuration"></a>
<a id="product-availability-and-quantity"></a>
<a id="supported-overrides"></a>
<a id="causal-confirmation-of-add-to-cart"></a>
<a id="evidence-and-visible-behavior"></a>
<a id="address-lookup-confirmation"></a>
<a id="input-synchronization"></a>
<a id="api-test-boundary"></a>
<a id="correlating-payment-and-cart-with-the-current-observation"></a>
<a id="independent-total-and-invoice-validation"></a>
<a id="current-order-proof"></a>
<a id="api-failure-with-partial-history"></a>
<a id="why-the-api-report-differs-from-the-ui-report"></a>
<a id="boundary-between-shop-tests-and-the-reporting-library"></a>
<a id="changes-and-maintenance"></a>
<a id="owner-documentation"></a>
<a id="business-failure-acceptance"></a>
<a id="shared-support-boundary"></a>
<a id="shop-support-refactoring-target"></a>
<a id="report-directory-root"></a>
<a id="quick-check"></a>
<a id="locale-independent-configuration-and-projection"></a>
<a id="screenshot-evidence"></a>

| Guide | Contract |
|---|---|
| [Execution and ownership](docs/execution/README.md) | Source ownership, configuration, launch identity and test selection. |
| [Journeys and synchronization](docs/journeys/README.md) | Page transitions, account lifecycle, causal observations and business gates. |
| [API contracts](docs/api/README.md) | Requests, independent expected values, correlation and API acceptance. |
| [Evidence and publication](docs/reporting/README.md) | Extent ownership, expandable evidence, screenshots and output paths. |

## Quick verification

Run in [owned staging](../docs/execution/ATF_Build_And_Execution_Safety.md), with JDK 21 and Maven.

```powershell
mvn -B -pl atf-test-practice-shop -am "-Dtest=ShopApiRoutesTest,ShopApiRequestFactoryTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

This page-free selection checks routes and request construction. [The execution guide](docs/execution/README.md) owns suite selection; [API verification](docs/api/README.md#quick-verification) retains the broader commands and limits. Browser-backed cases and public-site journeys require their own qualification.

## Shipped YAML geometry

The table describes the shipped configuration, without process or test
overrides. The source is the [consumer YAML](src/test/resources/atf-practice-shop.yaml);
the pure calculation belongs to [UI](../atf-ui/README.md#native-context-geometry).

| Source | Requested output | Zoom | CSS viewport | DPR |
|---|---|---|---|---|
| Delivered YAML | `1440 × 1000` | `70` | `2057 × 1429` | `0.70` |

`DocumentedUiGeometryContractTest` compares the declaration with live YAML and
the executable UI model; mutants change only the document. It does not measure
screenshot pixels: browser geometry has its native proof at the UI owner, while
System publishes the effective run configuration, including when it differs
from this table.
