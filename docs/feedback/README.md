# ATF J1 — registrul feedback-ului activ

## Pe scurt

Registrul urmărește lacune reproductibile în codul, documentația și acceptanța
consumerului J1. J1 consumă bibliotecile versionate din [`lib`](../../lib/README.md);
notează observațiile despre biblioteci prin coordonată, versiune, hash și
reproducere locală.

## Constatări active

| Constatare | Responsabil local | Dovada următoare |
|---|---|---|
| [AUTOEX-UI-CART-CONFIRMATION-2026-11-19](ATF_Consumer_Business_Test_Focus_Feedback.md#autoex-ui-cart-confirmation-2026-11-19) | Journey-ul de cumpărare AutoEx | monitorizează; la reapariție compară modalul și urma de rețea cu rularea Extent focalizată în browser nou |
| [J1-SHOP-COMPONENT-SUITE-BROWSER-BUDGET-2026-11-25](ATF_Reporting_Feedback.md#j1-shop-component-suite-browser-budget-2026-11-25) | Limita suitei Shop | mută invariabilele fără pagină în componente; păstrează limita de 1.100 ms și califică toate cazurile browser |
| [J1-RECOVERY-IDE-REPORT-PARITY-2026-11-22](ATF_Reporting_Feedback.md#j1-recovery-ide-report-parity-2026-11-22) | Configurarea lansării consumerilor | rulează componentele recovery din IntelliJ și validează artefactele emise cu acceptanța browser existentă |

## Backlog de proiectare AI amânat

[Lacunele evaluatorului și workflow-ului AI](README_AI_Evaluation.md) rămân
criterii de proiectare deschise, în afara ordinii curente de mentenanță. Comparatorul
livrat este separat de registrul, lifecycle-ul și proiecția în raport propuse.

## Responsabilii contractelor curente

| Contract | Responsabil |
|---|---|
| Identitatea bibliotecilor și acceptanța locală | [Catalogul bibliotecilor](../../lib/README.md) și testele modulelor |
| Reporting și dovezile lansării | [Ghidul testării](../execution/ATF_Testing_Guide.md) și README-urile modulelor consumer |
| Dovezi screenshot complete | [Contractul de captură](../reporting/ATF_Evidence_Capture_Contract.md) |
| Documentația și edițiile de limbă | [Standardul documentar](../practices/README_Atf_DocumentationBestPractices.md) |

## Înregistrează o observație despre bibliotecă

1. Reprodu-o în cel mai mic test J1 afectat, folosind JAR-ul fizic selectat.
2. Notează coordonata Maven, versiunea, hash-urile JAR/POM, comportamentul
   așteptat și observat și calea raportului, dacă este relevantă.
3. Păstrează politica aplicației și constatările adaptorului lângă modulul local.
   Descrie comportamentul bibliotecii prin ghidul publicat și dovezile inspectabile
   de J1.

## Închidere și istoric

Mută regula stabilă în README-ul relevant și elimină o constatare numai după ce
trece dovada de închidere. Controalele verificate ale testelor și bazele lor Git
rămân în [baseline](../governance/ATF_Test_Changes_Baseline.md); nu deduce o rulare nouă din
copierea unui director sau redenumirea unui artefact.

## Întărirea guvernanței comune

Biblioteca comună deține admiterea surselor, faptele sintactice în lot și interpretarea dependențelor directe. Wrapper-ele locale păstrează politicile modulelor, identitățile native și protocolul original de dovezi ale execuției.

| Prioritate 1–100 | Maturitate 1–100 | Acceptanță rămasă |
|---|---|---|
| 88 | 84 | Califică perechea selectată, controalele invalide/reparate păstrate și ambele ediții documentare |

[Identitatea receiptului canonic GOV-006](../../lib/README.Governance.md#publication-evidence) înregistrează cele 626 de fișiere admise: 25.949→7.056 secunde și task-uri 626→1, cu surse/fapte/constatări stabile în profil neutru. J8 nu arată speedup, iar metricul sumat al vârfurilor heap crește aproximativ 2× pe cohortele mari; nu reprezintă RSS sau heap simultan activ. Acceptanța nativă/source-proof locală rămâne în așteptare.

Implementarea este în revizie. O nouă trecere nativă sau acoperirea legăturilor nu sunt declarate înaintea execuției.

<details>
<summary>Control — actualizarea guvernanței surselor</summary>

```yaml
testChanges:
  - id: J1-SHARED-GOVERNANCE-HARDENING-20261202
    status: ACTIVE
    base: fd98123ff7133240b12e1c5ebdc12b3d06eaa90d
    expires: 2026-12-16
    reason: Partajează analiza surselor în lot și regulile dependențelor literale, păstrând controalele native și politica locală.
    proof: mvn -B -ntp -pl atf-tests -am test -Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryIntegrityTest,PlatformLibraryContractTest,ConsumerAuditSourceGraphTest -Dsurefire.failIfNoSpecifiedTests=false
    paths:
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/README.md
      - pom.xml
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureModuleBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfGovernanceTestSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerAuditSourceGraph.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerAuditSourceGraphTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/DeploymentFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeploymentTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/BinaryCoreFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/CoreGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfJavaSourceInventory.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/ConsumerSuiteCoverageGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/source/JavaMethodSpacing.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
      - atf-tests/src/test/java/atf/libraries/PublicationPairAcceptance.java
```

</details>
