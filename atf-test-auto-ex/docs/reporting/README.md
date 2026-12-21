# AutoEx — Evidence and publication

## At a glance

Extent ownership, expandable evidence, screenshots and output paths.

[Module overview](../../README.md) · [Documentation index](../README.md)

<a id="autoex-same-run-evidence"></a>

## Evidence from the same AutoEx run

For the published purchase with one final capture, open its [run receipt](../../../release/test-evidence/autoex-purchase/receipt.json), [JUnit projection](../../../release/test-evidence/autoex-purchase/junit.xml) and [Extent report](../../../release/test-evidence/autoex-purchase/extent-1.html). The receipt identifies the tested source, module, selector and launch UUID.

From the repository root, verify the expected selection with the [publication verifier](../../../atf-tests/tools/publication-evidence.ps1).

~~~powershell
pwsh -File atf-tests/tools/publication-evidence.ps1 -Verify release/test-evidence/autoex-purchase -Selection autoex-purchase -PassThru
~~~

Use the selection named by the review. The verifier rejects a Shop receipt offered for this AutoEx selection. The Git-reviewed receipt binds the launch to the JUnit and Extent bytes and includes the [published CodeSource](#autoex-public-reporting-origin).

For an original AutoEx dossier, take the expected selector and run UUID from the launch under review. Pass them to the [selection collector](../../../atf-tests/tools/selection-evidence.ps1) with the AutoEx module.

~~~powershell
pwsh -File atf-tests/tools/selection-evidence.ps1 -Verify -Dossier $dossier -Module atf-test-auto-ex -Selector $selector -RunId $runId
~~~

The [selection receipt](../../../docs/testing/ATF_Test_Evidence.md#selection-receipt) describes the native files and the [publication flow](../../../docs/testing/ATF_Test_Evidence.md#consumer-publication) shows how the reviewed receipt qualifies the published copies.

<a id="autoex-public-reporting-origin"></a>

### Published CodeSource for the same purchase

The public receipt's **reportingOrigin** preserves the observed Reporting class, JAR name and SHA-256 from the JVM that produced this purchase. It repeats the module, selector, tested source, UUID and native journal digest so the [publication verifier](../../../atf-tests/tools/publication-evidence.ps1) can check them against the receipt.

The publication step reads the sealed native journal and checks the JAR against provenance at the tested commit. The public projection retains the JAR name. The original journal retains the machine-local path and process.

For this purchase, verify the expected selection with the command above and read **reportingOrigin** in the [same receipt](../../../release/test-evidence/autoex-purchase/receipt.json).

<a id="autoex-reporting-origin"></a>

### Reporting JAR from the same AutoEx JVM

For a fresh AutoEx selection, collect with **-RequireReportingOrigin**. The [observer](../../../atf-tests/tools/ReportingOriginObserver.java) reads the CodeSource of the actual Reporting session class in the Surefire JVM that loaded the selected test class. The collector retains its origin, SHA-256, process and launch identity in the journal whose bytes are bound by the native receipt.

~~~powershell
pwsh -File atf-tests/tools/selection-evidence.ps1 -RequireReportingOrigin -Module atf-test-auto-ex -Selector $selector -Dossier $dossier
pwsh -File atf-tests/tools/selection-evidence.ps1 -Verify -RequireReportingOrigin -Module atf-test-auto-ex -Selector $selector -RunId $runId -Dossier $dossier
~~~

- Use the selector and UUID from the AutoEx launch under review.
- The [collector](../../../atf-tests/tools/selection-evidence.ps1) checks the expected identity, the native receipt and the [JAR hash adopted at the tested revision](../../../lib/README.Reporting.md#adopted-reporting-package).
- A Shop dossier with an identical Reporting JAR is refused on the module.
- This scope applies to the recorded JVM and its native receipt.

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
