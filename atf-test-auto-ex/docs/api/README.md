# AutoEx — API contracts

## At a glance

Requests, independent expected values, correlation and API acceptance.

[Module overview](../../README.md) · [Documentation index](../README.md)

## Direct API and the UI/API evidence boundary

<details>
<summary><strong>Contract, owners, and evidence — Direct API and the UI/API evidence boundary</strong></summary>


The public routes are listed in [API List](https://automationexercise.com/api_list).

- The `UI_API` purchase variant observes traffic produced by the browser journey.
- Existing-client self-service prepares the account separately through
  `AutoExApiRequestFactory` before UI login.

The diagram separates the browser flow, offline component contracts, and the
two live API gates; they are not variants of the same test.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-28px); overflow: visible; } .node rect { rx: 6px; ry: 6px; } .edgeLabel [data-id=\"L_Existing_Factory_0\"] foreignObject { transform: translate(0px, -18px); } .edgeLabel [data-id=\"L_ReadOnly_Factory_0\"] foreignObject { transform: translate(0px, -18px); } .edgeLabel [data-id=\"L_AccountApi_Factory_0\"] foreignObject { transform: translate(0px, -18px); } .edgeLabel [data-id=\"L_ReadOnly_ApiReport_0\"] foreignObject { transform: translate(0px, -18px); } .edgeLabel [data-id=\"L_AccountApi_ApiReport_0\"] foreignObject { transform: translate(0px, -18px); }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    E2E["E2E suite"] -->|runs| Journey["Journey"]
    Journey -->|drives| Browser["Browser"]
    Browser -->|visits| Site["Site UI"]
    Browser -.->|UI_API observes| Inspector["Inspector"]
    Inspector -->|feeds| UiReport["E2E report"]
    Components["Components"] -->|verifies offline| Fixtures["Fixtures"]
    Existing["Existing client"] -->|prepares| Factory
    Existing -->|login + delete| Browser
    ReadOnly["Read-only API"] -->|uses| Factory["Request factory"]
    AccountApi["Account API"] -->|uses| Factory
    Factory -->|calls| Api["Live API"]
    ReadOnly -->|publishes| ApiReport["API report"]
    AccountApi -->|publishes| ApiReport
```

<details>
<summary><strong>Legend — choosing the API/UI path</strong></summary>

- `UI_API` observes browser-generated traffic and links it to checkpoints; direct
  account preparation is not attributed to those actions;
- `AutoExComponentSuite` verifies models and adapters using local fixtures,
  without the public service;
- `AutoExApiReadOnlyLiveContractTest` sends direct requests, including `POST`
  for search, but does not create or modify an account;
- `AutoExApiLiveSuite` is separate because it creates and updates a synthetic
  account, then attempts cleanup;
- UI and API reports have separate sessions and directories.
The short labels have the following meanings:

| Diagram label | Full meaning |
|---|---|
| E2E suite | AutoExE2eSuite |
| Journey | Purchase journey |
| Browser | ATF Playwright |
| Site UI | Automation Exercise UI |
| Inspector | network inspector |
| E2E report | shared E2E report |
| Fixtures | fixture contracts |
| Existing client | Existing client E2E |
| Request factory | request factory |
| Read-only API | live read-only API |
| Account API | live API with account |
| API live | Automation Exercise API |
| API report | Extent API report |
| login + delete | UI login and deletion |
| prepares | prepares separately |

</details>

| Surface | Verified behavior | Limit / effect |
|---|---|---|
| Request model | `AutoExApiRoute`, `AutoExApiRequestFactory`, and `AutoExApiAccount` describe routes and typed requests; the account representation redacts sensitive data | verifies request shape, not live service behavior |
| Component contract | the fixture verifies method, route, query/form, representative JSON response, and reported exchange | offline; does not certify the public service or its complete schema |
| Live read-only API | `AutoExApiReadOnlyLiveContractTest`; `GET` products/brands and `POST` product search | requires `-Datf.autoex.api.readonly.live.enabled=true`; does not create or modify accounts |
| Live API with account | `AutoExApiLiveSuite`; positive/negative contracts and synthetic account lifecycle with cleanup | requires `-Datf.autoex.api.live.enabled=true`; external effect, opt-in |
| Direct API report | `AutoExApiContractReportExtension` publishes exchanges and JSON assertions; default `artifacts/reports/api/auto-ex`, override `atf.autoex.api.report-directory`; `@AtfReportPath` publishes the location | component publisher verifies the artifact offline but does not replace live evidence |
| `UI_API` E2E traffic | the catalog precondition is reported separately from the causal window | first-party XHR/fetch, including cart traffic without the `/api/` prefix; scope and completeness are shown in the inspector |

### API failure with partial history

`AutoExApiFailureEvidence` in main converts the Core snapshot into Reporting
evidence. The JUnit extension calls it on failure and preserves class/suite
ownership, the diagnostic, and report closure.

- A 503 followed by a transport error remains one operation with two ordered
  attempts; the second has an unavailable status.
- Publishing does not retry the request or extend live API retries, which retain
  the existing single-attempt policy.
- `AutoExTerminalExecutionComponentTest` verifies the adapter with controlled
  transport in Extent/fallback, without certifying the public service.
- Component assertions remain in the standard collapsed step; the configured
  budget and redaction of the full text before truncation remain required.

The consumed [Core library contract](../../../lib/README.Core.md) defines the
request/response types; the [Reporting library contract](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#api-exchange-and-identity)
describes their report projection.

### Why the API report differs from the UI report

Both suites publish Extent HTML and use shared Extent settings; the session and
evidence depend on the channel:

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-28px); overflow: visible; } .node rect { rx: 6px; ry: 6px; } .edgeLabel [data-id=\"L_UI_UISession_0\"] foreignObject { transform: translate(24px, -18px); } .edgeLabel [data-id=\"L_Config_UISession_0\"] foreignObject { transform: translate(0px, -18px); } .edgeLabel [data-id=\"L_Config_ApiSession_0\"] foreignObject { transform: translate(0px, -18px); }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    UI[UI suite] -->|shares| UISession[UI session]
    UISession -->|publishes| UIReport[One Extent report]
    API[Live API suite] -->|selects| Classes[Opt-in API classes]
    Classes -->|shares within suite| ApiSession[API session]
    ApiSession -->|publishes| ApiReports[One Extent report]
    Config[Shared settings] -->|configures| UISession
    Config -->|configures| ApiSession
```
<details>
<summary><strong>Legend — sessions and evidence</strong></summary>

- the UI session is shared by the suite and publishes browser evidence;
- the API suite explicitly declares `suite` scope; active classes publish
  exchanges and JSON assertions in one session, with separate owners;
- an individually launched API class retains `class` scope and its own report;
- both sessions read shared Reporting settings, but the API does not publish UI
  steps or browser captures.

</details>

- `AutoExRunFactory` owns the UI session; `AutoExApiContractReportExtension`
  owns the direct API report;
- the API extension obtains the session in `BeforeAll` through `TestRunScope`,
  finalizes the phase/scenario in `AfterEach`, and the owner's Store closes the
  session exactly once;
- read-only, mutating, and both retain independent opt-ins; a failure in one class
  remains in the shared artifact without removing the other class's evidence;
- the `AtfReportPathOptIn` aggregator includes each active owner; successive runs
  do not reuse a closed session. `AutoExApiReportScopeComponentTest` verifies
  selection, individual launch, failure, and isolation between launches;
- lifecycle tests use `COMPONENT` metadata and declared mock transport; they do
  not present controlled responses as live HTTP executions;
- the API diagnostic redacts the full message before truncation; the assertion
  display limit is configurable and defaults to 240 characters;
- the default path is `artifacts/reports/api/auto-ex`, and `@AtfReportPath`
  announces the location.

Tests using `@AutoExComponentTest` publish one Extent report per owner:
an individual class has one report, while `AutoExComponentSuite` explicitly
declares `suite` scope and groups classes into a single artifact.

- Audit and scenario remain per method/parameterized invocation; sessions are
  not shared between launches, and Reporting fixtures retain their own artifacts.
- The default directory is `artifacts/reports/component/auto-ex`; the
  `atf.autoex.component.report-directory` override accepts a relative path under
  the reactor through shared Kit validation. The report factory is in the
  consumer's main source set.
- `@AtfReportPath` on a participating class can enable the single notification
  after the shared session is published; without opt-in, the report is generated
  without that notification.
- `AutoExComponentReportScopeComponentTest` verifies method, class, suite,
  parameterization, repeated launches, parallelism, and lifecycle failures.

Location notification is independent of HTML generation.

| Owner | Policy and publishing |
|---|---|
| Component class | explicit `@AtfReportPath`; `AutoExExtentTestExtension` connects the final event, including FAIL/abort and lifecycle failure |
| E2E | `@AutoExE2eTest` enables notification; direct declaration `@AtfReportPath(AtfReportPath.Policy.DISABLED)` allows opt-out |
| Root E2E report | `AutoExRunFactory` includes every class; any active owner requests a single notification, regardless of order and lifecycle messages |
| YAML | `reporting.console.enabled: false` suppresses the global message |

- `AutoExReportPathComponentTest` verifies the policy, parameterizations, and suite.
- Publishing fixtures use unique directories under `target`; they do not add
  diagnostic reports beside the suite's main artifact.
- `AutoExE2eReportPathComponentTest` verifies the real resource with a browser on
  `about:blank`; this check does not certify the public service.
- The policy remains on the Jupiter class when launching a method in IntelliJ;
  the annotation on the `@Suite` launcher does not propagate to selected classes.

| Case | Evidence in the report |
|---|---|
| Component method | comparisons evaluated through `AuditedAssertions` or `RecordedAssertions`, with operator/name, source where available, expected, actual, and result |
| JUnit lifecycle | `Component assertions` in the phase where checks were evaluated: `SETUP`, `TEST BODY`, or `TEARDOWN` |
| Component timing | the phase badge shows the sum of executed callbacks, measured monotonically; the tooltip separates snapshot publishing; totals do not double-count assertions |
| Business API and E2E | exchanges and API validations, and browser evidence, in their respective nodes |

- The standard step is initially collapsed; redaction precedes truncation, and
  text retains the default 240-character limit, including `…`, when expanded.
- Comparisons that display only numbers or booleans have declarative messages in
  English. `AutoExCheckoutUiGateComponentTest` explains the number of checks,
  registered owner, and checkout activation/order without changing the expected value.
- An expected exception produces the expected-exception check; an unconsumed
  FAIL cannot remain JUnit PASS. Abort preserves SKIP and its actual reason,
  without invented rows.
- The guard rejects a PASS without evaluated checks; a failure before the first
  comparison preserves its diagnostic. Unit tests are outside the reporting requirement.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Test["Test"] -->|verifies| Kit["Audit Kit"]
    Kit -->|transports| Adapter["Adapter"]
    Adapter -->|maps| Report["Assertion report"]
    Scope["Owner"] -->|owns| Run["Audit run"]
    Run -->|borrows| Report
    Report -->|publishes| Step["Assertions"]
```

<details>
<summary><strong>Legend — AutoEx component audit</strong></summary>

- Edges show data flow and ownership, not Maven dependencies: Kit does not import Reporting.
- A JUnit handler cannot hide an error already captured by the audit. FAIL/SKIP,
  cause, and timing stay aligned with the report, both individually and in the suite.
- PASS comparisons are not presented as the cause of a later exception;
  diagnostics without transport do not fabricate a request or HTTP duration.
- Phase duration includes inherited and parameterized callbacks for the
  invocation; resource acquisition and publishing are excluded. Expansion
  preserves execution time.
- Phase/scenario sums are not suite wall-clock time; a measured zero remains
  valid. Successful class fixtures are not distributed across scenarios.
- `AssertionAuditRun` closes the shared session at the owner; each invocation
  receives the configured `reporting.assertionMaxDisplayCharacters` budget from
  that owner before collection, including values above the default of 240. The effective
  value appears in `Overview → System`, under `Assertion preview`.
- Each invocation closes only its own scenario. Two suites have separate owners,
  even in the same launcher.
- [Kit](../../../lib/README.TestKit.md#scope-and-integration) owns delegation,
  per-invocation collection, and result reconciliation; the consumer injects
  redaction and configuration.
- [Reporting](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#verdict-and-assertions) owns
  the node, publishing lifecycle, and Extent/fallback rendering.
- Inherited methods, parameterization, and lifecycle use the same policy; scope
  is not implicitly propagated to other threads.
The short labels have the following meanings:

| Diagram label | Full meaning |
|---|---|
| Test | AutoEx component test |
| Adapter | AutoEx adapter |
| Assertion report | AssertionAuditReport |
| Owner | Owner class / suite |
| Assertions | Component assertions |
| verifies | verifies completely |
| transports | safe rows + phase timing |
| borrows | borrows the session |
| publishes | publishes collapsed |

</details>

`AutoExComponentPhaseTimingComponentTest` verifies the real connection to
Kit/Reporting, inherited callbacks, identical parameterized titles, and the
single report, both through the suite and when an individual method is run.

### Catalog search confirmation

`ProductsPage` requests activation through `AutoExCatalogPagePort`; the port does
not expose the browser or API log. The main runtime composes `AutoExCatalogSearch`.

- One native click owns one main-frame GET response. Its origin, path and
  single decoded search parameter must match the configured term; HTTP must be 2xx.
- A fresh parsed document must show the configured first product, with native
  polling inside the original shared action budget. URL-only history changes,
  stale DOM and a separately healthy JSON API cannot certify that click.
- A visible exact queue-full message or unsuccessful HTTP response fails
  explicitly, without spending the remaining budget waiting for a product.
  There is no search replay, recovery GET or timeout increase.
- `Catalog search response` is an INFO action carrying owned method/status/URL,
  navigation count, the awaited gate and observed DOM state. The timed Click
  retains PASS/FAIL; response metadata does not fabricate a business assertion.
- The passive observer uses `UiListenerScope` and detaches on success or failure.
  It ignores XHR/subframes and rejects a second main-frame request in its scope.
- `AutoExSearchReadinessComponentTest` retains delayed product, replaced
  document, wrong-query/product and one-click oracles at the original 700 ms.
  `AutoExSearchResponseComponentTest` adds terminal HTTP/DOM, stale-DOM,
  independent API and transport-failure regressions.
- Both browser fixtures explicitly prepare their initial native viewport in
  the existing 5 s navigation budget before starting the 700 ms action. Decoded
  PNG dimensions, fixture URL and trusted activation remain auditable comparisons.
- Preparation does not grant time to the document produced by Search; that
  transition still shares the original action deadline. The runner inherits the
  SDK-selected Node runtime by default; the [build and execution contract](../../../docs/execution/ATF_Build_And_Execution_Safety.md)
  owns runtime selection and explicit override rules.

The same composition is used in UI and UI+API. The inspector remains passive;
the DOM postcondition does not invent an HTTP response or rewrite a FAIL already published.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Page["ProductsPage"] -->|requests| Port["Page port"]
    Port -->|delegates| Search["Search"]
    Search -->|activates| Click["Single click"]
    Click -->|confirms| Ready["Confirmation"]
```

<details>
<summary><strong>Legend — search responsibilities</strong></summary>

The page object expresses intent, the runtime owns the browser and product
semantics, and UI performs the instrumented action. The UI+API profile observes
the same operation; it does not implement a different search.
The short labels have the following meanings:

| Diagram label | Full meaning |
|---|---|
| Page port | AutoExCatalogPagePort |
| Search | AutoExCatalogSearch |
| Single click | Strict pointer |
| Confirmare | Owned GET 2xx + exact query + fresh DOM + configured first product |
| requests | requests through the port |
| delegates | delegates to main |
| activates | activates once |
| confirms | confirms within the remaining budget |

</details>

### Causal boundary for `UI_API`

The shared diagram for capture, baseline, and publishing is in
[ATF Architecture](../../../docs/architecture/ATF_Architecture.md#ui-traffic-capture-and-selection).

- `AutoExCatalogApiPrecondition` executes and publishes a single
  `GET /api/productsList` precondition before marking the browser-traffic baseline.
- The inspector aggregates only exchanges observed after the baseline. The
  precondition remains in its own precondition checkpoint; it is not counted
  again as causal UI/API traffic.
- The default policy selects first-party XHR/FETCH before applying the budget
  and body capture. `includingOtherRequests()` adds first-party requests that
  are not classified as documents, XHR/FETCH, or static assets; `OTHER` bodies
  remain excluded. The real `GET /add_to_cart/1` XHR, including its `text/html`
  response, remains in the checkpoint; selection does not assume an `/api/` prefix.
- API validation uses only `UiApiValidationEvidence`, the same contract as Shop.
  The catalog precondition publishes its checks under its own exchange, not in
  `UI validation`; the UI verdict is not copied onto requests.
- `apiCheckpoint` links assertions to the selected GET exchange by capture
  sequence, method, and path. A neighboring POST or second GET on the same path
  does not receive the comparison; if the selected exchange is not captured
  uniquely, the report publishes a failed correlation check in API validation.
- In Extent, the AutoEx step contains a collapsible `API validation` node, and
  the selected GET has its own collapsible `API assertions` group. The component
  [AutoExRuntimeBoundaryComponentTest](../../src/test/java/atf/autoex/tests/component/lifecycle/AutoExRuntimeBoundaryComponentTest.java)
  verifies ownership, cardinality, and the absence of a synthetic exchange.
  [AutoExCatalogReportPresentationE2eTest](../../src/test/java/atf/autoex/tests/e2e/reporting/AutoExCatalogReportPresentationE2eTest.java)
  opens the local HTML in Playwright and verifies expansion of the assertions
  and the selected request.
- The number of UI steps is not an oracle for the number of observed requests.
  `@AutoExNetworkDocuments({"/"})` selects all first-party DOCUMENT routes for
  a UI+API profile without enabling documents globally for UI-only profiles.
  These profiles keep API setup separate from causal browser traffic and publish
  only observations retained in each checkpoint window.
- `UI_API` passively waits, with a bounded timeout, for the exact GET XHR/FETCH
  exchange started by the single product click. The 2xx status, HTTP rejection,
  and `requestFailed` are attached to the `CART_ADD` checkpoint; no exchange in
  the bounded window is reported as a missing observation, never as a 503.
- After a 2xx, the visible “Added!” confirmation is awaited. If transport failed
  or did not stabilize, the modal state is read without waiting; a missing
  confirmation is correlated with the transport verdict, while a success modal
  shown after a rejection remains a UI/API contradiction. A modal timeout after
  2xx is published in the same checkpoint. No case replays the click or request
  for the report.
- Static resources and third-party hosts remain excluded. `Capture coverage`
  exposes scope, accepted/retained/excluded/dropped counts, the limit, and setup/
  causal separation; capture is complete only within this scope, not for all
  possible browser traffic. A download with a 2xx response and
  `Content-Disposition: attachment` may report `requestfailed` with `ERR_ABORTED`
  after the server has sent the response; the inspector retains HTTP status and
  headers without reading downloaded bytes.
- When causal exchanges exist, they remain linked to the observed window and
  checkpoint; UI search navigates to `/products?search=...` and is not confused
  with the direct `POST /api/searchProduct` endpoint.

| YAML: `automationExercise.browser.networkInspection` | Default | Effect |
|---|---|---|
| `includeDocuments` | `false` | `true` includes navigations/forms, including checkout/payment; they are not automatically called API |
| `maxObservations` | `256` | limit for selected traffic; overflow remains visible |
| `maxBodyPreviewCharacters` | `12000` | capture limit; the smaller Reporting display limit applies separately |

- The UI-only profile keeps the inspector disabled; `UI_API` enables the same
  validated configuration without replacing its limits.
- Annotated selection adds the declared DOCUMENT routes and retains first-party
  XHR/FETCH/OTHER for the origin; static and third-party assets remain excluded.
- DOCUMENT and OTHER response bodies are not read. Method, route, status,
  headers, and auth classification remain available; form-urlencoded requests
  retain the body with passwords and the CSRF token masked. Attachment responses
  with `ERR_ABORTED` after HTTP 2xx are recorded as HTTP responses without bytes.
- XHR/FETCH bodies remain available within the configured limit. Observed
  headers, authentication, and provenance are adapted as typed values for Reporting.
- Terminal captures can also publish final exchanges.
- In `POST /payment`, the demo fixture's synthetic `card_number` and `cvc`
  values remain visible in the body/cURL, according to the policy accepted for
  this evidence; UI actions retain the existing masking.

Selection, budget, and cursor evidence belongs to the local `atf-ui` adapter.
The selected Reporting library supplies report presentation and snapshots;
AutoEx verifies its YAML, real cart route, catalog precondition, and business
journey through local consumer tests.

- `awaitCartExchange` passively waits for a GET XHR/FETCH on the product's exact
  path. The quantity query is not part of path equality; a prefixed product,
  another method, or a document does not match.
- `cartAddCheckpoint` links that status or `requestFailed` to the UI confirmation
  in the same action. If the wait expires without an exchange, it remains
  explicitly “unobserved”; no HTTP status is inferred and the click is not repeated.

#### UI+API profiles and Network Inspector coverage

Adapter isolation is verified by the [component test with a real browser](../../src/test/java/atf/autoex/tests/component/reporting/AutoExEvidenceProfileIsolationComponentTest.java).
A loopback GET returns 500 for failure and 200 for the next scenario; the real
E2E extension preserves the cause, capture, and one HTML report per launch.

Verdict markers are checked in markup, without scripts/styles, according to the
[shared testing rule](../../../docs/execution/ATF_Testing_Guide.md#consumer-component-audit).
The presence of the FAIL selector at runtime does not replace published evidence.

| Evidence | Contract and limit |
|---|---|
| Individual UI and UI_API failure | the original result remains FAIL; UI_API publishes the inspector, UI does not inherit it |
| failure → success in the opposite profile, both orders | fresh browser/context and localStorage; System aggregates effective configurations without verdict contamination |
| independent HTTP counter | one observed GET per invocation, with no retransmission of the failed operation |
| live business suites | accounts, orders, and invoices are verified separately; loopback does not certify public site availability or stability |

- `AutoExE2eSuite` includes UI+API variants for Account, Cart, Existing
  customer, and Purchase; these select first-party documents with
  `@AutoExNetworkDocuments({"/"})`.
- UI+API profiles retain XHR/FETCH capture and include first-party OTHER
  requests without bodies.
- UI-only variants do not start the Network Inspector; static assets and
  third-party hosts are explicitly excluded.

| Story / presentation | Shared entry point | Difference between profiles |
|---|---|---|
| Account UI and UI+API | `AutoExAccountJourney.registersAndDeletesOwnAccount` | the channel adds browser observations in UI+API |
| Cart UI and UI+API | the same two `AutoExCartJourney` methods | the channel adds browser observations in UI+API |
| Purchase UI, UI+API, and final screenshot | `AutoExPurchaseJourney.execute` | the channel or screenshot policy changes evidence, not business actions |
| Existing customer UI+API | `AutoExExistingCustomerUiApiE2eTest` | the API precondition creates the existing customer; this is not equivalent to UI registration |

E2E wrappers choose the channel and evidence; shared Account, Cart, and Purchase
journeys retain the same business path. The Existing customer scenario remains
separate because it starts with an identity created through the API.

Capture completeness is interpreted within the declared scope and using the
execution's effective counters. `OTHER` does not promise global capture: the
first-party limit and configured budgets apply; a successful run does not prove
that all profiles are equivalent.

### Business failure acceptance

[AutoExBusinessFailureAcceptance](../../src/test/java/atf/autoex/tests/e2e/failures/AutoExBusinessFailureAcceptance.java)
is an explicit CLI entry point with nested JUnit E2E fixtures. It is not part of
the canonical gate and does not intentionally turn the business suites red.

| Area | Observation altered by the fixture | Real expected result and cleanup |
|---|---|---|
| Account | name read after registration | independent synthetic identity; deletion only after re-confirming ownership |
| Cart | quantity read after relogin | configured quantity; one add and the same account identity |
| Purchase | order heading after payment | existing business confirmation; one payment and cleanup of the owned account |

The `individual`, `suite`, and `all` modes separately require
`-Datf.business.failures.live.enabled=true` and `-Datf.autoex.e2e.enabled=true`.
The read-only/mutating API flags belong to the direct API suites; they are not a
third gate for this CLI. The journey's explicit API request uses the
`ApiTransportPolicy.explicitLive()` programmatic policy from `AutoExLiveApi`.
`-Datf.business.probe.root=<reactor TMP>` sets the evidence directory; an
individual case can be selected with `-Datf.business.probe.case=AccountUi` or
`AccountApi`, `CartUi`, `CartApi`, `PurchaseUi`, `PurchaseApi`.

- Each UI/UI_API fault retains FAIL in JUnit and Extent; the CLI accepts only the
  exact checkpoint cause, counted mutations, and confirmed cleanup.
- For an individual run, the fault is followed by the same healthy story in the
  opposite profile. The fixture suite retains a fresh browser per invocation
  and one shared HTML report.
- The original capture contains the fixture's visual marker before cleanup.
  DOM restoration precedes the original deletion callback, without its own navigation.
- The creation counter distinguishes the full form from the initial name/email
  submit, although both use `POST /signup`. Deletion requires exactly one GET
  DOCUMENT navigation; additional OTHER events remain separate diagnostics,
  without an invented replay verdict.
- The acceptance result does not measure stability across many repetitions and
  does not automatically authorize removing protected business selections.

The CLI verifies each invocation in Tests/Fails/Overview: exact owner and
scenario, phase, verdict, checkpoint, original cause, and capture with its own
color marker. `UiCheckpointFailure` preserves the comparison already
published; the evidence requires an original capture, including for the final
empty-cart failure. The healthy neighbor does not inherit the cause or FAIL evidence.

The oracle mutates only the report DOM loaded in the audit browser: it removes a
capture, reassigns one, changes the verdict, removes the cause, and inserts a
foreign cause in the healthy neighbor. Each rejection identifies the invocation
and field; the saved artifact and application are not changed. HTML is served
through a locally intercepted route, without the Windows path-length limit and
without an external request.

`artifact-expectations.json` is written from execution observations before HTML
verification. `audit <artifact-expectations.json>` rechecks that report and its
mutants without live opt-in, a new account, or replay. Neutral launch and
collection use [ScopedAcceptanceRun](../../../lib/README.TestKit.md#scope-and-integration);
the launcher, account policy, and AutoEx oracle remain in the consumer's test
scope. TAB audit and local components remain separate evidence.

Local components verify only injection and restoration without the public
service. The browser fixture remains in test support; the journey port is in main.

### Existing customer setup

`AutoExCustomerApiSetup` creates a single synthetic identity through the public
API before Home/UI login. `AutoExLiveApi` provides the LIVE transport shared with
the API suites, with one attempt; there is no hidden creation retry. Setup uses
exactly the same configured origin as the browser.

- `AccountPage.trackDisposableAccountCreation` arms cleanup before the request,
  including when the creation result is uncertain; cleanup retains the identity
  check and rejects replay of a deletion already started.
- `GIVEN` is an API-only checkpoint: HTTP 200, JSON `responseCode: 201`, and the
  message are verified under the real exchange; it does not publish UI
  validation or a `Setup evidence` disclosure without checks.
- Reporting redacts the form-encoded password. The body is form-urlencoded,
  according to the public API, not artificially converted to JSON; the JSON
  response is validated independently of the received MIME header.
- The inspector baseline is marked after setup. Login and Delete account are
  DOCUMENT requests, not `/api/*` endpoints or XHR/FETCH. The class declares
  `@AutoExNetworkDocuments({"/login", "/delete_account"})`, so the report links
  them to the login and deletion checkpoints; the Home page, assets, and other
  documents remain excluded. HTML responses are not read. The form-urlencoded
  login keeps the password and `csrfmiddlewaretoken` redacted.
  `POST /api/createAccount` remains the explicit API exchange in GIVEN, separate
  from the browser-traffic baseline and causal summary.
- UI confirmation requires the exact identity, deletion route, dedicated heading,
  and a single request; successful API creation does not certify UI deletion.

### Coverage of the 14 cases listed in API List

`AutoExApiContractComponentTest` models the cases below offline. The values in
the third column are the JSON `responseCode` field published by API List, not
the transport's HTTP status. The component verifies these two dimensions
separately and uses fixture bodies; the table is not evidence about the live service.

| Case | Request / condition | Published `responseCode` | Effect / isolation |
|---|---|---:|---|
| API 1 | `GET /api/productsList` | 200 | read-only |
| API 2 | `POST /api/productsList` | 405 | method not allowed |
| API 3 | `GET /api/brandsList` | 200 | read-only |
| API 4 | `PUT /api/brandsList` | 405 | method not allowed |
| API 5 | `POST /api/searchProduct`, `search_product` present | 200 | non-mutating search |
| API 6 | `POST /api/searchProduct`, missing parameter | 400 | input validation |
| API 7 | `POST /api/verifyLogin`, valid credentials | 200 | synthetic account created by the test |
| API 8 | `POST /api/verifyLogin`, missing email | 400 | input validation |
| API 9 | `DELETE /api/verifyLogin` | 405 | method not allowed |
| API 10 | `POST /api/verifyLogin`, invalid credentials | 404 | uses the test's synthetic account |
| API 11 | `POST /api/createAccount` | 201 | creates a unique synthetic account |
| API 12 | `DELETE /api/deleteAccount` | 200 | cleanup only for the test account |
| API 13 | `PUT /api/updateAccount` | 200 | updates only the test account |
| API 14 | `GET /api/getUserDetailByEmail` | 200 | reads the test's synthetic identity |

- API 11 arms cleanup before attempting creation; API 7, 13, and 14 use the
  same synthetic identity in the mutating live suite.
- Component tests do not create accounts or access the public service.
- `responseCode` in API List is an application JSON result, not the HTTP status.
  Live suites assert both values separately.
- The observed service also returned HTTP 200 for results such as
  `responseCode: 405` or `201`. This is the behavior observed in the current
  run, not a permanent guarantee; rerun live suites after upstream changes.
- `AutoExApiLiveContractTest` arms `AutoExApiAccountCleanup` before attempting
  creation; the scope attempts deletion even on failure. The component test
  verifies the unarmed state, cleanup after failure, and preservation of the
  initial cause when deletion fails; the live suite confirms cleanup after success.
- Retain `Content-Type` as a transport header in evidence and validate the JSON
  body independently. The observed upstream sometimes returns valid JSON with
  `text/html; charset=utf-8`; do not require `application/json` unless the public
  contract explicitly requires it.

The E2E precondition reads `/api/productsList` and is published in its own
checkpoint. After that checkpoint, the journey marks the baseline; search on
the UI page uses `/products?search=...`, not the direct
`POST /api/searchProduct` endpoint. This keeps API setup separate from causal
traffic generated by browser interactions in the report.


</details>

### Credentials in API component assertions

The form oracle compares the original maps in full, including the value,
presence, and casing of the `password` key. The report receives a projection of
non-sensitive fields and the boolean result of the full equality check; it does
not receive the fixture password, even when the comparison fails.

[AutoExApiContractComponentTest](../../src/test/java/atf/autoex/tests/component/api/AutoExApiContractComponentTest.java)
retains the round trip for reserved characters and Unicode. Negative cases
reject mismatches, a missing field, an unexpected empty field, and a key with
incorrect casing; the JUnit diagnostic and standard collapsed step remain free
of raw credentials.

## Catalog BE policy

`automationExercise.browser.recovery` is OFF by default, with an empty allowlist
and passive capture OFF. The only initial semantic operation is
`catalog-readiness`, mapped by `AutoExBackendRecovery` in main to GET
`/api/productsList`.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Yaml["YAML +<br/>annotation"] -->|constrains| Adapter["Adapter"]
    Adapter -->|classifies| Scope["UI scope"]
    Scope -->|publishes| Evidence["INFO decision"]
```

<details>
<summary><strong>Legend — opt-in and explicit use</strong></summary>

- The recovery block belongs to the AutoEx browser; the storeAvailability policy
  remains separate.
- The JUnit extension applies `AtfUiRecoveryResolver` before resources are
  created. The annotation can narrow the policy without enabling YAML OFF or
  adding routes.
- `run.backendRecovery()` provides the controller;
  `begin(CATALOG_READINESS)` precedes the single action, then `await` receives
  only read-only DOM evidence. Opening the run does not add retries to journeys.
- Scope and listeners close before the browser, including on failure. Signup,
  account, cart, checkout, payment, and cleanup are not replayed.
- The BE signal is metadata-only and independent of UI/UI_API presentation;
  UI-only does not activate extra API calls or API preconditions.
- Published decisions are INFO: policy, source, budget, attempt, reason,
  receipt, and separate timings. A published FAIL does not become PASS.
The short labels have the following meanings:

| Diagram label | Full meaning |
|---|---|
| Adapter | AutoEx adapter in main |
| UI scope | UI scope before the action |
| INFO decision | INFO observations in the UI sequence |
| classifies | classifies the read |
| publishes | records the decision |

</details>

<details>
<summary><strong>Example recovery block and verification</strong></summary>

Insert the example under `automationExercise.browser.recovery`, without changing
the engine. The values below are an explicit opt-in for the catalog in this document.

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

`AutoExBackendRecoveryComponentTest` verifies loading, annotation restriction,
delayed catalog readiness, exhaustion, and missing capture. Writes through GET
and unknown operations are rejected before the browser starts.

Assertions from these components remain in the standard `Component assertions`
step, collapsed by default, with redaction before the configured limit, which
defaults to 240 characters. The consumer-owned
[AutoExRecoveryReportObservation](../../src/test/java/atf/autoex/tests/support/reporting/AutoExRecoveryReportObservation.java)
projects each typed `UiRecoveryTrace` beside its matching INFO action record.
`Operation` shows `catalog-readiness`; `Event` separately shows
`Backend observation #N`. Decision, reason, signal, three measured `Duration`
values, policy, and INFO result stay in attempt order. Timing uses the typed
values and does not parse the action's display text.

`AutoExExtentTestExtension` publishes this observation through Test Kit K3
phase observations and Reporting J26. In the rendered component result,
`TEST BODY` contains separate expandable `Component assertions` and INFO
recovery-trace steps. The normal assertions, verdict, and test count remain
intact.
The synthetic Playwright probe checks the action-table target and its
collapsed local disclosure. The opt-in
`AutoExRecoveryActualReportAcceptanceTest` opens an actual suite report and
checks its owner, expands the component result and `TEST BODY`, expands the
standard assertion step, and independently checks the recovery disclosure
after `Expand all nodes`. It verifies complete recovered and exhausted traces,
semantic operation, event label, ISO-8601 timings, INFO results, and body/URL
redaction. It saves a viewport capture under `target`. The acceptance contract is in
[AutoExRecoveryActualReportAcceptanceTest](../../src/test/java/atf/autoex/tests/component/recovery/AutoExRecoveryActualReportAcceptanceTest.java).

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

The consumer maps typed attempts locally; K3 publishes the separate assertion
and trace steps in `TEST BODY`, Reporting renders HTML, and opt-in acceptance
opens that artifact.

</details>

Generate a suite report and run actual-report acceptance in separate fresh
staging areas, as required by the [build procedure](../../../docs/execution/ATF_Build_And_Execution_Safety.md):

```powershell
mvn -B -ntp -pl atf-test-auto-ex -am "-Dtest=AutoExBackendRecoveryComponentTest" "-Datf.autoex.component.report-directory=target/recovery-suite-report" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-auto-ex -am "-Dtest=AutoExRecoveryActualReportAcceptanceTest" "-Datf.autoex.recovery.actual-report=<configured-report-file>" "-Datf.autoex.component.report-directory=target/recovery-report-acceptance" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

The acceptance test is inactive when `atf.autoex.recovery.actual-report` is not
set. This verifies a Maven-generated component report; it does not claim an
IntelliJ-launched report check or public-site E2E acceptance.

</details>

The deadline, rejections, and limits are in [UI](../../../atf-ui/README.md#backend-recovery-through-passive-observation).
