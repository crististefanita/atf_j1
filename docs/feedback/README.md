# ATF J1 — registrul feedback-ului activ

## Pe scurt

Registrul urmărește lacune reproductibile în codul, documentația și acceptanța
consumerului J1. J1 consumă bibliotecile versionate din [`lib`](../../lib/README.md);
notează observațiile despre biblioteci prin coordonată, versiune, hash și
reproducere locală.

## Constatări active

| Constatare | Responsabil local | Dovada următoare |
|---|---|---|
| [Cod și guvernanță](ATF_Code_Quality_Feedback.md) | Controale și adaptor Playwright | dovezi executate, analiză delimitată și coeziune |
| [AUTOEX-UI-CART-CONFIRMATION-2026-11-19](ATF_Consumer_Business_Test_Focus_Feedback.md#autoex-ui-cart-confirmation-2026-11-19) | Journey-ul de cumpărare AutoEx | monitorizează; la reapariție compară modalul și urma de rețea cu rularea Extent focalizată în browser nou |
| [J1-SHOP-COMPONENT-SUITE-BROWSER-BUDGET-2026-11-25](ATF_Reporting_Feedback.md#j1-shop-component-suite-browser-budget-2026-11-25) | Limita suitei Shop | mută invariabilele fără pagină în componente; păstrează limita de 1.100 ms și califică toate cazurile browser |
| [J1-RECOVERY-IDE-REPORT-PARITY-2026-11-22](ATF_Reporting_Feedback.md#j1-recovery-ide-report-parity-2026-11-22) | Configurarea lansării consumerilor | rulează componentele recovery din IntelliJ și validează artefactele emise cu acceptanța browser existentă |
| [UI-RUNTIME-PREPARATION](ATF_Reporting_Feedback.md#ui-runtime-preparation--pregătirea-browserelor-înaintea-testului) | Compoziția browserului | pregătire explicită, preflight limitat și probă de refuz fără instalare în test |
| [DOC-CONSUMER-ENTRYPOINTS](ATF_Documentation_Feedback.md#doc-consumer-entrypoints--separarea-orientării-de-contractele-ample) | Ghidurile Shop și AutoEx | puncte de intrare concise, contracte deținute și ancore păstrate |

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
