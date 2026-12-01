# Code quality and governance — active gaps

## At a glance

Test packages obey the eight-class limit. This register keeps cohesion and code-verification gaps.

## UI-PLAYWRIGHT-COHESION — nine classes at one public boundary

**Status: Open. Owner:** the atf-ui Playwright adapter.

- The atf.ui.playwright production inventory contains nine classes; AtfPackageCohesionGovernanceTest keeps the exception rationale explicit.
- Evaluate an evidence or execution split only if it reduces coupling without exposing internal seams or changing public contracts. Do not move files just to reach a number.
- Close after a cohesive split into packages of at most eight classes, with lifecycle, shared-budget and evidence tests, then remove the obsolete exception.

[Owner and checks](../../atf-ui/src/main/java/atf/ui/playwright/README.md) · [OOP practices](../practices/README_Atf_CodeBestPractices.md)


## GOV-VERIFIED-PROOF — bind closure to executed evidence

**Status: Open. Priority: P1. Owner:** test-change governance.

- Current controls validate paths, base, expiry and a Maven proof command; the declaration does not attest execution.
- Keep change authorization distinct from verified closure. Close after the control identity, reviewed commit/diff, actual positive and negative selectors, native results and report bytes are bound and validated; missing, foreign, changed or empty evidence must fail.

[Policy](../../atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicy.java) · [Controls](../governance/ATF_Test_Changes_Baseline.md)

## GOV-STATIC-ANALYSIS — maintained analysis of compiled and authored code

**Status: Open. Priority: P2. Owner:** code-quality governance.

- The reactor has focused source and library-integrity guards, but no maintained combined profile for compiled dependency boundaries, static bug analysis and duplication across main/test sources.
- Close after a pinned, bounded profile produces complete outputs, rejects absent inputs and bypassed scope, and demonstrates a real invalid/repair pair. Triage findings individually; warning totals are not defect counts or quality scores.

[Code practices](../practices/README_Atf_CodeBestPractices.md) · [Reactor](../../pom.xml)
