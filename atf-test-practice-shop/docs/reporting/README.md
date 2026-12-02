# Shop — Evidence and publication

## At a glance

Extent ownership, expandable evidence, screenshots and output paths.

[Module overview](../../README.md) · [Documentation index](../README.md)

## Evidence and visible behavior

- `UI` retains browser validations and actions but does not publish API
  validation or a network aggregate; browser traffic continues normally.
- `UI_API` binds captured exchanges to checkpoints declared in
  `validation.apiEvidence`; the network aggregate is a summary, not a second
  copy of the canonical exchanges.
- The journal retains ordered HTTP observations, but only exchanges associated
  with a configured checkpoint reach API validation. A response without a
  checkpoint owner is not automatically promoted to business evidence; a
  failed request without a response remains explicitly `Unavailable`, with no
  invented JSON.
- Body previews are limited and subject to data redaction; local fixture and
  checkout data are not copied into Overview/System.
- Before journaling/publication, `ShopJsonEvidence` redacts sensitive fields
  and personal data; malformed/non-JSON bodies are omitted fail-closed, not
  published as raw text. Consecutive compaction changes presentation only, not
  the complete audit retained by the journal.
- System metadata comes from a Shop allowlist and describes the relevant
  environment/configuration, not suites, test classes, or business steps.
- The terminal `UI validation` capture includes the `Audit screen contract`
  observation recorded before evidence is drained; it remains `OBSERVE`, not a
  Playwright action or verdict. The fallback without a screenshot does not
  claim visual evidence.
- `ShopBrowserCaptureProvider` masks `input`, `textarea`, `select`, and
  `[contenteditable]` controls in screenshots; do not disable this mask to get
  a more legible capture of entered data.
- `checkout.billingStrategy` selects address completion. `configured-fields`
  enters and checks fixture values; `postal-lookup` enters the country, postal
  code, and house number, then validates fields populated by the application.
  The same strategy is retained in UI and UI_API; evidence does not choose the
  path. For `postal-lookup`, observation is armed before inputs and correlates
  the origin/route from `api.endpoint`, wire country, postal code, and house
  number. Only a complete response from a new request can confirm the DOM
  fields; old non-empty values, ambiguous queries, and transport without a
  response do not yield PASS. A current result equal to the old address is
  accepted after completion; we do not require an artificial value change.
  `configured-fields` retains comparisons against the independent fixture: it
  waits for possible autofill to finish without requiring or inventing a lookup
  if the application does not emit one.
- The `@WithE2eHarness` meta-annotation includes `@AtfConsoleMessages(DETAILS)`
  and `@AtfReportPath`; after publication, the absolute Extent path is sent to
  the console when output is enabled. `reporting.console.enabled: false`
  remains authoritative. Generic details belong to `atf-console` and `atf-test-kit`.

<details>
<summary><strong>API operations owned by the consumer</strong></summary>

Stable routes and intents are centralized in `ShopApiRoutes` and
`ShopApiOperation`; IDs remain dynamic. Operations relevant to journeys are:

| Seam | Operations and routes |
|---|---|
| Account | `POST /users/register` for a new account; `POST /users/login` for a session |
| Catalog | `GET /products/search`; `GET /products/{productId}` |
| Cart | `POST /carts`; `POST /carts/{cartId}`; `GET /carts/{cartId}` |
| Billing API | `GET /postcode-lookup` in API flows that verify the lookup |
| Payment | `POST /payment/check` verifies the selected method; it does not create the order |
| Order | `POST /invoices/guest` or `POST /invoices` after explicit confirmation |

Component API tests separately verify routes and typed methods, guest/authenticated
variants, payloads, and exchange semantics through controlled transports. They
do not certify the live service; `ShopStandaloneApiReportTest` is a separate
opt-in proof, while generic renderer and markup tests belong to
[Reporting library contract](../../../docs/reporting/ATF_Reporting_Library_Atlas.md).

`PUT` for quantity updates and `DELETE` for removing a product are module API
contracts, not steps in the current E2E purchase. Billing completion is chosen
by `checkout.billingStrategy`, independently of the UI/UI_API channel; changing
the channel does not change the checkout fixture.

</details>

Rendering contracts, tables, disclosures, screenshots, and the Extent model
are owned by [`atf-reporting`](../../../docs/reporting/ATF_Reporting_Library_Atlas.md) and the
[reporting contract](../../../docs/reporting/ATF_Reporting_Contract.md). The inspector, CSS
locators, and generic browser lifecycle are owned by [`atf-ui`](../../../atf-ui/README.md).
This README covers only how the consumer configures them and binds them to
Practice Shop checkpoints.

## Report directory root

`reports.ui`, `reports.api`, and their relative overrides resolve against the
parent of the Shop module identified by its own POM. Reporting may be a source
module or JAR; the presence of a Reporting checkout does not determine the destination.

| Launch | Resolution |
|---|---|
| reactor, Shop module, or module subdirectory | same base for UI/API and components; no default output under the module |
| configured absolute path | retained in normalized form, without changing the base |
| standalone with no Shop module in its ancestors | falls back to working directory, without using a foreign Reporting marker |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":6,"diagramPadding":20}}}%%
flowchart LR
    Start["Working<br/>directory"] -->|searches ancestors| Own["Shop POM"]
    Own -->|identifies| Root["Reactor"]
    Root -->|resolves| Output["UI / API output"]
```

<details>
<summary><strong>Legend — root for relative output paths</strong></summary>

- An absolute path is retained; when the module is absent from the ancestors, the standalone fallback in the table is used. Configuration resolution does not create directories.

| In diagram | Full meaning |
|---|---|
| Working directory | reactor, module, or subdirectory captured when configuration is loaded |
| Shop POM | consumer module marker found through Core |
| Reactor | parent of the Shop module; Reporting's source/JAR form does not affect the choice |
| UI / API output | configured relative path, resolved against the same base |

</details>

`ShopConfigurationLoader` reuses Core's file search, without a runtime
dependency on Kit. [ShopConfigurationTest](../../src/test/atf/shop/tests/component/configuration/ShopConfigurationTest.java)
checks the public API in both layouts and retains `user.dir` isolation. The
component report publishes each invocation's checks in the collapsed
`Component assertions`.

## Locale-independent configuration and projection

UI/UI_API profiles, checkpoint aliases, HTTP method identity, and Overview/System
precondition vocabulary use `Locale.ROOT`. The JVM locale does not change
evidence selection or the profile obtained by loading YAML.

[ShopLocaleConfigurationComponentTest](../../src/test/atf/shop/tests/component/configuration/ShopLocaleConfigurationComponentTest.java)
checks aliases, YAML without overrides, and precondition projection in `tr-TR`,
`en-US`, and `lt-LT`. The test restores all locale categories and keeps its
assertions in the standard collapsed `Component assertions` step.

## Screenshot evidence

Screenshot evidence uses the whole browser viewport at the configured 70% zoom,
retaining the page around the current action. Region close-ups supplement the
complete frame; the report fits the full image with its aspect ratio and all edges.

The [shared capture contract](../../../atf-ui/README.md#full-context-screenshots) and
[native pixel regression](../../../atf-ui/src/test/java/atf/ui/playwright/geometry/PlaywrightPointerGeometryComponentTest.java)
protect context independently of the screenshot publication policy.
