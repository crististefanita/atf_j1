# J1 test strategy

## At a glance

Choose the smallest test that can distinguish the failure and find its owner in the [test level matrix](#detailed-module--test-level-matrix). For Shop and AutoEx, see the [consumer selections](#consumer-test-selections). The [evidence guide](ATF_Test_Evidence.md) sets out what the result can prove.

## From change to evidence

~~~mermaid
flowchart LR
    Change["Changed contract"] -->|locate| Owner["Owning module"]
    Owner -->|choose| Level["Smallest useful level"]
    Level -->|select| Run["Existing class or suite"]
    Run -->|record| Evidence["Result and evidence"]
    Evidence -->|check when needed| Browser["Rendered report"]
~~~

<details>
<summary><strong>Legend — test selection and acceptance</strong></summary>

- Identify which module owns the observable behavior.
- Select an existing class or suite with the relevant boundary and data.
- Match the reported result to the executed comparison.
- Open the report in a browser when the change affects rendering or interaction.

</details>

## Choose by risk

| Change | First verification | When to extend |
|---|---|---|
| Validation policy, DTO or configuration | Unit test of the rule, model or parser with explicit inputs and an independent expectation. | Use a component when the public API combines rules, normalization or returned evidence. |
| UI adapter, API adapter or fixture | Component with controlled inputs and explicit assertions at the public boundary. | Use integration for real collaboration or a returned artifact whose identity matters. |
| Purchase journey or direct live API | Select the owning consumer and confirm its prerequisites and opt-in. | Use UI E2E for browser transitions and a separate live API selection for the direct endpoint contract. |
| Reporting and evidence | Use the consumer probe that owns the report and compare its evidence with the test result. | Use browser inspection for disclosure, navigation, layout or screenshots. |
| Source, libraries or documentation | Use the relevant existing governance checks in `atf-tests`. | Run consumer verification for an affected behavior or a selected binary contract. |

One class declares one executable level. UI, API and UI_API describe the channel, and execution location describes the environment. The [annotation contract](../execution/ATF_Test_Infrastructure_Annotations.md) defines these choices and their lifecycle.

<a id="detailed-module--test-level-matrix"></a>
## Detailed module × test level matrix

A check mark means that executable test sources in the Maven module declare the level. A dash means that the module has no declaration at that level. The [reactor POM](../../pom.xml) owns module membership.

| Maven module | Unit | Component | Integration | E2E | Main verification boundary |
|---|:---:|:---:|:---:|:---:|---|
| [`atf-validation`](../../atf-validation/README.md) | ✅ | ✅ | — | — | Validation rules, typed results and local evaluation contracts. |
| [`atf-ui`](../../atf-ui/README.md) | ✅ | ✅ | — | — | Playwright configuration, readiness, recovery and worker ownership. |
| [`atf-test-practice-shop`](../../atf-test-practice-shop/README.md) | ✅ | ✅ | ✅ | ✅ | Configuration and model checks, adapters, direct API and browser journeys. |
| [`atf-test-auto-ex`](../../atf-test-auto-ex/README.md) | — | ✅ | ✅ | ✅ | Consumer components, direct API and browser purchase or report journeys. |
| [`atf-tests`](../../atf-tests/README.md) | ✅ | ✅ | ✅ | — | Source and documentation governance, library contracts and reactor boundaries. |

- CI matches the displayed levels to executable declarations through the [layer check](../../atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java).
- Suites select cases. Executable cases, parameterized invocations, and fixture helpers have distinct roles.
- The [binary library index](../../lib/README.md) lists consumed artifacts. J1 supplies its own integration evidence for them.

<a id="consumer-test-selections"></a>
## Existing consumer selections

| Purpose | Practice Shop | Automation Exercise |
|---|---|---|
| Local contracts and adapters | `ShopComponentSuite` selects configured local packages, including eligible units and support tests. | `AutoExComponentSuite` selects the component package. |
| Browser journey or rendered acceptance | `ShopE2eSuite` selects the declared browser cases. | `AutoExE2eSuite` selects the declared browser cases and evidence profiles. |
| Direct live API | `ShopApiLiveSuite` selects the standalone API report contract. | `AutoExApiLiveSuite` selects the read-only and synthetic account lifecycle contracts with separate activation. |

The [consumer suite coverage check](../../atf-tests/src/test/java/atf/api/tests/governance/layers/ConsumerSuiteCoverageGovernanceTest.java) checks selector membership and overlap. Follow the [Shop execution guide](../../atf-test-practice-shop/docs/execution/README.md) and [AutoEx execution guide](../../atf-test-auto-ex/docs/execution/README.md) for individual runs, suite commands, and external prerequisites.

## Evidence handoff

For a report-producing selection, capture the [selection receipt](ATF_Test_Evidence.md#selection-receipt) from the same launch. Scope the result to the recorded invocation identities and use the rendered check when interaction matters.

## Owning guides

| Need | Source |
|---|---|
| Expected artifacts and claims | [Test evidence and report acceptance](ATF_Test_Evidence.md) |
| Test design and consumer acceptance procedures | [Execution testing guide](../execution/ATF_Testing_Guide.md) |
| Isolated staging, Maven and IDE execution | [Safe builds and execution](../execution/ATF_Build_And_Execution_Safety.md) |
| Active gaps with closure criteria | [Feedback](../feedback/README.md) |

[Documentation index](../README.md)
