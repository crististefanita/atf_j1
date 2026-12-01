# Code quality — remaining boundary

## At a glance

Test packages obey the eight-class limit. One explicit exception remains in local production code.

## UI-PLAYWRIGHT-COHESION — nine classes at one public boundary

**Status: Open. Owner:** the atf-ui Playwright adapter.

- The atf.ui.playwright production inventory contains nine classes; AtfPackageCohesionGovernanceTest keeps the exception rationale explicit.
- Evaluate an evidence or execution split only if it reduces coupling without exposing internal seams or changing public contracts. Do not move files just to reach a number.
- Close after a cohesive split into packages of at most eight classes, with lifecycle, shared-budget and evidence tests, then remove the obsolete exception.

[Owner and checks](../../atf-ui/src/main/java/atf/ui/playwright/README.md) · [OOP practices](../practices/README_Atf_CodeBestPractices.md)
