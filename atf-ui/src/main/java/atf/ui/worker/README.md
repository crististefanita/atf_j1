# Isolated UI execution

## At a glance

The host supervises one complete local JUnit selection in a worker JVM. The
worker retains the existing suite, shared state, extensions and detailed Extent
report. SDK-owned pages, locators and callbacks stay in that JVM.

| Responsibility | Owner | Contract |
|---|---|---|
| Atomic containment | [WindowsJob](windows/WindowsJob.java) | Windows 10+; creation-time job assignment, non-inherited host handle, kill on close |
| Deadlines and result | [IsolatedUiWorker](IsolatedUiWorker.java) | monotonic startup/SDK and whole-task limits; cleanup precedes the returned verdict |
| SDK acquisition | [SdkAcquisition](SdkAcquisition.java) | each real public SDK creation publishes its own acquisition identity |
| Status transfer | [WorkerWire](WorkerWire.java) | owned run, bounded atomic snapshots, coordinated readers and writer |
| JUnit and Extent | consumer launchers | original selector and detailed worker report; separate host boundary report |

## Execution and cancellation

```mermaid
flowchart LR
  Host["Consumer host"] -->|creates in job| Worker["Worker JVM"]
  Worker -->|owns| Native["SDK Node + browser"]
  Worker -->|atomic status| Host
  Host -->|deadline or cancellation| Job["Terminate owned job"]
  Job -->|releases all members| Native
  Host -->|typed result| Extent["Boundary Extent report"]
```

<details>
<summary>Legend — process ownership and report boundaries</summary>

- JNA 5.19.1 binds Windows job and process APIs. `PROC_THREAD_ATTRIBUTE_JOB_LIST` assigns containment during process creation; no later PID attachment or descendant snapshot supplies the guarantee.
- The restricted inherited handle list contains only standard streams, never the job handle. The host verifies membership in the exact job; the child checks containment without opening a job handle that could keep the group alive after host death.
- The host starts the initialization clock before worker boot. Each later `INITIALIZING` acquisition starts a fresh initialization clock; a separate whole-task clock bounds execution after readiness.
- Existing browser launch, action, navigation and consumer observation budgets retain their values.
- The worker rejects a factory result at or after its own acquisition deadline before publishing READY. A late timeout remains terminal even after aggregate JUnit failure.
- Timeout, interruption, crash, malformed status or cleanup failure cannot be PASS. The host terminates the job and waits up to 10 seconds for zero active members.
- An interrupted caller retains its interrupt flag after cleanup. Monotonic worker elapsed time includes native cleanup and is supplied to Reporting as phase execution time.
- Original exception type/message and bounded cause facts cross as redacted text, not Throwable identity. Pages, locators and SDK implementation objects never cross.

</details>

<details>
<summary><strong>Details — process ownership and report boundaries</strong></summary>

- No runtime dependency on JUnit or Reporting is introduced. An already rejected SDK outcome remains primary if publication also fails; the publication error is retained as a secondary cause (`suppressed`).

- The healthy worker publishes the existing journey/component report. The host always publishes `worker-boundary_<timestamp>.html` with an expandable completion assertion and failure evidence.

- It does not merge HTML or invent completed test steps.

- Abrupt host death closes its job handle and releases members. A killed host cannot publish a final report; this OS lifetime guarantee is separate from ordinary cancellation reporting.

- Forced termination ends the worker without Java cleanup callbacks. External application data remains owned by the consumer fixture; process containment does not roll back actions already sent to an application.

</details>

## Launch contract

Use the consumer's `isolated-ui` Maven profile with `-DskipTests verify`, or run its
Java main class with the module test classpath and working directory. Maven
forwards the selector, isolation limits/output, consumer YAML path, E2E opt-in
and explicit browser path.

Java main additionally forwards the host's ATF
application properties. Do not use `maven.test.skip`, which skips compilation.

| Setting | Default | Meaning |
|---|---|---|
| `atf.ui.selection` | consumer E2E suite | one fully qualified browser-backed local class/suite or `Class#method`; no-argument methods only |
| `atf.ui.isolation.initializationSeconds` | `90` | worker bootstrap and each SDK acquisition |
| `atf.ui.isolation.executionSeconds` | `1200` | complete worker execution, including initialization |
| `atf.ui.isolation.output` | `target/isolated-ui` | fresh owned worker directory, host report, status and native logs |

The production backend requires Windows 10+ and a prepared browser. Unsupported
platforms fail explicitly; there is no non-atomic fallback.
At least one SDK acquisition must reach READY; selections without an SDK
acquisition are rejected by this UI-specific entry point.

Direct legacy
`PlaywrightUiSession.open` calls outside this launcher remain inline and do not
gain a pre-instance SDK cancellation guarantee. The SDK-selected Node and the
browser-download prohibition remain unchanged.

## Verification

| Check | Evidence |
|---|---|
| real browser and repeated acquisition | [native worker components](../../../../../test/java/atf/ui/worker/UiWorkerContainmentComponentTest.java) |
| SDK stall, child creation during cancellation, crash, late result and interruption | same native components; real SDK Node with fixture-only preload; descendant cancellation waits for observed native readiness under a hard startup ceiling |
| abrupt host death and unrelated peer survival | [job lifetime components](../../../../../test/java/atf/ui/worker/WindowsJobLifetimeComponentTest.java) |
| foreign state, ordering, cause retention and redaction | [protocol tests](../../../../../test/java/atf/ui/worker/UiWorkerProtocolTest.java) |
| unchanged selector and dependency direction | [consumer architecture governance](../../../../../../../atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java) |

The controlled preload is failure injection only. Production never overrides
Node selection or adds a preload. Consumer components additionally execute one
existing browser case through their actual JUnit adapter and verify boundary
report verdicts for every failure status.

The repeated-acquisition clock uses an explicitly blocked factory after a real
browser; the other native cases verify actual SDK stalls.

[UI module](../../../../../../README.md) · [Windows job contract](https://learn.microsoft.com/en-us/windows/win32/procthread/job-objects)
