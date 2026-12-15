# Shop — Journeys and synchronization

## At a glance

Page transitions, account lifecycle, causal observations and business gates.

[Module overview](../../README.md) · [Documentation index](../README.md)

## Purchase journey

<details>
<summary><strong>Details — purchase journey</strong></summary>

The guest journey uses the product and data declared in YAML:

```text
catalog → product → cart → guest checkout → billing → payment → confirmation
```

`ShopPurchaseFlow` composes the screens and checkpoints. The E2E test asserts
the observed result; it does not duplicate selectors, the request factory, or
the report lifecycle.

### Checkout gates

`ShopCheckoutFlow` coordinates the phases without Playwright; the Shop adapter
owns UI reads and API evidence.

```text
observe screen → publish checkpoint → PASS gate → grouped transition
                                      └─ FAIL → stop before next transition
payment check → PASS gate → explicit Confirm → order confirmation + INV number
```

`ShopCheckoutFlowComponentTest`, `ShopPurchaseCheckpointPublisherTest`, and
`ShopPurchaseStageInputsComponentTest` probe ordering, the gate, error
propagation, and stage boundaries without a browser.

- `ShopPurchaseCheckpointPublisher` builds and publishes checkpoints.
- `ShopConfiguration.CatalogSelection` and `ShopCheckoutConfiguration` provide
  only the data required by each stage; Home/Product/Cart receive a URI, name,
  and quantity, while Login/Registration receive the URI resolved at the
  composition root, not global configuration. `ShopCatalogFlow` consumes the
  same Catalog projection.
- The per-journey context provides separate immutable inputs; checkout does not
  receive the home validator.
- The coordinator keeps the PASS/FAIL gate separate from UI/API observation.
- `POST /payment/check` verifies the demo payment method. Explicit confirmation
  places the order.
- The `THEN` checkpoint links the confirmation message to the `INV-` number;
  the `UI_API` profile correlates the API response with the displayed number.

### Initial catalog loading

The journey projects only the collection endpoint from API configuration into
`CatalogInputs`. `ShopHomePage.open(homeUrl, catalogEndpoint)` explicitly links
this read to `ShopCatalogReadiness`; the single-URI compatibility overload
preserves the existing native wait.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Read["Read catalog"] -->|confirmed transient| Refresh["One home GET"]
    Read -->|2xx| Dom["DOM check"]
    Refresh -->|same deadline| Dom
    Read -->|rejection or exhaustion| Fail["FAIL"]
    Dom -->|product visible| Next["Catalog gates"]
    Dom -->|absent at deadline| Fail
