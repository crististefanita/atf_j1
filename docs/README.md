# Documentația ATF J1

J1 verifică biblioteci Java reutilizabile de testare prin două aplicații, Practice Shop și Automation Exercise. [POM-ul rădăcină](../pom.xml) declară cele cinci module Maven locale și versiunile bibliotecilor selectate.

## Pe scurt

| Vreau să | Deschid |
|---|---|
| Înțeleg modulele și dependențele lor | [Arhitectură](architecture/ATF_Architecture.md) · [Catalogul bibliotecilor](execution/ATF_Workspace_Synchronization.md#consumed-library-catalog) |
| Aleg un test și găsesc modulul responsabil | [Strategia de testare](testing/README.md) · [Matricea modulelor](testing/ATF_TestingStrategy.md#detailed-module--test-level-matrix) |
| Rulez o verificare locală, API sau în browser | [Trasee de execuție](execution/README.md#pe-scurt) |
| Identific JAR-ul Reporting încărcat în verificarea pachetului | [Pachetul Reporting și CodeSource](../lib/README.Reporting.md#adopted-reporting-package) |
| Leg JUnit și Extent de aceeași rulare | [Fișa selecției](testing/ATF_Test_Evidence.md#selection-receipt) |
| Verific un dosar de dovezi publicat | [Recipisa publicării și refuzul](testing/ATF_Test_Evidence.md#consumer-publication) |
| Înțeleg sau inspectez un raport | [Contracte de raportare](reporting/README.md) · [Inspectarea raportului](testing/ATF_Test_Evidence.md#inspecția-secțiunilor-expandabile) |
| Editez documentația și verific cele două ediții | [Practici de redactare](practices/README_Atf_DocumentationBestPractices.md) · [Verificarea edițiilor](#verificare) |
| Înțeleg o regulă sau semnalez o problemă reproductibilă | [Guvernanță](governance/README.md) · [Feedback](feedback/README.md) |

## De la schimbare la rezultat

~~~mermaid
flowchart LR
    Change["Comportament modificat"] -->|stabilește| Level["Nivelul de testare"]
    Level -->|restrânge| Selection["Selecția modulului"]
    Selection -->|produce| Proof["Rezultatul original"]
~~~

<details>
<summary><strong>Legendă — nivelul de testare și dovada</strong></summary>

- Nivelul de testare stabilește ce verifici. Ghidul modulului indică selectorul și condițiile de rulare.
- JUnit înregistrează verdictul testului. Pentru aspectul sau comenzile raportului, urmează pașii de inspecție în browser din ghidul de dovezi.

</details>

[Practici de inginerie](practices/README.md) · [Regulile spațiului de lucru](execution/ATF_Workspace_Rules.md) · [Configurația proiectului](execution/ATF_Workspace_Synchronization.md#runtime-configuration)

## Verificare

[Edițiile documentației în Actions](../.github/workflows/j1-documentation-editions.yml) verifică ambele commituri publicate față de revizuirea lor comună.

~~~mermaid
flowchart LR
    EN["main · EN"] -->|selectează| Pair["Commiturile exacte ale edițiilor"]
    RO["main_RO · RO"] -->|selectează| Pair
    Pair -->|verifică| CI["Revizuirea perechii"]
    Pair -->|selectează| Anchors["Legături și ancore locale"]
    CI -->|păstrează| Evidence["Verdict și rapoarte cu amprente"]
    Anchors -->|păstrează| Evidence
~~~

<details>
<summary><strong>Legendă — verificarea edițiilor</strong></summary>

- Verificarea perechii compară inventarul Markdown, structura și destinațiile linkurilor.
- Maven verifică destinațiile locale și fragmentele la fiecare commit selectat.
- Verdictul perechii identifică revizuirea înregistrată. Fiecare artefact de ancore leagă în `SHA256SUMS` commitul, jurnalul, codul de ieșire și XML-urile Surefire disponibile.
- Pentru verificarea artefactului descărcat, rulează `sha256sum --check SHA256SUMS` în directorul lui.

</details>

Rulează verificările pentru edițiile documentației din rădăcina reactorului:

~~~powershell
node atf-tests/tools/documentation-editions.mjs compare <english-root> <romanian-root>
node --test atf-tests/tools/documentation-editions.test.mjs
~~~

Suita de guvernanță verifică și catalogul bibliotecilor documentate, precum și relațiile directe din documentație. Consultă [README-ul ATF Tests](../atf-tests/README.md) pentru gate-urile exacte și [baseline-ul modificărilor de teste](governance/ATF_Test_Changes_Baseline.md) pentru controalele testelor protejate.
