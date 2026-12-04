# Test evidence and report acceptance

## At a glance

Keep the execution result, the published evidence and the rendered inspection distinct. Use the artifact produced by the selected invocation and the checks owned by that module.

## Evidence by selection

| Selection | Evidence to inspect | What it establishes |
|---|---|---|
| Unit, governance or reactor contract | JUnit verdict and diagnostics. For Maven, match Surefire XML to the current selection. | Which cases ran and which assertions or controls passed, failed or were skipped. |
| Report-producing Shop or AutoEx component | JUnit result and the generated report. Inspect the `Component assertions` step for evaluated comparisons. | The exercised local contract and its evidence. |
| Direct API selection with reporting | Execution result and the generated report, including each declared request, response and execution record. | The observed exchange and its scoped verdict. |
| UI or UI_API with reporting | Execution result and the generated report, including setup, checkpoints, checks and configured captures. | The journey exercised and the observations attached to its steps. |
| Reporting or disclosure change | Identified HTML inspected as markup and opened in a browser when interaction matters. | Static structure and, separately, access to the rendered evidence. |

The [consumer reporting guide](../reporting/ATF_Reporting_Consumer.md) explains Extent and fallback acceptance. Keep the actual output type in the result. The [evidence capture contract](../reporting/ATF_Evidence_Capture_Contract.md) owns capture policy and provenance boundaries.

## Inspect drill-down

1. Match the launch scope and selected identities to the JUnit result. Include the parameterized invocation when applicable.
2. Open the scenario and relevant step. For a component, expand `Component assertions`. For API evidence, inspect the request, response and execution groups that the invocation actually published.
3. Compare the verdict and the expected and observed values. When interaction is in scope, expand through the final expected row, close the parent and reopen it to check the declared descendant behavior.
4. Record the actual artifact and the exercised scope. Treat skipped cases, fallback output and incomplete inspection as separate observations.

For existing component and browser probes, follow the [execution testing guide](../execution/ATF_Testing_Guide.md). Keep generated reports and intermediate files in [isolated staging](../execution/ATF_Build_And_Execution_Safety.md).

[Testing strategy](README.md) · [Module and selection matrix](ATF_TestingGuide.md)
