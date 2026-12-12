# Raportare — feedback consumer

## Pe scurt

Registrul urmărește problemele deschise și criteriile de închidere. Linkurile pentru constatările rezolvate trimit la ghidurile și controalele curente.

<a id="j1-recovery-ide-report-parity-2026-11-22"></a>
## J1-RECOVERY-IDE-REPORT-PARITY-2026-11-22 — paritatea raportului IntelliJ

**Stare: Deschis; amânat la cererea utilizatorului. Owner:** configurația de lansare.
Rapoartele Maven au trecut oracolele browser; un raport generat efectiv de IntelliJ
nu a trecut aceleași verificări pentru ambii consumeri.

- Rulați fiecare componentă recovery din IntelliJ și păstrați calea raportului emis.
- Furnizați calea către ShopRecoveryActualReportAcceptanceTest sau AutoExRecoveryActualReportAcceptanceTest.
- Verificați separarea aserțiuni/urmă, expandarea, câmpurile tipizate ordonate, redactarea, verdictul și rădăcina output-ului.

Păstrați constatarea deschisă până trec ambele artefacte generate de IDE.

<a id="j1-shop-component-suite-browser-budget-2026-11-25"></a>
## J1-SHOP-COMPONENT-SUITE-BROWSER-BUDGET-2026-11-25 — caz cu browser în poarta rapidă

**Stare: Deschis. Proprietar:** limita suitei Shop și fixture-ul local de browser.

| Unde verifici | Criteriu |
|---|---|
| Test unitar sau componentă fără browser | Verifică identitatea cererii, răspunsurile curente și vechi, duplicatele și curățarea cu așteptările existente. |
| Componentă cu browser | Verifică disponibilitatea controalelor pentru acțiune, aplicarea răspunsului și cauza inițială a depășirii termenului. Păstrează limita de observare de 1.100 ms și cazurile negative. |
| `ShopComponentSuite` completă | Cere o rulare trecută și inspectează verdictul și dovezile expandate din raportul Extent al acelei execuții. |

<a id="j1-public-evidence-binding"></a>

## J1-PUBLIC-EVIDENCE-BINDING — rezolvat

Poarta de publicare leagă rularea și revizia testată de cazurile native și verifică dovezile în pasul din TEST BODY. Controalele de refuz acoperă cele șase cazuri raportate. Rapoartele Shop noi preiau confirmarea și numărul facturii din elementul dedicat comenzii. [Contractul de publicare](../testing/ATF_Test_Evidence.md#consumer-publication) · [Controalele de refuz](../../atf-tests/tools/publication-evidence.tests.ps1)