```

<details>
<summary><strong>Legend — bounded repeated read and original evidence</strong></summary>

- `Await visible` retains the configured 20 s grid budget: the `Retry-After` pause, document GET, and final observation consume the same remaining time. Initial navigation and search waiting retain their existing contracts.
- Only the current request's response, from the main frame and the exact `/products` endpoint, can authorize a reload. Eligible conditions are 429/502/503/504 and a Chromium-confirmed connection reset/close, network change, or transport timeout.
- An absent response or unknown error does not authorize a retry.
- The reload is a GET of the home page. The application performs its native `GET`/`QUERY` read again, with the original method and body; no substitute API GET is sent.
- The business search, product click, cart, checkout, and order are not retried.
- HTTP 200 does not replace product visibility. A permanent rejection, second error, `Retry-After` beyond the budget, or different document stops loading.
- An external reload at the same URL is still a different document; the scope cannot receive a new deadline.
- `Catalog response`, `Retry catalog home GET`, and terminal diagnostics are INFO observations. The final verdict belongs to the DOM check; the original cause and FAIL are preserved.

</details>

<details>
<summary><strong>Details — bounded repeated read and original evidence</strong></summary>

- Diagnostics include the URL, document, product count, observed requests, and last response, without the body or authentication headers. With no HTTP response, the status is `unavailable`, separate from the transport error.

- Listeners close before the business gates. This explicit home-loading protocol is separate from the passive BE controller below; it does not change its opt-in or enable global retry or an API client in UI-only mode.

- `ShopCatalogReadinessComponentTest` verifies GET and QUERY over real loopback HTTP: delayed success, 503→200, reset connection, exhaustion, 200 with no products, 403, `Retry-After`, shared budget, replaced document, and ineligible routes/methods. Comparisons use the standard `Component assertions` step, collapsed by default, with the configured budget, 240 by default.

- The artificial fixture and test-owned server remain in test.

- Live verification compares the same class individually and through a filtered `ShopE2eSuite`, with one HTML report per launch. A sampled PASS does not prove continuous availability and does not retrospectively attribute the old incident to a 503; that artifact did not contain the required classification.

- The new diagnostics let the owner make this distinction without increasing the timeout or fabricating a PASS verdict.

</details>

### Catalog gates

`ShopCatalogPurchaseFlow` coordinates home, filters, product grid, and the
selected product through a semantic port. The per-journey adapter
`ShopCatalogPurchaseStage` reads the browser using immutable `CatalogInputs`;
the coordinator publishes each `ShopPurchaseCheckpoint` before the gate and
allows add-to-cart only after all four PASS verdicts.

Checkout receives `CheckoutInputs`, including the address lookup endpoint,
without `ShopConfiguration`, `CatalogSelection`, or `ShopHomeScreenValidator`.
[The capability proof](../../src/test/atf/shop/flow/ShopPurchaseStageInputsComponentTest.java)
checks the input set and forbidden types, independently of reflection order.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Inputs["Inputs"] -->|supplies| UI["Catalog stage"]
    Flow["Catalog flow"] -->|requests screen| UI
    UI -->|returns| Checkpoint["Checkpoint"]
    Checkpoint -->|publishes| Report["Observer"]
    Report -->|publicat| Gate{"Verdict"}
    Gate -->|PASS| Next["Transition"]
    Gate -->|FAIL| Stop["Stop"]
```

<details>
<summary><strong>Legend — observation, publication, and transition</strong></summary>

- `ShopCatalogPurchaseFlowComponentTest` checks each screen with an incorrect or missing value, timeout, and publication failure: no retry, add-to-cart, or next observation occurs after an error. The checkpoint keeps UI and API separate; validators, configured expectations, and traffic ordering are not reconstructed in the coordinator.
- A timeout before observation does not invent a checkpoint with nonexistent data. The short labels have these meanings:

| In diagram | Full meaning |
|---|---|
| Inputs | CatalogInputs · selection + capabilities |
| Catalog stage | Catalog stage · UI/API observations |
| Checkpoint | immutable checkpoint |
| Observer | report observer |
| Transition | next screen / add |
| Stop | stop before mutation |
| published | successful publication |

</details>
### Screen and locator contracts

`ShopScreen` defines the semantic identities, while `@ShopPageContract` binds
page objects to routes and required controls. Checkout screens share the same
application route; the distinction among cart, guest identity, billing,
payment, and confirmation comes from the observed contract, not the URL.

| Screen | UI route | Observed contract |
|---|---|---|
| `HOME` | `/` | navigation, banner, filters, grid, pagination, and footer |
| `PRODUCT` | `/product/*` | product, price, description, quantity, and add-to-cart |
| `CART` | `/checkout` | selected product, quantity, and checkout continuation |
| `GUEST_CHECKOUT` / `BILLING` | `/checkout` | guest identity, address, and form continuation |
| `AUTHENTICATED_CHECKOUT` | `/checkout` | continuation action for the authenticated session |
| `PAYMENT` / `CONFIRMATION` | `/checkout` | demo method, payment check, and order confirmation |
| `LOGIN` / `ACCOUNT` / `REGISTRATION` | `/auth/login`, `/account`, `/auth/register` | authentication controls, account identity, and registration form |

`ShopLocators` owns the selectors used by page objects. In the catalog,
`ShopProductSelector` identifies the product by its full name within its card
and escapes the dynamic value; this keeps the test independent of the product's
rotating ID and partial matches. Stable hooks (`data-test`, `id`, `name`, `href`)
are preferred over visual classes or ambiguous selectors; the generic CSS
convention is in [`atf-ui`](../../../atf-ui/README.md).

