# Documentația ATF J1

Acest index descrie reactorul J1 cu cinci module și bibliotecile versionate selectate de POM. Începe cu [Arhitectura](architecture/ATF_Architecture.md) pentru modulele locale și scope-ul dependențelor, apoi consultă ghidul relevant pentru detaliile de implementare.

## Pe scurt

| Nevoie | Începe aici |
|---|---|
| Înțelegerea modulelor locale și a bibliotecilor selectate | [Arhitectura](architecture/ATF_Architecture.md), [catalogul bibliotecilor](execution/ATF_Workspace_Synchronization.md#consumed-library-catalog) și POM-ul rădăcină |
| Urmărirea unei cereri sau adăugarea unui scenariu API | [Ghidul testelor API](execution/ATF_Api_Test_Guide.md), [ghidul Core](architecture/ATF_Core_Consumer.md) și README-ul modulului consumator |
| Înțelegerea ieșirii UI, API și Extent | [Ghidul consumatorului Reporting](reporting/ATF_Reporting_Consumer.md), [contractul Reporting](reporting/ATF_Reporting_Contract.md) și [contractul de afișare](reporting/ATF_Reporting_Display_Contract.md) |
| Alegerea nivelului de test și a suitei | [Strategia de testare](testing/README.md), [matricea modulelor](testing/ATF_TestingGuide.md) |
| Utilizarea artefactelor de bibliotecă selectate | [Indexul bibliotecilor](../lib/README.md) și [sincronizarea artefactelor](execution/ATF_Workspace_Synchronization.md) |
| Consultarea unei lacune active sau a criteriului de închidere | [Registrul feedback-urilor](feedback/README.md) și documentul ownerului indicat |
| Actualizarea sigură a documentației | [Bune practici pentru documentație](practices/README_Atf_DocumentationBestPractices.md) și [siguranța build-ului](execution/ATF_Build_And_Execution_Safety.md) |

~~~mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
  POM[POM rădăcină] -->|selectează versiunile| Libraries[Perechi JAR/POM versionate]
  POM -->|declară| Modules[Cinci module locale J1]
  Modules -->|dețin scenariile și testele| Evidence[Dovezi locale și rapoarte Extent]
  Governance[atf-tests] -.->|verifică fapte, linkuri și limite| Docs[Documentație în engleză și română]
~~~

<details>
<summary>Legendă — responsabilitate și limita verificării</summary>

- POM-ul selectează artefactele binare și declară modulele locale. Testele modulelor oferă dovezi pentru scenariile selectate; guvernanța verifică documentația și limitele, iar acceptanța randată aparține testului care deține artefactul.

</details>

POM-ul rădăcină este sursa normativă pentru reactor și versiunile dependențelor. POM-urile modulelor definesc scope-urile dependențelor directe; documentația explică utilizarea acestor dependențe și verificarea comportamentului local.

## Grupuri de documentație

| Grup | Scop |
|---|---|
| [Arhitectură și limitele bibliotecilor](architecture/README.md) | Module, porturi și dependențe. |
| [Strategie de testare și dovezi](testing/README.md) | Risc, acoperire pe module, selecția suitelor și acceptanța raportului. |
| [Proiectarea testelor și execuție sigură](execution/README.md) | Proceduri, configurare și staging. |
| [Contracte de raportare și dovezi](reporting/README.md) | Scenarii, aserțiuni și randare Extent. |
| [Practici pentru cod și documentație](practices/README.md) | OOP, revizie și stil documentar. |
| [Guvernanță](governance/README.md) | Reguli automate și controale de schimbare. |
| [Feedback](feedback/README.md) | Probleme active și criterii de închidere. |

## Regula de lucru pentru modificări

Configurația comună a reactorului este [config/atf.yaml](../config/atf.yaml); [ghidul de sincronizare](execution/ATF_Workspace_Synchronization.md#runtime-configuration) explică descoperirea și căile limitate la proiect.

Aplică [regulile workspace-ului](execution/ATF_Workspace_Rules.md) întregului reactor; procedurile detaliate rămân la ownerii lor.

~~~text
inspectează codul live și feedback-ul → pregătește cea mai mică modificare în staging → rulează verificările relevante de guvernanță și comportament → inspectează dovezile generate → reconciliază EN/RO → sincronizează selectiv
~~~

Păstrează execuțiile active. Rapoartele generate, cache-urile și fișierele temporare de verificare rămân în afara directoarelor de surse. Procedura detaliată este în [Siguranța build-ului și a execuției](execution/ATF_Build_And_Execution_Safety.md).

## Reguli pentru documentație

- README-urile modulelor descriu responsabilitatea locală, utilizarea publică și verificarea modulului.
- Ghidurile bibliotecilor descriu artefactul selectat și contractul vizibil consumatorilor J1.
- Edițiile în engleză și română păstrează aceeași ordine a secțiunilor, tabele, diagrame și destinații relative ale linkurilor.
- Diagramele arată dependențele POM și ownership-ul actual; actualizează-le când se schimbă codul sau limitele modulelor.
- Capabilitățile stabile apar în documentația ownerului. Feedback-ul înregistrează doar lacune deschise, reproductibile, și dovezile de închidere.
- Nu include note de calitate, nume de rapoarte generate sau starea temporară a unei rulări în README-urile normative.
- POM-urile, codul și testele sunt sursele faptice. Nu documenta un comportament pe care testele selectate nu îl verifică.

## Verificarea raportului randat

Pentru un test de componentă sau UI care generează raport, inspectează HTML-ul rezultat în raport cu aserțiunile și scenariul:

1. Confirmă că apar ierarhia testelor și scenariilor așteptate.
2. Extinde testul și grupurile de aserțiuni relevante; verifică prezența tuturor pașilor și mesajelor așteptate.
3. Compară statusul, durata și dovezile vizibile cu rezultatul testului.
4. Pentru comportamentul vizibil în browser, verifică raportul randat și comenzile lui în browser.
5. Înregistrează coordonata bibliotecii selectate și testul local care stabilește comportamentul.

## Termeni

| Termen | Sens în această documentație |
|---|---|
| Reactor J1 | Cele cinci module Maven declarate de POM-ul rădăcină |
| Bibliotecă consumată | O pereche JAR/POM versionată din lib, selectată de POM-ul rădăcină |
| Acceptanță a consumatorului | Dovezi produse de un modul J1 pentru scenariile pe care le rulează efectiv |
| Guvernanță | Teste din atf-tests care verifică arhitectura, documentația și identitatea artefactelor locale |
| Feedback | Registru de lacune deschise și reproductibile, cu criterii de închidere |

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
