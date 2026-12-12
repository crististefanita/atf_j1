# Shop — API contracts

## At a glance

Requests, independent expected values, correlation and API acceptance.

[Module overview](../../README.md) · [Documentation index](../README.md)

## Catalog BE policy

`practiceShop.recovery` is OFF by default, with an empty allowlist and passive
capture OFF. The only initial semantic operation is `catalog-readiness`, mapped
by `ShopBackendRecovery` in main to GET `/products`.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Yaml["YAML +<br/>annotation"] -->|restricts| Adapter["Adapter"]
    Adapter -->|classifies| Scope["UI scope"]
    Scope -->|publishes| Evidence["INFO decision"]
```

<details>
<summary><strong>Legend — opt-in and explicit use</strong></summary>

- The Shop schema remains flat: `practiceShop.browser` is the engine name, and recovery is a separate block.
- The JUnit extension applies `AtfUiRecoveryResolver` before resources are acquired. The annotation can narrow the policy without enabling YAML OFF or adding routes.
- `context.backendRecovery(actions)` provides the controller; `begin(CATALOG_READINESS)` precedes the single action, then `await` receives only a read-only DOM proof. Opening the run does not add retries to journeys.
- The scope and listeners close before the browser, including on failure. Signup, account creation, cart, checkout, payment, and cleanup are not retried.
- The context keeps one controller and the same recorder; a second acquisition cannot create another deadline owner for the same invocation.
- The BE signal contains metadata only, independent of UI/UI_API presentation; UI-only does not enable extra API calls or API preconditions.
- Published decisions are INFO: policy, source, budget, attempt, reason, receipt, and separate timings. A published FAIL does not become PASS.

| In diagram | Full meaning |
|---|---|
| Adapter | Shop adapter in main |
| UI scope | UI scope before the action |
| INFO decision | INFO observations in the UI sequence |
| classifies | classifies the read |
| publishes | records the decision |

</details>

<details>
<summary><strong>Example recovery block and verification</strong></summary>

Insert the example under `practiceShop.recovery`, without changing the engine.
The values below are an explicit opt-in for the catalog in this document.

```yaml
recovery:
  enabled: true
  profile: read-only
  operations: [catalog-readiness]
  maxAttempts: 4
  totalTimeout: PT5S
  backoff: PT0.1S
  captureBackendSignals: true
```

`ShopBackendRecoveryComponentTest` checks loading, annotation restrictions,
delayed catalog response, exhaustion, and missing capture. Writes through GET
and unknown operations are rejected before the browser starts.

Assertions for these components remain in the standard `Component assertions`
step, collapsed by default, with redaction before the configured limit, 240
characters by default. The consumer-owned
[ShopRecoveryReportObservation](../../src/test/atf/shop/tests/support/reporting/ShopRecoveryReportObservation.java)
projects each typed `UiRecoveryTrace` beside its matching INFO action record.
`Operation` shows `catalog-readiness`; `Event` separately shows
`Backend observation #N`. Decision, reason, signal, three measured `Duration`
values, policy, and INFO result stay in attempt order. Timing uses the typed
values and does not parse the action's display text.

`ShopExtentTestExtension` publishes this observation through Test Kit K3
phase observations and Reporting J26. In the rendered component result,
`TEST BODY` contains separate expandable `Component assertions` and INFO
recovery-trace steps. The normal assertions, verdict, and test count remain
intact.
The synthetic Playwright probe checks the action-table target and its
collapsed local disclosure. The opt-in
`ShopRecoveryActualReportAcceptanceTest` opens an actual suite report and
checks its owner, expands the component result and `TEST BODY`, expands the
standard assertion step, and independently checks the recovery disclosure
after `Expand all nodes`. It verifies complete recovered and exhausted traces,
semantic operation, event label, ISO-8601 timings, INFO results, and body/URL
redaction. It saves a viewport capture under `target`. The acceptance contract is in
[ShopRecoveryActualReportAcceptanceTest](../../src/test/atf/shop/tests/component/recovery/ShopRecoveryActualReportAcceptanceTest.java).

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Trace["Trace and<br/>INFO action"] -->|maps| Projection["Recovery<br/>projection"]
    Projection -->|publishes| Phase["Lifecycle<br/>adapter"]
    Assertions["Component<br/>assertions"] -->|joins| Phase
    Phase -->|renders| Html["Extent HTML"]
    Acceptance["Browser<br/>acceptance"] -->|opens| Html
