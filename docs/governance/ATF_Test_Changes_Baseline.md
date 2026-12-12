# ATF — test change control register

J1 retains local controls and distinct historical evidence. Exact expired producer duplicates are recorded in the producer register, available through the [Governance Kit source](../../lib/README.md#shared-library-source).

## At a glance

Resolve the Git base for the current review. Owner feedback tracks active work, and the release register preserves the verified controls and receipts.

| What do I need to decide? | Where to start |
| --- | --- |
| Admit a test change | [Current owner feedback](../feedback/README.md#current-feedback) and [scope rules](#baseline-scope-rules) |
| Verify and promote the demonstrated change | [Lifecycle](#baseline-lifecycle) and [native governance](../../atf-tests/README.md#test-change-governance) |
| Recover retained evidence | [Evidence by owner](#baseline-evidence-index) |

## Business purpose

Changing a test must preserve confidence in the behavior it verifies.
The technical control links the change to its requirement and reproducible evidence.

| Objective | Intended result | Acceptance criterion |
|---|---|---|
| Regression confidence | changes preserve the contract or explain its change | explicit requirement and relevant evidence, including negative cases |
| Clear review | reason, scope, and evidence can be traced together | one eligible control per path and baseline |
| Current documentation | readers distinguish delivered behavior from remaining work | owner contract, gaps in feedback, temporary Git control |

These objectives provide context for the register. Concrete functional requirements and
their priority remain with the domain owner and are indexed in the
[feedback register](../feedback/README.md).

## Context and responsibilities

| Layer | Question | Responsible owner and outcome |
|---|---|---|
| Business need | Why is this behavior needed? | product/consumer owner: desired outcome and priority |
| Requirement / contract | What must the system do? | domain owner: criteria in feedback, then a stable contract in its documentation |
| Rule | Which invariant must be preserved? | module/governance owner: documented rule and executable guard |
| Acceptance test | How do we demonstrate the behavior? | test owner: suitable unit, component, integration, or E2E test |
| Change control | Which Git difference do we cover? | change author: baseline, exact paths, reason, expiry, and Maven command |
| Integration | When do we remove the entry? | integrator: checks the diff against the new base and keeps the contract with its owner |

A single person may fill several roles; decisions and evidence remain
distinct. VERIFIED describes verification of the technical increment, while
business acceptance is decided separately against the requirement criteria.

<a id="baseline-scope-rules"></a>

## Usage rules

| Rule | Application |
|---|---|
| Exact scope | a control covers only declared paths and the resolved Git base; deletions require allowDelete: true |
| Single transfer | when moving to VERIFIED, move the entry from owner feedback into the release register; keep its ID and avoid duplicate eligible owners |
| Separate evidence | proof declares a command; the gate checks schema and eligibility without running the command or certifying its result |
| Local status | verifying an increment allows its promotion; the functional requirement remains open while any criteria are unmet |
| Removal from register | remove the control when the diff against the gate base no longer contains the covered changes; a new commit alone is insufficient |
| Reconciliation | expiry or a different baseline requires review of the control and evidence; do not extend or rebase it automatically |

Moving or renaming a test changes its protected path: do not automatically replace
the old path with the new one or add wildcards. A VERIFIED entry
retains the exact path set approved for its base; a new path
or deletion requires an exact, active control authorized in feedback. The proof field
is a proposed reproduction command, not evidence of execution and not
additional permission.

The field schema and exact file protection are defined once
in [test change governance](../../atf-tests/README.md#test-change-governance).
The gate reads active controls from the owner feedback and verified controls from release. [Release register](../../release/test-evidence/governance-controls.md)

<a id="baseline-lifecycle"></a>

## Lifecycle

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":6,"diagramPadding":20}}}%%
flowchart LR
    Need["Requirement"] -->|defines| Active["ACTIVE"]
    Active -->|verifies| Proof["Tests"]
    Proof -->|promotes| Docs["Documentation"]
    Proof -->|transfers| Verified["VERIFIED"]
    Verified -->|diff is in base| Remove["Removal"]
```

<details>
<summary><strong>Legend — acceptance, transfer, and removal</strong></summary>

- ACTIVE tracks work in progress in the owner document feedback.
- Relevant tests verify the change scope; promote the demonstrated contract before removing the corresponding feedback gap.
- VERIFIED retains only a verified increment control that still appears in the diff; transfer does not automatically close the entire functional requirement.
- If the diff no longer requires the control, remove the entry directly; VERIFIED is not a required archive stage.
- Stable documentation remains with the owner after the technical entry is removed.

| In diagram | Full meaning |
|---|---|
| Requirement | Requirement and criterion |
| ACTIVE | ACTIVE control in owner feedback |
| Tests | Relevant tests |
| Documentation | Owner documentation |
| VERIFIED | VERIFIED control |
| Removal | Removal from the register |
| verifies | verifies the increment |
| promotes | promotes the contract |
| transfers | transfers the control |

</details>

<a id="baseline-evidence-index"></a>

## Evidence by owner

Open the relevant section to recover the original control. The record carries its original base, paths and declared proof. Where qualification produced a receipt, the same section identifies it.

| Owner | Retained controls |
| --- | --- |
| AutoEx | [Search response](#baseline-autoex-search) · [Cart and invoice](#baseline-cart-invoice) |
| Reporting | [Reporting consolidation](#baseline-reporting) |
| Governance | [Verified scopes](#baseline-verified-scopes) · [Native library adoption receipt](#baseline-governance-adoption) |

<a id="baseline-archive"></a>

<a id="baseline-autoex-search"></a>

## AutoEx search owned response

The [AutoEx search contract](../../atf-test-auto-ex/README.md) and its permanent
component tests define owned responses, fresh DOM, terminal queue-full behavior
and preserved budgets. Existing controls keep their historical bases.

[Historical search controls](../../release/test-evidence/autoex-search.md)

<a id="recovery-extent-report-rendering"></a>

[Original recovery report evidence](../../release/test-evidence/autoex-search.md#recovery-extent-report-rendering)

## Release evidence <a id="verified-technical-controls"></a><a id="controale-tehnice-verificate"></a>

Open the retained controls in the release evidence. [Governance release archive](../../release/test-evidence/governance-controls.md)

<a id="baseline-verified-scopes"></a>

- [Verified technical controls](../../release/test-evidence/governance-controls.md#baseline-verified-scopes)

<a id="baseline-cart-invoice"></a>

- [Cart and invoice](../../release/test-evidence/governance-controls.md#baseline-cart-invoice)

<a id="baseline-reporting"></a>

- [Reporting consolidation](../../release/test-evidence/governance-controls.md#baseline-reporting)

<a id="baseline-governance-adoption"></a>

- [Native library adoption](../../release/test-evidence/governance-controls.md#baseline-governance-adoption)

<a id="j1-shared-governance-hardening-20261202"></a>

- [Shared governance maintenance](../../release/test-evidence/governance-controls.md#j1-shared-governance-hardening-20261202)

<a id="j1-quality-governance-adoption-20261203"></a>

- [Shared quality mechanisms](../../release/test-evidence/governance-controls.md#j1-quality-governance-adoption-20261203)

<a id="j1-package-cohesion-20261209"></a>

- [Package cohesion](../../release/test-evidence/governance-controls.md#j1-package-cohesion-20261209)
