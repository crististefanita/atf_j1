# AutoEx — Journeys and synchronization

## At a glance

Page transitions, account lifecycle, causal observations and business gates.

[Module overview](../../README.md) · [Documentation index](../README.md)

## AutoEx test contract

<details>
<summary><strong>Contract, owners, and proofs — AutoEx test contract</strong></summary>


- `@AtfE2eTest` and `@AtfTestChannel(UI/UI_API)` classify tests by boundary and
  channel; UI is the usual business selection.
- The shared `@AtfUiEvidence` contract in Test Kit declares flow form and
  capture policy separately; the AutoEx adapter maps it to a Reporting profile.
  The variant with one success capture uses `FINAL_AND_FAILURE`: it adds no
  checkpoint captures but retains the terminal capture and one on failure.
  `CONFIGURED` inherits the actual axis from `reports.evidence`; missing capture
  configuration there inherits Reporting policy. Direct and composed
  declarations are resolved before resources, with a conflict diagnostic;
  metadata alone does not start the browser or lifecycle.
- `@UiReportSubdirectory("auto-ex")` and `@AtfConsoleMessages(DETAILS)` keep
  consumer output and diagnostics in the specified location/policy.
- `AutoExE2eExtension` composes a per-test session; `AutoExE2eSuite` runs
  classes sequentially and shares the report.

### Evidence configuration

| Key under `automationExercise.reports.evidence` | Default | Effect |
|---|---|---|
| `flowMode` | `screen-checkpoints` | `screen-checkpoints` or `unified-flow` |
| `screenshotPolicy` | inherits Reporting | `each-checkpoint`, `final-only`, `failure-only`, `final-and-failure`, `none` |
| `actionDetailsMode` | `included-collapsed` | `included-collapsed` or `summary-only` |

Precedence is configuration → explicit axis from `@AtfUiEvidence`, direct or
composed. Channel selection remains separate; evidence configuration does not
enable the API, select business steps, or allow mutation replay. Unknown keys
and values are rejected before the browser starts.

### Cart gate and account owner

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-28px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Journey["Journey"] -->|cere checkout| Business["Cart flow"]
    Business -->|observes| Port["Cart port"]
    Port -->|implemented by| UI["UI adapter"]
    UI -->|bounded wait| Identity["Visible identity"]
    Identity -->|observes| Snapshot
    UI -->|operates| Page["CartPage"]
    Page -->|instruments| Recorder["Recorder"]
    Business -->|compares| Snapshot["Expected<br/>/ observed"]
    Business -->|publishes| Adapter["Assertions"]
