# Governance and controlled improvement

## At a glance

Governance detects reproducible deviations; maintenance chooses the smallest repair. A green suite proves executed criteria without automatically certifying UI scenarios or IntelliJ acceptance.

~~~mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8}}}%%
flowchart LR
  Scan["Sources"] -->|feed| Gate["Rules"]
  Gate -->|locate| Finding["Finding"]
  Finding -->|guides| Repair["Repair"]
  Repair -->|faces| Proof["Probes"]
  Proof -->|inform| Owner["Owners"]
~~~

<details>
<summary><strong>Legend — from a deviation to a verified contract</strong></summary>

- The inventory uses POM-declared sources and project-owned documents. A diagnostic names the file, rule and repair; tests preserve an invalid case and its real repair.
- Human review confirms meaning, rendering where relevant and selective promotion.

</details>

## Rules and checks

| Boundary | Permanent check |
|---|---|
| Known project root and mandatory source input | ProjectSourceScopeGovernanceTest; `GOV-ROOT` and `SOURCE-INVENTORY-EMPTY` reject unevaluated reviews |
| At most eight classes in each test package | AtfPackageCohesionGovernanceTest; no test-package size waivers |
| At most eight immediate entries in each documentation group | DocumentationOrganizationGovernanceTest; documents, index and child groups, including module-owned documentation |
| A blank line between adjacent methods or constructors | AtfSourceReadabilityGovernanceTest and JavaMethodSpacingTest; JDK syntax analysis |
| Active feedback without closed sections | DocumentationContextArtifactGovernanceTest; stable rules remain with their owner |
| Rules retained in the standard suite | CodeGovernanceSuiteCoverageTest; deliberate omissions are detected |

## Verification and maintenance

- See the [governance library contract](ATF_Governance_Library.md) for distribution, local ownership and acceptance.
- Run the [governance suite](../../atf-tests/README.md) in [isolated staging](../execution/ATF_Build_And_Execution_Safety.md).
- Record test changes in the [explicit controls](ATF_Test_Changes_Baseline.md); preserve existing oracles.
- Move stable rules to their owner and keep only open gaps and closure criteria in [feedback](../feedback/README.md).
- Numeric limits do not replace OOP cohesion or semantic review; do not generate automatic refactorings or acceptance scores.

[Documentation index](../README.md)

[Maintained quality review and executed closure](quality/README.md) — native analyzers, compiled boundaries, complete outputs and original execution archives.

The library producer owns the shared implementation and producer tests. J1 keeps the Git baseline for its own paths, library adoption, and acceptance runs. See the [Governance Kit guide](../../lib/README.Governance.md).

J1 owns Shop and AutoEx application tests and the local shared UI and Validation modules. Keep their change controls and consumer acceptance in the J1 register.
