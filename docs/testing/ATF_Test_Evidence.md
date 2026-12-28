# Dovezi de testare și acceptanța raportului

## Pe scurt

Păstrează distincte rezultatul execuției, dovezile publicate și inspecția randată. Folosește artefactul produs de invocarea selectată și verificările deținute de modulul respectiv.

Păstrează criteriile de acceptare în ghidurile proiectului. Consemnează datele rulărilor, reviziile testate, amprentele și măsurătorile împreună cu dovezile execuției. [Indexul dovezilor de release](../../release/test-evidence/README.md)

## Dovezi după selecție

| Selecție | Dovezi de inspectat | Ce stabilește |
|---|---|---|
| Test unitar, guvernanță sau contract de reactor | Verdictul și diagnosticul JUnit. În Maven, corelează XML-ul Surefire cu selecția curentă. | Ce cazuri au rulat și ce aserțiuni sau controale au trecut, au eșuat ori au fost omise. |
| Componentă Shop sau AutoEx care produce raport | Rezultatul JUnit și raportul generat. Inspectează pasul `Component assertions` pentru comparațiile evaluate. | Contractul local exercitat și dovezile lui. |
| Selecție API directă cu raportare | Rezultatul execuției și raportul generat, inclusiv înregistrările declarate pentru cerere, răspuns și execuție. | Schimbul observat și verdictul pentru granița sa. |
| UI sau UI_API cu raportare | Rezultatul execuției și raportul generat, inclusiv pregătirea, checkpointurile, verificările și capturile configurate. | Parcursul exercitat și observațiile atașate pașilor lui. |
| Schimbare de raportare sau expandare | HTML-ul identificat, inspectat ca structură și deschis într-un browser când interacțiunea contează. | Structura statică și, separat, accesul la dovezile randate. |

[Ghidul de raportare în consumatori](../reporting/ATF_Reporting_Consumer.md) explică acceptanța Extent și a variantei de rezervă. Consemnează tipul de ieșire obținut. [Contractul de captură a dovezilor](../reporting/ATF_Evidence_Capture_Contract.md) definește politica de captură și granițele provenienței.

<a id="selection-receipt"></a>
## Fișa selecției

| Artefact | Identitate și verificare | Colector |
|---|---|---|
| `selection.properties` | Fixează UUID-ul lansării, commitul sursă, modulul și selectorul Surefire înainte de execuție. | [Comanda de lansare](../../atf-tests/tools/selection-evidence.ps1) |
| `junit/` | XML-ul Surefire original. Confruntă identitățile lansării și sursei și selectorul, apoi păstrează fiecare clasă, metodă, invocare și rezultat. | [Colectarea JUnit](../../atf-tests/tools/selection-evidence.ps1) |
| `extent/` | HTML-ul Extent original, din evenimentele de publicare sau dintr-un director nou de rapoarte indicat explicit. | [Colectarea Extent](../../atf-tests/tools/selection-evidence.ps1) |
| `execution.properties` | Înregistrează identitățile și rezultatele observate, dimensiunile și SHA-256 pentru jurnalul lansării, XML și fișierele Extent. | [Înregistrare și verificare](../../atf-tests/tools/selection-evidence.ps1) |

Rulează colectorul într-un checkout de staging curat cu PowerShell 7. Folosește un dosar unic în afara checkout-ului. Ghidul modulului rămâne sursa pentru activări și configurare.

~~~powershell
pwsh -File atf-tests/tools/selection-evidence.ps1 -Module atf-test-practice-shop -Selector atf.shop.tests.api.component.reporting.ShopApiContractReportComponentTest -Dossier ../evidence-shop-api -ReportDirectory artifacts/reports/api
pwsh -File atf-tests/tools/selection-evidence.ps1 -Verify -Dossier ../evidence-shop-api
~~~

- Când selecția nu emite un eveniment nativ de publicare, transmite calea ieșirii relativă la proiect prin `-ReportDirectory`. Directorul trebuie să lipsească înaintea lansării.
- Formulează concluzia principală la nivelul lansării.
- Fișa califică artefactele și rezultatele exacte din acel scop, iar inspecția de mai jos califică interacțiunea în browser.
- Jurnalul original al lansării și XML-ul se păstrează în dosarul de lucru.

