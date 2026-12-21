# ATF Governance — J1 artifacts and module boundaries

## At a glance

This package verifies the J1 reactor declared by its root POM and the six
versioned library artifacts consumed from `lib`. It reads only this checkout's
POM, artifact files, and provenance.

## Local library catalog

| Library | Coordinate | Local pair |
|---|---|---|
| Core | `atf.api:atf-core:1.0.0-c6` | `lib/atf-core-1.0.0-c6.jar` + POM |
| Reporting | [Adopted Reporting package](../../../../../../../../../lib/README.Reporting.md#adopted-reporting-package) | JAR and POM listed in the adopted package |
| Console | `atf.api:atf-console:1.0.0-c3` | `lib/atf-console-1.0.0-c3.jar` + POM |
| Mock | `atf.api:atf-mock:1.0.0-m3` | `lib/atf-mock-1.0.0-m3.jar` + POM |
| Test Kit | `atf.api:atf-test-kit:1.0.0-k6` | `lib/atf-test-kit-1.0.0-k6.jar` + POM |
| Debug UI | `atf.api:atf-debug-ui:1.0.0-d2` | `lib/atf-debug-ui-1.0.0-d2.jar` + POM; test-scoped inspector, not a report producer |

The root POM selects the versions. `lib/library-provenance.json` identifies the
binary/POM hashes and retained package evidence.
The [j34 adoption record](../../../../../../../../../release/reporting-j34/README.md) retains the earlier package qualification.

## Verification surfaces

| Entry point | Responsibility | Proof |
|---|---|---|
| [GovernanceDeployment](GovernanceDeployment.java) | strict local Maven catalog and declared deployment | [module and target checks](GovernanceDeploymentTest.java) |
| [CoreGovernanceSurface](core/CoreGovernanceSurface.java) | Core artifact identity, bytecode boundary, and loaded class | [Core mutants](core/CoreGovernanceSurfaceTest.java) |
| [ReportingGovernanceSurface](ReportingGovernanceSurface.java) | Reporting POM, provenance, and source/JAR boundary | [provenance and mutants](ReportingGovernanceSurfaceTest.java) |
| [DeploymentFixture](DeploymentFixture.java) / [BinaryReportingFixture](BinaryReportingFixture.java) | isolated local deployment mutations | the live reactor and published artifacts stay unchanged |

## Evidence flow

~~~mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    POM["J1 root POM"] -->|selects| Pair["Library pairs"]
    Pair -->|resolved by| Reactor["J1 modules"]
    Reactor -->|exercised by| Tests["Consumer checks"]
    Tests -->|record| Evidence["Provenance<br/>and reports"]
    Guard["artifact<br/>governance"] -. checks .-> Pair
~~~

<details>
<summary><strong>Legend — local artifact evidence</strong></summary>

- The POM defines local modules and the six selected library versions.
- Governance verifies artifact coordinates, bytes, dependency boundaries, and loaded identity without reading an adjacent workspace.
- A native-test catalog in provenance records package evidence; it does not claim that those tests ran in J1.
- Consumer acceptance covers only the J1 scenarios that were selected and run.

</details>

## Invariants and limits

- The J1 POM defines its local module inventory; missing declared modules fail.
- Binary distribution reads the matching JAR/POM pairs from `lib`.
- Governance rejects source shadows, missing files, duplicate coordinates, and
  undeclared modules.
- The embedded POM must match the distributed POM; CodeSource and JDK `jdeps`
  checks identify a different loaded binary or forbidden bytecode dependency.
- Documentation facts are compared with the root POM, physical pairs, and local
  library index.
- Test-change governance uses this checkout's review base.

## Maintenance

A library version change updates the root property, matching JAR/POM pair,
provenance, documentation catalog, and affected consumer proof in one reviewed
increment. A missing or renamed file does not imply that the dependency has
been removed.
