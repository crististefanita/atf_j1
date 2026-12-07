# Raportare — feedback consumer

## Pe scurt

Registrul păstrează doar problemele deschise și criteriile lor de închidere. Contractele stabile aparțin ghidurilor și testelor locale.

<a id="j1-shop-autoex-evidence-publication"></a>

## J1-SHOP-AUTOEX-EVIDENCE-PUBLICATION — P1

**Responsabil:** J1, dovezi și publicare pentru consumatori. [Dosarul public](../../release/test-evidence/README.md) conține o probă live de coș AutoEx și o verificare locală a raportului. Shop încă lipsește din dosar. [Fișa selecției](../testing/ATF_Test_Evidence.md#fișa-selecției) identifică deja rularea nativă. Refolosește-o la admitere. Preia de la [ATF AI](https://github.com/crististefanita/ATF_AI/blob/main_RO/artifacts/reports/README.md#publish-local-extent) separarea dintre rularea originală, copia publicată și recepție.

| Consumator | Dovada cerută pentru închidere |
| --- | --- |
| Practice Shop | Califică o selecție de componentă cu aserțiuni de business și un parcurs browser existent, în mediul declarat. Păstrează limita de observare de 1.100 ms și acceptanța întregii suite în [criteriul Shop existent](#j1-shop-component-suite-browser-budget-2026-11-25). Un test nativ poate emite două vizualizări HTML și se numără o singură dată. |
| Automation Exercise | Califică separat o selecție de componentă. Păstrează distincte coșul live, parcursul de cumpărare și inspecția locală a raportului. Raportul actual de coș acoperă recalcularea și eliminarea. Achiziția cere propria execuție nativă și propriile aserțiuni de business. |

1. **Un singur index public.** Grupează intrările după Shop și AutoEx. Indică nivelul și profilul rulat efectiv, componentă, API direct, UI sau UI_API. Afișează browserul numai unde a fost folosit. Pentru fiecare intrare dă comanda, mediul, revizia sursei, verdictul nativ și linkul Extent. Păstrează ruta dosarului existent la consolidarea catalogului.
2. **Califică rularea originală.** Confruntă ID-ul lansării, commitul testat, modulul, selectorul și rezultatul nativ al fiecărui caz, inclusiv invocările parametrizate. Păstrează XML-ul Surefire, jurnalele și HTML-ul originale în staging. Reconciliază rezultatele native cu raportul exact înainte de a publica Extent original, o recepție compactă și resursele necesare. Dacă recepția publică este o proiecție redactată, păstrează identitățile și verdictele și declară proiecția.
3. **Inspectează copia publicată.** Verifică rezultatul așteptat față de cel observat, ultima aserțiune expandabilă și cauza inițială a eșecului, când există. Pentru dovezi UI, verifică dacă imaginea integrală aparține acelui caz și pas. Deschide HTML-ul descărcat, verifică resursele și confruntă octeții cu recepția. Fă vizibile separat fixture-urile, precondițiile indisponibile și rezultatele din alte revizii.
4. **Testează refuzul publicării.** Adaugă un dosar valid pentru fiecare consumator. Respinge raportul schimbat între module sau lansări, cazurile native lipsă ori omise prezentate drept suită calificată, FAIL-ul ori aserțiunea pierdută, atașamentul obligatoriu străin sau absent, fișierul descărcat modificat și metadatele private rămase în copia publică. Păstrează linkul curent dacă admiterea eșuează.

Închide când ambele module au un traseu navigabil și descărcabil din același index până la raportul și recepția exacte. Păstrează distincte verdictul aplicației, auditul raportului și acceptarea publicării. Implementarea Reporting și regresiile generice ale rendererului rămân la J0.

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