```

<details>
<summary><strong>Legend — gate and lifecycle without page ownership</strong></summary>

- `AutoExCartFlow` does not import browser, JUnit, configuration, or Reporting. It reads a snapshot, compares product/price/quantity/total, and allows checkout only after a PASS gate and result publication.
- Missing observation fails.
- `AutoExCartUiFlow` implements the port through `CartPage`; the evidence mapper retains the four assertions and existing checkpoint. Timeout or failed publication does not authorize continuation or repeating the mutation.
- `AutoExAccountLifecycle` belongs to `AutoExE2eRun`. All `AccountPage` instances and cleanup see the same identity and deletion state.
- Uncertain creation remains tracked; a different identity or borrowed account is not eligible for deletion. A deletion started without confirmation is not repeated.
- After registration, `AutoExCheckoutFlow` rereads the current identity and cart before checkout. The expected identity is `signupName()` of the account created by this test; the expected cart comes from product configuration.
- `AutoExCheckoutAccess` publishes five comparisons in `CHECKOUT_PRECONDITIONS`: customer, product, price, quantity, and total. A missing/foreign account, a difference, or failed publication blocks the single activation; the account/cart are not recreated.
- The business gate does not import browser, configuration, or Reporting. The `AutoExCheckoutUiFlow` adapter observes pages, while the mapper retains full comparisons before the configured preview.

| In diagram | Full meaning |
|---|---|
| Journey | Purchase journey |
| Cart port | AutoExCartPort |
| Recorder | PlaywrightActionSequence |
| Expected / observed | Expected + observed order line |
| Assertions | AutoExCheckoutAssertions |
| operates | reads and acts |
| publishes | publishes the result |

</details>

<details>
<summary><strong>Details — gate and lifecycle without page ownership</strong></summary>

- Business failure remains the primary cause even if publication fails; the publication cause is suppressed.

- `AutoExCheckoutAccessComponentTest` and `AutoExCheckoutUiGateComponentTest` probe the model and real public review stage, including rejections; purchase vocabulary retains all 14 distinct checkpoints.

- `AccountPage.awaitLoggedInName()` uses `AutoExCustomerIdentityObservation`: a read-only observation of one visible identity with non-empty text, within the existing native budget. The locator waits for non-empty text through Playwright, including after document replacement; it does not poll with `count()` reads during the transition.

- Expected customer identity remains exclusively in the business gate.

- Permanent absence, empty text, or an ambiguous selector stops observation; diagnostics retain URL, cardinality, visibility, last text, and native cause. A visible foreign customer is rejected by the gate, without checkout.

- `loggedInNameIfPresent()` remains an immediate observation for its callers; checkout review uses the bounded capability. The local browser proof `AutoExCustomerIdentityObservationComponentTest` goes through the page and adapter; fixtures cover delayed, immediately/eventually foreign, absent, empty, ambiguous identity, delayed text, and replaced document.

- Visibility after the deadline does not extend the budget or allow checkout after rejection.

</details>

| Local test | What it demonstrates |
|---|---|
| `AutoExCartFlowComponentTest` | observation/gate/publication/checkout order; wrong or missing field, timeout, and preserved primary cause |
| `AutoExCartDomComponentTest` | port uses the real page and recorder; incorrect price blocks the click and produces one correlated failure in Extent |
| `AutoExRuntimeBoundaryComponentTest` | 2xx response, 503, `requestFailed`, and missing exchange; neighboring route/method/resource, transport/modal correlation, and API assertion ownership |
| `AutoExAccountLifecycleComponentTest` | shared owner across pages, uncertain creation, different identity, and deletion started without confirmation |

The DOM component report intentionally contains one PASS and one FAIL scenario.
The test passes only if both results and checkout blocking are correct; this is
a controlled proof, distinct from the public shop's E2E report.

### Purchase stages and UI adapter

`AutoExPurchaseJourney.execute` is the composition root: it captures catalog,
profile, demo payment, and cleanup destination in `AutoExPurchaseInputs`, keeps
search and API precondition, then composes the coordinator with the per-purchase
adapter. `AutoExPurchaseFlow` knows nine semantic stages, without browser,
configuration, JUnit, or Reporting. `AutoExPurchaseUiFlow` owns pages and UI
observations; `AutoExPurchaseAssertions` projects existing rules into report rows.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Root["Composition"] -->|captures| Inputs["Inputs"]
    Root -->|composes| Flow["Purchase flow"]
    Inputs -->|supplies| Adapter["UI adapter"]
    Flow -->|requests a stage| Adapter
    Adapter -->|publishes verdict| Gate{"Checkpoint"}
    Gate -->|PASS| Next["Next stage"]
    Gate -->|FAIL or error| Stop["Cleanup"]
```

<details>
<summary><strong>Legend — gates before the next mutation</strong></summary>

- Order remains product → add → cart → registration → review → payment → order → invoice → cleanup.
- Cart retains `AutoExCartFlow` and its business exception, including publication cause.
- UI/API retain the same checkpoint, passive observation after add, and UI confirmation: a rejected/unobserved response does not wait for the success modal; modal timeout after 2xx produces a failed UI comparison at the checkpoint.
- `AutoExPurchaseFlowComponentTest` checks stopping without retry at every stage; `AutoExPurchaseUiAdapterComponentTest` probes real pages/adapter with an instrumented port, including missing values and transport without confirmation.
- No extraction alone proves equivalence of all remote profiles.

| In diagram | Full meaning |
|---|---|
| Composition | Journey · composition root |
| Inputs | Purchase inputs · independent expectations |
| Purchase flow | Purchase flow · stage order |
| UI adapter | UI adapter · pages + observations |
| Next stage | next stage |
| Cleanup | stop + lifecycle cleanup |

</details>


</details>

## Product transition confirmation

`ProductsPage` passes the configured name through `AutoExCatalogPagePort` to
`AutoExProductTransition`. The consumer validates the numeric same-origin route
without query/fragment before the single native click.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Click["One native click"] -->|commit| Document["Observed<br/>document GET"]
    Document -->|520, 525, or queue-full| Recover["Exact<br/>bounded GET"]
    Recover -->|same attempts| Document
    Document -->|2xx + owned route| Product["Configured name"]
    Product -->|confirms| Audit["Action + verdict"]
