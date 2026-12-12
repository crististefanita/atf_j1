# ATF J1 Documentation

This index describes the five-module J1 reactor and the versioned libraries selected by its POM. Start with [Architecture](architecture/ATF_Architecture.md) for local modules and dependency scope, then use the relevant guide for implementation details.

## At a glance

| Need | Start here |
|---|---|
| Understand local modules and selected libraries | [Architecture](architecture/ATF_Architecture.md), [library catalog](execution/ATF_Workspace_Synchronization.md#consumed-library-catalog), and the root POM |
| Follow a request or add an API scenario | [API test guide](execution/ATF_Api_Test_Guide.md), [Core guide](architecture/ATF_Core_Consumer.md), and the consumer module README |
| Understand UI, API, and Extent output | [Reporting consumer guide](reporting/ATF_Reporting_Consumer.md), [reporting contract](reporting/ATF_Reporting_Contract.md), and [display contract](reporting/ATF_Reporting_Display_Contract.md) |
| Choose a test level and suite | [Testing strategy](testing/README.md), [module matrix](testing/ATF_TestingGuide.md) |
| Work with selected library artifacts | [Library index](../lib/README.md) and [artifact synchronization](execution/ATF_Workspace_Synchronization.md) |
| See an active gap or closure condition | [Feedback register](feedback/README.md) and the linked owner document |
| Update documentation safely | [Documentation best practices](practices/README_Atf_DocumentationBestPractices.md) and [build safety](execution/ATF_Build_And_Execution_Safety.md) |

~~~mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
  POM[Root POM] -->|selects versions| Libraries[Versioned library JAR/POM pairs]
  POM -->|declares| Modules[Five local J1 modules]
  Modules -->|own scenarios and tests| Evidence[Local test evidence and Extent reports]
  Governance[atf-tests] -.->|checks facts, links, and boundaries| Docs[English and Romanian documentation]
~~~

<details>
<summary>Legend — ownership and verification boundary</summary>

- The POM selects binary artifacts and declares local modules. Module tests supply evidence for their selected scenarios; governance checks documentation and boundaries, while rendered acceptance belongs to the test that owns the artifact.

</details>

The root POM is authoritative for the reactor and dependency versions. The
module POMs define direct dependency scopes; the documentation explains how
those dependencies are used and how local behavior is verified.

## Documentation groups

| Group | Purpose |
|---|---|
| [Architecture and library boundaries](architecture/README.md) | Modules, ports and dependencies. |
| [Test strategy and evidence](testing/README.md) | Risk, module coverage, suite selection and report acceptance. |
| [Test design and safe execution](execution/README.md) | Procedures, configuration and staging. |
| [Reporting and evidence contracts](reporting/README.md) | Scenarios, assertions and Extent rendering. |
| [Engineering and documentation practices](practices/README.md) | OOP, review and documentation style. |
| [Governance](governance/README.md) | Automated rules and change controls. |
| [Feedback](feedback/README.md) | Open gaps and closure criteria. |

## Working rule for changes

The shared reactor configuration is [config/atf.yaml](../config/atf.yaml); the [synchronization guide](execution/ATF_Workspace_Synchronization.md#runtime-configuration) explains discovery and project-bounded paths.

Apply the [workspace rules](execution/ATF_Workspace_Rules.md) across the reactor; detailed procedures remain with their owners.

~~~text
inspect live code and feedback → stage the smallest change → run the relevant governance and behavior checks → inspect generated evidence → reconcile EN/RO → selectively synchronize
~~~

Preserve active runs. Keep generated reports, caches, and temporary verification files outside source directories. The detailed procedure is in [Build and execution safety](execution/ATF_Build_And_Execution_Safety.md).

## Documentation rules

- Module READMEs describe the local module's responsibility, public usage, and verification.
- Library guides describe the selected artifact and the contract visible to J1 consumers.
- English and Romanian editions keep the same section order, tables, diagrams, and relative link destinations.
- Diagrams show current POM dependencies and ownership; update them when code or module boundaries change.
- Stable capabilities belong in owner documentation. Feedback records only a reproducible unresolved gap and its closure evidence.
- Do not put quality scores, generated report names, or temporary run state in normative READMEs.
- Treat POMs, code, and tests as the factual sources. Do not document behavior that the selected tests do not establish.

## Rendered report verification

For a report-producing component or UI test, inspect the generated HTML against the assertions and scenario:

1. Confirm the expected test and scenario hierarchy appears.
2. Expand the relevant test and assertion groups; verify all expected steps and messages are present.
3. Check visible status, timing, and evidence against the test result.
4. For browser-visible behavior, verify the rendered report and its controls in the browser.
5. Record the selected library coordinate and the local test that establishes the behavior.

## Terms

| Term | Meaning in this documentation |
|---|---|
| J1 reactor | The five local Maven modules listed by the root POM |
| Consumed library | A versioned JAR/POM pair under lib selected by the root POM |
| Consumer acceptance | Evidence produced by a J1 module for the scenarios it actually runs |
| Governance | Tests in atf-tests that check local architecture, documentation, and artifact identity |
| Feedback | A register of open, reproducible gaps and their closure criteria |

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
