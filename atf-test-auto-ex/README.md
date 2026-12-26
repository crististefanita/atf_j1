# ATF Automation Exercise — UI/API and E2E Consumer

`atf-test-auto-ex` verifies Account, Cart, and Purchase on
[Automation Exercise](https://automationexercise.com/), together with that
site's API contracts. Data, routes, and business rules belong to the consumer;
the ATF infrastructure provides the browser and report publication.

## At a glance

**Quick links:** [Choose a run](docs/execution/README.md#run-selection) · [Journey](docs/journeys/README.md#purchase-journey) ·
[API and UI_API](docs/api/README.md#direct-api-and-the-uiapi-evidence-boundary) ·
[Negative acceptance](docs/api/README.md#business-failure-acceptance) · [Local proof](#quick-verification) · [Evidence from the same AutoEx run](docs/reporting/README.md#autoex-same-run-evidence) · [Published evidence](../release/test-evidence/README.md#automation-exercise).

| I want to verify | Entry point | Boundary |
|---|---|---|
| application rules and offline adapters | [components](docs/execution/README.md#suites-and-evidence-variants) | controlled fixture; no public service |
| a delayed response while adding an item to the basket | [Request and confirmation correlation](docs/execution/README.md#cart-request-evidence) | component proof for a stale request started before the click |
| business outcome on the site | [E2E journey](docs/journeys/README.md#purchase-journey) | UI/UI_API and per-run owned account |
| direct API contract | [API suite](docs/execution/README.md#the-three-main-suites) | separate opt-in for read-only access and a synthetic account |
| failure, cleanup, and healthy neighbor | [explicit acceptance](docs/api/README.md#business-failure-acceptance) | negative E2E fixtures, outside canonical selection |

**Local guide:** [runtime](src/main/java/atf/autoex/runtime/README.md). Run the commands below from an
[external staging area](../docs/execution/ATF_Build_And_Execution_Safety.md), with JDK 21 and Maven.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Inputs["YAML + selection"] -->|configures| Consumer["AutoEx consumer"]
    Consumer -->|runs| Journey["UI / UI_API<br/>journey"]
    Consumer -->|calls| Api["Live API<br/>contract"]
    Consumer -->|verifies| Local["Offline<br/>components"]
    Journey -->|evidence| Report["Extent report"]
    Api -->|evidence| Report
    Local -->|audits| Report
```

<details>
<summary><strong>Legend — consumer scope</strong></summary>

- `YAML + selection` fixes configuration and opt-in; read-only API access and API access with a synthetic account have separate selections.
- The `AutoEx consumer` owns site data and rules; UI provides the browser and Reporting provides publication.
- `UI / UI_API journey` preserves the same business behavior; UI_API adds browser observations and API preconditions explicitly declared by the journey.
- `Live API contract` uses the application's request factory and explicit live transport; `Offline components` use local fixtures.
- The `Extent report` is individual or shared by a suite; sharing a report does not implicitly share the browser or account identity.

</details>

<details>
<summary><strong>Composition and diagnostics — shared run boundaries</strong></summary>

Generic exception diagnostics use the
[Reporting formatter](../docs/reporting/ATF_Reporting_Library_Atlas.md#diagnostics-and-navigation).
AutoEx retains API and phase correlation, together with proofs for the real
adapter. Cyclic-graph handling, redaction, and neutral rendering are described
by the selected [Reporting library contract](../docs/reporting/ATF_Reporting_Library_Atlas.md);
local consumer tests verify only the behavior exercised by their scenarios.

- This module owns the E2E journey and support specific to the AutoEx site.
- The usual gate selects `AutoExPurchaseUiE2eTest` directly and runs the purchase once.
  Evidence profiles are run options for the same business behavior, not
  additional coverage objectives.
- `atf-ui` owns browser execution; `atf-reporting` owns evidence modeling and
  publication.
- The [evidence profile](docs/journeys/README.md#evidence-configuration) separates the flow, screenshots,
  and action details; `Audit screen contract` observes evidence without issuing its own verdict.

</details>

## Contract guides

<a id="autoex-boundary"></a>
<a id="autoex-test-contract"></a>
<a id="evidence-configuration"></a>
<a id="cart-gate-and-account-owner"></a>
<a id="purchase-stages-and-ui-adapter"></a>
<a id="suites-and-evidence-variants"></a>
<a id="autoex-support-cohesion"></a>
<a id="public-service-availability-limit"></a>
<a id="product-transition-confirmation"></a>
<a id="purchase-journey"></a>
<a id="complete-invoice-amount-validation"></a>
<a id="causal-invoice-download"></a>
<a id="vignette-and-javascript-activation"></a>
<a id="created-account-and-cleanup-under-vignette"></a>
<a id="delete-account--interrupted-navigation"></a>
<a id="cart-and-session-continuity"></a>
<a id="overview-and-e2e-narrative"></a>
<a id="site-routes-and-locators"></a>
<a id="vocabulary-and-addresses"></a>
<a id="reuse-after-the-practice-shop-analysis"></a>
<a id="direct-api-and-the-uiapi-evidence-boundary"></a>
<a id="api-failure-with-partial-history"></a>
<a id="why-the-api-report-differs-from-the-ui-report"></a>
<a id="catalog-search-confirmation"></a>
<a id="causal-boundary-for-ui_api"></a>
<a id="uiapi-profiles-and-network-inspector-coverage"></a>
<a id="business-failure-acceptance"></a>
<a id="existing-customer-setup"></a>
<a id="coverage-of-the-14-cases-listed-in-api-list"></a>
<a id="credentials-in-api-component-assertions"></a>
<a id="catalog-be-policy"></a>
<a id="junit-launch-identity"></a>
<a id="run-selection"></a>
<a id="the-three-main-suites"></a>
<a id="shared-support-and-source-sets"></a>
<a id="runtime-in-main-and-the-junit-boundary"></a>
<a id="readiness-before-checkout"></a>
<a id="screenshot-evidence"></a>

| Guide | Contract |
|---|---|
| [Execution and ownership](docs/execution/README.md) | Source ownership, configuration, launch identity and test selection. |
| [Journeys and synchronization](docs/journeys/README.md) | Page transitions, account lifecycle, causal observations and business gates. |
| [API contracts](docs/api/README.md) | Requests, independent expected values, correlation and API acceptance. |
| [Evidence from the same run](docs/reporting/README.md#autoex-same-run-evidence) | Match the purchase selection, JUnit, Extent and reviewed receipt. |

## Quick verification

| Decision | Source and limit |
|---|---|
| Purchase rules with an independent expected value | [owner source](src/main/java/atf/autoex/flow/purchase/AutoExPurchaseUiFlow.java); test: [AutoExPurchaseBusinessComponentTest](src/test/java/atf/autoex/tests/component/journey/AutoExPurchaseBusinessComponentTest.java) |
| Dependencies and source sets | [POM](pom.xml); the declared scope is authoritative for integration |
| What this test does not demonstrate | The component contract does not confirm the public site or the identity/cart after registration. |

<details>
<summary><strong>Command for the local test</strong></summary>

Run from the root of an [external staging area](../docs/execution/ATF_Build_And_Execution_Safety.md), with JDK 21 and Maven.

```powershell
mvn -B -pl atf-test-auto-ex -am "-Dtest=AutoExPurchaseBusinessComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

The command selects the named test and builds its dependencies; it does not
claim that the whole module passed. The component contract does not confirm the
public site or the identity/cart after registration.

</details>

## Shipped YAML geometry

The table describes the shipped configuration, without process or test overrides.
The source is the [consumer YAML](src/test/resources/atf-auto-ex.yaml); the pure
calculation belongs to [UI](../atf-ui/README.md#native-context-geometry).

| Source | Requested output | Zoom | CSS viewport | DPR |
|---|---|---|---|---|
| Delivered YAML | `1440 × 1000` | `70` | `2057 × 1429` | `0.70` |

`DocumentedUiGeometryContractTest` compares the declaration with the live YAML
and executable UI model; mutants change only the document. It does not measure
capture pixels: browser geometry has its native test in the UI owner, while
System publishes the run's effective configuration, including when it differs
from this table.