```

<details>
<summary><strong>Legend — deadline, rejection, and evidence</strong></summary>

- **Document** means the method, status, and URL of the main response; an apparently correct heading in a 403 response does not authorize continuation.
- If the vignette appears after the pointer action, the existing handler can activate the visible `Close` control once, within the same budget. Explicit DOM activation remains distinct from pointer input; the product click is not repeated, and the vignette is not bypassed by direct navigation.
- Missing or ambiguous Close retains FAIL.
- The child `Google vignette Close` fact is INFO and includes the observed duration; it is already included in `Click` and is not added to timing again.
- **Exact GET** reuses AutoEx policy and the same action budget; the scope retains the attempt count between observations. A backoff that does not fit is rejected; POST and a foreign origin are not recovered.
- **Configured name** is compared independently with the visible heading. A wrong name, incomplete or replaced document, and exhausted attempts retain FAIL.
- Purchase adapter overloads implement the typed intent `openFirstProduct(expectedProduct)`, not the old lower-level click. Rejection of this transition preserves the same exception and stops both the later business checkpoint and add-to-cart.
- **Deterministic deadline** is tested through the real `clickAndAwait` owner, with a controlled clock in UI's `ObservationBudgetComponentTest`: pointer, observations, and final check consume the same 1100 ms budget. Exhaustion does not publish PASS or repeat the pointer action.

</details>

<details>
<summary><strong>Details — deadline, rejection, and evidence</strong></summary>

- **Bounded observation** natively awaits the heading or queue-full message and reads DOM identity and the resolved locator's text in a single snapshot, without parsing the message or a separate visibility read. the already confirmed URL is not awaited again; the document GET is checked before observation and product acceptance, within the same deadline.

- **Browser fixture** prepares the document and render capture within the existing 3-second navigation budget, without activations or product requests. The functional action retains 1100 ms; the test no longer infers deadline compliance from browser wall-clock time or two slow GETs.

- `AutoExReadOnlyBudgetBoundaryComponentTest` measures timeouts passed to the browser adapter for two real GET recoveries: both borrow the remaining budget, and the second receives less than the first. An independent counter confirms one pointer and three GETs total; a renewed timeout is rejected.

- **Audit** includes the single activation and confirmation duration, original cause, and observed method/status/path. GET recovery does not double the duration with a second timed action and does not repeat the click, account, cart, or payment.

`AutoExProductTransitionComponentTest` checks the nominal case, delayed heading, recoverable 520/525/queue-full, including delayed queue-full with whitespace normalized by the locator, persistent 520/525, POST 525, 403, wrong or ambiguous product, missing document, unsafe target, and POST. It also probes the post-click vignette: delayed/missing/ambiguous Close, no dismissal, and continuation to 520→200, with independent native counters.

</details>

## Purchase journey

<details>
<summary><strong>Details — purchase journey</strong></summary>

The scenario combines [Test Case 14 — Place Order: Register while Checkout](https://automationexercise.com/test_cases#collapse14)
with [Test Case 24 — Download Invoice after purchase](https://automationexercise.com/test_cases#collapse24):

1. opens the store and searches for the configured product;
2. checks the product, price, availability, and quantity in details/cart;
3. registers a synthetic account at checkout and checks addresses and order;
4. completes demo payment, checks confirmation, and downloads the invoice;
5. deletes the synthetic account and checks the terminal state.

`CheckoutPage.downloadInvoice()` passes the artifact name and path to
`AutoExInvoiceReader`, which reads observed content without a browser or verdict.
`AutoExInvoiceValidator` compares name, customer, amount, and availability;
`AutoExInvoiceAssertions` only converts results for Reporting.

| Boundary | Component test |
|---|---|
| UTF-8 reading, missing artifact, and preserved IO error | `AutoExInvoiceComponentTest` |
| Wrong identity/amount/file, without filling observations from expected values | `AutoExInvoiceComponentTest`, `AutoExPurchaseBusinessComponentTest` |
| Remote order and invoice | E2E journey; components do not certify the public service |

| Stage | Business expectation | Expectation source |
|---|---|---|
| Search and product | identity, exact price, and availability | YAML catalog |
| Cart | product, unit price, quantity, and line total | catalog + quantity calculation |
| Checkout | recipient, company, both address lines, city/state/postal code, country, and phone in both addresses | YAML registration profile |
| Review order | same cart line and grand total | catalog + calculated total |
| Demo payment | form and order confirmation | site's UI contract |
| Invoice | downloaded file, customer, and this order's amount | current identity and total |
| Cleanup | account deleted and return to store | identity created in this run |

`AutoExCheckoutAssertions` compares address lines after normalizing
presentation spaces and applies the same rule to the cart and checkout rows. A
correct name cannot hide an incorrect postal code, phone, price, or quantity.

### Complete invoice amount validation

The validator extracts the clause after `total purchase amount is`, with an
optional case-insensitive `Rs.` prefix. The clause ends at the line/artifact
end or at a sentence period followed by horizontal whitespace or end of input;
decimal points and internal spaces remain part of the observation.

| Criterion | Contract |
|---|---|
| Syntax | ASCII digits, optional period and at least one fractional digit; no sign, exponent, suffix, or thousands separators |
| Value | `BigDecimal.compareTo` against the independent expected value; `1000`, `1000.0`, and `1000.0000` are equivalent |
| Diagnostic | full observed value, without currency prefix or sentence punctuation; no repair from expected or a numeric prefix |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Amount["Observed amount"] -->|extracts| Syntax["Syntax"]
    Syntax -->|valid| Value["BigDecimal"]
    Syntax -->|invalid| Check["Invoice amount"]
    Value -->|compares| Check
```

