# AutoEx — Execution and ownership

## At a glance

Source ownership, configuration, launch identity and test selection.

[Module overview](../../README.md) · [Documentation index](../README.md)

## AutoEx boundary

<details>
<summary><strong>Contract, owners, and proofs — AutoEx boundary</strong></summary>


| Area | Content specific to this consumer |
|---|---|
| `src/main` | Site configuration, route/selector catalog, page objects, purchase journey, and synthetic-account cleanup |
| `src/test` | Business E2E gate, manual evidence selections, AutoEx component contracts, and JUnit adapter |
| Execution | Public site; E2E is opt-in in Maven, and direct IntelliJ runs are supported |

The default configuration is [`atf-auto-ex.yaml`](../../src/test/resources/atf-auto-ex.yaml)
and belongs to the test profile, not a published library:

- `AutoExConfigurationLoader` reads it from the classpath, falling back to the
  module file for IDE launches;
- select an alternate YAML with `-Datf.autoex.config=<path>`; relative paths
  resolve against the process working directory;
- configure the URL, browser, timeouts, demo product, synthetic identity, demo
  payment, and report directory there;
- YAML disables E2E by default for ordinary Maven runs; the extension recognizes
  the IntelliJ marker and can enable it even when `e2eEnabled: false`.
- `AutoExE2eExtension` extracts AutoEx-specific signals (JVM property,
  `e2eEnabled` from YAML, and IntelliJ marker) and passes them to the neutral resolver
  `AtfE2eActivationPolicy` from `atf-test-kit`.
- Shared precedence is explicit JVM override → configured opt-in → IDE fallback
  → disabled; explicit `false` stops the test in any runner, and invalid values
  fail closed. Test Kit proves the policy, and whole-ATF governance protects
  consumer wiring.

The profile contains only synthetic data and demo payment details; it does not
put real personal data, passwords, or real payment instruments in YAML. The
model redacts registration and payment fields from its text representation.

- `AutoExPurchaseJourney` uses `AutoExPurchaseSession` for the purchase that

  may have an API precondition; it remains before UI search. `AutoExCartJourney`

  receives `AutoExCartJourneyPort`, without checkout operations or an API inspector.

  The shared UI catalog is exposed separately through `AutoExCatalogSearchPort`.

- `AutoExAccountJourneyPort` composes only account, Home, and terminal capture
  capabilities. Account receives no catalog, checkout, or API inspector;
  Cart explicitly adds search, and Purchase adds checkout.
- `HomePage`, `CheckoutPage`, and `AccountPage` receive their capability ports

  (`AutoExHomePagePort`, `AutoExCheckoutPagePort`, `AutoExAccountPagePort`), while

  search and product opening use `AutoExCatalogPagePort` and the explicitly

  expected name. `AutoExPagePortsComponentTest` checks checkpoint order,

  UI search without API capabilities, and stopping on failure without a full runtime.

- Reading a missing heading, a search result that does not appear in time, or

  missing session identity or payment confirmation stops the transition before

  the next action; page objects do not automatically repeat the operation. The

  payment page heading is checked before filling the card. If the registration

  result heading is missing, the cause propagates, the identity remains marked

  for cleanup, and the checkpoint/Continue does not run. Fail-fast proofs are in

  the same component.

- `AutoExE2eRun` implements it in the `runtime` package under `src/main/java`,

  without JUnit or Test Kit.

- `AutoExRunFactory` and `AutoExE2eExtension` in the `extension` package under `src/test/java` resolve

  JUnit declarations and own resource acquisition.

- `AutoExConsoleBridge` maps Reporting fields through
  `AtfConsoleEvent.fromExternalEnums(...)`; the adapter uses the selected
  library contracts without adding a source-level library test module here.

- This separation keeps site-specific support testable, without production

  sources depending on the runner or Test Kit.

- On failure, the inspector and `Failure evidence` capture are published while

  the Playwright page is still available; the browser then closes, and the phase and

  scenario are finalized independently.

- `FailureAwareCleanupTest` checks the generic order of capture, cleanup,

  diagnostics, and close; `AutoExE2eRun` supplies only the consumer's

  business/UI callbacks.

- If the test failed before teardown, `AutoExE2eRun.finish` captures the
  viewport and redacts sensitive fields before account cleanup can navigate the page.
- It then runs cleanup and publishes the network inspector. If the first failure
  occurs during teardown, capture happens after diagnosis and before browser close.
- The phase and scenario are finalized independently; the original cause remains
  primary, and later errors are attached as `suppressed`.