```
<details>
<summary><strong>Legend — recovery-report flow</strong></summary>

- The consumer maps typed attempts locally; K3 publishes the separate assertion and trace steps in `TEST BODY`, Reporting renders HTML, and opt-in acceptance opens that artifact.

</details>

Generate a suite report and run actual-report acceptance in separate fresh
staging areas, as required by the [build procedure](../../../docs/execution/ATF_Build_And_Execution_Safety.md):

```powershell
mvn -B -ntp -pl atf-test-practice-shop -am "-Dtest=ShopBackendRecoveryComponentTest" "-Datf.practice.api-report-directory=target/recovery-suite-report" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-practice-shop -am "-Dtest=ShopRecoveryActualReportAcceptanceTest" "-Datf.shop.recovery.actual-report=<configured-report-file>" "-Datf.practice.api-report-directory=target/recovery-report-acceptance" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

The acceptance test is inactive when `atf.shop.recovery.actual-report` is not
set. This verifies a Maven-generated component report; it does not claim an
IntelliJ-launched report check or public-site E2E acceptance.

</details>

The deadline, rejections, and limits are in [UI](../../../atf-ui/README.md#backend-recovery-through-passive-observation).

## Quick verification

<a id="shop-offline-selection"></a>

### Run offline Shop components

From the reactor root, run `ShopComponentSuite` for local contracts. Its fixtures require no Shop account. Prepare the [browser runtime](../execution/README.md#isolated-ui-execution) for the components that drive a local browser.

<details>
<summary><strong>Maven command</strong></summary>

```text
mvn -pl atf-test-practice-shop -am "-Dtest=ShopComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

<details>
<summary><strong>Details — quick verification</strong></summary>

The commands below run the suites defined in `src/test`; `-am` also builds the
ATF modules on which the consumer depends.

`ShopComponentSuite` is the fast aggregate gate: it includes consumer support,
`unit` and `component` API contracts, and evidence, but excludes E2E journeys
and live integration. Capture and HTTP fidelity contracts are in
`atf.shop.tests.api.network`, already selected by the suite. Focused diagnosis
selects concrete classes without parallel suites.

| Source set / package | Responsibility |
|---|---|
| main `atf.shop.support.api` | journal, selection, validations, and mapping used by the UI+API runtime and publisher |
| test `atf.shop.tests.api.network` | journal and method fidelity contracts; local fixtures are separate from tests |

- Capture: observations enter through `UiNetworkInspector.capture` and the
  public subscription; the recorder and internal service alias remain encapsulated.
- Conversion: `ShopApiEvidenceMapper` accepts observed values and Core
  executions without owning capture or selection.
- Query: the inspector redacts it before subscription; the converter test
  separately retains the path and decoding of the received value.
- Fixtures: no network; reports declare the controlled provenance.

Consumer architecture governance runs separately in `atf-tests`, through
`ConsumerModuleArchitectureGovernanceTest`; it is no longer a business test
selected by `ShopComponentSuite`. `ConsumerSuiteCoverageGovernanceTest` requires
each executable class to belong to exactly one primary suite.

API unit contracts, without a client or transport:

```text
mvn -pl atf-test-practice-shop -am "-Dtest=ShopApiRoutesTest,ShopApiRequestFactoryTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

### API test boundary

The table describes the selection and exercised contract; behavioral proof
comes from the actual run, with the sources and profile used at that time.

| Test | Exercised contract | Does not prove |
|---|---|---|
| `ShopComponentSuite` | all local business and adapter contracts, including unit/component and package-private support | behavior of the real service |
| `ShopE2eSuite` | all retained UI variants, with purchase through order and invoice confirmation | does not replace direct API contracts |
| `ShopApiLiveSuite` | `ShopStandaloneApiReportTest`, with the existing authenticated opt-in | does not enter the local gate |
| `ShopStandaloneApiReportTest` | login, catalog, response filtering/sorting, mutations/read-back on an isolated cart, address/payment over live HTTP | final invoice, permanent fixture validity, or UI session authentication |

`ShopUiNetworkSettlementComponentTest` checks only Shop read-back selection
after the cursor, observed quantity/product, and missing evidence at timeout.
The fixture supplies observations; it does not execute a mutation or prove no-replay.

Generic compaction has a [UI test](../../../atf-ui/src/test/java/atf/ui/network/UiNetworkPresentationStreamComponentTest.java).
Single activation is checked at the [real Shop port](../../src/test/atf/shop/tests/component/cart/ShopCartAcknowledgementComponentTest.java),
using browser/request counters and rejection of stale, foreign, or failed responses.

### Correlating payment and cart with the current observation

The journey captures `sequenceMarker()` before the payment check and before
adding the product to the cart. The journal selects the latest eligible capture
after the marker, then `ShopApiAssertions` evaluates the status and JSON. A
400/500 response remains the current evidence, even when the body resembles success.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Marker["Capture marker"] -->|precedes| Action["One UI click"]
    Action -->|produces| Observed["Observed<br/>response"]
    Observed -->|selects| Current["Method +<br/>route + order"]
    Current -->|evaluates| Verdict["API validation"]
    Verdict -->|publishes| Report["Auditable<br/>checkpoint"]
```

<details>
<summary><strong>Legend — selection, validation, and missing responses</strong></summary>

- Correlation uses capture order in the same browser session. Payment requires `POST /payment/check` after the marker and retains the selected sequence in `API trace`, together with the event ID from the evidence.
- Payment passes only with the expected method, HTTP 200, success JSON, and the correct content type. An already visible UI message is evaluated separately from the API.
- In the active API checkpoint, payment capture is awaited passively within the page timeout, even when old UI text is already visible. Expiry produces FAIL comparisons for missing current evidence.
- For the cart, the marker is passed explicitly from the catalog stage to the checkout stage. The add must contain exactly the selected product; the read belongs to the same resource and must be captured after the latest selected add.
- The add and read HTTP statuses are checked after selection. A read before the latest add or one for a different cart does not confirm the operation.
- Missing current capture clears the checkpoint's old selection. Missing comparisons appear as FAIL in API validation; only observed exchanges are published, retaining the add when only the read is missing.
- Overloads without a marker remain for compatibility with existing callers. The journey uses the explicit-marker variants; `UI_ONLY` keeps API checkpoints disabled.
- The existing UI action runs once. Selection, validation, and publication are passive and do not repeat payment, add, or read.

</details>

<details>
<summary><strong>Details — selection, validation, and missing responses</strong></summary>

- Assertion values retain full redaction before the configured limit, 240 characters by default including the ellipsis, in Tests, Fails, and after expansion.

</details>

`ShopCurrentOperationEvidenceComponentTest` checks the journal through the
inspector's public subscription. `ShopCheckoutPaymentCorrelationComponentTest`
exercises the checkout adapter, a real click, and loopback HTTP, including old
successful UI, a 500 response, and no new request; the negative report retains
the FAIL verdict.

### Independent total and invoice validation

`ShopOrderExpectation` retains the unit price read from the product page and
the configured quantity before adding the item to the cart. The same immutable
snapshot reaches checkout and order response validation.

- Calculation is exact: `BigDecimal`, price × quantity, with no `double`,
  tolerance, implicit rounding, assumed taxes, or currency conversion. The
  current UI displays `$`; the `unit-price` element separately exposes the decimal value.
- The cart compares unit price, line total, and cart total with the snapshot,
  alongside product/quantity. A difference is published and stops checkout.
- The API requires a numeric `total` equal to the expected sum, and textual ID
  and invoice values. UI confirmation must contain exactly one complete invoice
  token equal to the one created by the server; `INV-12` does not match `INV-123`,
  a suffix, or multiple invoices.

Expected/actual rows retain the configured budget after redaction. UI-only
checks cart amounts without fabricating API evidence; UI+API adds the same
comparison for guest or authenticated orders and retains the existing causal window.

`ShopOrderValidationComponentTest` covers monetary and identity differences,
invalid types/fields, and differences after preview.
`ShopCheckoutOrderCorrelationComponentTest` uses a browser and loopback HTTP:
snapshot before payment, rejection before checkout, a single Confirm, and the
API verdict projected into the checkpoint.

### Current order proof

`ShopApiNetworkJournal.orderCreated()` selects the latest `ORDER_CREATE` observation
whose request started after the marker before Confirm, in the same scope,
for `POST /invoices/guest` or `POST /invoices`.
Status and body are evaluated after selection; they do not filter out the
current candidate.

| Current window | Selection and verdict | Publication |
|---|---|---|
| 201 followed by 500 | latest 500, including a success-shaped body; FAIL | status, body, and trace from the same capture |
| Checkpoint evaluated earlier, then 500 | new capture replaces the old selection | current event ID, without borrowing a 201 |
| No capture after marker | empty selection; all five comparisons remain FAIL | API correlations without a fabricated request/response |
| Observed request fails before response | capture remains selected, with `Unavailable` and the transport cause | does not invent HTTP 0/200 or JSON |
| Different method/route or capture before marker | does not replace the current eligible operation | traffic remains in the journal, not attributed to the order |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Fence["Confirm marker"] -->|delimits| Window["Eligible<br/>observations"]
    Window -->|selects latest| Capture["Current capture"]
    Window -->|no capture| Empty["Empty selection"]
    Capture -->|replaces| Selection["ORDER checkpoint"]
    Empty -->|clears| Selection
    Selection -->|evaluates| Checks["Comparisons"]
    Checks -->|publishes| Report["Extent /<br/>fallback"]
```

<details>
<summary><strong>Legend — current selection before evaluation</strong></summary>

- The journal reuses the operation selector and `storeObserved`; an empty list clears only the ORDER selection.
- `requestMarker()` delimits request starts; an old request that completes later remains only in raw history.
- Missing identity or identity from another scope does not satisfy ORDER. Both Page and inspector adapters keep the same rule.
- `sequenceMarker()` reads the receipt counter after the passive barrier and saves the typed fence under the same returned key; pending captures enter the snapshot. Raw receipt, registration, and payment retain their numeric semantics.
- Two reads with the same receipt and fence are idempotent. If a request with no response starts between them, the same number cannot represent two windows: the numeric association becomes ambiguous and ORDER rejects it without silent overwrite.
- The Confirm flow uses typed `requestMarker()`, independent of legacy collisions. `ShopLegacyMarkerComponentTest` probes the snapshot, idempotence, and collision rejection through the Page and inspector adapters.
- Trace, order, and capture identity are retained; raw history and sibling checkpoints are not deleted.
- `ShopApiAssertions` evaluates the same capture; `ShopApiValidationResult.order` retains missing checks as assertions, without an invented exchange.

</details>

<details>
<summary><strong>Details — current selection before evaluation</strong></summary>

- Correlation without an API invoice retains an explicit expected value and separates missing API evidence from the UI value; total uses the independent oracle.

- UI may display an old successful invoice; this does not turn a 500 or missing API evidence into PASS.

- `awaitOrderCreated` passively awaits capture within the Page timeout, even when UI already shows the old confirmation.

- If UI throws, an already observed capture is bound before propagating the same cause; secondary errors remain suppressed.

- Selection and publication do not resend Confirm, retrieve the order through another transport, or change the timeout.

- `UI_ONLY` keeps the API channel disabled; report values are subject to the redaction and 240-character preview limits.

</details>

- `ShopOrderEvidenceComponentTest`: selection and missing capture;
- `ShopOrderEvidenceSelectionComponentTest`: success-shaped body with status
  500, prior cache, missing capture, transport, and scenario isolation;
- `ShopCheckoutOrderCorrelationComponentTest`: one Confirm in the browser,
  loopback HTTP, and checkpoint projection into Extent/fallback, including Fails and backlink.

The 201→500 window uses controlled observations; it does not claim two HTTP
responses for one POST. The adapter test seeds the old capture in the fixture
before the marker and executes one current request; a pre-HTTP failure does not
reach the server.

`ShopRequestStartComponentTest` keeps a prior POST in flight and probes the
current request as absent/201/500 for both routes and adapters, with one Confirm
and no additional dispatch. The old response does not prove the current order;
unknown or foreign identity is explicitly rejected.

### API failure with partial history

`ShopApiRunReport` consumes the Core snapshot through `ShopApiEvidenceMapper`
in main. The failed request receives typed history before report finalization,
preserving the primary cause and other observed exchanges.

- The last response from another attempt does not become the terminal response.
  A timeout or failed transport does not receive HTTP 0 or an invented body.
- Cancellation during backoff retains completed calls and the planned retry,
  without another dispatch. Publication does not rerun the business operation.
- `ShopTerminalExecutionComponentTest` checks the adapter in Extent/fallback;
  `ShopApiBusinessRunComponentTest` retains success/FAIL and cleanup probes.
- Component assertions remain in the standard collapsed step, with redaction
  before the 240-character limit. Controlled transport remains distinct from a live verdict.

The producer and availability are in [Core library guide](../../../docs/architecture/ATF_Core_Consumer.md),
and rendering is in [Reporting](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#api-exchange-and-identity).

### Why the API report differs from the UI report

API and UI use the same Extent settings and redaction; evidence and resource
ownership differ. `ShopApiBusinessRun` in main receives typed inputs, the client
factory, and the audit factory.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px","actorFontSize":"15px","messageFontSize":"12px","noteFontSize":"12px"},"themeCSS":".actor { font-size: 15px !important; } .messageText, .labelText, .loopText, .noteText { font-size: 12px !important; }","sequence":{"actorFontSize":15,"messageFontSize":12,"noteFontSize":12,"width":120,"height":42,"actorMargin":40,"messageMargin":24,"mirrorActors":false,"wrap":true,"wrapPadding":6}}}%%
sequenceDiagram
    participant Test as Test API Shop
    participant Run as Runtime main
    participant Audit as Audit per run
    participant API as HTTP service
    Test->>Run: inputs and oracle
    Run->>Audit: opens before client
    Run->>API: login and business flow
    alt HTTP response received
        API-->>Run: observed exchange
        Run->>Audit: retains exchange and validations
    else transport without response
        Run->>Audit: retains request and original cause
    end
    Run->>Run: closes cart and client
    Run->>Audit: publishes on completion, including failure
    Audit-->>Test: PASS or FAIL artifact
```

<details>
<summary><strong>Legend — publication after success or failure</strong></summary>

- The audit exists before the client, credential loading, and first request; it also retains exchanges received before a catalog/cart/checkout failure.
- Rejected HTTP login produces an exchange and FAIL validation; no response produces the known request and a diagnostic, without an invented response status or body.
- The business observation of login distinguishes an empty body, uncaptured body, and received JSON; it does not automatically attribute a Playwright limitation to a rejected HTTP response.
- Collection performs no reporting I/O during cleanup; publication occurs after API resources close, and secondary errors remain `suppressed`.
- Report initialization/publication failure remains an infrastructure error; no valid artifact is declared if atomic publication fails.
- `ShopApiBusinessRunComponentTest` probes success, 401 with/without a body, login/cart timeout, invalid catalog, business contract FAIL, cleanup, and publication errors.

</details>

- UI: `ShopE2eTestSupport` shares `UiExtentReportSession`, including actions and screenshots.
- SETUP and TEST BODY use explicit monotonic timing through
  `UiPhase.measureExecution()`; screenshots and evidence publication remain
  separate. Incomplete setup does not create a TEST BODY; HTML flush and browser
  release remain outside execution, according to the
  [Reporting contract](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#timing-measured-by-the-caller).
- API: `ShopApiLiveSuite` selects `ShopStandaloneApiReportTest`; the test keeps
  the oracle and opt-in, while the main runtime owns execution and the artifact.
- `reports.api` sets the directory; the filename uses prefix
  `api-atf-practice-shop-standalone_`. Individually launched classes retain the same lifecycle.
- Controlled transport is classified as component/acceptance; it does not certify a live PASS.

Tests marked `@ShopComponentTest` publish one Extent report per owner in the
`component` subdirectory of `reports.api`. An individual class has one report;
`ShopComponentSuite` declares `suite` scope and groups classes in one artifact.

- Audit, scenario, and verdict remain per invocation; parameterized cases with
  the same display name are not deduplicated. Two launches do not reuse a closed session.
- The configuration and metadata factory is in main; Kit owns the scope, while
  Reporting owns the session and publication on its thread.
- `@AtfReportPath` on a participant can enable one notification after the
  shared artifact is published; the policy neither enables nor disables audit.
- `ShopComponentReportScopeComponentTest` probes method, class, suite,
  parameterization, repeated launches, parallelism, and lifecycle failures.

The location notification is independent of HTML generation.

| Owner | Policy and publication |
|---|---|
| Component class | explicit `@AtfReportPath`; `ShopExtentTestExtension` connects the final event, including FAIL/abort and lifecycle failure |
| E2E | direct declaration `@AtfReportPath(AtfReportPath.Policy.DISABLED)` overrides the `@WithE2eHarness` default, retaining the infrastructure |
| Shared report | any active owner requests one final notification |
| YAML | `reporting.console.enabled: false` suppresses the global message |

- `ShopReportPathComponentTest` probes policy, publication before the message,
  parameterized cases, and suite launch.
- Publication fixtures use unique directories under `target`; they do not add
  diagnostic reports beside the suite's primary artifact.
- The declaration belongs to the Jupiter class, including when launching a
  method in IntelliJ; an annotation on `@Suite` does not propagate to selected classes.
- Lifecycle details and the configurable assertion budget, 240 by default,
  remain separate policies.

[Audit observations](../../src/test/atf/shop/tests/component/evidence/ShopAuditObservationsTest.java)
receive a captured request and an explicit verdict when the HTTP response is
missing. FAIL and terminal evidence remain in the checkpoint; the `Audit API
exchange` row is not invented. A valid screen does not promote failed transport
to PASS. These local probes use no browser or real external service.

- `ShopCartAcknowledgementFixture` prepares the first bounded render, then
  measures the 600 ms action. The DOM counter and transport cause distinguish a
  postcondition rejection from a timeout before injection; pointer use and zero
  replay remain required.
- `ShopQuantityFixture` separates navigation/document setup from product
  availability, whose native timeout remains 500 ms. Delayed states are armed
  after preparation; initialization rejection closes resources and preserves the cause.

| Case | Evidence in report |
|---|---|
| Component method | comparisons evaluated through `AuditedAssertions` or `RecordedAssertions`, with operator/name, source where available, expected, actual, and result |
| JUnit lifecycle | `Component assertions` in the phase where checks were evaluated: `SETUP`, `TEST BODY`, or `TEARDOWN` |
| Component timing | phase badge shows the sum of executed callbacks, measured monotonically; tooltip separates snapshot publication; totals do not double-count assertions |
| Business API and E2E | exchanges and API validations, and browser evidence, in their respective nodes |

- The standard step is initially collapsed; redaction precedes truncation, and
  text retains the default 240-character limit including `…`, even after expansion.
- Numeric and boolean comparisons explain the invariant in English.
  `ShopOrderRequestStartComponentTest` distinguishes the old request, single
  activation, and current exchange, including the failed HTTP status, without
  changing the oracle.
- An expected exception produces the expected check; an unconsumed FAIL cannot
  remain JUnit PASS. Abort retains SKIP and the actual reason, with no invented rows.
- The guard rejects PASS without evaluated checks; a failure before the first
  comparison retains its diagnostic. Unit tests remain outside the reporting requirement.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Test["Test"] -->|checks| Kit["Audit Kit"]
    Kit -->|transports| Adapter["Adapter"]
    Adapter -->|maps| Report["Assertion report"]
    Scope["Owner"] -->|owns| Run["Audit run"]
    Run -->|borrows| Report
    Report -->|publishes| Step["Assertions"]
```

<details>
<summary><strong>Legend — Shop component audit</strong></summary>

- Edges show data flow and ownership, not Maven dependencies: Kit does not import Reporting.
- A JUnit handler cannot hide an error already captured by the audit. FAIL/SKIP, cause, and timing remain aligned with the report, individually and through the suite.
- PASS comparisons are not presented as the cause of a later exception; a diagnostic without transport does not fabricate a request or HTTP duration.
- Phase duration includes inherited and parameterized callbacks for the invocation; resource acquisition and publication are excluded. Expansion retains execution time.
- Phase/scenario totals are not the suite wall-clock time; a measured zero is valid. Successful class fixtures are not distributed across scenarios.
- `AssertionAuditRun` closes the shared session at the owner; each invocation receives the configured `reporting.assertionMaxDisplayCharacters` budget from that owner before collection, including values above the default 240. The effective value appears in `Overview → System` under `Assertion preview`.
- Each invocation closes only its own scenario. Two suites have separate owners, even in the same launcher.
- [Kit](../../../lib/README.TestKit.md#scope-and-integration) owns delegation, per-invocation collection, and result reconciliation; the consumer injects redaction and configuration.

| In diagram | Full meaning |
|---|---|
| Test | Shop component test |
| Adapter | Shop adapter |
| Assertion report | AssertionAuditReport |
| Owner | Owner class / suite |
| Assertions | Component assertions |
| checks | checks in full |
| transports | safe rows + phase timing |
| borrows | borrows the session |
| publishes | publishes collapsed |

</details>

<details>
<summary><strong>Details — Shop component audit</strong></summary>

- [Reporting](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#verdict-and-assertions) owns the node, publication lifecycle, and Extent/fallback rendering.

- The final message follows closure by the shared owner; changing the assertion preview does not change the artifact count or path opt-in policy.

- Inherited methods, parameterization, and lifecycle use the same policy; scope is not implicitly propagated to other threads.

</details>

`ShopComponentPhaseTimingComponentTest` checks the real link to Kit/Reporting,
inherited callbacks, identical parameterized titles, and the single report,
both through the suite and when running an individual method.

In the component suite, `ShopApiEndpointMatrixTest` checks shared transport
invariants; `ShopApiContractVariantTest` and `ShopApiScreenFlowTest` add distinct
semantic assertions for payload and data propagation. Route overlap is
intentional when the evidence differs; the matrix does not replace the semantic
test, and no mock fixture is presented as proof of live behavior.

The live contract retains these safeguards:

- filtering checks that each product belongs to the requested category, and
  sorting compares prices numerically, not lexicographically;
- `ShopApiCartScope` in main owns the isolated cart, checks read-back after update and
  remove, and confirms the cart is empty during cleanup; DELETE is not repeated;
- mutating operations have one attempt; cleanup after success and interruption
  has deterministic probes, without fabricating a remote error;
- the authenticated fixture is a precondition, not a permanent guarantee; a
  401 stops the flow, and credentials do not enter documentation or reports.

Interactive audit uses the new artifact produced by the Shop adapter with
controlled transport, without repeating remote mutations to check the renderer.
Compare the UI+API `Request → Response → Execution` schema,
`AUTH PROFILE`/`AUTH TYPE`, redacted JSON, and disclosure state.

Local scrolling, glyph/ARIA, reopening parents, and Fails → Tests are checked
in MCP/ATF Debug. Readability at narrow widths is a Reporting layout contract,
separate from HTTP success and Shop mapping.

### Boundary between Shop tests and the Reporting library

Apply the [shared ownership rule](../../../docs/execution/ATF_Testing_Guide.md#test-owner-business-adapter-or-infrastructure);
the section below defines only Shop-specific examples and boundaries. The owner
is determined by the asserted invariant, not by whether the test publishes a report.

| Invariant | Owner and example | Does not move here |
|---|---|---|
| Shop business intent, routes, order, and redaction | Shop; `ShopApiContractReportComponentTest` and `ShopApiCallAuditReportComponentTest` check adapter semantics and exchange association | Extent markup or renderer implementation |
| selected Reporting contract: HTML hierarchy, tables, disclosure, and rendering | library guide describes the contract; Shop verifies its local report adapter | Shop-specific registration/address policy |
| Generic test-only annotations, resolvers, and cleanup utilities | selected Test Kit library JAR | screenshot policy, Shop profile, or browser harness |

Each consumer verifies its request ownership and business mapping against the selected
Reporting library. Shop retains its assertions about intent and distinct `/users/login` calls.

<details>
<summary><strong>Boundary between local and reusable tests</strong></summary>

| Current test | Contract retained by Shop | Shared library contract consumed by J1 |
|---|---|---|
| `ShopApiAuthenticationSchemaTest` | profile/mechanism through the mapper and browser journal; credentials absent from both artifacts | selected Reporting contract describes canonical labels and projection; Shop verifies its local mapping |
| `ShopApiCallAuditReportComponentTest` | intent/status association with the exchange, missing explicit contract, and audit diagnosis | selected Reporting contract describes retry rendering and diagnostic projection |
| `ShopApiBodyRedactionReportTest` | Shop policy for registration/address, malformed body, and actual adapter output | selected Reporting contract describes generic redaction; Shop verifies its actual output |
| `ShopE2eFailureBoundaryTest` | business error remains primary when evidence publication and close fail; secondary errors are suppressed in order | reverse-order closing through `FailureAwareCleanup` is tested directly in Test Kit |
| `ShopScreenshotPolicyTest` | policy mapping and YAML precedence over the legacy option | selected Reporting contract describes provider filtering before capture |

The local retry test checks attempts/history/provenance through the mapper and
Shop's published model, including the initial login contract. The selected
Reporting contract describes the pipeline across Extent, fallback, and UI+API,
including exhausted retry. Cleanup lifecycle and capture filtering are
described by the selected library contract rather than duplicated in Shop.

Tests for intent/status association, JUnit failure, and personal data remain
local: they check adapter invocation and Shop policy, not layout. A neutral
gate cannot replace the safety of the artifact produced by the application.

</details>

Focused diagnosis of components with API exchanges over controlled transport:

```text
mvn -pl atf-test-practice-shop -am "-Dtest=ShopApiClientContractTest,ShopApiContractVariantTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

<a id="shop-browser-selection"></a>

### Run Shop browser journeys

Prepare the [isolated browser runtime](../execution/README.md#isolated-ui-execution). The suite can create a synthetic account on the selected service. The existing-account scenario needs its local fixture.

One guest UI + API journey:

```text
mvn -pl atf-test-practice-shop -am "-Dtest=ShopPurchaseE2eTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.practice.shop.e2e.enabled=true" test
```

All five E2E variants in suite order, with authenticated setup and associated
remote effects:

```text
mvn -pl atf-test-practice-shop -am "-Dtest=ShopE2eSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.practice.shop.e2e.enabled=true" test
```

- `ShopUiOnlySingleFlowPurchaseE2eTest` repeats the guest UI-only journey with a
  different evidence grouping; it is not a new business case.
- The suite retains this variant for now; criteria for reducing its live run are in the
  [business acceptance contract](../../../docs/execution/ATF_Testing_Guide.md#individual-and-suite-business-acceptance).

Authenticated E2E with an existing account requires the local fixture
described above. `ShopNewAccountPurchaseE2eTest` and `ShopE2eSuite` can create
accounts in the external demo; run them only when you accept that remote effect.

Launching an E2E class or suite from IntelliJ opens a browser to the live
application; there is no property opt-in for this execution. For checks without
a browser or mutations to the demo service, launch one of the component suites.
Running `ShopAuthenticatedPurchaseE2eTest` alone requires a local fixture,
while `ShopNewAccountPurchaseE2eTest` performs synthetic remote registration.

To run individually from Maven with an existing account:

```text
mvn -pl atf-test-practice-shop -am "-Dtest=ShopAuthenticatedPurchaseE2eTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

<a id="shop-live-api-selection"></a>

### Run the live Shop API suite

Prepare the [authenticated fixture](../execution/README.md#supported-overrides). This suite contacts the selected Shop service and can change an isolated cart.

<details>
<summary><strong>Maven command</strong></summary>

~~~powershell
mvn -pl atf-test-practice-shop -am "-Dtest=ShopApiLiveSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.practice.authenticated-e2e=true" test
~~~

</details>

| Test | Boundary and effect | Verification criterion |
|---|---|---|
| `ShopStandaloneApiReportTest` | Opt-in through `atf.practice.authenticated-e2e=true` and authenticated fixture in `src/test/resources`; checks sort/filter, update/remove with read-back on an isolated cart and checkout/payment, without a final invoice. | Authenticated `LIVE / HTTP` run, business contracts passed, and cleanup confirmed; a failed login publishes a diagnostic and does not validate later mutations. |
| Unit/component suites | Request, validator, and lifecycle variants with controlled neighbors; no account and no traffic to the external service. | Deterministic; not presented as proof of server semantics. |

Component tests check the runtime, contracts, and artifacts for success,
rejected HTTP, transport without a response, and failed cleanup. The live
authenticated run checks server behavior separately; an auditable 401 report
does not certify a successful flow.

Generic report interaction is tested in
[Reporting library contract](../../../docs/reporting/ATF_Reporting_Library_Atlas.md); business mapping remains in Shop.
API login does not automatically prove UI authentication for the same account.

</details>

## Missing catalog observations

The product assertion projection retains its six named rows when search or detail capture is absent. Missing observations fail their own checks; no synthetic exchange or successful response is invented. [Projection regression](../../src/test/atf/shop/tests/api/unit/exchange/ShopApiAssertionsTest.java) preserves the existing behavior for present captures.
