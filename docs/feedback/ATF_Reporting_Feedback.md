# Raportare — feedback consumer

## Pe scurt

Registrul păstrează doar problemele deschise și criteriile lor de închidere. Contractele stabile aparțin ghidurilor și testelor locale.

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

Închide după acceptarea invariantelor fără pagină, a cazurilor de browser păstrate și a întregii ShopComponentSuite cu limitele inițiale, apoi inspectează verdictul și dovezile expandate din raportul Extent al acelei execuții. Păstrează rezultatele exploratorii în TMP; nu publica un raport agregat drept calificat înaintea acestei dovezi.

<a id="j1-worker-probe-startup-20261202"></a>
## J1-WORKER-PROBE-STARTUP-20261202 — admiterea probei native sub încărcare

**Stare: Deschis. Prioritate: P3. Responsabil:** fixture-urile componentelor workerului nativ.

Calificarea paralelă a edițiilor a atins limita de 15 secunde a probei storm înainte
ca Node-ul SDK real să scrie confirmarea. Sursele identice au trecut când rulările
native ale edițiilor au fost separate; limita de producție de 90 de secunde a rămas neschimbată.

- Bazează admiterea creării descendenților pe disponibilitatea observată, cu un
  plafon separat și strict de pornire. Păstrează SDK-ul real, crearea în timpul anulării,
  absența membrilor activi și respingerea rezultatelor întârziate ca oracole.

Închide după ce probele cu și fără încărcare observă crearea și eliberarea
descendenților nativi. Expirarea înaintea confirmării rămâne respinsă și nu poate
califica izolarea. [Responsabilul fixture-ului](../../atf-ui/src/test/java/atf/ui/worker/UiWorkerContainmentComponentTest.java).