- `FailureEvidenceCleanup` in Test Kit owns generic orchestration. AutoEx
  component tests verify the adapter profile and wiring without duplicating
  generic primitives.

`AutoExRunFactory` uses `TestRunInitialization` from Test Kit for acquisition
with injectable factories. The runtime receives the `AutoExRunLifecycle` port;
`AutoExRunLifecycleAdapter` connects it in test to neutral cleanup in Kit.
`TestRunInitializationTest` protects ordering and cause:

- failure after each acquired handle: only available phase/scenario nodes are
  marked FAIL, then the browser is closed;
- every rollback stage is attempted; setup error remains primary, and rollback
  failures are `suppressed`;
- Extent nodes created internally before a factory returns its handle belong to
  the atomicity of the `atf-reporting` contract, not the consumer.

**Boundary decision:** `AutoExPurchaseSession` remains in `src/main` as an
internal API for the consumer runtime because the production journey uses it.
It is not a generic ATF API; JUnit and annotation resolution remain in `src/test`,
while the browser and publication are in the main runtime. Revisit this decision
if runtime callers change or if the architecture test no longer confirms this
ownership; any generic extraction must be behaviorally proven in both consumers.


</details>

## Suites and evidence variants

The usual run selects `AutoExPurchaseUiE2eTest`: one account, one demo order,
one invoice, and cleanup.

The local `@AutoExE2eTest` annotation composes the same infrastructure for all
eight classes: E2E marker, console and runtime extensions, `auto-ex` directory,
report path publication, and sequential execution. The `UI`/`UI_API` channel,
`@Order`, and any `@AtfUiEvidence` remain on the concrete class; composition
does not select the scenario, change IntelliJ activation, or hide test-specific
policy. `AutoExEvidenceProfileComponentTest` checks the real annotation and
exact suite list.

Select the other classes explicitly in IntelliJ or with `-Dtest=<class>` when
another evidence policy is needed:

| Class | Channel and evidence | Contribution |
|---|---|---|
| `AutoExPurchaseUiE2eTest` | UI; standard checkpoints and captures | UI business journey |
| `AutoExPurchaseUiApiE2eTest` | UI + observed first-party traffic | catalog API precondition and traffic integration with the real journey |
| `AutoExPurchaseUiFinalScreenshotE2eTest` | UI; consolidated flow, final capture, and capture on failure | evidence profile for the same UI journey |

Account self-service can be selected separately, without payment or an invoice:

| Class | Initial state | Verified business behavior |
|---|---|---|
| `AutoExAccountUiE2eTest` | unregistered visitor | UI registration, delete own identity, return to the store |
| `AutoExExistingCustomerUiApiE2eTest` | synthetic account prepared through the real API | UI login, delete own identity, return to the store |

Both classes are included in `AutoExE2eSuite` and can be launched individually.
They are not promotional tests: they verify customer self-service and handle a
vignette only if the site displays it naturally. They do not request or fabricate
one, or delay the flow to provoke it.

- The final-screenshot variant adds no business rule; reducing live repetition
  requires a local proof of the annotation through publication.
