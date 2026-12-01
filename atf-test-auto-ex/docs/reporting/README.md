# AutoEx — Evidence and publication

## At a glance

Extent ownership, expandable evidence, screenshots and output paths.

[Module overview](../../README.md) · [Documentation index](../README.md)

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

- The kit resolves the channel and evidence declaration; the AutoEx adapter
  combines them with the YAML before resources are created. The snapshot receives
  the explicitly declared environment.
- `Client` is `Playwright browser`; `Browser` includes engine, headless/headed,
  viewport, and zoom in the same format as Shop.
- `Viewport` separately shows the requested output, CSS viewport, and DPR through
  the shared UI calculation. [AutoExPointerGeometryComponentTest](../../src/test/java/atf/autoex/tests/component/geometry/AutoExPointerGeometryComponentTest.java)
  verifies this projection and the trusted pointer in a local headless browser,
  without claiming that a headed profile or external journey was executed.
- The host, profile, UI/navigation timings, retry, and effective policies for
  capture, layout, and action details are published.
- UI_API adds the endpoint, transport, precondition, inspector, body capture,
  and observation limit. The browser handles the HTTP request; the observation
  wait is not presented as the request timeout.
- UI-only omits API fields. A shared report receives each scenario's snapshot
  through `includeScenarioEnvironment`; differences and fields missing from a
  sibling scenario become `Mixed — varies by scenario`.
- Origins omit user info, path, query, and fragment. System retains operational
  configuration; account, card, flow, and body data remain outside it.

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
