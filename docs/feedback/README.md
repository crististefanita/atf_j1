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
| [J1-DOC-BASELINE-NAVIGATION](#j1-doc-baseline-navigation) | Documentația modificărilor de teste | Urmărește un control curent și recuperează o dovadă originală dintr-un singur index. |

<a id="j1-doc-baseline-navigation"></a>
### J1-DOC-BASELINE-NAVIGATION — separarea ghidului de lucru de dovezi

[Registrul modificărilor de teste](../governance/ATF_Test_Changes_Baseline.md) amestecă parcursul cititorului cu o listă lungă de controale păstrate. Evaluatorii parcurg aceeași pagină pentru decizia curentă și pentru dovezile istorice.

- Păstrează admiterea, verificarea și promovarea într-un parcurs scurt. Grupează controalele păstrate după decizie sau responsabil.
- Închide constatarea după ce un evaluator poate urmări din index un control activ și o dovadă istorică. Păstrează identificatorul, sursa exactă, amprenta dovezii și autoritatea fiecărui control.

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

Governance Kit G6 citește XML-ul și faptele rapoartelor native. J1 stabilește clasele compilate obligatorii, prospețimea, proveniența și verdictul fiecărei execuții.

- Cele 274 teste din selecția nativă au trecut, cu zero erori sau omisiuni. Testele originale acoperă proprietățile duplicate, constatările fără fișier sursă asociat și inventarul SpotBugs cu clase lipsă, duplicate, străine sau reparate.
- Aceeași sursă a refuzat scrierea dovezii în copia de lucru cu diagnosticul `TEST-PROOF-OUTPUT`. Înregistratorul a verificat XML-urile pozitive și negative și a legat arhiva de control.
- Sursa executată a fost `023fc9b4146c6cc65bb63eccfa20ba0680929a07`. Arhiva SHA-256 este `6fb441241c297836f39ecd92bfd3d6e50c155c7b38f4fbf014ea95a009166a7c`.

[Controlul verificat](../governance/ATF_Test_Changes_Baseline.md#j1-quality-governance-adoption-20261203) păstrează baza de revizie și selecția originală.
