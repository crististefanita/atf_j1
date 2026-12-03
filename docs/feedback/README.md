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

## Mentenanța guvernanței comune

J1 păstrează politicile modulelor, identitățile native și protocolul original de dovezi ale execuției și consumă biblioteca comună selectată.

- **Acceptanță:** g3 a trecut toate cele 274 de teste native în fiecare ediție, păstrând oracolele originale, fără eșecuri, erori sau teste omise.
- **Dovezi:** poarta originală a refuzat un fișier de domeniu în checkout. Recorderul nemodificat a acceptat ambele arhive; identitățile rămân în [controlul verificat](../governance/ATF_Test_Changes_Baseline.md#j1-shared-governance-hardening-20261202). Rulările anterioare rămân diagnostice externe.
- **Corecție:** oracolele consumatorului au expus un defect de identitate a fragmentelor de adnotări. g3 păstrează numele logice, compunerea imbricată și tratarea ciclurilor și refuză diferențele de nume/pachet. Regula privind relațiile documentației rămâne nemodificată.

[Identitatea receiptului canonic GOV-006](../../lib/README.Governance.md#publication-evidence) descrie cohorta capturată de 626 de surse într-un profil neutru:

- 25.949→7.056 secunde și task-uri de compilare 626→1; digesturile surselor, faptelor și constatărilor rămân stabile.
- Cea mai mică cohortă de benchmark nu arată speedup; nu este promis un prag fix de performanță.
- Suma vârfurilor măsurate ale pool-urilor heap crește aproximativ 2× pe cohortele mari; nu reprezintă RSS sau heap simultan activ.

## Adopția mecanismelor comune de calitate

Revizia a identificat decodoare XML și reconcilierea rapoartelor native duplicate. Adaptoarele propuse reutilizează biblioteca selectată și păstrează politica J1.

Calificarea nativă și arhiva originală de execuție sunt încă necesare. Rezultatele g3 de mai sus rămân istorice; nu califică aceste modificări.

<details>
<summary><strong>Control tehnic — adopția mecanismelor de calitate</strong></summary>

```yaml
testChanges:
  - id: J1-QUALITY-GOVERNANCE-ADOPTION-20261203
    status: ACTIVE
    base: e1acee33b674c85693f958ffcefa2c5bee9d6915
    expires: 2026-12-17
    reason: Deleagă XML-ul securizat, faptele rapoartelor native și hash-urile individuale către biblioteca comună. Păstrează regulile locale pentru proveniență, surse și bytecode, verdictele pozitive/de respingere, declarațiile native originale și lansarea portabilă din fișier Java.
    proof: mvn -B -ntp -pl atf-tests -am test -Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryIntegrityTest,PlatformLibraryContractTest,ConsumerAuditSourceGraphTest -Dsurefire.failIfNoSpecifiedTests=false
    paths:
      - pom.xml
      - atf-tests/src/test/java/atf/api/tests/governance/quality/QualityReports.java
      - atf-tests/src/test/java/atf/api/tests/governance/quality/QualityReportsGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/evidence/EvidenceReports.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/evidence/TestChangeEvidenceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
```

</details>

### Revizia adoptării ClassStats

Modelul candidat expune acum `ClassStats.class` cu duplicatele originale. Adaptorul păstrează politica J1 pentru clasele obligatorii și diagnosticele de domeniu.

- Verifică omisiunea clasei selectate, duplicatele care ascund lipsa, intrarea străină și inventarul reparat în metoda nativă existentă.
- Calificarea nativă și proba originală de execuție rămân necesare înaintea închiderii.
