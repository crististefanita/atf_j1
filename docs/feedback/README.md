# ATF J1 — registrul feedback-ului activ

## Pe scurt

Registrul urmărește lacune reproductibile în codul, documentația și acceptanța
consumerului J1. J1 consumă bibliotecile versionate din [`lib`](../../lib/README.md);
notează observațiile despre biblioteci prin coordonată, versiune, hash și
reproducere locală.

<a id="current-feedback"></a>

## Constatări active

| Constatare | Responsabil local | Dovada următoare |
|---|---|---|
| [J1-PUBLIC-EVIDENCE-BINDING](ATF_Reporting_Feedback.md#j1-public-evidence-binding) | Publicarea dovezilor | respinge identități străine, cazuri native schimbate și dovezi mutate în altă fază |
| [AUTOEX-UI-CART-CONFIRMATION-2026-11-19](ATF_Consumer_Business_Test_Focus_Feedback.md#autoex-ui-cart-confirmation-2026-11-19) | Journey-ul de cumpărare AutoEx | monitorizează; la reapariție compară modalul și urma de rețea cu rularea Extent focalizată în browser nou |
| [J1-SHOP-COMPONENT-SUITE-BROWSER-BUDGET-2026-11-25](ATF_Reporting_Feedback.md#j1-shop-component-suite-browser-budget-2026-11-25) | Limita suitei Shop | mută invariabilele fără pagină în componente; păstrează limita de 1.100 ms și califică toate cazurile browser |
| [J1-RECOVERY-IDE-REPORT-PARITY-2026-11-22](ATF_Reporting_Feedback.md#j1-recovery-ide-report-parity-2026-11-22) | Configurarea lansării consumerilor | rulează componentele recovery din IntelliJ și validează artefactele emise cu acceptanța browser existentă |

<details>
<summary><strong>Perimetrul curent al modificării testelor</strong></summary>

```yaml
testChanges:
  - id: J1-DOC-BASELINE-NAVIGATION-EN
    status: ACTIVE
    base: ae64d2ae0b2ec9833e36b167cfa012b95a6ba253
    expires: 2027-01-03
    reason: Menține traseele J1 de lucru și ale dovezilor originale vizibile înaintea controalelor istorice.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: J1-DOC-BASELINE-NAVIGATION-RO
    status: ACTIVE
    base: 5e2cd50eb4eaeb342c1d3b92047fd47af89c783b
    expires: 2027-01-03
    reason: Menține traseele J1 de lucru și ale dovezilor originale vizibile înaintea controalelor istorice.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: J1-COMPONENT-BUSINESS-EVIDENCE-EN
    status: ACTIVE
    base: 34b7dd1374ea979d8deeddf99d5ba59a7e21421d
    expires: 2027-01-03
    reason: Expune datele de intrare și verdictele de business ale componentelor în rapoartele publice.
    proof: mvn -B -ntp -pl atf-test-auto-ex,atf-test-practice-shop -am -Dtest=ShopOrderEvidenceComponentTest,AutoExPurchaseBusinessComponentTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/journey/AutoExPurchaseBusinessComponentTest.java
  - id: J1-COMPONENT-BUSINESS-EVIDENCE-RO
    status: ACTIVE
    base: 7400038628da2b16bd9b98447c1f0d1798e54335
    expires: 2027-01-03
    reason: Expune datele de intrare și verdictele de business ale componentelor în rapoartele publice.
    proof: mvn -B -ntp -pl atf-test-auto-ex,atf-test-practice-shop -am -Dtest=ShopOrderEvidenceComponentTest,AutoExPurchaseBusinessComponentTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/journey/AutoExPurchaseBusinessComponentTest.java
```

</details>

## Backlog de proiectare AI amânat

[Lacunele evaluatorului și workflow-ului AI](README_AI_Evaluation.md) rămân
criterii de proiectare deschise, în afara ordinii curente de mentenanță. Comparatorul
livrat este separat de registrul, lifecycle-ul și proiecția în raport propuse.

<a id="j1-doc-baseline-navigation"></a>

## Responsabilii contractelor curente

| Contract | Responsabil |
|---|---|
| Identitatea bibliotecilor și acceptanța locală | [Catalogul bibliotecilor](../../lib/README.md) și testele modulelor |
| Reporting și dovezile lansării | [Ghidul testării](../execution/ATF_Testing_Guide.md) și README-urile modulelor consumer |
| Dovezi screenshot complete | [Contractul de captură](../reporting/ATF_Evidence_Capture_Contract.md) |
| Documentația și edițiile de limbă | [Standardul documentar](../practices/README_Atf_DocumentationBestPractices.md) |
| Decizii despre modificarea testelor | [Fluxul modificării testelor și dovezile originale](../governance/ATF_Test_Changes_Baseline.md#baseline-evidence-index) |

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

Governance Kit G6 citește XML-ul și faptele rapoartelor native. J1 stabilește clasele compilate obligatorii, prospețimea, proveniența și verdictul fiecărei execuții.

- Cele 274 teste din selecția nativă au trecut, cu zero erori sau omisiuni. Testele originale acoperă proprietățile duplicate, constatările fără fișier sursă asociat și inventarul SpotBugs cu clase lipsă, duplicate, străine sau reparate.
- Aceeași sursă a refuzat scrierea dovezii în copia de lucru cu diagnosticul `TEST-PROOF-OUTPUT`. Înregistratorul a verificat XML-urile pozitive și negative și a legat arhiva de control.
- Sursa executată a fost `023fc9b4146c6cc65bb63eccfa20ba0680929a07`. Arhiva SHA-256 este `6fb441241c297836f39ecd92bfd3d6e50c155c7b38f4fbf014ea95a009166a7c`.

[Controlul verificat](../governance/ATF_Test_Changes_Baseline.md#j1-quality-governance-adoption-20261203) păstrează baza de revizie și selecția originală.

<details>
<summary><strong>Controlul publicării Governance Kit</strong></summary>
```yaml
testChanges:
  - id: J1-GOVERNANCE-KIT-G19
    status: ACTIVE
    base: 40f64ee01e5ac45eaf56b21993cb40b1290175f9
    expires: 2027-01-03
    reason: Selectează perechea calificată de producător și păstrează guvernanța locală și admiterea binarelor.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=TestChangeGovernanceTest,GovernanceLibraryAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml

```

</details>

<details>
<summary><strong>Control de revizuire pentru strategia canonică de testare</strong></summary>

```yaml
testChanges:
  - id: J1-ATLAS-TESTING-STRATEGY-EN
    status: ACTIVE
    base: 64fdff6e9aaad589ef405cb8ad6cbcd2915ca600
    expires: 2027-01-03
    reason: Verify the canonical testing strategy and preserve existing documentation routes.
    proof: mvn -o -B -ntp -pl atf-tests -am "-Dtest=DocumentationTargetGovernanceTest,DocumentationAnchorGovernanceTest,DocumentationLinkGovernanceTest,TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=64fdff6e9aaad589ef405cb8ad6cbcd2915ca600" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: J1-ATLAS-TESTING-STRATEGY-RO
    status: ACTIVE
    base: 2f6449f0e7727ff8fc3a46604cf3846ee0551182
    expires: 2027-01-03
    reason: Verify the canonical testing strategy and preserve existing documentation routes.
    proof: mvn -o -B -ntp -pl atf-tests -am "-Dtest=DocumentationTargetGovernanceTest,DocumentationAnchorGovernanceTest,DocumentationLinkGovernanceTest,TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=2f6449f0e7727ff8fc3a46604cf3846ee0551182" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
```

</details>

## J1-PACKAGE-COHESION-20261209

Hotarul Playwright are deja nouă fișiere Java revizuite individual. Califică aceiași membri prin regula de pachete din biblioteca Governance Rules și aplică decizia comună și seturilor de surse de test. Testul nativ existent verifică adăugarea, substituția și repararea.