### Gherkin vocabulary and journey cardinality

`ShopPurchaseTraceStep` is the local dictionary of static statements. It does
not store the product, quantity, URL, or exchanges in the enum; these are
runtime observations/evidence. For guest checkout, the published vocabulary is:

| Order | Keyword | Checkpoint |
|---:|---|---|
| 1 | `GIVEN` | catalog home |
| 2–4 | `AND` | filters, product grid, and product page |
| 5 | `WHEN` | cart contains the configured product and quantity |
| 6–9 | `AND` | guest checkout, billing, payment method, and payment check |
| 10 | `THEN` | order confirmation |

The details that define the consumer contract are:

- `SETUP` for authentication remains outside the ten guest checkpoints;
- the authenticated branch uses `AUTHENTICATED_CHECKOUT` instead of guest checkout;
- `ShopPurchaseTraceStepTest` protects the vocabulary, while
  `ShopPurchaseCheckpoint` separates UI assertions from `UiApiValidationEvidence`;
- when both forms of evidence exist, they appear under the same Gherkin
  statement, without a second step with a duplicate title.

The generic visual form is in the
[Reporting contract](../../../docs/reporting/ATF_Reporting_Contract.md#request-evidence).

</details>

## E2E variants

<details>
<summary><strong>Details — E2E variants</strong></summary>

`ShopE2eSuite` declares `suite` scope through `@ConfigurationParameter`,
Jupiter engine ordering through `ClassOrderer.OrderAnnotation`, and disabled
parallel execution. Classes run in the `@Order` shown below. Running the suite
creates external effects in the Practice Shop demo; use component tests for
variations that do not need a browser or server.

| Order | Class | Specific contract |
|---:|---|---|
| 1 | `ShopNewAccountPurchaseE2eTest` | registers a synthetic account and confirms login in `SETUP`, then completes the authenticated purchase |
| 2 | `ShopAuthenticatedPurchaseE2eTest` | logs in with an existing account in `SETUP`, then makes an authenticated purchase; in the suite, reuses the account created in step 1 |
| 3 | `ShopPurchaseE2eTest` | guest purchase with UI validations and selected API evidence |
| 4 | `ShopUiOnlyPurchaseE2eTest` | the same guest business journey, without publishing API evidence |
| 5 | `ShopUiOnlySingleFlowPurchaseE2eTest` | UI-only, declares `UNIFIED_FLOW`; with the current YAML configuration, aggregates the flow and keeps the successful capture at the end |

### Flow separation baseline

All five selections keep the same business order in
`ShopPurchaseTraceStep`; only account identity/setup and the evidence policy
differ. This map is the baseline for incremental migration of observation,
gates, and publication:

| Phase | Operations and observations | Gate before continuing | Ownership variation |
|---|---|---|---|
| Setup | guest configuration or authenticated fixture; UI login is confirmed separately | valid fixture and confirmed identity before purchase | existing fixture is borrowed; a new synthetic account is used only in `ShopNewAccountPurchaseE2eTest` |
| Catalog | home, filters, grid, selected product, and effective route | structure, controls, and product/route match the configuration | API evidence is observed passively only when the channel and binding require it |
| Cart and identity | cart product and quantity; guest checkout or authenticated continuation action | product/quantity and checkout form are validated before billing | `ShopPurchaseFlow` drives the UI; `ShopApiNetworkJournal` correlates observed exchanges without replay |
| Billing and payment | configured address or postal lookup; demo method and payment-check confirmation | observed fields and business response are validated before order confirmation | billing strategy is business configuration, independent of the evidence channel |
| Order | final confirmation and order number | the page and order confirmation are validated | placing the order remains a real UI mutation; it is not compensated by resubmission |

`ShopNewAccountPurchaseE2eTest` adds a remote registration mutation before the
flow; `ShopAuthenticatedPurchaseE2eTest` borrows the existing identity. The
three guest tests keep the same story and differ only in channel or report
presentation. No selections are removed until each variant's adapter and the
equivalent Reporting contracts have been proven.

Profiles are composed along distinct axes, without changing the journey:

| Axis | Owner / live value | Effect |
|---|---|---|
| Channel | `@AtfTestChannel(UI)` or `UI_API` on the class | `UI` does not publish API evidence; `UI_API` requires an allowlisted inspector and selected checkpoints before the browser opens |
| Form | `reporting.flowMode` supplies the base; `@AtfUiEvidence(flow = UNIFIED_FLOW)` can override it | changes evidence grouping, not business steps or verdict; `CONFIGURED` inherits the actual base |
| Screenshots | YAML `reporting.screenshotPolicy: each-checkpoint`; `@AtfUiEvidence(screenshots = ...)` can explicitly override the value for its scenario | the effective policy determines allowed screenshots, without leakage between sibling scenarios |
| Action details | `reporting.actionDetailsMode`, then an explicit override from the harness or `@AtfUiEvidence` | conflicting explicit values fail before resources are acquired; the choice does not stop action capture |

`UI_ONLY` stops API evidence capture/publication, not browser requests.
`@AtfUiEvidence` declares class intent; the consumer resolves axes left as
`CONFIGURED`. The generic annotation model is in
[`atf-test-kit`](../../../lib/README.TestKit.md#scope-and-integration).

### Authenticated accounts

`ShopAuthenticatedPurchaseE2eTest` can be launched individually from IntelliJ.
The class annotation selects an existing local fixture; VM options are not
required.

```text
atf-test-practice-shop/src/test/resources/
└── practice-software-testing-account.local.properties
```

Format of the local fixture ignored by Git:

```properties
email=<registered-test-account-email>
password=<registered-test-account-password>
firstName=<test-first-name>
lastName=<test-last-name>
```

Preflight requires a complete, registered fixture with an unreserved email,
located under `src/test/resources`. Credentials are excluded from assertions,
console output, Overview/System, and skip messages. Guest tests do not inspect
or require the local account fixture; it is loaded only by profiles that choose
authentication.

| Account mode | Current code usage | Local rules |
|---|---|---|
| `REUSE_FIXTURE` | `ShopAuthenticatedPurchaseE2eTest`; in the suite, reuses the account created by the previous test | uses `practice-software-testing-account.local.properties` |
| `REGISTER_PER_RUN + SYNTHETIC` | `ShopNewAccountPurchaseE2eTest` | `@AllowsRegistrationPerRun`; generated `atf.invalid` email and password |
| `REGISTER_PER_RUN + LOCAL` | supported by `@AuthenticatedE2e`, but unused by the current suite | copy the example to `practice-software-testing-registration.local.properties`; `{runId}` appears exactly once and the domain is controlled by the owner |

- Registration is a remote mutation; it is not retried automatically.
- The remote policy retains the created account: teardown does not execute DELETE.
- An existing fixture is borrowed and is not deleted.
- Preflight does not display values.

| Ownership | Behavior |
|---|---|
| Individually launched class | implicit `class` scope; the class Store owns the reference. `REUSE_FIXTURE` requires its own fixture; `REGISTER_PER_RUN` prepares one account per class. |
| `ShopE2eSuite` | explicit `suite` scope; the root Store owns the account created and reused by authenticated classes. The mode is not inferred from the suite name or ID. |
| Browser session | UI login is confirmed in `SETUP` for each method; sharing the account does not share the browser. |
| Uncertain setup | failed state blocks re-registration and automatic fallback; dependent consumers report the failed setup. |
| Closing | the reference is released even if report publication fails; losing the reference does not mean deleting the remote account. |

In `SETUP`, the new account, existing fixture, and reused account are distinct;
credentials remain redacted. The neutral primitive is
[`TestRunScope`](../../../lib/README.TestKit.md#scope-and-integration).
`ShopAccountScopeComponentTest` probes the adapter with real Jupiter, including
failed publication and two successive launches; these local probes do not
replace registration and purchase through the real application.

### Shared report — consumer state

| Contract part | State and owner |
|---|---|
| Scenario profile | `ShopE2eContext` passes the resolved profile when publishing to the shared session; config supplies the base, and the annotation can override declared axes. |
| Sibling scenario isolation | `ShopE2eContextEvidenceProfileTest` publishes siblings with different profiles on success and failure; the selected Reporting contract describes projection and screenshots. |
| Overview/System | Each scenario contributes its resolved snapshot. Shared values remain exact; a field that differs or is absent in a sibling becomes `Mixed — varies by scenario`. The mapper receives the environment captured by the composition root explicitly and does not read JVM state. |
| Phase aggregation | In the `UNIFIED_FLOW` profile, Shop enables per-scenario accumulation. Guest UI-only publishes configuration checks directly in `TEST BODY`, without a `SETUP` phase. Authenticated setup keeps its own phase and status; a single terminal Gherkin node renders checkpoints in order, with provenance, assertions, and API validation beside their checkpoint. Failed authenticated setup completes the flow in `SETUP`, with no `TEST BODY` or invented terminal capture. `SCREEN_CHECKPOINTS` profiles retain publication by phase. |

The generic lifecycle and rendering contract is owned by
[`atf-reporting`](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#captures-and-profiles).

- Generic probes verify profile isolation; Shop probes verify mapping and
  integration. Lifecycle, phase order, and failed setup without `TEST BODY` are
  described by the [owner](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#tree-and-scopes).
- `ShopUiOnlySingleFlowPurchaseE2eTest` keeps the same annotation and business
  flow. On UI-only success, the Reporting owner projects actions, observations,
  and cross-phase assertions into a shared UI validation, with one terminal
  capture permitted below the Playwright table. Phase provenance remains in a
  UI disclosure; failed setup and UI+API scenarios are not compacted.

</details>

## Address lookup confirmation

`ShopBillingPage` receives the explicit endpoint from the checkout context.
`ShopPostalLookup` observes browser traffic only and compares the response with
independently read street/city/state; it sends no extra HTTP request and does
not repeat inputs.

| Signal | Result |
|---|---|
| Request started before arming, another frame/origin, or different parameters | does not confirm the current lookup |
| Current 2xx response, non-empty address, and matching DOM, with no owned lookup requests pending | confirmed within the observation budget |
| HTTP failure, invalid JSON, incomplete address, or interrupted transport | FAIL; private data from invalid JSON is not included in textual diagnostics |
| No correlated completion, changed document, or divergent DOM | rejected or deadline exhausted; no PASS based on pre-existing fields |

Observation uses the [UI scope](../../../atf-ui/README.md#observation-listener-scope)
and the existing `awaitVisible` budget; it receives no additional timeout.
`ShopPostalLookupComponentTest` checks the real page method, while
`ShopBillingLookupTest` separately retains the address record contract.
`ShopBillingSynchronizationComponentTest` measures settlement after
`inputsApplied`, separately from browser startup and fixture navigation, and
keeps successful settlement within its configured 1.1-second budget.

A [separate fixture test](../../src/test/atf/shop/tests/support/billing/ShopBillingLookupSiteLifecycleComponentTest.java) verifies on a simulated page that closing the fixture detaches its original listener exactly once.

### Input synchronization

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Inputs["Country +<br/>code + number"] -->|single entry| Settle["Debounce<br/>+ pending"]
    Settle -->|configured-fields| Fill["Fill fixture"]
    Settle -->|postal-lookup| Read["Current<br/>response + DOM"]
    Fill -->|independent comparison| Audit["Expected<br/>/ actual"]
    Read -->|independent observation| Audit
```

<details>
<summary><strong>Legend — two strategies, same scope</strong></summary>

- **Debounce + pending** covers the application's 300 ms debounce and the settlement of owned requests under one deadline.
- `configured-fields` also waits for the loading indicator to disappear, then enters street/city/state once; no lookup is legitimate.
- `postal-lookup` requires the complete current response and matching DOM. Old identical values are accepted only after that proof, without typing over autofill.
- Event callbacks track requests until the wait returns. The test then reads the response and form.
- A new pending request or a different response invalidates the comparison.
- `ShopBillingSynchronizationComponentTest` exercises duplicate and delayed requests, document replacement, the state-field race and manual entry without lookup.

</details>
