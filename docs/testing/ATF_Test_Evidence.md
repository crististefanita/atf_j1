# Dovezi de testare și acceptanța raportului

## Pe scurt

Păstrează distincte rezultatul execuției, dovezile publicate și inspecția randată. Folosește artefactul produs de invocarea selectată și verificările deținute de modulul respectiv.

## Dovezi după selecție

| Selecție | Dovezi de inspectat | Ce stabilește |
|---|---|---|
| Test unitar, guvernanță sau contract de reactor | Verdictul și diagnosticul JUnit. În Maven, corelează XML-ul Surefire cu selecția curentă. | Ce cazuri au rulat și ce aserțiuni sau controale au trecut, au eșuat ori au fost omise. |
| Componentă Shop sau AutoEx care produce raport | Rezultatul JUnit și raportul generat. Inspectează pasul `Component assertions` pentru comparațiile evaluate. | Contractul local exercitat și dovezile lui. |
| Selecție API directă cu raportare | Rezultatul execuției și raportul generat, inclusiv înregistrările declarate pentru cerere, răspuns și execuție. | Schimbul observat și verdictul pentru granița sa. |
| UI sau UI_API cu raportare | Rezultatul execuției și raportul generat, inclusiv pregătirea, checkpointurile, verificările și capturile configurate. | Parcursul exercitat și observațiile atașate pașilor lui. |
| Schimbare de raportare sau expandare | HTML-ul identificat, inspectat ca structură și deschis într-un browser când interacțiunea contează. | Structura statică și, separat, accesul la dovezile randate. |

[Ghidul de raportare în consumatori](../reporting/ATF_Reporting_Consumer.md) explică acceptanța Extent și a variantei de rezervă. Consemnează tipul de ieșire obținut. [Contractul de captură a dovezilor](../reporting/ATF_Evidence_Capture_Contract.md) definește politica de captură și granițele provenienței.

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

- Când selecția nu emite un eveniment nativ de publicare, indică explicit directorul gol al ieșirii, relativ la proiect.
- Formulează concluzia principală la nivelul lansării.
- Fișa califică artefactele și rezultatele exacte din acel scop, iar inspecția de mai jos califică interacțiunea în browser.
- Jurnalul original al lansării și XML-ul se păstrează în dosarul de lucru.

<a id="consumer-publication"></a>
## Publicarea dovezilor Shop și AutoEx

[Verificarea dovezilor publicate](../../.github/workflows/j1-publication-evidence.yml) păstrează verdictul în artefactul Actions.

[Indexul public](../../release/test-evidence/README.md) grupează selecțiile calificate de componentă și browser. [Contractele de publicare](../../atf-tests/tools/publication-selections.json) definesc clasele exacte, numărul de invocări, domeniul și dovezile Extent necesare.

~~~mermaid
flowchart LR
    Run["Rulare selectată"] -->|înregistrează| Receipt["Confirmarea lansării"]
    Receipt -->|intră| Gate{"Calificată?"}
    Gate -->|Trece| Index["Index public"]
    Index -->|alimentează| Audit["Controlul de integritate în CI"]
    Audit -->|păstrează| Verdict["Verdict descărcabil"]
    Gate -->|Refuzată| Dossier["Dosar original"]
~~~

<details>
<summary><strong>Legendă — publicarea dovezilor</strong></summary>

- Confirmarea originală leagă revizia testată și ID-ul lansării de XML-ul Surefire și de fișierul Extent.
- O selecție refuzată își păstrează dosarul și nu creează o intrare publică.
- Un refuz în Actions consemnează revizia verificată, etapa și diagnosticul.

</details>

1. Rulează selecția existentă cu [utilitarul de colectare](../../atf-tests/tools/selection-evidence.ps1). Păstrează în dosar XML-ul Surefire original, jurnalul lansării și Extent HTML.
2. Pregătește selecția cu [verificarea de publicare](../../atf-tests/tools/publication-evidence.ps1). Proiecția JUnit publică păstrează identitățile și verdictele cazurilor. HTML-ul își păstrează conținutul original.
3. Deschide raportul pregătit într-un browser. Extinde până la ultima comparație, inspectează captura din pasul aplicabil și confruntă fișierele descărcate cu confirmarea publică. Leagă directorul verificat din index.

<details>
<summary><strong>Pregătirea și verificarea unei selecții de consumator</strong></summary>

~~~powershell
./atf-tests/tools/publication-evidence.tests.ps1
./atf-tests/tools/publication-evidence.ps1 -Selection shop-component -Dossier ../evidence-shop-component -Stage ../publish-shop-component
./atf-tests/tools/publication-evidence.ps1 -Verify ../publish-shop-component
~~~

</details>

## Inspecția secțiunilor expandabile

1. Corelează scopul lansării și identitatea selecțiilor cu rezultatul JUnit. Include invocarea parametrizată când se aplică.
2. Deschide scenariul și pasul relevant. Pentru o componentă, extinde `Component assertions` și secțiunea de dovezi a cazului din TEST BODY. Pentru dovezi API, inspectează grupele de cerere, răspuns și execuție pe care invocarea le-a publicat efectiv.
3. Compară verdictul cu valorile așteptate și observate. Când interacțiunea intră în scop, extinde până la ultimul rând așteptat, închide părintele și redeschide-l pentru a verifica starea declarată a secțiunilor copil.
4. Consemnează artefactul obținut și granița exercitată. Tratează cazurile omise, ieșirea de rezervă și inspecția incompletă ca observații separate.

Pentru probele existente de componentă și browser, urmează [ghidul de execuție a testelor](../execution/ATF_Testing_Guide.md). Păstrează rapoartele generate și fișierele intermediare în [staging izolat](../execution/ATF_Build_And_Execution_Safety.md).

[Strategia de testare](README.md) · [Matricea modulelor și a selecțiilor](ATF_TestingGuide.md)
