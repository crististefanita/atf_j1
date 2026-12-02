# Shop — Execution and ownership

## At a glance

Source ownership, configuration, launch identity and test selection.

[Module overview](../../README.md) · [Documentation index](../README.md)

## Module ownership

<details>
<summary><strong>Details — module ownership</strong></summary>

| Surface | Module owner | Boundary |
|---|---|---|
| Configuration | `src/test/resources/atf-practice-shop.yaml`, `ShopConfigurationLoader` | Practice Shop values and fixtures, not global ATF configuration |
| UI | `routes`, `locators`, `pages`, `flow` in `src/main/atf/shop` | application semantics; generic browser remains in `atf-ui` |
| API | `api` and `support/api` in the same source root | wire contracts and mapping to Shop evidence; generic transport remains in `atf-core` |
| Evidence runtime | `src/main/.../{runtime,evidence,reporting}` | browser/journal acquisition, screenshots, report factory, and Shop metadata projection, without JUnit/Kit |
| Consumer harness | `src/test/.../support/{lifecycle,reporting}` | ownership of acquired resources, composition root, and JUnit integration; renderer remains in Reporting |
| Tests | `src/test/atf/shop/tests` | compose and verify Shop; reusable ATF tests belong to the module that owns the generic contract |

Shop behavior uses `atf-core`, `atf-console`, `atf-reporting`, and `atf-ui`;
`atf-test-kit` is declared in `test` scope for annotations and contracts used
only by consumer tests. No generic ATF module depends on Practice Shop.

<details>
<summary><strong>Source roots and local responsibilities</strong></summary>

```text
POM source roots: src/main, src/test

src/main/atf/shop
├── config/       YAML, typed models, and profiles
├── api/          request factory, operations, routes, and screen APIs
├── routes/       relative UI routes
├── locators/     CSS selectors and exact product selection
├── pages/        page objects, including account flows
├── flow/         semantic journey and its stages
├── evidence/     capture provider with masking of sensitive Shop fields
├── reporting/    screenshot policy and metadata projection from Shop configuration
├── runtime/      browser and report-session acquisition, with explicit inputs
└── support/      checkpoint, validation, API report mapping, and Shop network journal

src/test/atf/shop/tests
├── e2e/          composition roots for real journeys
├── suites/       suite selection and ordering
├── component/    config, catalog, evidence, purchase, and Shop adapters
├── api/
│   ├── component/{contract,exchange,lifecycle,reporting}
│   ├── unit/{auth,contract,exchange,reporting}
│   ├── integration/  API live opt-in
│   ├── network/      UI observation and controlled settlement
│   ├── reporting/    component exchange audit
│   └── support/      fixtures and local test-only transports
└── support/
    ├── lifecycle/  browser/report context per scenario and its probes
    ├── reporting/ JUnit reporting adapter; metadata mapping remains in main
    └── ...         fixtures, extension, and E2E probes
```

`src/main` keeps the application model, locators, pages, flows, and Shop
contracts that can be reused by the consumer, including pure capture factories
and the screenshot policy. `runtime.ShopBrowserRuntime`, `ShopRunReportFactory`,
and `reporting.environment.ShopReportSystemMetadata` own acquisition and
configuration projection in main, with explicit sink and environment inputs.
The store, extensions, and JUnit resolution remain in test, and `atf-test-kit`
remains test-scoped.

`ShopE2eContext` resolves `AtfConsoleTestContext` only at the test boundary and
delegates to the two main-source factories. The harness owns the returned
resources; acquisition failure closes the browser already opened and preserves
the primary cause. The per-scenario context composes Kit cleanup and the
publication protocol; it does not export JUnit/Kit into the runtime artifact.
The consumer suite remains focused on `e2e`, `component`, and `api`; `support`
is test infrastructure, not a third test type.

`ShopE2eTestSupport` composes the tests, while
[`ShopE2eContext`](../../src/test/atf/shop/tests/support/lifecycle/ShopE2eContext.java)
owns browser/report resources only for E2E runs. Whole-ATF governance checks
the harness and adapter source sets, locator boundaries, suites, and consumer
dependencies; pages, flows, and locators remain in `src/main`.

Generic failure-aware cleanup is provided by `atf-test-kit` and consumed only
from test scope; the context, browser, reporting, and ownership remain local
Shop adapters. `ShopE2eActivationExtension` retains IntelliJ detection and
passes the JVM override to `AtfE2eActivationPolicy` in `atf-test-kit`. The
generic resolver applies this precedence: explicit override → configured
opt-in → IDE fallback → disabled; `false` takes precedence over the IDE, and
an invalid value fails closed. Test Kit probes the policy, while whole-ATF
governance verifies Shop wiring.