<details>
<summary><strong>Legend — observation, syntax, and verdict</strong></summary>

- The observer captures browser facts; the readiness check evaluates the expected product state. A successful response alone does not confirm the journey.


| In diagram | Full meaning |
|---|---|
| Observed amount | clause read from the artifact; not completed from expected |
| Syntax | validates the entire token, including spaces and unsupported suffixes |
| BigDecimal | compares only a syntactically valid observation with the expected total |
| Invoice amount | FAIL for invalid syntax or a different value; PASS only when both criteria are met |

</details>

`1000.00oops`, `1000.00.99`, `1000,99`, and `1000 99` remain FAIL with the
faithful actual value; `1000.00. Thank you.` retains the nominal form. Filename,
customer, and availability have independent checks. Both
`AutoExInvoiceAssertions` overloads retain the verdict and values; the adapter
and preview do not reevaluate the amount or change the configured display limit.

[AutoExInvoiceComponentTest](../../src/test/java/atf/autoex/tests/component/journey/AutoExInvoiceComponentTest.java)
tests the real UTF-8 file, invalid forms, equivalent scales, and both adapters
through audited assertions. Publication acceptance runs the same checkpoint on
local artifacts, individually and through a filtered suite: JUnit and Extent
retain FAIL, while the healthy case remains PASS in the shared report. This test
does not certify a faulty invoice from the public service or repeat the download.

### Causal invoice download

`CheckoutPage` requests the download through the checkout port; `AutoExE2eRun` composes
`AutoExInvoiceDownload`, and `PlaywrightActionSequence.download(...)` records
activation and event waiting in a single measured action.

| Observation | Decision within the initial budget |
|---|---|
| Download event received | reads the artifact; validator independently compares customer and amount |
| Queue-full main document, GET to exact same-origin invoice href | may retry only that GET, according to `storeAvailability`; the click is not repeated |
| POST, foreign document, or another route | rejects recovery; does not substitute the method or target |
| Event absent, attempts exhausted, or backoff does not fit | Download action FAIL, with duration and cause; no new deadline |

- Accepted route is `/download_invoice/` followed by the observed numeric suffix,
  without query or fragment. An invoice is not inferred from expected or an old file.
- Listeners are scoped to the operation and removed on success or failure. A
  distinct cleanup error is suppressed on the original cause, without self-suppression.
- `AutoExInvoiceDownloadComponentTest` probes download, queue-full, rejections,
  and the single click; `PlaywrightDownloadComponentTest` protects the generic recorder.

`AutoExInvoiceValidator` checks invoice text; the mapper retains the result.
An existing but empty file, or one for another order, produces FAIL. These rules
are tested with positive and negative business data in `AutoExPurchaseBusinessComponentTest`.

- Catalog, identity, and payment use demo values from YAML; email and password
  are unique per run.
- Account cleanup is armed before registration submit, and a cleanup error does
  not mask the primary cause.
