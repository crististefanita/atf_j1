# Dovezile căutării AutoEx

Aceste controale verificate păstrează selecția, baza și dovezile originale. Ghidul de lucru descrie regula curentă. [Ghid de lucru](../../docs/governance/ATF_Test_Changes_Baseline.md#baseline-autoex-search)

<details>
<summary><strong>Controale verificate — baza inițială de revizuire J1</strong></summary>

```yaml
testChanges:
  - id: AUTOEX-SEARCH-READINESS-143
    status: VERIFIED
    base: 94b88a3e4d3f9aa8ba300e16e99409d5b0da28ac
    expires: 2026-11-30
    reason: Protejează răspunsurile deținute ale căutării și DOM-ul nou, eșecurile terminale queue-full/HTTP și rezultatele independente API/de transport; păstrează un singur click, bugetele originale și oracolele negative independente.
    proof: mvn -B -pl atf-test-auto-ex -am "-Dtest=AutoExSearchReadinessComponentTest,AutoExSearchResponseComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/pages/AutoExSearchResponseComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/pages/AutoExSearchReadinessComponentTest.java
  - id: J1-EXISTING-REPORTING-J18-ADOPTION
    status: VERIFIED
    base: 94b88a3e4d3f9aa8ba300e16e99409d5b0da28ac
    expires: 2026-11-30
    reason: Înregistrează diferența existentă a POM-ului consumatorului de la J16 la J18, versiunea livrată anterior; JAR-ul fizic este neschimbat și reverificat prin componenta de căutare, UI-ul real și acceptanța artefactului randat.
    proof: mvn -B -pl atf-tests -am "-Dtest=ReportingGovernanceSurfaceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - pom.xml
```

Perechea POM/bibliotecă este anterioară remedierii căutării și nu este promovată
din nou. Acceptanța Reporting J18 (înregistrarea istorică a execuției) rămâne
distinctă de execuția nouă a acestui consumator; niciun control istoric nu este
rebazat sau extins.

</details>

<details>
<summary><strong>Control verificat — guvernanța limbii sursei</strong></summary>

```yaml
testChanges:
  - id: J1-SOURCE-LANGUAGE-GOVERNANCE-20261124
    status: VERIFIED
    base: 13e9825714a9dea56e03a4b76518e71cc18f79d7
    expires: 2026-12-24
    reason: Adaugă guard-ul comun pentru limba sursei din Test Kit în suita explicită de guvernanță J1 și păstrează datele localizate din fixture-uri.
    proof: mvn -o -B -ntp -pl atf-tests -am "-Dtest=TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=13e9825714a9dea56e03a4b76518e71cc18f79d7" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/source/SourceLanguageGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/quality/CodeGovernanceSuiteCoverageTest.java
```

</details>

<details>
<summary><strong>Control verificat — adoptarea binară Debug UI</strong></summary>

```yaml
testChanges:
  - id: J1-DEBUG-UI-BINARY-MIGRATION-20261124
    status: VERIFIED
    base: 4b0d993ac24e8e11cc2223cc5bf996a0bf27a82d
    expires: 2026-12-24
    reason: Elimină modulul Debug UI duplicat din reactorul consumer J1 după împachetarea sursei și a testelor native în proiectul owner; păstrează verificările contractului binar, hash-ului, CodeSource-ului, scope-ului și documentației.
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=4b0d993ac24e8e11cc2223cc5bf996a0bf27a82d" "-Dsurefire.failIfNoSpecifiedTests=false" test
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
<summary><strong>Control verificat — guvernanța înregistrărilor nedatate de verificare</strong></summary>

```yaml
testChanges:
  - id: J1-DOC-VERIFICATION-RECORD-SCOPE-20261121
    status: VERIFIED
    base: 07a1fac012bbdab02916a2ef6d6cd8a735b3d3c0
    expires: 2026-12-21
    reason: Elimină rapoartele independente de verificare după mutarea contractelor durabile la owneri; respinge numele și titlurile datate și nedatate prin fixture-uri negative.
    proof: mvn -B -ntp -pl atf-tests -am "-Dmaven.repo.local=$env:ATF_MAVEN_LOCAL_REPO" "-Dtest=WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=07a1fac012bbdab02916a2ef6d6cd8a735b3d3c0" "-Datf.test.heap.max=384m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/DocumentationContextArtifactGovernanceTest.java
```

</details>

<a id="recovery-extent-report-rendering"></a>
<details>
<summary><strong>Control verificat — randarea raportului Extent pentru recovery</strong></summary>

```yaml
testChanges:
  - id: UI-RECOVERY-EXTENT-20261121
    status: VERIFIED
    base: 07a1fac012bbdab02916a2ef6d6cd8a735b3d3c0
    expires: 2026-12-21
    reason: Înlocuiește argumentele booleene poziționale din testul recovery AutoEx cu scenarii numite; verifică proiecțiile Extent locale AutoEx pentru urme recovered și exhausted, observațiile colapsate, expand-all, rândurile ordonate și redactarea body-ului/URL-ului; păstrează selectorii ambilor consumatori în fațade dedicate de test.
    proof: mvn -B -ntp -pl atf-ui,atf-test-auto-ex,atf-test-practice-shop,atf-tests -am "-Dmaven.repo.local=$env:ATF_MAVEN_LOCAL_REPO" "-Dtest=AutoExBackendRecoveryComponentTest,ShopBackendRecoveryComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=07a1fac012bbdab02916a2ef6d6cd8a735b3d3c0" "-Datf.test.heap.max=384m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/recovery/AutoExBackendRecoveryComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/support/reporting/AutoExRecoveryExtentReportProbe.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java
```

Verificările rapoartelor au trecut în ambii consumatori, în EN și RO. Fiecare
test component construiește un scenariu sintetic și un pas cu rezultatul în
titlu; înregistrările recovery capturate de J1 trec prin rendererul selectat.
`ConsumerModuleArchitectureGovernanceTest` impune fațada selectorilor raportului
în AutoEx și păstrează controlul existent pentru Shop. Testul component Shop
rămâne în afara căilor protejate ale schimbărilor de teste; comportamentul său
este acoperit de testul component.

</details>

<details>
<summary><strong>Control verificat — urma recovery în rapoartele JUnit reale</strong></summary>

```yaml
testChanges:
  - id: J1-RECOVERY-RUNNER-TRACE-20261121
    status: VERIFIED
    base: 29f50cf6ecf2742ea6eedf5fe5913523151f9449
    expires: 2026-12-21
    reason: Fixează perechea fizică Reporting J26/Test Kit K3 consumată și protejează proiecția observațiilor pe fază AutoEx; păstrează aserțiunile, verdictul și numărul testelor, câmpurile măsurate, redactarea și disclosure-ul trace independent. Proiecția Shop pereche rămâne acoperită de testul component focalizat.
    proof: mvn -B -ntp -pl atf-tests,atf-test-auto-ex,atf-test-practice-shop -am "-Dmaven.repo.local=$env:ATF_MAVEN_LOCAL_REPO" "-Dtest=AutoExBackendRecoveryComponentTest,ShopBackendRecoveryComponentTest,DocumentedLibraryCatalogTest,TestChangeGovernanceTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=29f50cf6ecf2742ea6eedf5fe5913523151f9449" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/recovery/AutoExBackendRecoveryComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/extension/AutoExExtentTestExtension.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedLibraryCatalogTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
      - pom.xml
```

Verificările Maven ale componentelor și ale întregului reactor rulează în
ambele ediții. Acceptanța browserului pe raportul real rulează separat, într-un
staging proaspăt, folosind calea HTML generată, conform instrucțiunilor din
README-urile modulelor. Paritatea directorului de output IntelliJ rămâne
deschisă separat.

</details>

<details>
<summary><strong>Control verificat — proiecția tipizată a trace-ului recovery</strong></summary>

```yaml
testChanges:
  - id: J1-RECOVERY-REPORT-PROJECTION-20261122
    status: VERIFIED
    base: 447da3cb49f631838cfa554ec66e11e8984cfd3b
    expires: 2026-12-22
    reason: Păstrează proiecția tipizată a operației semantice și duratelor, acceptanța browserului pe raportul real și selectorii deținuți de consumatori în AutoEx și guvernanță.
    proof: mvn -B -ntp -pl atf-test-practice-shop,atf-test-auto-ex,atf-tests -am "-Dtest=ShopBackendRecoveryComponentTest,AutoExBackendRecoveryComponentTest,ConsumerModuleArchitectureGovernanceTest,TestChangeGovernanceTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=447da3cb49f631838cfa554ec66e11e8984cfd3b" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/recovery/AutoExBackendRecoveryComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/recovery/AutoExRecoveryActualReportAcceptanceTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/support/reporting/AutoExRecoveryExtentReportProbe.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/support/reporting/AutoExRecoveryReportObservation.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java
```

</details>

<details>
<summary><strong>Control verificat — hărți de proiect și snapshot-uri de verificare datate</strong></summary>

```yaml
testChanges:
  - id: J1-DOC-MAP-AND-SNAPSHOT-GOVERNANCE-20261120
    status: VERIFIED
    base: fc9ebb0c88a13368e3da3f97f36d4bde2f0d2268
    expires: 2026-11-30
    reason: Elimină hărțile generale ale proiectului și snapshot-urile de verificare/acceptanță datate sau legate de versiuni de bibliotecă; previne revenirea lor prin scanarea repository-ului, fixture-uri negative și selecția suitei complete.
    proof: mvn -B -ntp -pl atf-tests -am "-Dmaven.repo.local=$env:ATF_MAVEN_LOCAL_REPO" "-Dtest=WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=fc9ebb0c88a13368e3da3f97f36d4bde2f0d2268" "-Datf.test.heap.max=384m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/DocumentationContextArtifactGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/quality/CodeGovernanceSuiteCoverageTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
```

</details>

<details>
<summary><strong>Control verificat — overview-ul root și selecția guvernanței</strong></summary>

```yaml
testChanges:
  - id: J1-ROOT-AND-CODE-GOVERNANCE-20261120
    status: VERIFIED
    base: 754eb315045e565c150ca819498cf63154bee9b4
    expires: 2026-11-30
    reason: Păstrează overview-ul root local-first, concis și de sus în jos; cere fluxul API/UI către Extent, aserțiunile colapsabile de componentă, limita raportării testelor unitare și selecția porților de calitate a codului în ambele ediții.
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=TestChangeGovernanceTest,RootReadmeGovernanceTest,CodeGovernanceSuiteCoverageTest,DocumentationDiagramGovernanceTest,DocumentationProseGovernanceTest,DocumentationReadmeStructureGovernanceTest,DocumentationLinkGovernanceTest,DocumentationDirectRelationshipGovernanceTest,DocumentationLanguageGovernanceTest,DocumentationAnchorGovernanceTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=754eb315045e565c150ca819498cf63154bee9b4" "-Datf.test.heap.max=384m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/RootReadmeGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/quality/CodeGovernanceSuiteCoverageTest.java
```

Selecția focalizată de guvernanță a trecut cu 37/37, iar entry point-ul complet
al reactorului a trecut cu 187/187 în EN și RO la 2026-11-20, fără eșecuri,
erori sau teste omise.

</details>

<details>
<summary><strong>Control verificat — commitul live reconciliat după promovare</strong></summary>

Commitul live concurent a schimbat baza Git; toate cele 372 de intrări compilate
și toate cele unsprezece fișiere promovate sunt identice la nivel de octet cu
instantaneul verificat. Acest control separat păstrează înregistrările inițiale
și acoperă revizuirea curentă.

```yaml
testChanges:
  - id: AUTOEX-SEARCH-LIVE-BASE-143
    status: VERIFIED
    base: f2aaa41e1f0939b93ccdab509492f862c09d18cc
    expires: 2026-11-30
    reason: Reconciliază aceeași remediere de căutare revizuită cu noul commit live J1 observat, păstrând controlul inițial și oracolele HTTP/DOM independente; fără modificări ale intrărilor sursă, termenelor-limită sau bibliotecilor.
    proof: mvn -B -pl atf-tests -am "-Dtest=TestChangeGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/pages/AutoExSearchResponseComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/pages/AutoExSearchReadinessComponentTest.java
```

</details>

<details>
<summary><strong>Control verificat — aserțiuni API Extent J1 și catalog live</strong></summary>

```yaml
testChanges:
  - id: J1-EXTENT-API-CORRELATION-20261119
    status: VERIFIED
    base: 5773a1567e14b570b17608b25058158bb2b1c114
    expires: 2026-12-19
    reason: Leagă aserțiunile catalogului de observația GET selectată unic, verifică aserțiunea API colapsabilă și detaliile cererii într-un vizualizator Extent local, păstrează folosirea API-ului Playwright în stratul E2E și impune prin guvernanța documentației catalogul live al modulelor și bibliotecilor.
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

Dovada concentrată verifică răspunsul API selectat, prezentarea Extent,
documentația factuală și limitele straturilor de testare. Whole-ATF a rulat
separat și a trecut cu 171/171; coeziunea pachetelor este reconciliată prin
mutarea unui pachet și o excepție precisă, revizuită, cu un criteriu explicit
de eliminare.

</details>

<details>
<summary><strong>Control verificat — comparația de catalog și expandarea Extent în suita J1</strong></summary>

```yaml
testChanges:
  - id: J1-CATALOG-SUITE-EXTENT-20261120
    status: VERIFIED
    base: 754eb315045e565c150ca819498cf63154bee9b4
    expires: 2026-12-20
    reason: Adaugă o probă Extent offline, deținută de suită, care confirmă că numai GET-ul capturat al catalogului deține comparația și că aserțiunile și detaliile requestului se expandează în raportul publicat.
    proof: mvn -B -pl atf-tests,atf-test-auto-ex -am "-Dtest=TestChangeGovernanceTest,AutoExE2eOverviewNarrativeComponentTest" "-Datf.governance.testChanges.baseRef=754eb315045e565c150ca819498cf63154bee9b4" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/reporting/system/AutoExE2eOverviewNarrativeComponentTest.java
```

`AutoExE2eOverviewNarrativeComponentTest` a trecut 1/1 în ambele ediții.
Scope-ul explicit de suită a generat un singur raport local UI/UI_API; Playwright
a verificat GET-ul selectat al catalogului drept unic owner al comparației și a
expandat assertions API și detaliile requestului. Suita canonică cu site-ul public
nu a fost rulată.

</details>

<details>
<summary><strong>Control verificat — guvernanța documentației bilingve J1</strong></summary>

```yaml
testChanges:
  - id: J1-DOC-EDITION-GOVERNANCE-20261120
    status: VERIFIED
    base: 5773a1567e14b570b17608b25058158bb2b1c114
    expires: 2026-12-20
    reason: Extinde guvernanța documentației bilingve pentru limbă, linkuri, structură, afirmații factuale și controale explicite pentru schimbările de teste; mută verificarea structurii README într-un pachet coerent și păstrează guvernanța ștergerilor.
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

`WholeAtfGovernanceSuiteTest` a trecut cu 171/171 la 2026-11-20 în ambele ediții. Suita completă AutoEx E2E nu a făcut parte din această dovadă.

</details>

<details>
<summary><strong>Control verificat — relațiile documentare directe J1</strong></summary>

```yaml
testChanges:
  - id: J1-DOC-DIRECT-RELATIONSHIP-20261120
    status: VERIFIED
    base: 754eb315045e565c150ca819498cf63154bee9b4
    expires: 2026-12-20
    allowDelete: true
    reason: 'Impune limitele directe ale documentației și guvernanței J1: artefacte de bibliotecă selectate, fără dependențe de căi către workspace-uri vecine și cu ținte documentare locale; păstrează auditul istoric și verifică catalogul bilingv și randarea raportului.'
    proof: 'mvn -B -o -pl atf-tests,atf-test-practice-shop,atf-test-auto-ex -am "-Dtest=TestChangeGovernanceTest,ArchitectureOwnershipBoundaryTest,GovernanceDeploymentTest,DocumentationDirectRelationshipGovernanceTest,DocumentedLibraryCatalogTest,LibraryDocumentationInventoryTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest,AutoExE2eOverviewNarrativeComponentTest,ShopApiCallAuditReportComponentTest,AutoExApiContractReportPublisherComponentTest,ShopComponentReportScopeComponentTest,AutoExComponentReportScopeComponentTest" "-Datf.governance.testChanges.baseRef=754eb315045e565c150ca819498cf63154bee9b4" "-Dsurefire.failIfNoSpecifiedTests=false" test; mvn -B -o -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=754eb315045e565c150ca819498cf63154bee9b4" "-Dsurefire.failIfNoSpecifiedTests=false" test'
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

La 2026-11-20, verificările locale de raport și guvernanță au trecut în ambele ediții: Shop 21/21, AutoEx 22/22 și atf-tests 22/22 (65/65 în fiecare ediție). Verificarea de browser local AutoEx a expandat raportul Extent generat. Guvernanța Whole-ATF a trecut cu 179/179 în EN și 179/179 în RO, fără eșecuri, erori sau teste omise. Testele instrumentului de ediții au trecut 10/10; comparatorul nu a găsit probleme între cele 56 de documente Markdown.

</details>

**Context J1:** controalele istorice copiate își păstrează bazele Git inițiale.
Controalele J1 folosesc baza reală de review a consumerului; eligibilitatea
este verificată de [controlul Git](../../atf-tests/README.md#guvernanța-schimbării-testelor), fără conversia implicită a bazelor.
