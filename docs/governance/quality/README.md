# Maintained quality review

## At a glance

The optional `quality-review` profile reviews authored main/test sources and their compiled classes in all five local modules. Ordinary tests retain their existing selectors and budgets. Findings are candidates for source review, never automatic grades.

~~~mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8}}}%%
flowchart LR
  Sources["Main + test"] -->|compile| Classes["Bytecode"]
  Classes -->|analyze| Native["Native reports"]
  Native -->|validate| Complete["Complete scope"]
  Complete -->|triage| Owner["Code owner"]
~~~

<details>
<summary><strong>Legend — complete input precedes defect triage</strong></summary>

- PMD inspects selected source rules; CPD finds token duplication; SpotBugs inspects compiled behavior; JDK jdeps checks compiled ownership. Admission requires fresh original XML, unchanged source/class digests and complete SpotBugs class inventory.
- Missing, stale, empty or unresolved scope fails even when a tool exits successfully.

</details>

## Run and inspect

Use a private Maven repository and a prepared Java 21 environment. The first run may need dependency access for the pinned plugins.

`-DskipTests` compiles tests for analysis; it does not execute them. Run the normal governance and component selectors separately.

```powershell
mvn -B -ntp -Pquality-review -DskipTests "-Dmaven.repo.local=<private-maven-repository>" verify
```

| Tool | Pin | Scope / output |
|---|---|---|
| PMD | Maven plugin 3.28.0 | main/test Java; `target/pmd.xml` |
| CPD | Maven plugin 3.28.0 | main/test Java, 100 tokens; `target/cpd.xml` |
| SpotBugs | Maven plugin 4.10.5.0 | main/test classes, Max/Low; `target/spotbugsXml.xml` |
| JDK jdeps | selected Java 21 | main/test dependency graphs; `target/quality-jdeps-*.txt` |

Each non-aggregator module emits `target/quality-input.properties` before analysis and `target/quality-complete.properties` only after admission. The completion record retains input and original-report digests, tool versions and warning counts. Retain the native XML and dependency graphs together outside source control when reviewing a change; a completion file alone is insufficient.

## Interpret findings

- Review each candidate at its owner.
- Confirm the trigger and consequence in live code, prefer a small cohesive repair, and add a behavioral regression for a real defect.
- Record an unresolved issue concisely in the existing feedback owner.
- Do not copy raw warning inventories into documentation or suppress whole categories to obtain a clean total.

## Executed closure of protected changes

An ACTIVE test-change control authorizes the declared edit. New VERIFIED closure also needs a content-addressed execution archive supplied with `-Datf.governance.testChanges.evidenceDirectory=<archive-root>`.

The archive binds the control, base, proposed source tree, canonical diff, origin identity, run UUID, actual positive selection, source-derived suite members, passing native results, a genuine rejection run and original report bytes. Feedback/control lifecycle and edition-review pins are excluded from the source snapshot to permit closure without changing the qualified code.

1. Prepare the source snapshot with `EvidenceSnapshot`, pass its `atf.governance.evidence` stamps to the native Maven runs, and request `-Datf.governance.evidence.recordScope=<external-properties-file>` in the passing governance run.
2. Preserve raw positive/rejection XML before rerunning Surefire.
3. `TestChangeEvidence record` validates and archives those files; only its returned SHA-256 belongs in `evidenceSha256`.

A proof command in YAML is not proof of execution. Historical VERIFIED controls remain historical; they do not qualify a new edit automatically.

Archives are external execution artifacts, not delivered consumer dossiers. The checks detect accidental omission, drift, foreign scope and modified bytes; they do not claim cryptographic attestation against a party able to fabricate every input. Method selectors require explicit support before use; current controls select complete classes.

## Checks and owners

- [Admission and compiled-boundary regression](../../../atf-tests/src/test/java/atf/api/tests/governance/quality/QualityReportsGovernanceTest.java)
- [Executed-evidence controls](../../../atf-tests/src/test/java/atf/api/tests/governance/changes/evidence/TestChangeEvidenceTest.java)
- [Focused PMD rules](../../../config/quality/pmd.xml)
- [Code practices](../../practices/README_Atf_CodeBestPractices.md) · [Governance](../README.md)