The remaining local tests verify Shop-specific contracts: its reporting,
capture, profiles, API mapping, and business rules. Neutral primitives are not
duplicated here: selector escaping belongs to `atf-ui`, and generic diagnostics
for an unavailable API body belong to `atf-core`.

`reporting.environment.ShopReportSystemMetadata` in main projects run
configuration into the System allowlist. `ReportUiEnvironment` in Reporting
formats the fields shared by AutoEx/Shop, and the consumer adds its API policy.

- `atf.shop.reporting.ShopScreenshotPolicy` converts YAML policy into
  `ReportEvidenceProfile`; `evidence.ShopBrowserCaptureProvider` applies Shop
  masking before generic UI capture. These runtime adapters do not import JUnit/Kit.
- The context uses `ReportModelAdapters.uiActions(...)` directly, without a
  local bridge that only forwards the call.
- The shared screen audit belongs to `UiScreenAudit` in `atf-ui`, and resource
  closing belongs to Kit's `CloseOnceResource`.

The test-scoped composition passes Reporting event fields to
`AtfConsoleEvent.fromExternalEnums(...)` in Core, then publishes to the
configured sink; Console does not depend on Reporting. The selected library
contracts define the shared event vocabulary, while browser and Shop rules
remain local.

</details>

</details>

## JUnit launch identity

A collapsed INFO `Launch context` phase records the canonical class/method and
outermost suite exposed by JUnit ancestry. `ShopLaunchMetadata` projects the
immutable `TestLaunchContext.capture(context)` snapshot supplied by Test Kit K4.
It publishes the actual launcher selectors, filtered discovered-test inventory,
and exact discovery count through Reporting's existing observation boundary.

The count is measured at plan start, includes disabled tests, and excludes later
dynamic registrations. Their count at capture is a separate field. Neither value
is reconstructed from completed or successful tests.

A plan executed in another session retains its inventory/count and explicitly identifies missing request
provenance; disabling the SPI observer yields unavailable metadata.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Request["Launcher request"] -->|discovers| Plan["Filtered<br/>TestPlan"]
    Plan -->|snapshots| Kit["Test Kit"]
    Kit -->|supplies| Adapter["Shop adapter"]
    Adapter -->|publishes| Reporting["Reporting"]
    Reporting -->|renders| Tests["Tests ·<br/>Launch context"]
```

<details>
<summary><strong>Legend — module interaction and count semantics</strong></summary>

- Kit observes public launcher callbacks; it starts no tests, browser, or report.
- The consumer owns the immutable report projection and its selector facade.
- Launcher selectors retain source identity; display titles and filenames do not define selection.
- `ShopLaunchMetadataComponentTest` verifies direct class/method and canonical
  or tag-filtered suites, duplicate titles, repeated launches, exact counts,
  original selectors, selected sources, and browser expansion of every field.

</details>

## Module configuration

<details>
<summary><strong>Details — module configuration</strong></summary>

The canonical source is
[`atf-practice-shop.yaml`](../../src/test/resources/atf-practice-shop.yaml). The loader
reads it from the classpath, with a fallback for launches from
IntelliJ or the module checkout.

| YAML key | Relevant default | Effect in this consumer |
|---|---|---|
| `baseUrl` | `https://practicesoftwaretesting.com` | the only base host for UI routes |
| `browser`, `headless`, `timeout`, `navigationTimeout`, `viewport`, `zoomPercent` | Chromium, headed, 20 s, 45 s, requested output 1440×1000, 70% | native context with CSS viewport 2057×1429 and DPR 0.70 |
| `validation.profile` | `ui-api` | the base profile; the E2E's `@AtfTestChannel` annotation explicitly selects `UI` or `UI_API` |
| `validation.apiEvidence` | `product`, `registration`, `login`, `cart`, `payment`, `order` | checkpoints that can receive API evidence |
| `networkInspector` | enabled; allowlist `api.practicesoftwaretesting.com` | observes relevant real traffic; does not resend requests |
| `retry` | `maxAttempts: 1`, no eligible operations | does not retry mutating browser actions |
| `api.endpoint`, `api.mode`, `api.precondition`, `api.timeout` | Practice Shop API, `live`, `authenticated`, 20 s | standalone API configuration; this precondition does not authenticate the UI session |
| `reports.ui`, `reports.api` | `artifacts/reports/ui`, `artifacts/reports/api` | separate destinations, relative to the reactor root |
| `reporting.systemBodyPreviewCharacters` | `100` | limit for the preview Shop provides for Overview/System |
| `reporting.screenshotPolicy` | `each-checkpoint` | base capture profile; class-level profile limits in the shared report are described above |
| `reporting.flowMode` | `screen-checkpoints` | base for `CONFIGURED`; alternatively `unified-flow` |
| `reporting.actionDetailsMode` | `included-collapsed` | base for `CONFIGURED`; alternatively `summary-only` |
| `checkout.billingStrategy` | `configured-fields` | `configured-fields` or `postal-lookup`; business choice independent of the channel |
| `authenticatedE2eEnabled` | `false` | the YAML default remains guest; the `@AuthenticatedE2e` profile explicitly enables the authenticated class |
| `productName`, `productPath`, `checkout` | `Pliers`, `auto`, quantity 2, Cash on Delivery | the demo's business fixture; the product is found by name, not by rotating ID |

