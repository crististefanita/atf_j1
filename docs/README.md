# ATF J1 Documentation

J1 verifies reusable Java test libraries through two applications, Practice Shop and Automation Exercise. The [root POM](../pom.xml) owns the five local Maven modules and the selected library versions.

## At a glance

| I want to | Open |
|---|---|
| Understand the modules and their dependencies | [Architecture](architecture/ATF_Architecture.md) · [Library catalog](execution/ATF_Workspace_Synchronization.md#consumed-library-catalog) |
| Choose a test and find its owner | [Test strategy](testing/README.md) · [Module matrix](testing/ATF_TestingStrategy.md#detailed-module--test-level-matrix) |
| Run a local, API or browser check | [Execution routes](execution/README.md#overview) |
| Identify the Reporting JAR loaded by the package check | [Reporting package and CodeSource](../lib/README.Reporting.md#adopted-reporting-package) |
| Bind JUnit and Extent to the same run | [Selection receipt](testing/ATF_Test_Evidence.md#selection-receipt) |
| Verify a published evidence dossier | [Publication receipt and refusal](testing/ATF_Test_Evidence.md#consumer-publication) |
| Understand or inspect a report | [Reporting contracts](reporting/README.md) · [Report inspection](testing/ATF_Test_Evidence.md#inspect-drill-down) |
| Edit documentation and verify the two editions | [Writing practices](practices/README_Atf_DocumentationBestPractices.md) · [Edition checks](#verification) |
| Understand a rule or report a reproducible gap | [Governance](governance/README.md) · [Feedback](feedback/README.md) |

## From a change to a result

~~~mermaid
flowchart LR
    Change["Changed behavior"] -->|determines| Level["Test level"]
    Level -->|narrows| Selection["Module selection"]
    Selection -->|produces| Proof["Original result"]
~~~

<details>
<summary><strong>Legend — test level and evidence</strong></summary>

- The test level sets the boundary. The module guide gives the selector and prerequisites.
- JUnit records the test verdict. For claims about report appearance or controls, follow the rendered inspection in the evidence guide.

</details>

[Engineering practices](practices/README.md) · [Workspace rules](execution/ATF_Workspace_Rules.md) · [Project configuration](execution/ATF_Workspace_Synchronization.md#runtime-configuration)

## Verification

[Documentation editions in Actions](../.github/workflows/j1-documentation-editions.yml) checks both published commits against their shared review.

~~~mermaid
flowchart LR
    EN["main · EN"] -->|selects| Pair["Exact edition commits"]
    RO["main_RO · RO"] -->|selects| Pair
    Pair -->|checks| CI["Paired review"]
    Pair -->|selects| Anchors["Local links and anchors"]
    CI -->|retains| Evidence["Verdict and checksummed reports"]
    Anchors -->|retains| Evidence
~~~

<details>
<summary><strong>Legend — edition verification</strong></summary>

- The pair check compares the Markdown inventory, structure and link destinations.
- Maven checks local destinations and fragments at each selected commit.
- The pair verdict identifies the recorded review. Each anchor artifact binds its commit, logs, exit code and available Surefire XML in `SHA256SUMS`.
- To check a downloaded anchor artifact, run `sha256sum --check SHA256SUMS` in its directory.

</details>

Run the documentation edition checks from the reactor root:

~~~powershell
node atf-tests/tools/documentation-editions.mjs compare <english-root> <romanian-root>
node --test atf-tests/tools/documentation-editions.test.mjs
~~~

The governance suite also checks the documented library catalog and direct documentation relationships. See the [ATF Tests README](../atf-tests/README.md) for the exact gates and the [test-change baseline](governance/ATF_Test_Changes_Baseline.md) for protected-test controls.
