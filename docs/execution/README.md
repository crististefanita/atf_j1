# Test design and safe execution

<a id="overview"></a>
<a id="pe-scurt"></a>

## At a glance

Choose a route by what you need to verify. Use an isolated copy for runs that build, generate reports or connect to a test application.

| I want to | Open | What to check |
|---|---|---|
| Find the module and test level | [Module matrix](../testing/ATF_TestingGuide.md) | The check can observe the behavior in question. |
| Run a Practice Shop selection | [Shop component, API and browser commands](../../atf-test-practice-shop/docs/api/README.md#quick-verification) | The suite and its prerequisites match the selected environment. |
| Run an Automation Exercise selection | [AutoEx run selection](../../atf-test-auto-ex/docs/execution/README.md#run-selection) | The suite and its prerequisites match the selected environment. |
| Prepare a clean workspace | [Isolated build procedure](ATF_Build_And_Execution_Safety.md) | The checkout, Maven cache and outputs stay within their selected boundaries. |
| Verify the documentation editions | [Edition checks](../README.md#verification) | The pair verdict names both revisions. Check each edition’s native results. |
| Accept a test result or a report | [Evidence by selection](../testing/ATF_Test_Evidence.md) | The original results support the stated scope. Inspect HTML in a browser when presentation is in scope. |

## Design and maintenance

- [API test design](ATF_Api_Test_Guide.md) · [Test levels and acceptance](ATF_Testing_Guide.md)
- [Test classification and lifecycle](ATF_Test_Infrastructure_Annotations.md) · [Workspace rules](ATF_Workspace_Rules.md) · [Library and runtime configuration](ATF_Workspace_Synchronization.md)

[Documentation index](../README.md) · [Governance](../governance/README.md)