Pentru a verifica o lansare precisă, transmite la `-Verify` valorile așteptate pentru `-Module`, `-Selector` și `-RunId`. [Colectorul](../../atf-tests/tools/selection-evidence.ps1) verifică fiecare valoare furnizată înainte de a verifica octeții dosarului.

Pentru o rulare selectată cu JAR-ul Reporting observat, urmează [proba originii în AutoEx](../../atf-test-auto-ex/docs/reporting/README.md#autoex-reporting-origin).

<a id="consumer-publication"></a>
## Publicarea dovezilor Shop și AutoEx

[Indexul public](../../release/test-evidence/README.md) grupează selecțiile calificate de componentă și browser. [Catalogul revizuit](../../atf-tests/tools/publication-selections.json) fixează fiecare confirmare publică și definește cazul, faza și dovezile cerute.

~~~mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":18,"rankSpacing":16,"padding":7}}}%%
flowchart LR
    Run["Dosar"] -->|intrare| Stage["-Stage"]
    Stage -->|pregătește| Review["Revizuire umană"]
    Review -->|fixează SHA-256| Catalog["Catalog Git"]
    Review -->|leagă| Index["Index public"]
    Catalog -->|fixează recipisa| CI["-Verify / CI"]
    Index -->|enumeră| CI
    CI -->|consemnează| Verdict["Verdict"]
~~~

<details>
<summary><strong>Legendă — publicarea dovezilor</strong></summary>

- Confirmarea lansării leagă revizia și ID-ul rulării de XML-ul Surefire original și de raportul Extent.
- În `TEST BODY`, verifică în același pas comparațiile evaluate și captura, unde este cerută. [Inspecție în browser](#inspecția-secțiunilor-expandabile)
- [Artefactul verdictului Actions](../../.github/workflows/j1-publication-evidence.yml) consemnează recipisa revizuită, revizia testată, rularea, cazurile native exacte și pasul dovezii. Un refuz indică etapa și cauza.

</details>

1. Colectează rularea selectată în staging. Păstrează XML-ul Surefire original, jurnalul lansării și Extent HTML. [Colectorul selecției](../../atf-tests/tools/selection-evidence.ps1)
2. Pregătește dosarul și deschide raportul local. Confruntă cazul și verdictul cu JUnit. Extinde rândurile evaluate și deschide captura cerută în același pas. [Comanda de publicare](../../atf-tests/tools/publication-evidence.ps1)
3. Compară confirmarea pregătită cu cea a lansării. Înregistrează SHA-256 afișat de `-Stage` în `reviewedReceiptSha256`. Revizuiește împreună în Git catalogul, dosarul și linkul din index, apoi rulează `-Verify`. [Catalogul de publicare](../../atf-tests/tools/publication-selections.json)

<details>
<summary><strong>Pregătirea și verificarea unei selecții de consumator</strong></summary>

~~~powershell
./atf-tests/tools/publication-evidence.tests.ps1
./atf-tests/tools/publication-evidence.ps1 -Selection shop-component -Dossier ../evidence-shop-component -Stage ../publish-shop-component
./atf-tests/tools/publication-evidence.ps1 -Verify release/test-evidence/shop-component -PassThru
~~~

</details>

<a id="inspect-drill-down"></a>
## Inspecția secțiunilor expandabile

1. Corelează scopul lansării și identitatea selecțiilor cu rezultatul JUnit. Include invocarea parametrizată când se aplică.
2. Deschide scenariul și pasul relevant. Pentru o componentă, extinde `Component assertions` și secțiunea de dovezi a cazului din TEST BODY. Pentru dovezi API, inspectează grupele de cerere, răspuns și execuție pe care invocarea le-a publicat efectiv.
3. Compară verdictul cu valorile așteptate și observate. Când interacțiunea intră în scop, extinde până la ultimul rând așteptat, închide părintele și redeschide-l pentru a verifica starea declarată a secțiunilor copil.
4. Consemnează artefactul obținut și granița exercitată. Tratează cazurile omise, ieșirea de rezervă și inspecția incompletă ca observații separate.

Pentru probele existente de componentă și browser, urmează [ghidul de execuție a testelor](../execution/ATF_Testing_Guide.md). Păstrează rapoartele generate și fișierele intermediare în [staging izolat](../execution/ATF_Build_And_Execution_Safety.md).

[Strategia de testare](README.md) · [Matricea modulelor și a selecțiilor](ATF_TestingStrategy.md#detailed-module--test-level-matrix)