The `Viewport` row in Overview/System uses the same calculation as the session:
requested output, effective CSS viewport, and DPR. Screenshot rounding and
full-page semantics are covered by the [UI owner contract](../../../atf-ui/README.md#native-context-geometry).
[ShopPointerGeometryComponentTest](../../src/test/atf/shop/tests/component/geometry/ShopPointerGeometryComponentTest.java)
checks Shop configuration, the trusted pointer, and overlay rejection with a
local headless browser and auditable assertions; it does not simulate a public checkout.

The inspector is bounded by the consumer's YAML settings: at most `256`
observations, a body preview of at most `12000` characters, and compaction of
consecutive signatures only in the presentation stream. Post-action settlement
is disabled by default (`10 s` timeout, `100 ms` polling if enabled). The
observation cursor allows a later read-back after a mutation; it does not rerun
the action or turn a timeout into success.

### Product availability and quantity

Demo stock can vary between launches. Selection retains the configured
name/route; it does not substitute the product or modify stock through the API
to obtain PASS.

| Observed state | Behavior | Evidence |
|---|---|---|
| Quantity still disabled, no stock verdict | waits for quantity to become enabled or the visible `out-of-stock` marker, within the existing timeout | native read-only action, with no mutating retry |
| `out-of-stock` marker visible | publishes the product checkpoint as FAIL before quantity/cart | `Product availability` comparison, expected/actual, and screenshot |
| Quantity and Add to cart enabled, no marker | applies the configured value and checks `inputValue` before the single click | `Fill`, `Expect value`, `Click` in the same sequence |
| Value adjusted by the application or stock lost | stops before Add to cart; stock is reread before Fill as well | original cause and failure evidence |
| State unresolved by deadline | keeps the native timeout; does not invent an “out of stock” verdict | infrastructure/loading FAIL, distinct from stock state |

`ShopProductAvailability` is the immutable snapshot shared by the screen
validator and the pre-mutation guard. `ShopLocators` owns the selectors, and
`ShopProductPage` composes the existing UI actions; Reporting and timeouts are unchanged.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Product["Configured<br/>product"] -->|observes| Stock["Stock and<br/>controls"]
    Stock -->|publishes| Check["Comparison"]
    Check -->|FAIL| Stop["Auditable stop"]
    Check -->|PASS| Quantity["Observed<br/>quantity"]
    Quantity -->|confirms value| Cart["Single add<br/>to cart"]
```

<details>
<summary><strong>Legend — availability and quantity before mutation</strong></summary>

- Settled UI supplies the verdict; a disabled input alone does not prove out-of-stock status.
- The product checkpoint is published before the continuation decision; FAIL retains standard collapsible comparisons.
- Between the checkpoint and Fill, the snapshot is reread; a stock change stops the mutation.
- Checking the observed value stops the click if the application adjusts the quantity.
- `ShopProductQuantityComponentTest` probes delayed loading, exhausted stock, deadline, adjusted value, and lost stock.
- Components use `ShopComponentTest` and `AuditedAssertions`; the selected Reporting library supplies shared rendering.

</details>

### Supported overrides

The loader exposes only the overrides below; other values are changed in the
module YAML. Process properties do not replace the channel annotations on E2E
classes.

<details>
<summary>Accepted system properties and environment variables</summary>

| System property | Environment variable | Controlled value |
|---|---|---|
| `atf.practice.base-url` | — | UI host |
| `atf.practice.account-file` | `ATF_PRACTICE_ACCOUNT_FILE` | local account fixture, restricted to `src/test/resources` |
| `atf.practice.product-name` | — | product selected by name |
| `atf.practice.product-path` | — | exact route or `auto` |
| `atf.practice.validation-profile` | — | `ui-only` or `ui-api` for the configured harness |
| `atf.practice.config` | module YAML | explicit alternate YAML file; missing file fails, with no fallback to the default fixture |
| `atf.practice.api-evidence-checkpoints` | — | CSV list of API checkpoints |
| `atf.practice.api-endpoint` | — | API host |
| `atf.practice.api-mode` | — | API transport mode |
| `atf.practice.api-precondition` | — | standalone API precondition |
| `atf.practice.ui-report-directory` | — | UI report directory |
| `atf.practice.api-report-directory` | — | API report directory |
| `atf.practice.authenticated-e2e` | — | explicit activation of the authenticated fixture for consumers that require it |

</details>

</details>

### Causal confirmation of add-to-cart

`ShopProductPage` composes `ShopCartAdditionConfirmation` with the API origin
from journey configuration. The observer is armed before the single click;
the request owns confirmation, while the toast is diagnostic only.

| Criterion | Required evidence |
|---|---|
| Ownership | POST started after arming, to the `/carts/{id}` resource on the configured origin |
| Intent | `product_id` from the opened product and the observed/configured quantity match the payload |
| Acceptance | 2xx response from the same Request object, within the click and postcondition deadline |
| Rejection | stale/unrelated response, mismatched payload, HTTP/network error, or missing response does not confirm the mutation |

- `clickAndAwait` records activation and confirmation within the same budget;
  it does not repeat the click or POST, even when read-only retry is enabled.
- After acceptance, the cart is read: product, quantity, and totals are
  validated independently before checkout. An accepted response does not replace this gate.
- `ShopCartAcknowledgementComponentTest` covers normal/short/absent toasts,
  ownership, and rejections. Existing quantity probes retain their assertions.

## Changes and maintenance

- Product or checkout changes start in Shop configuration/fixtures; route,
  selector, or screen contract changes start with the dedicated owner in `src/main`.
- Add deterministic variations to component/API component tests; live API stays
  opt-in, and E2E remains for wiring and the real browser effect.
- `ShopApiEndpointMatrixTest` retains shared transport invariants, while
  `ShopApiContractVariantTest` checks distinct semantic forms and results; unit/component
  ownership and suites are documented above.
- Generic Playwright, reporting, console, or TestKit changes belong in the
  respective ATF owner, not in a local Practice Shop fork.
- A stable contract belongs here; the feedback register keeps only open gaps
  and their closure criteria.

For cross-cutting test and code conventions, see the
[ATF code best practices](../../../docs/practices/README_Atf_CodeBestPractices.md); they are
not copied here as parallel rules.

## Owner documentation

- [ATF architecture](../../../docs/architecture/ATF_Architecture.md) — module boundaries and ownership;
- [ATF testing guide](../../../docs/execution/ATF_Testing_Guide.md) — verification levels and canonical path;
- [Annotation contract](../../../docs/execution/ATF_Test_Infrastructure_Annotations.md) — declarations for level, channel, fixture, and output;
- [Capture contract](../../../docs/reporting/ATF_Evidence_Capture_Contract.md) — generic axes for flow, actions, and screenshots;
- [Core library guide](../../../docs/architecture/ATF_Core_Consumer.md) — neutral contracts and transport;
- [Console library guide](../../../lib/README.Console.md) — diagnostic policy and report path display;
- [`atf-ui`](../../../atf-ui/README.md) — browser, locator, and inspector contracts;
- [`atf-reporting`](../../../docs/reporting/ATF_Reporting_Library_Atlas.md) — report model and rendering;
- [`atf-test-kit`](../../../lib/README.TestKit.md#scope-and-integration) — annotations and test selection;
- [Documentation best practices](../../../docs/practices/README_Atf_DocumentationBestPractices.md) — structure and README governance;
- [Feedback register](../../../docs/feedback/README.md) — active gaps only.

### Business failure acceptance

[ShopBusinessFailureAcceptance](../../src/test/atf/shop/tests/e2e/failures/ShopBusinessFailureAcceptance.java)
explicitly launches JUnit E2E fixtures for Account, Cart, and Purchase in UI
and UI_API. Canonical business suites retain their selections and expectations.

| Area | Fault after real setup | Verified stop |
|---|---|---|
| Account | account heading becomes invisible | page contract fails; add or checkout does not start |
| Cart | observed line total becomes `0.01` | quantity and product remain real; the total gate stops order placement |
| Purchase | invoice token is replaced after confirmation | terminal message remains visible; the invoice oracle rejects incomplete success |

CLI requires `-Datf.business.failures.live.enabled=true` and Shop E2E opt-in.
The `individual`, `suite`, and `all` modes use
`-Datf.business.probe.root=<reactor TMP>` for evidence; optional selection
`-Datf.business.probe.case=AccountUi` also accepts `AccountApi`, `CartUi`,
`CartApi`, `PurchaseUi`, `PurchaseApi`; the filter affects individual launches,
while the suite remains complete.

- Negative cases remain FAIL in JUnit/Extent; acceptance requires the exact
  cause, single injection, counted requests, and the original capture with the fixture marker.
- The next healthy story runs in the opposite profile and a fresh context.
  The fixture suite shares the report and scoped account reference, not the browser.
- Shop releases account references when the owner closes; it does not delete
  borrowed accounts. This policy is not replaced by deleting the AutoEx account.
- Local components probe injection only; external execution and report audit
  remain distinct tests, without mutation retry or an increased timeout.

The CLI associates each invocation with its owner, scenario, and phase in the
HTML, then checks the verdict, checkpoint, cause, and each original capture.

| Evidence | Criterion |
|---|---|
| Captures | Cart/Purchase: rejected checkpoint and later diagnostic; Account/AfterSetup: failure without intervening business actions |
| Ownership | distinct color marker; a sibling's capture is rejected |
| Consistency | Tests/Fails/Overview retain JUnit totals and the healthy neighbor without an inherited cause |

<details>
<summary><strong>Details — controlled degradations and audit without the application</strong></summary>

Negative controls remove or reassign one capture, change a verdict, remove the
cause, and contaminate the healthy neighbor. They mutate only the DOM in the
audit browser, preserving the saved artifact and business requests. The report
is loaded through a locally intercepted route, with no external request.

`artifact-expectations.json` retains execution observations before the HTML
audit. `audit <artifact-expectations.json>` mode rechecks the existing report
without E2E opt-in and without new registration. The neutral launch/collection
part uses [ScopedAcceptanceRun](../../../lib/README.TestKit.md#scope-and-integration);
the launcher and oracle remain with the consumer, in test scope.

</details>

### Shared support boundary

UI/UI_API isolation has a [proof through the real E2E harness](../../src/test/atf/shop/tests/component/reporting/ShopEvidenceProfileIsolationComponentTest.java),
with loopback HTTP 500/200 and a real browser. Individual failure and failure
followed by success in the opposite profile retain the cause, capture, and one
HTML report per launch.
Verdict markers are checked in markup, without scripts/styles, according to the
  [shared test rule](../../../docs/execution/ATF_Testing_Guide.md#consumer-component-audit).

| Axis | Verified contract |
|---|---|
| browser and state | each invocation starts on `about:blank`; localStorage from the previous scenario is absent |
| evidence and result | UI_API retains the inspector; UI does not inherit it, and the healthy scenario remains PASS after its neighbor fails |
| executed operations | server counter records one GET per invocation; failure does not authorize replay |
| configurable capture | main factory passes the configured API origin to response capture; UI_API requires the real exchange, while UI requires zero journal exchanges; delivery required by gates is not automatically moved to request-finished |
| shared report | selected scenarios appear in one HTML report, with aggregated System configurations and inspectable failed comparison |

This test checks the adapter's local boundary. Registration, billing, payment,
and business suite isolation still require execution of real scenarios; the
canonical selection is not reduced based on similarity between the two profiles.

`ShopBrowserRuntime.open` keeps acquisition in main and transfers resources
only after full assembly. On failure after opening the browser, it is closed
once; the original cause remains primary, and a distinct cleanup error is suppressed.

- The factory seam is package-private, for inducing failures at different stages;
  the public API, configuration, and sink remain the same.
- [ShopBrowserAcquisitionComponentTest](../../src/test/atf/shop/runtime/ShopBrowserAcquisitionComponentTest.java)
  uses the real browser and native close event, including failure after the journal is attached.

- On success, the caller owns the browser; the factory does not close it implicitly.
- Repeating the same throwable does not cause self-suppression, and an `Error`
  is not replaced by a later cleanup error.

| Owner | Contains |
|---|---|
| Shop `src/main` | pages, flows, payloads, Shop capture/policy, and terminal `ShopPurchaseConfirmation` validation; no JUnit/Test Kit |
| Shop `src/test` | Shop-specific business tests, fixtures, and JUnit/report adapters |
| `atf-test-kit` | neutral lifecycle; receives no browser, Reporting, or business logic |
| atf-ui / Shop and AutoEx consumer tests | neutral screen audit / local report integration checks |

### Shop support refactoring target

The goal is less auxiliary test code, not moving the entire harness into
main. The source sets in the table above describe the current implementation.

- Account scope and the two runtime factories have the owners described above;
  we do not widen the Kit dependency as a shortcut for other moves.
- Checkpoint publisher and stage inputs are separate; each Catalog/Checkout
  observation becomes an immutable checkpoint, published before the gate. The
  context retains composition of shared Page/action/API/locator/validation
  resources; we do not extract per-click wrappers.
- One complete journey remains shared for step-based UI, compact UI with a
  final screenshot, and UI+API; YAML configuration now supplies flow and action
  details separately.
- The three gates remain complete until equivalence tests are proven; screenshot
  policy does not justify a second business story.

The [business acceptance contract](../../../docs/execution/ATF_Testing_Guide.md#individual-and-suite-business-acceptance)
describes the required evidence and separate review before reducing the selection.

The catalog/checkout stages in `ShopPurchaseFlow` are implemented; separating
business → UI flow → composed actions → Playwright remains a design target.
The [testing guide](../../../docs/execution/ATF_Testing_Guide.md#separating-business-flows-ui-flows-and-validations)
defines the boundaries and component proof for the first increment.

## Quick check

| Decision | Source and limit |
|---|---|
| Selection and verification of order evidence | [owner source](../../src/main/atf/shop/support/api/ShopApiNetworkJournal.java); test: [ShopOrderEvidenceComponentTest](../../src/test/atf/shop/tests/component/api/ShopOrderEvidenceComponentTest.java) |
| Dependencies and source sets | [POM](../../pom.xml); declared scope is authoritative for integration |
| What this test does not prove | A capture received after the marker alone does not prove that the current request started after it. |

<details>
<summary><strong>Command for the local test</strong></summary>

Run from the root of an [external staging area](../../../docs/execution/ATF_Build_And_Execution_Safety.md), with JDK 21 and Maven.

```powershell
mvn -B -pl atf-test-practice-shop -am "-Dtest=ShopOrderEvidenceComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

The command selects the named test and builds its dependencies; it does not
claim that the entire module passed. A capture received after the marker alone
does not prove that the current request started after it.

</details>

<a id="isolated-ui-execution"></a>
## Isolated UI execution

[ShopIsolatedUiLauncher](../../src/test/atf/shop/tests/support/worker/ShopIsolatedUiLauncher.java) runs the complete selected JUnit suite
or no-argument method in the [contained worker](../../../atf-ui/src/main/java/atf/ui/worker/README.md).
The canonical E2E suite remains the default; its selectors, shared state and
extensions are unchanged.

External journeys still require explicit
`-Datf.practice.shop.e2e.enabled=true`. Disabled, empty, skipped-only and failed selections cannot pass.

```powershell
mvn -pl atf-test-practice-shop -am -Pisolated-ui -DskipTests "-Datf.ui.selection=atf.shop.tests.component.geometry.ShopPointerGeometryComponentTest#anOverlayCannotBeBypassedToMakeGeometryPass" verify
```

- The example uses an existing local browser component. Provision the browser
  first; `atf.ui.playwright.executablePath` selects an installed executable.
- Maven forwards the selection, isolation settings, consumer config, E2E opt-in
  and browser path. Java main additionally accepts the host's ATF overrides.
- IntelliJ uses this main class with the module test classpath and working
  directory. Ordinary direct JUnit launches remain inline.

| Artifact | Owner and meaning |
|---|---|
| `target/isolated-ui/worker-<run>/worker-boundary_<timestamp>.html` | Host; expandable completion assertion and failure cause facts. |
| Existing detailed consumer report | Worker; original configured destination, actual test steps and application verdicts. |

The host does not claim successful test-body steps after a timeout. Defaults
are 90 seconds per initialization, 1,200 seconds for the complete task and up
to 10 seconds for process-group release.
