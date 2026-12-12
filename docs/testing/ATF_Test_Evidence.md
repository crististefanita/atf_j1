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

## Selection receipt

| Artifact | Identity and verification | Collector |
|---|---|---|
| `selection.properties` | Pins the launch UUID, source commit, module and Surefire selector before execution. | [Launch command](../../atf-tests/tools/selection-evidence.ps1) |
| `junit/` | Original Surefire XML. Match launch and source stamps and selector, then keep every native class, method, invocation and outcome. | [JUnit collection](../../atf-tests/tools/selection-evidence.ps1) |
| `extent/` | Original Extent HTML from publication events or a fresh, explicitly owned report directory. | [Extent collection](../../atf-tests/tools/selection-evidence.ps1) |
| `execution.properties` | Records observed identities and outcomes, sizes and SHA-256 for the launch log, XML and Extent files. | [Record and verify](../../atf-tests/tools/selection-evidence.ps1) |

Run the collector in a clean staging checkout with PowerShell 7. Use a unique dossier outside that checkout. The module guide remains the owner of opt-ins and configuration.

~~~powershell
pwsh -File atf-tests/tools/selection-evidence.ps1 -Module atf-test-practice-shop -Selector atf.shop.tests.api.component.reporting.ShopApiContractReportComponentTest -Dossier ../evidence-shop-api -ReportDirectory artifacts/reports/api
pwsh -File atf-tests/tools/selection-evidence.ps1 -Verify -Dossier ../evidence-shop-api
~~~

- When a selection has no native publication event, select its empty, project-relative output directory explicitly.
- Keep the primary conclusion at the launch level.
- The receipt qualifies the exact artifacts and outcomes at that scope, while the browser inspection below qualifies the interaction.
- The raw launch log and original XML are execution inputs retained in the working dossier.

<a id="consumer-publication"></a>
## Publish Shop and AutoEx evidence

[Published evidence verification](../../.github/workflows/j1-publication-evidence.yml) records its verdict in the Actions artifact.

The [public index](../../release/test-evidence/README.md) groups qualified component and browser selections. The [publication contracts](../../atf-tests/tools/publication-selections.json) define the exact classes, invocation counts, scope and required Extent evidence.

~~~mermaid
flowchart LR
    Run["Selected run"] -->|records| Receipt["Launch receipt"]
    Receipt -->|enters| Gate{"Qualifies?"}
    Gate -->|Pass| Index["Public index"]
    Index -->|feeds| Audit["CI integrity check"]
    Audit -->|retains| Verdict["Downloadable verdict"]
    Gate -->|Refused| Dossier["Original dossier"]
~~~

<details>
<summary><strong>Legend — evidence publication</strong></summary>

- The original receipt binds the tested revision and run ID to Surefire XML and the Extent bytes.
- A refused selection retains its dossier and creates no public entry.
- An Actions rejection records the inspected revision, failing phase and diagnostic.

</details>

1. Run the existing test selection with the [receipt collector](../../atf-tests/tools/selection-evidence.ps1). Keep the original Surefire XML, launch log and Extent HTML in the dossier.
2. Stage the selection with the [publication gate](../../atf-tests/tools/publication-evidence.ps1). The public JUnit projection keeps case identities and verdicts. The HTML retains its original bytes.
3. Open the staged report in a browser. Expand through the last comparison, inspect the capture from the applicable step and verify the downloaded files against the public receipt. Link the verified directory from the index.

<details>
<summary><strong>Stage and verify a consumer selection</strong></summary>

~~~powershell
./atf-tests/tools/publication-evidence.tests.ps1
./atf-tests/tools/publication-evidence.ps1 -Selection shop-component -Dossier ../evidence-shop-component -Stage ../publish-shop-component
./atf-tests/tools/publication-evidence.ps1 -Verify ../publish-shop-component
~~~

</details>

## Inspect drill-down

1. Match the launch scope and selected identities to the JUnit result. Include the parameterized invocation when applicable.
2. Open the scenario and relevant step. For a component, expand `Component assertions` and the case evidence in TEST BODY. For API evidence, inspect the request, response and execution groups that the invocation actually published.
3. Compare the verdict and the expected and observed values. When interaction is in scope, expand through the final expected row, close the parent and reopen it to check the declared descendant behavior.
4. Record the actual artifact and the exercised scope. Treat skipped cases, fallback output and incomplete inspection as separate observations.

For existing component and browser probes, follow the [execution testing guide](../execution/ATF_Testing_Guide.md). Keep generated reports and intermediate files in [isolated staging](../execution/ATF_Build_And_Execution_Safety.md).

[Testing strategy](README.md) · [Module and selection matrix](ATF_TestingGuide.md)
