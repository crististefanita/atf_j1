# J1 testing guide

## At a glance

Use the matrix to locate executable coverage, then use the selected module's guide for commands and prerequisites. The [test strategy](README.md) defines how to choose the required proof.

<a id="detailed-module--test-level-matrix"></a>
## Detailed module × test level matrix

A check mark means that executable test sources in the Maven module declare the level. A dash means that the module has no declaration at that level. The [reactor POM](../../pom.xml) owns module membership.

| Maven module | Unit | Component | Integration | E2E | Main verification boundary |
|---|:---:|:---:|:---:|:---:|---|
| [`atf-validation`](../../atf-validation/README.md) | ✅ | ✅ | — | — | Validation rules, typed results and local evaluation contracts. |
| [`atf-ui`](../../atf-ui/README.md) | ✅ | ✅ | — | — | Playwright configuration, readiness, recovery and worker ownership. |
| [`atf-test-practice-shop`](../../atf-test-practice-shop/README.md) | ✅ | ✅ | ✅ | ✅ | Configuration and model checks, adapters, direct API and browser journeys. |
| [`atf-test-auto-ex`](../../atf-test-auto-ex/README.md) | — | ✅ | ✅ | ✅ | Consumer components, direct API and browser purchase or report journeys. |
| [`atf-tests`](../../atf-tests/README.md) | ✅ | ✅ | ✅ | — | Source and documentation governance, library contracts and reactor boundaries. |

- CI matches the displayed levels to executable declarations through the [layer check](../../atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java).
- Suites select cases. Executable cases, parameterized invocations, and fixture helpers have distinct roles.
- The [binary library index](../../lib/README.md) lists consumed artifacts. J1 supplies its own integration evidence for them.

## Existing consumer selections

| Purpose | Practice Shop | Automation Exercise |
|---|---|---|
| Local contracts and adapters | `ShopComponentSuite` selects configured local packages, including eligible units and support tests. | `AutoExComponentSuite` selects the component package. |
| Browser journey or rendered acceptance | `ShopE2eSuite` selects the declared browser cases. | `AutoExE2eSuite` selects the declared browser cases and evidence profiles. |
| Direct live API | `ShopApiLiveSuite` selects the standalone API report contract. | `AutoExApiLiveSuite` selects the read-only and synthetic account lifecycle contracts with separate activation. |

The [consumer suite coverage check](../../atf-tests/src/test/java/atf/api/tests/governance/layers/ConsumerSuiteCoverageGovernanceTest.java) checks selector membership and overlap. Follow the [Shop execution guide](../../atf-test-practice-shop/docs/execution/README.md) and [AutoEx execution guide](../../atf-test-auto-ex/docs/execution/README.md) for individual runs, suite commands, and external prerequisites.

For a governance change, select the existing check in [`atf-tests`](../../atf-tests/README.md). For a report change, use the [evidence guide](ATF_Test_Evidence.md) to pair execution with the appropriate static or rendered inspection.

[Testing strategy](README.md)
