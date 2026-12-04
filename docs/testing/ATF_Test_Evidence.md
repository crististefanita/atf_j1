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

## Inspecția secțiunilor expandabile

1. Corelează scopul lansării și identitatea selecțiilor cu rezultatul JUnit. Include invocarea parametrizată când se aplică.
2. Deschide scenariul și pasul relevant. Pentru o componentă, extinde `Component assertions`. Pentru dovezi API, inspectează grupele de cerere, răspuns și execuție pe care invocarea le-a publicat efectiv.
3. Compară verdictul cu valorile așteptate și observate. Când interacțiunea intră în scop, extinde până la ultimul rând așteptat, închide părintele și redeschide-l pentru a verifica starea declarată a secțiunilor copil.
4. Consemnează artefactul obținut și granița exercitată. Tratează cazurile omise, ieșirea de rezervă și inspecția incompletă ca observații separate.

Pentru probele existente de componentă și browser, urmează [ghidul de execuție a testelor](../execution/ATF_Testing_Guide.md). Păstrează rapoartele generate și fișierele intermediare în [staging izolat](../execution/ATF_Build_And_Execution_Safety.md).

[Strategia de testare](README.md) · [Matricea modulelor și a selecțiilor](ATF_TestingGuide.md)
