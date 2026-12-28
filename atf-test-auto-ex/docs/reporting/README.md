# AutoEx — Evidence and publication

## At a glance

Extent ownership, expandable evidence, screenshots and output paths.

[Module overview](../../README.md) · [Documentation index](../README.md)

<a id="autoex-same-run-evidence"></a>

## Evidence from the same AutoEx run

Choose the case in the [execution guide](../execution/README.md#autoex-browser-selection).

- AutoEx owns the business assertions.
- The [selection collector](../../../atf-tests/tools/selection-evidence.ps1) binds the native case and artifacts.
- The [publication verifier](../../../atf-tests/tools/publication-evidence.ps1) checks the reviewed receipt and its evidence.

| Purchase selection | JUnit owner | Evidence from the recorded launch |
| --- | --- | --- |
| `autoex-purchase-standard` | [`AutoExPurchaseUiE2eTest`](../../src/test/java/atf/autoex/tests/e2e/AutoExPurchaseUiE2eTest.java) | [Receipt](../../../release/test-evidence/autoex-purchase-standard/receipt.json) · [JUnit](../../../release/test-evidence/autoex-purchase-standard/junit.xml) · [Extent](../../../release/test-evidence/autoex-purchase-standard/extent-1.html) |
| `autoex-purchase` | [`AutoExPurchaseUiFinalScreenshotE2eTest`](../../src/test/java/atf/autoex/tests/e2e/AutoExPurchaseUiFinalScreenshotE2eTest.java) | [Receipt](../../../release/test-evidence/autoex-purchase/receipt.json) · [JUnit](../../../release/test-evidence/autoex-purchase/junit.xml) · [Extent](../../../release/test-evidence/autoex-purchase/extent-1.html) |

The standard method is `completesPurchaseUsingUiEvidence`. In its Extent report, follow
**TEST BODY → THEN the demo checkout confirms the order → UI validation**.

The case establishes the purchase outcome. An activation count requires an observation that measures it.

### Evidence review as a LangGraph decision model

The graph models the review decision. The native tools in the legend implement the checks.

~~~mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":18,"padding":8}}}%%
flowchart LR
    accTitle: AutoEx evidence admission
    accDescr: A native or published check admits evidence for inspection or ends with the reason for refusal.
    Request["Expected claim"] -->|guides| Form{"Evidence form?"}
    Form -->|original dossier| Native["Native verification"]
    Form -->|reviewed publication| Public["Publication verification"]
    Native -->|verified| Inspect["Inspect the case"]
    Public -->|verified| Inspect
    Native -->|mismatch| Refuse["Record refusal"]
    Public -->|mismatch| Refuse
~~~

<details>
<summary><strong>Legend — inputs, checks and outcomes</strong></summary>

- **Expected claim.** Take the requested selector and UUID from the review or original launch. The incoming report is an evidence candidate.
- **Native verification.** The collector checks expected module, selector and UUID, then validates the native receipt and original JUnit and Extent bytes.
- **Publication verification.** The verifier checks the expected publication selection, its Git-reviewed receipt and the case, step and files bound by that receipt.
- **Inspect the case.** Cite the exact invocation and the relevant observation. The [inspection guide](../../../docs/testing/ATF_Test_Evidence.md#inspect-drill-down) owns the reading procedure.
- **Record refusal.** Retain the verifier diagnostic. The [publication controls](../../../atf-tests/tools/publication-evidence.tests.ps1) exercise selection and artifact mismatches.

</details>

<a id="autoex-collect-standard"></a>

<details>
<summary><strong>Collect and verify the standard purchase dossier</strong></summary>

Run from a clean staging checkout. Keep the UUID from the original `selection.properties` for the later check.

~~~powershell
$selector = 'atf.autoex.tests.e2e.AutoExPurchaseUiE2eTest#completesPurchaseUsingUiEvidence'
$dossier = '../autoex-purchase-evidence'
pwsh -File atf-tests/tools/selection-evidence.ps1 -Module atf-test-auto-ex -Selector $selector -Dossier $dossier -ReportDirectory artifacts/reports/ui/auto-ex -MavenProperties '-Datf.autoex.e2e.enabled=true'
$runId = '<UUID recorded for the original launch>'
pwsh -File atf-tests/tools/selection-evidence.ps1 -Verify -Module atf-test-auto-ex -Selector $selector -RunId $runId -Dossier $dossier
~~~

The [native receipt format](../../../docs/testing/ATF_Test_Evidence.md#selection-receipt) describes the retained originals.

</details>

<details>
<summary><strong>Verify the reviewed standard publication</strong></summary>

~~~powershell
pwsh -File atf-tests/tools/publication-evidence.ps1 -Verify release/test-evidence/autoex-purchase-standard -Selection autoex-purchase-standard -PassThru
~~~

The command displays the UUID and native case from the reviewed receipt. For an expected UUID from a particular launch, verify its original dossier with the collector above.
The [shared publication contract](../../../docs/testing/ATF_Test_Evidence.md#consumer-publication) owns the review and pinning procedure.

</details>

<a id="autoex-public-reporting-origin"></a>

### Published CodeSource for the terminal capture

In the [terminal-capture receipt](../../../release/test-evidence/autoex-purchase/receipt.json),
`reportingOrigin` records the Reporting class, JAR name and SHA-256 observed by the JVM that produced this purchase.
The fields bind the origin to the module, selector, source, UUID and native journal digest.

The public projection retains the JAR name. The original journal retains the machine-local path and process.

~~~powershell
pwsh -File atf-tests/tools/publication-evidence.ps1 -Verify release/test-evidence/autoex-purchase -Selection autoex-purchase -PassThru
~~~

<a id="autoex-reporting-origin"></a>

### Reporting JAR from the same AutoEx JVM

For a fresh launch, the [CodeSource observer](../../../atf-tests/tools/ReportingOriginObserver.java) reads
the loaded Reporting session class in the Surefire JVM. The collector binds its journal and checks
the [JAR adopted at the tested revision](../../../lib/README.Reporting.md#adopted-reporting-package).

Add `-RequireReportingOrigin` to both commands in [Collect and verify the standard purchase dossier](#autoex-collect-standard).
Keep the report directory and the E2E opt-in on collection. Use the new launch UUID on verification.

An identical Reporting JAR in a Shop dossier leaves the AutoEx module check unsatisfied.

## Overview and E2E narrative

AutoEx and Shop publish the same operational vocabulary in Overview/System.
`AutoExReportSystemMetadata` projects effective configuration in main, while
Reporting's `ReportUiEnvironment` retains shared formatting.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Settings["YAML +<br/>annotations"] -->|resolves| Scenario["Scenario<br/>snapshot"]
    Scenario -->|aggregates| Common["Common values<br/>/ Mixed"]
    Common -->|displays| System["Overview<br/>/ System"]
```

<details>
<summary><strong>Legend — effective configuration, without treating the first scenario as the default</strong></summary>

- The kit resolves the channel and evidence declaration; the AutoEx adapter combines them with the YAML before resources are created. The snapshot receives the explicitly declared environment.
- `Client` is `Playwright browser`; `Browser` includes engine, headless/headed, viewport, and zoom in the same format as Shop.
- `Viewport` separately shows the requested output, CSS viewport, and DPR through the shared UI calculation. [AutoExPointerGeometryComponentTest](../../src/test/java/atf/autoex/tests/component/geometry/AutoExPointerGeometryComponentTest.java) verifies this projection and the trusted pointer in a local headless browser, without claiming that a headed profile or external journey was executed.
- The host, profile, UI/navigation timings, retry, and effective policies for capture, layout, and action details are published.
- UI_API adds the endpoint, transport, precondition, inspector, body capture, and observation limit. The browser handles the HTTP request; the observation wait is not presented as the request timeout.
- UI-only omits API fields. A shared report receives each scenario's snapshot through `includeScenarioEnvironment`; differences and fields missing from a sibling scenario become `Mixed — varies by scenario`.
- Origins omit user info, path, query, and fragment. System retains operational configuration; account, card, flow, and body data remain outside it.

</details>

Sentences use business anchors and `AND` continuations, as in Shop.
`ReportGherkinSequence` is owned by a single `AutoExE2eRun`; the same effective
form reaches the checkpoint and its row in Scenario correlation.

| Purchase group | Effective form | Meaning |
|---|---|---|
| Store opening and optional API precondition | `GIVEN`, then `AND` | initial state |
| Search, details, cart, account, checkout, and payment | `WHEN`, then `AND` | the same business action with intermediate checks |
| Order confirmation | `THEN` | purchase result |
| Invoice, account deletion, and terminal screen | `AND` | result continuation and declared cleanup |

Cart and account declare their own anchors; a new sequence starts for each
scenario. Explicit `AND`/`BUT` remain continuations, and an early failure does
not receive an invented success `THEN`.

- Sequencing changes only the connective, preserving the title, order, gate,
  assertions, captures, and execution timings.
- API-only preconditions keep their own exchange; the causal baseline excludes
  them from subsequent UI traffic without double-counting requests.
- `AutoExSystemMetadataComponentTest` verifies the resolved policies;
  `AutoExE2eOverviewNarrativeComponentTest` verifies the real JUnit wiring,
  shared UI/UI_API report, and effective sentences over HTTP loopback.

## Screenshot evidence

Screenshot evidence uses the whole browser viewport at the configured 70% zoom,
retaining the page around the current action. Region close-ups supplement the
complete frame; the report fits the full image with its aspect ratio and all edges.

The [shared capture contract](../../../atf-ui/README.md#full-context-screenshots) and
[native pixel regression](../../../atf-ui/src/test/java/atf/ui/playwright/geometry/PlaywrightPointerGeometryComponentTest.java)
protect context independently of the screenshot publication policy.
