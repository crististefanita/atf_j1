# Test design and safe execution

<a id="overview"></a>
<a id="pe-scurt"></a>

## At a glance

Choose a route by what you need to verify. Use an isolated copy for runs that build, generate reports or connect to a test application.

| I want to | Open | What to check |
|---|---|---|
| Find the module and test level | [Module matrix](../testing/ATF_TestingStrategy.md#detailed-module--test-level-matrix) | The check can observe the behavior in question. |
| Run components with local fixtures | [Shop](../../atf-test-practice-shop/docs/api/README.md#shop-offline-selection) · [AutoEx](../../atf-test-auto-ex/docs/execution/README.md#autoex-offline-selection) | Start here for local rules, adapters and report contracts. |
| Check the live API | [Shop](../../atf-test-practice-shop/docs/api/README.md#shop-live-api-selection) · [AutoEx](../../atf-test-auto-ex/docs/execution/README.md#autoex-live-api-selection) | Confirm the service, opt-in and permitted effects. |
| Run a browser journey | [Shop](../../atf-test-practice-shop/docs/api/README.md#shop-browser-selection) · [AutoEx](../../atf-test-auto-ex/docs/execution/README.md#autoex-browser-selection) | Prepare the runtime and the scenario's account fixture when required. |
| Review the Shop change check in Actions | [API](#shop-quick-ci) · [Catalog](#shop-catalog-quick) | Match the commit and selector to the original results. |
| Prepare a clean workspace | [Isolated build procedure](ATF_Build_And_Execution_Safety.md) | The checkout, Maven cache and outputs stay within their selected boundaries. |
| Verify the documentation editions | [Edition checks](../README.md#verification) | The pair verdict names both revisions. Check each edition’s native results. |
| Accept a test result or a report | [Evidence by selection](../testing/ATF_Test_Evidence.md) | The original results support the stated scope. Inspect HTML in a browser when presentation is in scope. |

<a id="shop-quick-ci"></a>

## Shop Quick in Actions

[Shop Quick](https://github.com/crististefanita/atf_j1/actions/workflows/j1-shop-quick.yml) runs `ShopApiContractReportComponentTest` for covered Shop or dependency changes on `main` and its pull requests. A manual run checks the selected revision.

~~~mermaid
flowchart LR
    Commit["Selected commit"] -->|runs| Suite["Shop API component"]
    Suite -->|records| Dossier["Downloadable dossier"]
    Dossier -->|feeds| Verify["Receipt verifier"]
~~~

<details>
<summary><strong>Legend — selection and evidence</strong></summary>

- The component runs against controlled HTTP inputs and publishes the original Extent report. The broader Shop component suite has its own local browser fixtures.
- Download `j1-shop-quick-*` and match `source` and `selector` in `selection.properties`.
- Inspect the original JUnit results and launch log with the [selection receipt](../testing/ATF_Test_Evidence.md#selection-receipt).

</details>

<a id="shop-catalog-quick"></a>

### Shop Catalog Quick

[Catalog Quick](https://github.com/crististefanita/atf_j1/actions/workflows/j1-shop-catalog-quick.yml) runs `ShopProductSelectorTest` when the product selector, its tests or shared build inputs change. The local cases cover exact names, escaping and blank input.

Download `j1-shop-catalog-quick-*` for the original Surefire XML, Extent report and launch log. Match the commit and selector in `selection.properties`, then verify the [selection receipt](../testing/ATF_Test_Evidence.md#selection-receipt).

## Design and maintenance

- [API test design](ATF_Api_Test_Guide.md) · [Test levels and acceptance](ATF_Testing_Guide.md)
- [Test classification and lifecycle](ATF_Test_Infrastructure_Annotations.md) · [Workspace rules](ATF_Workspace_Rules.md) · [Library and runtime configuration](ATF_Workspace_Synchronization.md)

[Documentation index](../README.md) · [Governance](../governance/README.md)
