# AutoEx search evidence

These verified controls retain their original selection, baseline and evidence. The operating guide owns the current rule. [Operating guide](../../docs/governance/ATF_Test_Changes_Baseline.md#baseline-autoex-search)

<details>
<summary><strong>Verified controls — initial J1 review base</strong></summary>

```yaml
testChanges:
  - id: AUTOEX-SEARCH-READINESS-143
    status: VERIFIED
    base: 94b88a3e4d3f9aa8ba300e16e99409d5b0da28ac
    expires: 2026-11-30
    reason: Guard owned search responses and fresh DOM, terminal queue-full/HTTP failures, independent API and transport outcomes; preserve one click, original budgets and independent negative oracles.
    proof: mvn -B -pl atf-test-auto-ex -am "-Dtest=AutoExSearchReadinessComponentTest,AutoExSearchResponseComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/pages/AutoExSearchResponseComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/pages/AutoExSearchReadinessComponentTest.java
  - id: J1-EXISTING-REPORTING-J18-ADOPTION
    status: VERIFIED
    base: 94b88a3e4d3f9aa8ba300e16e99409d5b0da28ac
    expires: 2026-11-30
    reason: Record the existing consumer POM delta from J16 to the previously delivered J18; the physical JAR is unchanged and reverified by search component, real UI and rendered artifact acceptance.
    proof: mvn -B -pl atf-tests -am "-Dtest=ReportingGovernanceSurfaceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - pom.xml
```

The POM/library pair predates the search repair and is not promoted again.
Reporting J18 acceptance (historical execution record) remains distinct from this
consumer's fresh execution; no historical control is rebased or extended.

</details>

<details>
<summary><strong>Verified control — source-language governance</strong></summary>

```yaml
testChanges:
  - id: J1-SOURCE-LANGUAGE-GOVERNANCE-20261124
    status: VERIFIED
    base: 13e9825714a9dea56e03a4b76518e71cc18f79d7
    expires: 2026-12-24
    reason: Add the shared Test Kit source-language guard to the explicit J1 governance suite and preserve localized fixture data.
    proof: mvn -o -B -ntp -pl atf-tests -am "-Dtest=TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=13e9825714a9dea56e03a4b76518e71cc18f79d7" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/source/SourceLanguageGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/quality/CodeGovernanceSuiteCoverageTest.java
```

</details>

<details>
<summary><strong>Verified control — Debug UI binary adoption</strong></summary>

```yaml
testChanges:
  - id: J1-DEBUG-UI-BINARY-MIGRATION-20261124
    status: VERIFIED
    base: 13e9825714a9dea56e03a4b76518e71cc18f79d7
    expires: 2026-12-24
    reason: Remove the duplicated Debug UI producer module after packaging its sources and native tests; select Test Kit k5 for the shared source-language gate and retain binary identity, scope, and documentation checks.
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=13e9825714a9dea56e03a4b76518e71cc18f79d7" "-Dsurefire.failIfNoSpecifiedTests=false" test
    allowDelete: true
    paths:
      - atf-debug-ui/pom.xml
      - atf-debug-ui/src/test/java/atf/debugui/AtfDebugUiLauncherParallelTest.java
      - atf-debug-ui/src/test/java/atf/debugui/DebugUiMemoryPolicyTest.java
      - atf-debug-ui/src/test/java/atf/debugui/DebugUiParallelStartupTest.java
      - atf-debug-ui/src/test/java/atf/debugui/DebugUiServerTest.java
      - atf-debug-ui/src/test/java/atf/debugui/DebugUiShutdownComponentTest.java
      - pom.xml
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureModuleBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeploymentTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/BinaryCoreFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationGovernanceSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/LibraryDocumentationInventoryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedLibraryCatalog.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/relationship/DocumentationDirectRelationshipGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/RootReadmeGovernanceTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
```

</details>

<details>
<summary><strong>Verified control — undated verification-record governance</strong></summary>

```yaml
testChanges:
  - id: J1-DOC-VERIFICATION-RECORD-SCOPE-20261121
    status: VERIFIED
    base: 72c387e98735b03fe1afd65cab1913b76b1d86b4
    expires: 2026-12-21
    reason: Remove standalone verification reports after moving durable contracts to their owners; reject dated and undated report names and titles with negative fixtures.
    proof: mvn -B -ntp -pl atf-tests -am "-Dmaven.repo.local=$env:ATF_MAVEN_LOCAL_REPO" "-Dtest=WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=72c387e98735b03fe1afd65cab1913b76b1d86b4" "-Datf.test.heap.max=384m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/DocumentationContextArtifactGovernanceTest.java
```

</details>

<a id="recovery-extent-report-rendering"></a>
<details>
<summary><strong>Verified control — recovery Extent report rendering</strong></summary>

```yaml
testChanges:
  - id: UI-RECOVERY-EXTENT-20261121
    status: VERIFIED
    base: 72c387e98735b03fe1afd65cab1913b76b1d86b4
    expires: 2026-12-21
    reason: Replace AutoEx recovery flags with named scenarios; verify its local recovered and exhausted Extent projections, collapsed observations, expand-all behavior, ordered rows, and body/URL redaction; keep both consumers' report selectors in test-scoped facades.
    proof: mvn -B -ntp -pl atf-ui,atf-test-auto-ex,atf-test-practice-shop,atf-tests -am "-Dmaven.repo.local=$env:ATF_MAVEN_LOCAL_REPO" "-Dtest=AutoExBackendRecoveryComponentTest,ShopBackendRecoveryComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=72c387e98735b03fe1afd65cab1913b76b1d86b4" "-Datf.test.heap.max=384m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/recovery/AutoExBackendRecoveryComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/support/reporting/AutoExRecoveryExtentReportProbe.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java
```

Both consumer report checks passed in EN and RO. Each component test builds a
synthetic scenario and outcome-bearing step; J1's captured recovery records
pass through the selected renderer. `ConsumerModuleArchitectureGovernanceTest`
enforces the report-selector facade in AutoEx and the existing Shop facade.
Shop component source remains outside protected test-change controls and is
covered by its component test.

</details>

<details>
<summary><strong>Verified control — recovery trace in actual JUnit reports</strong></summary>

```yaml
testChanges:
  - id: J1-RECOVERY-RUNNER-TRACE-20261121
    status: VERIFIED
    base: ac4ec410eb6ad81ebcb56645331f926c03ad0989
    expires: 2026-12-21
    reason: Pin the physical Reporting J26/Test Kit K3 consumer pair and protect the AutoEx phase-observation projection; preserve assertions, verdict and test count, measured attempt fields, redaction, and independent trace disclosure. The Shop companion projection is covered by its focused component test.
    proof: mvn -B -ntp -pl atf-tests,atf-test-auto-ex,atf-test-practice-shop -am "-Dmaven.repo.local=$env:ATF_MAVEN_LOCAL_REPO" "-Dtest=AutoExBackendRecoveryComponentTest,ShopBackendRecoveryComponentTest,DocumentedLibraryCatalogTest,TestChangeGovernanceTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=ac4ec410eb6ad81ebcb56645331f926c03ad0989" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/recovery/AutoExBackendRecoveryComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/extension/AutoExExtentTestExtension.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedLibraryCatalogTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
      - pom.xml
```

The Maven component and whole-reactor checks run in both editions. Actual-report
browser acceptance runs separately in a fresh stage using the generated HTML
path, as documented in each consumer README. IntelliJ output-root parity remains
open as a separate item.

</details>

<details>
<summary><strong>Verified control — typed recovery report projection</strong></summary>

```yaml
testChanges:
  - id: J1-RECOVERY-REPORT-PROJECTION-20261122
    status: VERIFIED
    base: 79f177117dfef986c98ce3846766fe89ff138a98
    expires: 2026-12-22
    reason: Keep typed semantic operation and duration projection, actual report browser acceptance, and consumer-owned selectors protected in AutoEx and governance.
    proof: mvn -B -ntp -pl atf-test-practice-shop,atf-test-auto-ex,atf-tests -am "-Dtest=ShopBackendRecoveryComponentTest,AutoExBackendRecoveryComponentTest,ConsumerModuleArchitectureGovernanceTest,TestChangeGovernanceTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=79f177117dfef986c98ce3846766fe89ff138a98" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/recovery/AutoExBackendRecoveryComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/recovery/AutoExRecoveryActualReportAcceptanceTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/support/reporting/AutoExRecoveryExtentReportProbe.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/support/reporting/AutoExRecoveryReportObservation.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java
```

</details>

<details>
<summary><strong>Verified control — project maps and dated verification snapshots</strong></summary>

```yaml
testChanges:
  - id: J1-DOC-MAP-AND-SNAPSHOT-GOVERNANCE-20261120
    status: VERIFIED
    base: ac8c77578400e331c6fa572db05df3208257e9ef
    expires: 2026-11-30
    reason: Remove general project maps and dated/library-versioned verification or acceptance snapshots; block their return with a repository scan, negative fixtures, and whole-suite selection.
    proof: mvn -B -ntp -pl atf-tests -am "-Dmaven.repo.local=$env:ATF_MAVEN_LOCAL_REPO" "-Dtest=WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=ac8c77578400e331c6fa572db05df3208257e9ef" "-Datf.test.heap.max=384m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/DocumentationContextArtifactGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/quality/CodeGovernanceSuiteCoverageTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
```

</details>

<details>
<summary><strong>Verified control — root overview and governance selection</strong></summary>

```yaml
testChanges:
  - id: J1-ROOT-AND-CODE-GOVERNANCE-20261120
    status: VERIFIED
    base: 4ec3e14b357e0968776399477592fd13c3713631
    expires: 2026-11-30
    reason: Keep the root overview local-first, concise, and top-down; require its API/UI-to-Extent path, collapsible component assertions, unit-test report boundary, and whole-reactor code-quality gate coverage in both editions.
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=TestChangeGovernanceTest,RootReadmeGovernanceTest,CodeGovernanceSuiteCoverageTest,DocumentationDiagramGovernanceTest,DocumentationProseGovernanceTest,DocumentationReadmeStructureGovernanceTest,DocumentationLinkGovernanceTest,DocumentationDirectRelationshipGovernanceTest,DocumentationLanguageGovernanceTest,DocumentationAnchorGovernanceTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=4ec3e14b357e0968776399477592fd13c3713631" "-Datf.test.heap.max=384m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/RootReadmeGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/quality/CodeGovernanceSuiteCoverageTest.java
```

The focused governance selection passed 37/37, and the whole-reactor entry point
passed 187/187 in EN and RO on 2026-11-20, with no failures, errors, or skips.

</details>

<details>
<summary><strong>Verified control — live commit reconciled after promotion</strong></summary>

The concurrent live commit changed the Git base, with all 372 compiled inputs
and all eleven promoted files byte-identical to the verified snapshot. This
separate control preserves the initial records and covers the current review.

```yaml
testChanges:
  - id: AUTOEX-SEARCH-LIVE-BASE-143
    status: VERIFIED
    base: f2aaa41e1f0939b93ccdab509492f862c09d18cc
    expires: 2026-11-30
    reason: Reconcile the same reviewed search fix against the newly observed J1 live commit, preserving the initial control and independent HTTP/DOM oracles; no source input, deadline or library changes.
    proof: mvn -B -pl atf-tests -am "-Dtest=TestChangeGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/pages/AutoExSearchResponseComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/pages/AutoExSearchReadinessComponentTest.java
```

</details>

<details>
<summary><strong>Verified control — J1 Extent API assertions and live catalog</strong></summary>

```yaml
testChanges:
  - id: J1-EXTENT-API-CORRELATION-20261119
    status: VERIFIED
    base: 5773a1567e14b570b17608b25058158bb2b1c114
    expires: 2026-12-19
    reason: Bind catalog assertions to the uniquely selected GET observation, verify the collapsible API assertion and request disclosures in a local Extent viewer, keep Playwright API use in the E2E layer, and enforce the live module and library catalog through documentation governance.
    proof: mvn -B -pl atf-tests,atf-test-auto-ex,atf-ui -am "-Dtest=DocumentedWorkspaceCatalogTest,DocumentationTargetGovernanceTest,ArchitectureOwnershipBoundaryTest,TestChangeGovernanceTest,AtfTestLayerArchitectureTest,AutoExRuntimeBoundaryComponentTest#catalogAssertionsBelongOnlyToTheSelectedGetAmongSamePathNeighbors+catalogApiCheckpointFailsClosedWhenTheSelectedEvidenceIsMissingOrAmbiguous,AutoExCatalogReportPresentationE2eTest,PlaywrightPagePreparationTest" "-Datf.governance.testChanges.baseRef=5773a1567e14b570b17608b25058158bb2b1c114" "-Datf.test.reportDirectory=artifacts/reports/j1-extent-api-20261119" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/lifecycle/AutoExRuntimeBoundaryComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/e2e/reporting/AutoExCatalogReportPresentationE2eTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/suites/AutoExE2eSuite.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/support/reporting/AutoExCatalogApiReportFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureOwnershipBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedWorkspaceCatalog.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedWorkspaceCatalogTest.java
      - atf-ui/src/test/java/atf/ui/playwright/PlaywrightPagePreparationTest.java
```

The focused proof checks the selected API response, Extent presentation, factual
documentation and test-layer boundaries. Whole-ATF was run separately and passed
171/171; package cohesion is reconciled through one package move and one precise
reviewed exception with an explicit removal criterion.

</details>

<details>
<summary><strong>Verified control — J1 suite-owned catalog comparison and Extent expansion</strong></summary>

```yaml
testChanges:
  - id: J1-CATALOG-SUITE-EXTENT-20261120
    status: VERIFIED
    base: 4ec3e14b357e0968776399477592fd13c3713631
    expires: 2026-12-20
    reason: Add an offline suite-owned Extent proof that the captured catalog GET alone owns the comparison and that its assertions and request disclosures expand in the published report.
    proof: mvn -B -pl atf-tests,atf-test-auto-ex -am "-Dtest=TestChangeGovernanceTest,AutoExE2eOverviewNarrativeComponentTest" "-Datf.governance.testChanges.baseRef=4ec3e14b357e0968776399477592fd13c3713631" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/reporting/system/AutoExE2eOverviewNarrativeComponentTest.java
```

`AutoExE2eOverviewNarrativeComponentTest` passed 1/1 in both editions. Its
explicit suite scope generated one local UI/UI_API report; Playwright verified
the selected catalog GET as the only comparison owner and expanded its API
assertions and request disclosure. The canonical public-site suite was not run.

</details>

<details>
<summary><strong>Verified control — J1 bilingual documentation governance</strong></summary>

```yaml
testChanges:
  - id: J1-DOC-EDITION-GOVERNANCE-20261120
    status: VERIFIED
    base: 5773a1567e14b570b17608b25058158bb2b1c114
    expires: 2026-12-20
    reason: Extend bilingual documentation governance for exact language, links, structure, factual claims, and protected test-change controls; move the README structure guard into its cohesive package and preserve deletion governance.
    proof: mvn -B -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=5773a1567e14b570b17608b25058158bb2b1c114" "-Datf.test.heap.max=384m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    allowDelete: true
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/AtfGovernanceTestSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationGovernanceSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContracts.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedUiGeometryContractTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedUiGeometryContracts.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguageGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguagePolicy.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguageRules.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/DocumentationReadmeStructureGovernanceTest.java
```

`WholeAtfGovernanceSuiteTest` passed 171/171 on 2026-11-20 in both editions. The complete AutoEx E2E suite was not part of this proof.

</details>

<details>
<summary><strong>Verified control — direct J1 documentation relationships</strong></summary>

```yaml
testChanges:
  - id: J1-DOC-DIRECT-RELATIONSHIP-20261120
    status: VERIFIED
    base: 4ec3e14b357e0968776399477592fd13c3713631
    expires: 2026-12-20
    allowDelete: true
    reason: 'Enforce the direct J1 documentation and governance boundary: selected library artifacts, no neighboring-workspace path dependency, and local documentation targets; preserve historical audit entries and verify the bilingual catalog and report expansion.'
    proof: 'mvn -B -o -pl atf-tests,atf-test-practice-shop,atf-test-auto-ex -am "-Dtest=TestChangeGovernanceTest,ArchitectureOwnershipBoundaryTest,GovernanceDeploymentTest,DocumentationDirectRelationshipGovernanceTest,DocumentedLibraryCatalogTest,LibraryDocumentationInventoryTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest,AutoExE2eOverviewNarrativeComponentTest,ShopApiCallAuditReportComponentTest,AutoExApiContractReportPublisherComponentTest,ShopComponentReportScopeComponentTest,AutoExComponentReportScopeComponentTest" "-Datf.governance.testChanges.baseRef=4ec3e14b357e0968776399477592fd13c3713631" "-Dsurefire.failIfNoSpecifiedTests=false" test; mvn -B -o -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=4ec3e14b357e0968776399477592fd13c3713631" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureOwnershipBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeploymentTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedWorkspaceCatalog.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedWorkspaceCatalogTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedLibraryCatalog.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedLibraryCatalogTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/relationship/DocumentationDirectRelationshipGovernanceTest.java
```

On 2026-11-20, focused local report and governance checks passed in both editions: Shop 21/21, AutoEx 22/22, and atf-tests 22/22 (65/65 total per edition). AutoEx's local browser check expanded the generated Extent report. Whole-ATF governance passed 179/179 in EN and 179/179 in RO, with no failures, errors, or skips. The edition-tool tests passed 10/10; the comparator found no problems across 56 Markdown documents.

</details>

**J1 context:** copied historical controls retain their original Git bases.
J1 controls use the consumer review base; eligibility
is verified by [Git control](../../atf-tests/README.md#test-change-governance), without implicitly converting bases.
