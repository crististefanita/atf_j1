# Playwright — Operations, Deadlines, and Browser Session

## At a glance

This package is the generic browser adapter. It receives explicit configuration
and a sink, records operations, and exposes observations; it does not decide a
checkout outcome or own the renderer or JUnit runner.


## Execution and ownership

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Budget["ObservationBudget"] -->|bounds| Ready["Readiness"]
    Ready -->|permits| Native["One native<br/>action"]
    Native -->|observes outcome| Result["Operation result"]
    Result -->|records| Recorder["UiActionRecorder"]
```

<details>
<summary>Legend — scope, ownership and evidence</summary>

This flow describes mutating interactions that allow one native dispatch. Read-only readiness may observe again within the same remaining budget; an exception after dispatch does not authorize replay. The consumer separately checks the application effect and chooses evidence.

</details>

## Inputs and responsibilities

| When investigating | Read first | Boundary |
|---|---|---|
| acquisition and release | [PlaywrightUiSession](PlaywrightUiSession.java) | owns Playwright/browser/context/page and the inspector |
| scale and iframe coordinates | [UiViewportScale](../config/geometry/UiViewportScale.java) → [PlaywrightUiSession](PlaywrightUiSession.java) | requested output, CSS viewport, and native DPR; no injected CSS |
| action vocabulary | [PlaywrightActionSequence](PlaywrightActionSequence.java) | public facade, not the implementation of every operation |
| download and observation cleanup | [PlaywrightBrowserActions](PlaywrightBrowserActions.java) | listener armed before click, shared deadline, and real event |
| readiness and budget | [PlaywrightBrowserActions](PlaywrightBrowserActions.java) | browser waits and observation within budget |
| explicit fixture preparation | [PlaywrightPagePreparation](PlaywrightPagePreparation.java) | load, current root attachment, and native PNG share the existing navigation budget; target actionability remains native |
| locator and interaction | [PlaywrightLocatorActions](PlaywrightLocatorActions.java) | locator operations |
| select replaced while waiting | [PlaywrightSelectAction](selection/PlaywrightSelectAction.java) | read-only observation before the single native call, with no replay |
| passive backend observation and unsubscribe | [UiBackendRecovery](recovery/UiBackendRecovery.java) and [UiRecoveryObserver](recovery/UiRecoveryObserver.java) | scoped metadata; no dispatch, replay, or captured body |
| partial attachment and release failures | [UiListenerScope](lifecycle/UiListenerScope.java) | active only after full attachment; attempts every release and retains distinct causes |
| cause, timing, and diagnostics | [UiActionRecorder](UiActionRecorder.java) | recording and operation retry policy |

## Invariants to preserve

- Readiness receives the remaining budget. A new read does not automatically
  get another full timeout; the business expected value is not a synchronization predicate.
- Do not equate a successful click with completion of its effect. Download,
  navigation, and HTTP response are distinct observations that need their own context and time.
- Check the retry policy before changing an operation; do not add a local retry
  to a mutation to hide a missing postcondition.
- Select re-observes the strict locator and option without activating the old
  control. The native event is allowed once, within the remaining deadline; an
  empty result or exception after dispatch remains FAIL and does not authorize another selection.
- Diagnostics for a sensitive action remain safe. HTML projection and preview
  belong to the Reporting library, not this adapter.

Preparation for the [geometry fixture gate](../../../../../../README.md#geometry-fixture-gate)
belongs to the test fixture: initialized documents, stable layout, and capture
within the navigation budget, followed by a pointer at 850 ms. Runtime gets no implicit warm-up.

## Proofs and neighbors

| Contract | Starting proof |
|---|---|
| action vocabulary and recording | [PlaywrightActionSequenceTest](../../../../../test/java/atf/ui/playwright/PlaywrightActionSequenceTest.java) |
| first-frame preparation and its independent deadline | [clock contracts](../../../../../test/java/atf/ui/playwright/PlaywrightPagePreparationTest.java) / [native pixels and refusals](../../../../../test/java/atf/ui/playwright/preparation/PlaywrightPagePreparationComponentTest.java) |
| trusted pointer, focus, capture, and refusal at 70% | [PlaywrightPointerGeometryComponentTest](../../../../../test/java/atf/ui/playwright/geometry/PlaywrightPointerGeometryComponentTest.java) |
| download, event, and cleanup | [PlaywrightDownloadComponentTest](../../../../../test/java/atf/ui/playwright/download/PlaywrightDownloadComponentTest.java) |
| select continuity and replay refusal | [PlaywrightSelectContinuityComponentTest](../../../../../test/java/atf/ui/playwright/selection/PlaywrightSelectContinuityComponentTest.java) |
| cause, rollback, and close-once | [UiListenerScopeComponentTest](../../../../../test/java/atf/ui/playwright/lifecycle/UiListenerScopeComponentTest.java) and [UiRecoveryObserverLifecycleComponentTest](../../../../../test/java/atf/ui/playwright/recovery/UiRecoveryObserverLifecycleComponentTest.java) |

For ownership and screenshots, continue in the [UI README](../../../../../../README.md);
for business operations, continue in the consumer's page/flow. A local fixture
does not certify readiness of the entire external application.

The callback checks `active()` before accessing any request/response/frame.
The scope contract is in the [UI README](../../../../../../README.md#observation-listener-scope);
the network inspector keeps its ownership and release order separate.

Continue with the [UI module guide](../../../../../../README.md).

## Cohesion and runtime preparation

The nine production classes are a reviewed, frozen package boundary: public operation types and package-private collaborators stay together. The exact-inventory governance rejects a tenth class or a substituted name. Revisit the exception when a new responsibility has an independent caller contract; a folder move that exposes internal seams is not a cohesion repair.

- Provision the selected browser before execution.
- The driver disables browser downloads, inherits the SDK-selected Node and validates the selected executable.
- Existing launch, action and navigation budgets remain unchanged.
- Acquisition rollback preserves the primary cause and attempts every owned release.

[Native preparation checks](../../../../../test/java/atf/ui/playwright/preparation/PlaywrightRuntimePreparationComponentTest.java) cover missing cache, invalid explicit path and a prepared browser with real input.

## Initialization cancellation boundary

The current inline API returns SDK-owned `Page` objects. Public `Playwright.create()` has no creation timeout or cancellation handle before it returns. Interruption can end the Java wait while the native Node and transport threads remain alive; it is not resource cleanup.

The required isolation design keeps the entire browser task in a worker process. It is an architectural constraint for a future adapter, not an implemented replacement for the inline API.

~~~mermaid
flowchart LR
  Host["Host"] -->|starts| Worker["Worker JVM"]
  Worker -->|owns| Native["SDK + browser"]
  Worker -->|returns facts| Report["Host report"]
  Deadline["Init deadline"] -->|cancels group| Worker
~~~

<details>
<summary>Legend — isolation, typed results and ownership</summary>

- The worker receives a known task and explicit configuration; `Page`, locators and callbacks stay inside its JVM. The host receives immutable outcome/failure facts and owned evidence references, rather than a remote mirror of the SDK.
- The host owns the initialization deadline and Extent preparation failure. It retains original failure facts and existing action/navigation budgets; a worker crash or forced cancellation must not fabricate a completed browser acquisition.
- Production needs an atomic OS process group or equivalent containment, including children created during cancellation, bounded release and tested late-result rejection. A snapshot of JVM descendants is insufficient for that guarantee.
- [Native fixture](../../../../../test/java/atf/ui/playwright/preparation/PlaywrightInitializationIsolationComponentTest.java) stalls the SDK-selected Node before browser launch, demonstrates the interrupted wait and releases the owned worker/Node. It qualifies that fixed fixture topology only. [Prepared-browser cohort](../../../../../test/java/atf/ui/playwright/preparation/PlaywrightRuntimePreparationComponentTest.java) separately checks successful worker-local input and normal release.
- Private SDK implementation imports are rejected by [architecture governance](../../../../../../../atf-tests/src/test/java/atf/api/tests/governance/ArchitectureModuleBoundaryTest.java). The fixture's intentional `NODE_OPTIONS` preload is controlled failure injection; production Node selection remains unchanged.

</details>

[Public creation API](https://playwright.dev/java/docs/api/class-playwright#create) · [Selected SDK initialization](https://github.com/microsoft/playwright-java/blob/v1.49.0/playwright/src/main/java/com/microsoft/playwright/impl/PlaywrightImpl.java)