- Captures redact form fields. The value returned by `Get text` is used only in
  the in-memory assertion; the `atf-ui` recorder retains `[REDACTED]` in the
  report and trace without preventing validation of the actual text.

- Before reading each address, `AccountPage` waits for the configured synthetic
  name in the delivery and invoice containers, respectively.
- The journey then validates the full address and order review using the
  semantic `waitForText` condition, not a fixed `sleep`.
- `AutoExCheckoutAddressComponentTest` checks wait → read ordering for both
  locators; the generic action remains owned by `atf-ui`.

- The CMP dialog is handled through its visible interface, choosing the
  minimum for optional purposes.
- If the Google vignette appears, the consumer handler explicitly activates
  the visible “Close” control and checks that the URL fragment disappears.
- The handler does not hide/remove the overlay, fabricate hashes, or use a
  forced click; the opt-in mechanism is bounded below.
- During cleanup, a page still on `#google_vignette` is replaced by explicit
  navigation to the store before account deletion. ATF records the navigation,
  and it does not rerun payment; failure evidence is captured before recovery,
  and the initial verdict remains FAIL.

### Vignette and JavaScript activation

AutoEx uses `zoomPercent: 70`. Only the Close control of a real vignette calls
`clickWithJavaScript(..., postcondition)` from `atf-ui`; other business actions
remain Playwright pointer clicks. Configuration does not silently change the
zoom or enable a general JavaScript fallback.

| Responsibility | Owner / contract |
|---|---|
| Ad handling | `AutoExVignetteHandler`: vignette fragment present and one visible Close control in the frame |
| Asynchronous loading | only after observing the fragment, read-only wait for a visible/active Close in the iframe within the browser timeout; no `sleep` or pause to provoke an ad |
| Ad absent | `dismissIfPresent` immediately returns `false`; if the fragment disappears on its own during the wait, it does not invent a Close click |
| Passive observation | before activation, `Observed Google vignette` retains the real URL and calculated CSS zoom; it does not request or modify the ad |
| Activation | `atf-ui`: one unique/active target, one `HTMLElement.click()`, no automatic retry |
| Result | read-only callback waits for fragment removal; the action passes only after that |
| Report | distinct `JavaScript click` row, real selector, duration, and explicit observation “not a trusted pointer click” |
| Limit | DOM activation does not certify pointer geometry at 70% or success of the next business step |

