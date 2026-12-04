# J1 test strategy

## At a glance

Choose the smallest test that can distinguish the failure. Start with the [module × test level matrix](ATF_TestingGuide.md) to find its owner and with the [evidence guide](ATF_Test_Evidence.md) to determine what the result can prove.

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

## Evidence handoff

For a report-producing selection, capture the [selection receipt](ATF_Test_Evidence.md) from the same launch. Scope the result to the recorded invocation identities and use the rendered check when interaction matters.

## Owning guides

| Need | Source |
|---|---|
| Levels, modules, and selectors | [Detailed testing guide](ATF_TestingGuide.md) |
| Expected artifacts and claims | [Test evidence and report acceptance](ATF_Test_Evidence.md) |
| Test design and consumer acceptance procedures | [Execution testing guide](../execution/ATF_Testing_Guide.md) |
| Isolated staging, Maven and IDE execution | [Safe builds and execution](../execution/ATF_Build_And_Execution_Safety.md) |
| Active gaps with closure criteria | [Feedback](../feedback/README.md) |

[Documentation index](../README.md)
