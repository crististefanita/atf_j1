# Raportare — feedback consumer

## Pe scurt

Registrul păstrează doar problemele deschise și criteriile lor de închidere. Contractele stabile aparțin ghidurilor și testelor locale.

<a id="j1-public-evidence-binding"></a>

## J1-PUBLIC-EVIDENCE-BINDING — P1

**Responsabil:** J1, verificarea dovezilor publice. [Selecțiile publicate pentru Shop și AutoEx](../../release/test-evidence/README.md) își păstrează perimetrul.

- Pe copii ale dosarului real Shop, `-Verify` a acceptat ID-ul și revizia unei rulări AutoEx cu fișierele Shop intacte. A acceptat și o metodă E2E redenumită în XML, respectiv o captură PNG AutoEx pusă în raportul Shop, după actualizarea amprentei publice a fișierului schimbat. Poarta a acceptat și o comandă refuzată în ACTUAL cu verdictul verde original.
- Verificatorul Extent a acceptat HTML controlat după eliminarea ultimului rând de date EXPECTED/ACTUAL sau mutarea singurei capturi din TEST BODY în TEARDOWN.
- Cere identitatea așteptată a rulării și a reviziei dintr-o sursă verificabilă independent, precum recepția calificată a selecției sau un registru ancorat în Git. Compară cazul E2E nativ și verdictul cu nodul său din Extent. Verifică aserțiunile evaluate și capturile calificate în cazul și faza care le-au produs.
- **Închidere.** Adaugă un control valid pe consumator și teste de refuz pentru cele șase modificări de mai sus. Păstrează dosarele originale, verdictele și verificările existente de integritate, redactare și resurse.
- În raportul de achiziție Shop, păstrează confirmarea de business ca valoare observată. O aserțiune generică afișează acum o previzualizare a întregii pagini, inclusiv textul introductiv fără legătură cu comanda. Folosește drept reper verificarea specifică a confirmării.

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

- ShopComponentSuite include cele 13 variante ShopBillingSynchronizationComponentTest. Selecția înregistrată a avut nouă eșecuri în 339,4 s; repetarea neschimbată a avut opt eșecuri în 375,3 s. Eșecurile diferă: acționabilitate, buget de observare, cauză pierdută și excepție așteptată absentă; o singură explicație de temporizare nu este demonstrată.
- Experimentele de reutilizare a sesiunii și extragerea temporară a unui registru nu sunt calificate. Patru cazuri deterministe, testele de lookup sau o verificare de cleanup cu Page simulat nu înlocuiesc acceptarea browserului ori a suitei.
- Separă identitatea cererilor, ordinea curent/vechi, duplicatele și cleanup-ul numai pe baza acelorași oracole. Păstrează parsarea și aplicarea DOM în cazurile minime care cer browser real, limita de observare de 1.100 ms și toate verificările negative.

La 7 decembrie 2026, `ShopBillingSynchronizationComponentTest` a raportat 8 eșecuri în 13 invocări în timpul lansării suitei. Proba separată `refreshAndSecondDomWaitShareOneBudget` a primit `IllegalStateException: Action observation budget exhausted` când aștepta `TimeoutError`. Păstrează limita de 1.100 ms și cere trecerea întregii suite.

Închide după acceptarea invariantelor fără pagină, a cazurilor de browser păstrate și a întregii ShopComponentSuite cu limitele inițiale, apoi inspectează verdictul și dovezile expandate din raportul Extent al acelei execuții. Păstrează rezultatele exploratorii în TMP; nu publica un raport agregat drept calificat înaintea acestei dovezi.
