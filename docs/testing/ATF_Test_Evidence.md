# Test evidence and report acceptance

## At a glance

Keep the execution result, the published evidence and the rendered inspection distinct. Use the artifact produced by the selected invocation and the checks owned by that module.

Keep acceptance criteria in the project guides. Record run dates, tested revisions, hashes and measurements with the execution evidence. [Release evidence index](../../release/test-evidence/README.md)

## Evidence by selection

| Selection | Evidence to inspect | What it establishes |
|---|---|---|
| Unit, governance or reactor contract | JUnit verdict and diagnostics. For Maven, match Surefire XML to the current selection. | Which cases ran and which assertions or controls passed, failed or were skipped. |
| Report-producing Shop or AutoEx component | JUnit result and the generated report. Inspect the `Component assertions` step for evaluated comparisons. | The exercised local contract and its evidence. |
| Direct API selection with reporting | Execution result and the generated report, including each declared request, response and execution record. | The observed exchange and its scoped verdict. |
| UI or UI_API with reporting | Execution result and the generated report, including setup, checkpoints, checks and configured captures. | The journey exercised and the observations attached to its steps. |
| Reporting or disclosure change | Identified HTML inspected as markup and opened in a browser when interaction matters. | Static structure and, separately, access to the rendered evidence. |

The [consumer reporting guide](../reporting/ATF_Reporting_Consumer.md) explains Extent and fallback acceptance. Keep the actual output type in the result. The [evidence capture contract](../reporting/ATF_Evidence_Capture_Contract.md) owns capture policy and provenance boundaries.

<a id="selection-receipt"></a>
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

- When a selection has no native publication event, pass its project-relative output path with `-ReportDirectory`. The directory must be absent before launch.
- Keep the primary conclusion at the launch level.
- The receipt qualifies the exact artifacts and outcomes at that scope, while the browser inspection below qualifies the interaction.
- The raw launch log and original XML are execution inputs retained in the working dossier.

To verify a specific launch, pass its expected `-Module`, `-Selector` and `-RunId` to `-Verify`. The [collector](../../atf-tests/tools/selection-evidence.ps1) checks each supplied value before it verifies the dossier bytes.

For a selected run with an observed Reporting JAR, follow the [AutoEx origin proof](../../atf-test-auto-ex/docs/reporting/README.md#autoex-reporting-origin).

<a id="consumer-publication"></a>
## Publish Shop and AutoEx evidence

The [public index](../../release/test-evidence/README.md) groups qualified component and browser selections. The [reviewed catalog](../../atf-tests/tools/publication-selections.json) pins each public receipt and defines the case, phase and evidence the selection must show.

~~~mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":18,"rankSpacing":16,"padding":7}}}%%
flowchart LR
    Run["Dossier"] -->|input| Stage["-Stage"]
    Stage -->|prepares| Review["Human review"]
    Review -->|pins SHA-256| Catalog["Git catalog"]
    Review -->|links| Index["Public index"]
    Catalog -->|binds receipt| CI["-Verify / CI"]
    Index -->|lists| CI
    CI -->|records| Verdict["Verdict"]
~~~

<details>
<summary><strong>Legend — evidence publication</strong></summary>

- The launch receipt binds the revision and run ID to the original Surefire XML and Extent report.
- In `TEST BODY`, review the evaluated comparisons and any required capture in the same step. [Browser inspection](#inspect-drill-down)
- [Actions verdict artifact](../../.github/workflows/j1-publication-evidence.yml) records the reviewed receipt, tested revision, run, exact native cases and evidence step. A refusal records its phase and reason.

</details>

1. Collect the selected run in staging. Keep the original Surefire XML, launch log and Extent HTML. [Receipt collector](../../atf-tests/tools/selection-evidence.ps1)
2. Stage the dossier and open the report locally. Match its case and verdict to JUnit. Expand the evaluated rows and open the required capture in the same step. [Publication command](../../atf-tests/tools/publication-evidence.ps1)
3. Review the staged receipt against the launch receipt. Record the SHA-256 printed by `-Stage` as `reviewedReceiptSha256`. Review the catalog, dossier and index link together in Git, then run `-Verify`. [Publication catalog](../../atf-tests/tools/publication-selections.json)

<details>
<summary><strong>Stage and verify a consumer selection</strong></summary>

~~~powershell
./atf-tests/tools/publication-evidence.tests.ps1
./atf-tests/tools/publication-evidence.ps1 -Selection shop-component -Dossier ../evidence-shop-component -Stage ../publish-shop-component
./atf-tests/tools/publication-evidence.ps1 -Verify release/test-evidence/shop-component -PassThru
~~~

</details>

<a id="inspect-drill-down"></a>
## Inspect drill-down

1. Match the launch scope and selected identities to the JUnit result. Include the parameterized invocation when applicable.
2. Open the scenario and relevant step. For a component, expand `Component assertions` and the case evidence in TEST BODY. For API evidence, inspect the request, response and execution groups that the invocation actually published.
3. Compare the verdict and the expected and observed values. When interaction is in scope, expand through the final expected row, close the parent and reopen it to check the declared descendant behavior.
4. Record the actual artifact and the exercised scope. Treat skipped cases, fallback output and incomplete inspection as separate observations.

For existing component and browser probes, follow the [execution testing guide](../execution/ATF_Testing_Guide.md). Keep generated reports and intermediate files in [isolated staging](../execution/ATF_Build_And_Execution_Safety.md).

[Testing strategy](README.md) · [Module and selection matrix](ATF_TestingStrategy.md#detailed-module--test-level-matrix)