Generic API tests belong to `atf-ui`; AutoEx checks ads that appear naturally
in real UI/UI_API flows, without artificial ad tests. Pointer geometry at 70%
has a neutral contract and tests at the
[UI owner](../../../atf-ui/README.md#native-context-geometry).
The context uses native CSS viewport and DPR, without injected CSS zoom. CSS
observation of the vignette describes the page, separately from context scale;
the explicit Close policy and fragment check remain unchanged.

- The vignette is optional and controlled by the site/AdSense. ATF does not
  know this store's effective eligibility/frequency settings.
- An ad in the catalog does not prove interruption of account deletion. We do
  not reset frequency through cookies/storage or artificially extend the flow
  to obtain another ad; transition acceptance remains distinct from the nominal regression.

### Created account and cleanup under vignette

Cleanup also handles a visible `queue full` document remaining after payment.
It preserves the initial failure and returns to Home through a GET before
checking identity.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Failure["Failure"] -->|preserves cause| Evidence["Evidence"]
    Evidence -->|interrupted document| Home[GET Home]
    Home -->|checks| Identity["Identity"]
    Identity -->|once only| Delete[Delete account]
```

<details>
<summary><strong>Legend — recovery without payment replay</strong></summary>

- The trigger is a document outside the configured host or the exact visible `queue full` message; the POST route is not reloaded.
- Home uses the existing bounded GET policy. Recovery failure is secondary to the business cause; it does not authorize another registration or payment.
- A different identity or deletion already started blocks the mutation. Confirmation requires the URL, heading, and one deletion navigation, as in the nominal flow.
- `AutoExAccountCleanupRecoveryComponentTest` checks real browser documents with controlled local responses; it does not certify public service availability.

| In diagram | Full meaning |
|---|---|
| Failure | Business failure |
| Evidence | Failure evidence |
| Identity | Owned identity |
| once only | allows once only |

</details>

| Observed situation | Behavior | Safety limit |
|---|---|---|
| Creation confirmed | `AccountPage` retains confirmation before the checkpoint and Continue navigation | page change does not turn the created account into cleanup `NO_OP` |
| Creation submit interrupted | retains that the attempt started; if the store document was lost, reopens it and attempts login with the current identity | does not assume missing confirmation means no account; failure remains primary |
| Cleanup starts or is interrupted by vignette | navigates to Home and publishes observed trigger and destination | at most one continuation after a new interruption; no injected DOM, fabricated hash, or payment retry |
| Customer logged out | reauthenticates only the already confirmed synthetic account | header name must exactly match the run identity before Delete account |
| Deletion confirmed | immediately disarms the callback, before capture and Continue | a later error does not repeat deletion of an already removed account |

Generic capture ordering and preservation of the primary cause and `suppressed`
errors are tested in Test Kit. Successful recovery and deletion do not promote
the initial failure to PASS; cleanup failure remains secondary. Ad activation
and business recovery are distinct mechanisms: closing the overlay is not
accepted as confirmation of account creation or deletion.

### Delete account — interrupted navigation

Deletion is tied to the run's synthetic account, not a generic heading.
`AutoExAccountDeletionAttempt` passively observes requests to the configured
endpoint from before the click through confirmation; it does not change traffic
or depend on UI_API inspector activation.

| Observed state | Business decision |
|---|---|
| Deletion request already started | waits for destination; no replay, including during cleanup failure |
| Vignette closed, zero requests, destination not reached | allows at most one navigation continuation, not a retry of an executed deletion |
| Before continuing | reloads Home; requires the same exact identity, visible Delete account, and still zero requests |
| Different identity or ambiguous state | FAIL; does not delete another account or repeat payment, registration, or arbitrary login |
| Confirmation | exact URL `/delete_account`, visible `account-deleted` heading, and exactly one document-type GET navigation in a complete snapshot; then disarms cleanup |
| Second interruption without confirmation | FAIL with evidence before recovery; no continuation loop |
| Additional traffic without navigation | does not become a second navigation; ACTUAL retains the total count and each observation: method, resource, navigation, and redirect path, without query or credentials |
| Zero/two navigations, unexpected method/resource, or incomplete diagnostic | FAIL; does not relax the condition to “at least one” |

`Traffic.singleDeletionNavigation()` checks the business navigation, while

`startedRequests()` separately protects every observed request against

replay. Two browser events do not certify two clicks or two

HTTP executions on the server; the report does not claim to measure server-side effects.

The listener and redirect diagnostic remove the query and fragment before
parsing the address because they do not participate in matching. An external
font URL with `|` in its query does not interrupt cleanup; the owned request
retains the counter and typed diagnostic, without query or fragment.
`AutoExBusinessFaultComponentTest` probes both cases in the browser and the redirect path.

- Observed continuation publishes a separate Gherkin step, request count before
  continuation, and revalidated identity; two UI clicks are not presented as
  two deletion requests.
- `AutoExAccountDeletionProgress` is the pure safety rule; the component test
  also checks rejection after any request has started and absence of permission
  when no interruption was observed.
- E2E tests use only real business flows at 70%; they do not inject overlays,
  hashes, responses, or fabricated ad navigations.
- Ad intermittency is handled by `dismissIfPresent`, not by retrying the whole
  test. A missing Close after timeout or an ambiguous target remains an error;
  there is no general `catch` that turns unconfirmed deletion into success.

`AutoExAccountUiE2eTest` directly checks account self-service: opens the store,
registers a synthetic customer, checks identity, deletes the account, and
confirms return to Home. Select it manually as a focused regression or through
the full UI gate, independently of checkout/payment.

`AutoExExistingCustomerUiApiE2eTest` prepares a customer through the public API
during setup, then checks login and deletion through UI. Setup and causal
browser traffic remain distinct; both paths reuse the
`AutoExLiveApi`, without automatic mutation retries.

</details>

## Cart and session continuity

`AutoExCartUiE2eTest` delegates two independent stories to `AutoExCartJourney`.
Each method receives an isolated browser session through the same ATF extension.

| Story | Business interactions | Verified result |
|---|---|---|
| Recalculation and removal | adds one unit, then the configured quantity of the same product, then removes the row | unit price, combined quantity, calculated total, and empty cart message |
| Guest cart after login | creates a synthetic account, logs out, adds the product as a guest, and logs in again | same identity and cart line before/after login; then explicit deletion |

- Quantity: the site does not allow direct editing in a row; the test adds the
  same product again, without DOM mutations or an invented endpoint.
- Expectations: `Catalog.withQuantity(...)` calculates the total; the search
  result is awaited before opening the product.
- Empty cart: reads visible `#empty_cart`, not the hidden element with the same name.
- Vignette: Close activation is the only JavaScript opt-in; the contract and
  pointer limit are described [above](#vignette-and-javascript-activation).
- Audit: Overview/System publishes the engine, headless setting, and configured
  zoom. The `Viewport` row separates requested output from effective CSS
  viewport and DPR; closing the ad does not change the business verdict.
- Ownership: `support.cart` owns journeys, `support.trace` owns Gherkin
  statements and the `AutoExTraceStep` port; purchase remains separate, and
  Reporting accepts both vocabularies.

## Site routes and locators

<details>
<summary><strong>Contract, owners, and evidence — Site routes and locators</strong></summary>

### Vocabulary and addresses

| Value | Owner | Use |
|---|---|---|
| Public site identity | `AutoExSite.PUBLIC_BASE_URI` | canonical Java reference; the effective endpoint remains `baseUrl` from YAML/override |
| Fake component endpoint | `AutoExApiFixture.BASE_URI`, only in `src/test` | deterministic transport and offline evidence; no call to the public site |
| API routes | `AutoExApiRoute` | the API factory and `AutoExRoutes.PRODUCTS_API` alias use the same definition |
| Form/query and JSON fields | `AutoExApiFormField`, `AutoExApiJsonField` | typed account, authentication, search, and catalog reads |
| Business API outcomes | `AutoExApiOutcome` | `responseCode`/`message` pairs; HTTP transport remains a separate contract |
| UI text and verdicts | `AutoExUiText`, `AutoExStoreAssertions` | shared pure rules for account, cart, and order pages and journeys |
| Search destination | `AutoExCatalogAssertions.searchLocation` | configured origin and path, a single `AutoExRoutes.SEARCH_PARAMETER`, with its exact decoded value |
| Reporting phases | `ReportUiContract.Phase` from Reporting | shared phase names, without a duplicate AutoEx catalog |
| Methods, headers, and MIME | `HttpMethod`, `HttpHeader`, `MediaTypes` from Core | shared protocol, including `APPLICATION_FORM_URLENCODED` |

The site's vocabulary remains separate from reusable primitives:

- the site constant is not a hidden fallback; the configuration test verifies
  propagation of another URL to the browser;
- wire fixtures remain an independent oracle from the serializer for field
  names, encoding, and omission of missing parameters, including negative cases;
- component tests verify partial and missing messages, duplicate queries,
  different domains, encoding, and configuration prefixes; tests do not replace
  the expected value with a value read from the same result;
- `AutoExRoutes` owns routes, `AutoExSelectors` owns selectors, and page objects
  consume the catalog without inline CSS; these are AutoEx contracts;
- `atf-ui` owns the [reusable CSS rules](../../../atf-ui/README.md#ui-locator-conventions)
  for `HtmlElement`, `HtmlAttribute`, and escaping; AutoEx exercises them on
  real markup without duplicating generic evidence with a synthetic DOM.

Run a Surefire method selector (`Class#method`) separately from `@Suite` classes:
the method filter can also reach suite discovery and produce
`NoTestsDiscoveredException`. For the evidence above, run `AutoExComponentSuite`
first, then run the selected business method or live suite separately.

### Reuse after the Practice Shop analysis

| Existing shared capability | Owner reused by AutoEx | Data that remains local |
|---|---|---|
| Classification, E2E activation, output, console, and evidence | `atf-test-kit`: annotations and `AtfE2eActivationPolicy` | site YAML and runner signals |
| Cleanup and preservation of the initial cause | `FailureAwareCleanup`, `FailureEvidenceCleanup` | AutoEx account identification and deletion |
| Browser, actions, capture, and redaction | `atf-ui` | AutoEx routes, selectors, CMP, and vignette |
| Per-scenario profile, assertions, and network inspector | `atf-reporting` | checkout expectations and association of observations with steps |

- Independence: there is no AutoEx → Practice Shop dependency; the Shop
  validators and log include that site's selectors, identity, and contract.
- Extraction: only a neutral API is moved, with the same behavior verified in
  relevant consumers; business logic is not transferred into infrastructure.
- Current increment: existing shared primitives are reused; address rules
  remain in `support.checkout`; cart and invoice have pure rules in `business`.

</details>