- The class is used by `AutoExEvidenceProfileComponentTest`, and suite selection
  is protected by governance; criteria are in the
  [business acceptance contract](../../../docs/execution/ATF_Testing_Guide.md#individual-and-suite-business-acceptance).

These three selections use the same `AutoExPurchaseJourney`; adding purchase
variants for capture or layout combinations would not demonstrate more business.
The selected Reporting library owns generic formatting, navigation, and
rendering, while AutoEx report-producing tests verify their local scenario
evidence.

`AutoExE2eSuite` includes:

- the site's eight E2E journeys;
- [UI audit of the local Extent report](../../src/test/java/atf/autoex/tests/e2e/reporting/AutoExCatalogReportPresentationE2eTest.java).

The report test opens only the artifact generated from controlled observations
and does not navigate to the public site. Stories for new/existing account,
cart/session, and purchase profiles remain the same. Concrete classes remain
single-flow selections, without overlapping suites.

`AutoExComponentSuite` verifies locally without opening the public site:

Apply the [shared ownership rule](../../../docs/execution/ATF_Testing_Guide.md#test-owner-business-adapter-or-infrastructure);
the points below describe only what Automation Exercise-specific tests assert.

- selects component tests from `atf.autoex.tests.component`;
- these cover consumer-specific decisions and adapters;
- catalog, API contract, account cleanup, response, and traffic-window tests
  remain here even when they use fixtures, because they assert Automation
  Exercise rules, not generic ATF behavior;
- `AutoExApiContractReportPublisherComponentTest` checks the AutoEx adapter:
  `responseCode`/message contract, API title, and JUnit failure diagnostics.
  Negative cases reject invalid JSON, mismatched code/message, and failed HTTP
  even when the body declares success; the DTO retains form encoding and the
  upstream MIME type. Extent and fallback artifacts are checked for password
  absence; shared formatting and redaction behavior comes from the selected
  Reporting library;
- this consumer check is limited to password absence in the actual AutoEx
  artifact; it does not claim generic replay-projection coverage;
- the default directory and API report override are consumer-specific; reusable
  validation of a relative path under the project root, including prevention
  of traversal/reparse-point escape, belongs to
  [`atf-test-kit`](../../../lib/README.TestKit.md#scope-and-integration);
- `AutoExEvidenceProfileComponentTest` checks only how the consumer applies
  `@AtfUiEvidence` over its configuration. Test Kit owns the neutral declaration
  and Reporting owns generic profiles/lifecycle; no Test Kit → Reporting
  dependency is introduced just to remove a consumer adapter;
- neutral factories and rollback are implemented and tested in Test Kit;
  AutoEx retains browser selection, scenario creation, and FAIL marking.
  Governance checks use of the shared primitive and absence of a local copy;
- cross-consumer ownership is defined in [ATF architecture](../../../docs/architecture/ATF_Architecture.md#ui-traffic-capture-and-selection)
  and the [testing guide](../../../docs/execution/ATF_Testing_Guide.md);
- the limit of eight classes per package is defined in
  [code best practices](../../../docs/practices/README_Atf_CodeBestPractices.md#package-cohesion--eight-class-threshold).
Generic browser and renderer contracts are described in the
[`atf-ui` README](../../../atf-ui/README.md) and the
[Reporting integration atlas](../../../docs/reporting/ATF_Reporting_Library_Atlas.md).

## AutoEx support cohesion

<details>
<summary><strong>Contract, owners, and proofs — AutoEx support cohesion</strong></summary>

Code in `src/main` is production support specific to the site, not runner code.
Support is separated by reasons for change, and each package stays below the
shared threshold of eight classes:

| Package | Responsibility |
|---|---|
| `runtime`, `runtime.config`, `runtime.account` in main | report session, run, observation mapping, and application-specific capabilities; no JUnit/Kit |
| `extension` in test | Store, activation, acquisition through Kit, and annotation adaptation; does not duplicate renderer or generic cleanup |
| `support.journey` | purchase coordination, trace, and catalog read-only API precondition |
| `support.account` | synthetic account and cleanup |
| `support.catalog` | catalog snapshot and assertions |
| `support.checkout` | address/order observations and mapping business results to assertions |
| `business.cart` / `business.invoice` / `business.purchase` | snapshots, gates, and purchase ordering, without UI, Reporting, or JUnit |
| `flow.cart` / `flow.checkout` / `flow.purchase` | UI adapters, purchase inputs, and invoice artifact reading |
| `ui.AutoExUiActions` | local port for instrumented UI operations |
| `support.browser` | consent and vignette handling |
| `api` | routes, request factory, and typed API account; used by direct API tests |

`ConsumerModuleArchitectureGovernanceTest` in `atf-tests` protects the
source-set boundary and composition of Shop/AutoEx entry points; it does not
check the exact inventory of production classes. The inventory is checked
separately by whole-ATF governance, while `AutoExCatalogApiPrecondition` and
its test are now included in their respective owner packages. Component tests
are split into thematic subpackages; the cohesion threshold is the shared ATF
rule in
[bunele practici de cod](../../../docs/practices/README_Atf_CodeBestPractices.md#package-cohesion--eight-class-threshold),
not a class count duplicated here.

Routes, payloads, browser handlers, trace, and purchase journey remain specific
to AutoEx. Shared primitives are promoted only after proving the same contract
in relevant consumers and retaining a neutral API; the Test Kit boundary is
described in the [owner README](../../../lib/README.TestKit.md#scope-and-integration)
and in [ATF architecture](../../../docs/architecture/ATF_Architecture.md).

### Public service availability limit

The exact visible message `This website is under heavy load (queue full)`
indicates that the document is unavailable, not that locators have changed.

| Control | Contract |
|---|---|
| Recognition | visible queue-full message or HTTP 520/525 from the observed main document; no general timeout catch |
| Document | observed navigation in the main frame: GET, same origin and same path/query |
| Eligible routes | Home, Products/search, and a product detail |
| Exclusions | POST, account, logout, checkout, add to cart, different origin, or unknown method |
| YAML budget | `browser.storeAvailability.maxAttempts` includes the first load; the module configures 3 and PT2S backoff |
| Opt-in | section absent or `maxAttempts: 1`: explicit diagnostic, no retry |
| Evidence | Store availability observation; within the bounded action, Store GET recovery and the single transition duration; UI-only does not enable the API inspector |
| Exhaustion | `AutoExStoreUnavailableException`, FAIL, and real capture; no fabricated PASS/SKIP |
| Search button | Separate one-click contract below: no recovery GET or pointer replay; its own HTTP/DOM result remains authoritative |

- Typed `UiRetryPolicy` is separate from retries for ordinary actions; it does
  not repeat clicks, search, the test, account creation, or payment.

<a id="cart-request-evidence"></a>

- **AutoEx cart confirmation.** A delayed HTTP 200 after the click can come from an old request. UI+API checks a GET started after activation and a visible confirmation in the same `CART_ADD` step. The [local check](../../src/test/java/atf/autoex/tests/component/lifecycle/AutoExRuntimeBoundaryComponentTest.java) covers both failure cases.
- Compare `Cart add response` and `Add-to-cart confirmation` in the same step. [UI+API test](../../src/test/java/atf/autoex/tests/e2e/AutoExCartUiApiE2eTest.java) · [Run receipt](../../../release/test-evidence/autoex-cart-confirmation/receipt.json) · [Recorded site report](../../../release/test-evidence/autoex-cart-confirmation/extent-1.html).
- The [local Chromium receipt](../../../release/test-evidence/autoex-cart-local.md) records the fixture scope.
- `AutoExStoreAvailabilityComponentTest` uses browser-intercepted documents:
  recovery, exhaustion, GET with side effects, POST, foreign origin, and absent
  element. Live proof remains in the E2E suite.

</details>

## JUnit launch identity

A collapsed INFO `Launch context` phase records the canonical class/method and
outermost suite exposed by JUnit ancestry. `AutoExLaunchMetadata` projects the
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
    Kit -->|supplies| Adapter["AutoEx adapter"]
    Adapter -->|publishes| Reporting["Reporting"]
    Reporting -->|renders| Tests["Tests ·<br/>Launch context"]
```

<details>
<summary><strong>Legend — module interaction and count semantics</strong></summary>

- Kit observes public launcher callbacks; it starts no tests, browser, or report.
- The consumer owns the immutable report projection and its selector facade.
- Launcher selectors retain source identity; display titles and filenames do not define selection.
- `AutoExLaunchMetadataComponentTest` verifies direct class/method and canonical or tag-filtered suites, duplicate titles, repeated launches, exact counts, original selectors, selected sources, and browser expansion of every field.

</details>

## Run selection

### The three main suites

| Suite | Level and scope | Activation / external effect |
|---|---|---|
| `AutoExComponentSuite` | all local business contracts and adapters | no contact with the public store |
| `AutoExE2eSuite` | UI journeys and retained evidence profiles | E2E opt-in; each class is included only once |
| `AutoExApiLiveSuite` | read-only contracts and synthetic account lifecycle | independent opt-ins; read-only does not enable mutations |

Do not add an empty unit suite for symmetry with Shop. Existing API components
have this declared level; a separate unit suite is justified only when actual
unit tests exist. Live suites do not select UI/E2E tests.

<a id="autoex-offline-selection"></a>

### Run offline AutoEx components

Run from the reactor root. The component suite uses controlled inputs.

<details>
<summary><strong>Maven command</strong></summary>

```powershell
mvn -pl atf-test-auto-ex -am "-Dtest=AutoExComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

<a id="autoex-live-api-selection"></a>

### Run AutoEx live API checks

Choose read-only for a live observation or the account lifecycle for a synthetic registration and cleanup.

<details>
<summary><strong>Commands and prerequisites</strong></summary>

The live read-only API test is separate and does not create accounts:

```powershell
mvn -pl atf-test-auto-ex -am "-Dtest=AutoExApiReadOnlyLiveContractTest" "-Datf.autoex.api.readonly.live.enabled=true" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Live API contracts with an account lifecycle form a separate, explicit gate:

```powershell
mvn -pl atf-test-auto-ex -am "-Dtest=AutoExApiLiveSuite" "-Datf.autoex.api.live.enabled=true" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Both API tests use the `baseUrl` configuration from `atf-auto-ex.yaml`; optional
overrides are `-Datf.autoex.api.base-url=<url>` and
`-Datf.autoex.api.timeout=PT20S`. Their opt-in properties are independent of
`e2eEnabled`: read-only uses
`atf.autoex.api.readonly.live.enabled`, while the account test uses
`atf.autoex.api.live.enabled`. Only the second creates and deletes a synthetic
account on the selected service.

</details>

<a id="autoex-browser-selection"></a>

### Run AutoEx browser journeys

Prepare the [isolated browser runtime](#isolated-ui-execution). Maven requires the E2E opt-in on the selected service.

<details>
<summary><strong>Commands and prerequisites</strong></summary>

The live [AutoExPurchaseUiE2eTest](../../src/test/java/atf/autoex/tests/e2e/AutoExPurchaseUiE2eTest.java) gate runs one purchase and publishes one report.

```powershell
mvn -pl atf-test-auto-ex -am "-Dtest=AutoExPurchaseUiE2eTest" "-Datf.autoex.e2e.enabled=true" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

For the standard launch receipt and its exact JUnit and Extent files, follow the [same-run evidence contract](../reporting/README.md#autoex-same-run-evidence).

The full UI gate, with business journeys and retained evidence profiles:

```powershell
mvn -pl atf-test-auto-ex -am "-Dtest=AutoExE2eSuite" "-Datf.autoex.e2e.enabled=true" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Classes and the three main suites can be launched directly from IntelliJ.

- In IntelliJ, `AutoExE2eSuite` or an E2E class can be run directly; the
  runner marker enables the test by default when the JVM property is absent,
  even if YAML sets `e2eEnabled: false`. `-Datf.autoex.e2e.enabled=false` takes
  precedence and disables it.
- In Maven, ordinary execution remains disabled by the default YAML. Opt in
  with `e2eEnabled: true` or `-Datf.autoex.e2e.enabled=true`; explicit `false`
  disables it in any runner. Diagnostics distinguish YAML, JVM property, and
  IDE detection; the IDE marker is not reported as an explicit opt-in.
- Reports are published under `artifacts/reports/ui/auto-ex/`; suite execution
  finalizes the report session when the JUnit root closes.
  Overview/System declares `Client = Playwright browser`; the generic Reporting
  fallback remains neutral for consumers that do not provide this context.
- TEST BODY uses explicit monotonic timing through `UiPhase.measureExecution()`.
  Captures and evidence publishing are separate; execution stops before final
  cleanup and browser release. Session flushing remains separate, according to
  the [Reporting contract](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#timing-measured-by-the-caller).

API contracts and the `UI_API` precondition are documented in this README.
`AutoExPurchaseSession` remains an internal boundary of the consumer runtime;
there is no active TODO for generic extraction. Annotations and JUnit lifecycle
remain in the test-scoped adapter; the browser and publishing belong to the main runtime.

</details>

### Shared support and source sets

| Owner | Contract |
|---|---|
| AutoEx `src/main/java` | pages, journeys, API, and `runtime`: browser, report, resolved profile, network mapping, and customer setup; no JUnit/Kit |
| AutoEx `src/test/java` | business tests and suites in `atf.autoex.tests`; JUnit adapters in `atf.autoex.tests.extension`; tests do not call other test classes |
| `atf-test-kit.lifecycle` | `TestRunInitialization`, cleanup, and compensation; a package in the existing Kit, not a new module |
| `atf-ui` | `UiNetworkInspector.observationCursor()` / `observationsSince(...)` and `UiScreenAudit`: shared terminal observation and PNG validation; does not calculate the application verdict |

### Runtime in main and the JUnit boundary

`atf.autoex.support` no longer hosts classes in test. Reusable capabilities have
explicit inputs and are published in main:

| Package / class | Responsibility |
|---|---|
| `runtime.AutoExE2eRun` | browser/checkpoint facade, without runner context |
| `runtime.AutoExReportSession` | report session and environment metadata; the caller owns its duration |
| `runtime.AutoExObservedExchangeMapper` | explicit UI → Reporting bridge, with observed headers and body availability |
| `runtime.AutoExRunLifecycle` | completion port with typed callbacks; keeps the runtime independent of Kit |
| `runtime.config` | project root and profile with Reporting enums already resolved |
| `runtime.account.AutoExCustomerApiSetup` | API customer setup with cleanup armed before mutation |

`extension.AutoExE2eExtension` retains the condition, Store, and ParameterResolver.
`AutoExRunFactory` resolves annotations and uses `TestRunInitialization`;
`AutoExRunLifecycleAdapter` delegates capture/cleanup/close ordering to Kit.
`AutoExEvidenceProfileAdapter` converts Kit declarations before main.

Kit and Console dependencies remain test-scoped; main has no JUnit/Kit.

`AutoExRunLifecycleAdapterComponentTest` verifies the primary error, all
suppressed errors, and closure after failure. `AutoExRuntimeBoundaryComponentTest`
tests the mapper and publishes a report through the runtime with local DOM,
actions, and a real capture; this is not execution of the remote site.

- The journey is not copied for another profile; UI+API adds evidence and

  explicit preconditions; it does not replace order/invoice confirmation.

- `AutoExAccountCleanupRecoveryComponentTest` locally verifies rejected order

  confirmation in UI/UI_API: the real validator and checkpoint preserve

  the expected value, single POST, original capture before cleanup, and deletion

  of the owned account. The next invocation receives an independent browser context.

  The fixture arms account ownership; it does not certify remote registration

  or failures at other journey points.
- [UI/UI_API cart test](../../src/test/java/atf/autoex/tests/component/navigation/AutoExAccountCleanupRecoveryComponentTest.java)
  passes through the real `CartPage`, `AutoExCartUiFlow`, and `AutoExCartFlow.checkout`.
  An incorrect DOM price preserves `AutoExCartValidationException` and the checkpoint cause;
  checkout is not activated and the local POST is not replayed. The cart capture
  precedes owned cleanup; the next invocation validates a correct cart and enters
  checkout once in a fresh context. The fixture does not certify remote
  registration, public catalog addition, or every Cart branch.

- [Failure after account setup](../../src/test/java/atf/autoex/tests/component/navigation/AutoExAccountCleanupRecoveryComponentTest.java)
  uses native registration through `AccountPage`, without manually arming the fixture.
  The same controlled error after Continue remains primary in UI/UI_API; signup and
  creation happen once. Cleanup deletes only the owned identity; a foreign identity
  rejects deletion and adds a secondary diagnostic. The initial capture, FAIL
  verdict, and fresh context for the healthy neighbor are preserved.
  Routes/forms are local: the test does not certify remote registration or the
  complete alternation of E2E profiles. Successful setup does not imply a PASS scenario.
- `AutoExE2eSuite` retains the complete selection. Reducing repeated purchases

  for evidence first requires adapter tests for success and failure.

The rest of the migration follows the [testing guide](../../../docs/execution/ATF_Testing_Guide.md#separating-business-flows-ui-flows-and-validations),
preserving order confirmation, invoice, and account cleanup.

### Readiness before checkout

`CartPage.proceedToCheckout` waits, with a bounded timeout, for the control to
become visible through the instrumented `AutoExUiActions.waitForVisible` port,
then performs the normal click with the existing uniqueness check. It does not
condition synchronization on button text and does not repeat the mutation.
Permanent absence or two controls stop the transition and remain in the reported sequence.

- The post-registration identity/cart are read again by the business gate before
  this action, according to the [explicit contract](../journeys/README.md#cart-gate-and-account-owner).
  Locator synchronization and business comparisons have separate owners and evidence.

`AutoExCheckoutReadinessComponentTest` tests a control inserted after
navigation, one that is absent, and an ambiguous one using the real browser and
recorder. Cart oracles remain independent; this local synchronization does not
implement the [catalog BE policy](../api/README.md#catalog-be-policy), which does not replay checkout.

<a id="isolated-ui-execution"></a>
## Isolated UI execution

[AutoExIsolatedUiLauncher](../../src/test/java/atf/autoex/tests/component/worker/AutoExIsolatedUiLauncher.java) runs the complete selected JUnit suite
or no-argument method in the [contained worker](../../../atf-ui/src/main/java/atf/ui/worker/README.md).
The canonical E2E suite remains the default; its selectors, shared state and
extensions are unchanged.

External journeys still require explicit
`-Datf.autoex.e2e.enabled=true`. Disabled, empty, skipped-only and failed selections cannot pass.

```powershell
mvn -pl atf-test-auto-ex -am -Pisolated-ui -DskipTests "-Datf.ui.selection=atf.autoex.tests.component.purchase.AutoExCheckoutReadinessComponentTest#delayedCheckoutBecomesVisibleBeforeExactlyOneClick" verify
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
