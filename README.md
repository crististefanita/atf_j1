# ATF J1

ATF J1 este un proiect Java/Maven pentru testarea automată a aplicațiilor Practice Shop și Automation Exercise (AutoEx), acoperind fluxuri API și comportamentul în browser. JUnit 5 rulează testele, Playwright controlează browserul, iar suitele cu raportare păstrează verdictele aplicației și aserțiunile auditabile în rapoarte HTML Extent.

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>

## Pe scurt

- **Responsabilitatea aplicației:** Shop și AutoEx dețin configurația, paginile, contractele API, scenariile și rezultatele așteptate. Acțiunile comune de browser întorc observații; aplicația decide dacă respectă contractul său.
- **Rezultate auditabile:** suitele aplicațiilor care au raportarea în contract publică rapoarte HTML Extent. Verificările auditate de componentă apar într-un pas colapsabil **Component assertions**; testele unitare nu publică rapoarte Extent.
- **Inspectare independentă:** un vizualizator de rapoarte doar pentru citire expune HTML-ul generat; guvernanța verifică reactorul, limitele codului, convențiile testelor și documentația.
- **Verificarea dovezilor de execuție:** [JAR-ul Reporting încărcat în JVM](lib/README.Reporting.md#adopted-reporting-package) · [JUnit și Extent din aceeași rulare](docs/testing/ATF_Test_Evidence.md#selection-receipt).

<a id="local-modules"></a>
<a id="module-locale"></a>

## Module locale

[POM-ul rădăcină](pom.xml) declară cinci module locale. Tabelul descrie responsabilitățile locale; săgețile diagramelor de mai jos descriu execuția și dovezile, fără a reprezenta direcția dependențelor Maven.

| Modul | Deține | Limită |
|---|---|---|
| atf-validation | [Contracte de răspuns și reguli de validare](atf-validation/README.md) | Port reutilizabil de validare; Shop și AutoEx își păstrează propriile verificări de domeniu. |
| atf-ui | [Sesiuni Playwright, politici de browser și observații](atf-ui/README.md) | Mecanisme de browser, fără verdicte specifice aplicației. |
| atf-test-practice-shop | [Scenarii și dovezi Practice Shop](atf-test-practice-shop/README.md) | Rezultatele așteptate pentru API, UI și checkout aparțin Shop. |
| atf-test-auto-ex | [Scenarii și dovezi Automation Exercise](atf-test-auto-ex/README.md) | AutoEx deține adaptoarele sale API/UI și scenariile E2E activate explicit. |
| atf-tests | [Guvernanța reactorului](atf-tests/README.md) | Verifică arhitectura, artefactele, codul, testele și ghidurile. |

<a id="technology-stack"></a>
<a id="tehnologii-folosite"></a>
<details>
<summary><strong>Tehnologii — execuție, raportare și verificare</strong></summary>

| Responsabilitate | Tehnologie | Utilizare în J1 |
|---|---|---|
| Execuție și build | [Java 21 · Maven](pom.xml) | Compilează cele cinci module locale; Maven Surefire rulează testele selectate. |
| Teste și suite | [JUnit 5 · JUnit Platform](atf-tests/pom.xml) | Declară cazurile de test și selectează suite și teste individuale. |
| Automatizarea browserului | [Playwright pentru Java](atf-ui/pom.xml) | Deține sesiunile de browser, acțiunile UI, observațiile traficului și capturile viewport-ului. |
| Izolarea proceselor SDK | [JNA](atf-ui/pom.xml) | Atribuie procesele UI izolate unor grupuri Windows la creare și eliberează descendenții lor nativi. |
| Transport API | [ATF Core](lib/atf-core-1.0.0-c6.pom) · `UrlConnectionTransport` | Execută cererile live Shop/AutoEx; fiecare aplicație deține rezultatele așteptate pentru API. |
| Configurație și date | [Jackson · JSON/YAML](lib/atf-core-1.0.0-c6.pom) | Încarcă configurația și mapează datele cererilor, răspunsurilor și dovezilor. |
| Aserțiuni auditate | [ATF Test Kit](lib/atf-test-kit-1.0.0-k6.pom) | Clasifică testele, capturează contextul lansării și înregistrează aserțiunile de componentă. |
| Randarea rapoartelor | [ExtentReports](lib/atf-reporting-1.0.0-j35.pom) prin ATF Reporting | Randează dovezile scenariului și aserțiunile auditabile în HTML Extent. |
| Inspectarea rapoartelor | [ATF Debug UI](lib/atf-debug-ui-1.0.0-d2.pom) | Servește HTML-ul generat în mod read-only; verdictele și acceptanța randării rămân separate. |
| Documentație | [Markdown · Mermaid](docs/practices/README_Atf_DocumentationBestPractices.md) | Menține ghidurile și diagramele de arhitectură. |
| Întreținerea documentației | Node.js · [instrumentele edițiilor](atf-tests/tools/documentation-editions.mjs) | Rulează separat verificările parității EN/RO și [testele lor de regresie](atf-tests/tools/documentation-editions.test.mjs). |

POM-urile indicate dețin versiunile și scope-urile dependențelor. Node.js rulează instrumentele independente de întreținere a documentației.

</details>

<a id="local-evidence-flow"></a>
<a id="fluxul-dovezilor"></a>

## Fluxul dovezilor

### De la observație la verdict

Un răspuns de transport sau o observație din browser devine dovadă când modulul aplicației îl asociază unui scenariu și unui rezultat așteptat explicit. Atât scenariile exclusiv API, cât și cele UI pot publica rapoarte; execuția unui browser nu este o condiție pentru raportul API.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    App["Shop · AutoEx"]
    API["API"]
    Browser["atf-ui<br/>browser"]
    Checks["Verificări<br/>de domeniu"]
    Evidence["Dovezi ale<br/>scenariului"]
    Report["Extent HTML"]
    Inspector["atf-debug-ui<br/>read-only"]
    App -->|apelează| API
    App -->|controlează| Browser
    API -->|răspunsuri| Checks
    Browser -->|observații| Checks
    Checks -->|aserțiuni| Evidence
    Evidence -->|formează| Report
    Report -->|inspectează| Inspector
```

<details>
<summary>Legendă — responsabilități și limitele dovezilor</summary>

- Shop și AutoEx dețin rezultatele HTTP așteptate, starea paginii și rezultatul de business. Mapările de dovezi API și publicarea rapoartelor păstrează această responsabilitate.
- `atf-ui` întoarce observații neutre. Capturile, traficul selectat și detaliile aserțiunilor respectă politica de dovezi a scenariului.
- `atf-validation` este un modul reutilizabil separat, fără a fi o etapă automată în traseele API ale celor două aplicații. Contractul său este verificat independent.
- Inspectorul read-only verifică HTML-ul generat; nu creează raportul și nu stabilește dacă elementele se randează sau se expandează corect. [Contractul de raportare](docs/reporting/ATF_Reporting_Contract.md)

</details>

### Ciclul de viață al raportului

Ciclul de mai jos descrie testele care produc rapoarte. Auditarea componentelor și scenariile de browser folosesc adaptoare diferite, păstrând vizibile identitatea scenariului, aserțiunile explicite și publicarea finală.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
sequenceDiagram
    participant Test as Test selectat
    participant Adapter as Adaptorul aplicației
    participant Session as Sesiunea de raport
    participant Html as Extent HTML
    Test->>Adapter: Rezolvă selecția<br/>și politica de dovezi
    Adapter->>Session: Identifică rularea<br/>și scenariul
    Test->>Adapter: Compară așteptat<br/>și observat
    Adapter->>Session: Înregistrează pași<br/>și aserțiuni
    Adapter->>Session: Încheie scenariul<br/>și domeniul deținut
    Session->>Html: Publică raportul<br/>complet
```

<details>
<summary>Legendă — încheiere, aserțiuni de componentă și randare</summary>

- Responsabilitatea rulării controlează închiderea sesiunii și publicarea fișierului. Metadatele de lansare identifică selecția reală; nu transformă un test neexecutat în dovadă.
- Aserțiunile auditate de componentă sunt grupate sub **Component assertions**. Pașii aplicației și dovezile de eșec își păstrează structura scenariului.
- Acceptanța raportului verifică artefactul generat și comportamentul randat, inclusiv controalele imbricate de expandare. [Ghidul de testare](docs/execution/ATF_Testing_Guide.md) precizează nivelul necesar.

</details>


<a id="test-layers"></a>
<a id="niveluri-de-testare"></a>

## Niveluri de testare

Alege nivelul minim care observă contractul. Nivelul testului, canalul de execuție și politica de dovezi descriu aspecte diferite; un apel API nu transformă singur testul în E2E.

| Nivel | Demonstrează | Limita dovezilor |
|---|---|---|
| Unitar | Reguli pure și transformări de valori. | Rezultate JUnit; fără raport Extent. |
| Componentă | O componentă de producție prin colaboratori controlați. | Aserțiuni auditate în raportul de componentă; fără pretenția acceptanței site-ului live. |
| Integrare | Compunere între limite locale. | Doar contractele și artefactele exercitate efectiv. |
| E2E | Un scenariu selectat al aplicației în mediul configurat. | Verdictele aplicației, dovezi API/UI selectate și acceptanța raportului randat. |
| Suport | Fixture-uri și probe reutilizabile. | Contribuie observații; nu oferă un verdict de business independent. |

<a id="verify"></a>
<a id="verificare"></a>

## Verificare

Configurația comună este [config/atf.yaml](config/atf.yaml); [descoperirea și bazele căilor](docs/execution/ATF_Workspace_Synchronization.md#runtime-configuration) păstrează aceleași ieșiri la lansarea din rădăcină sau dintr-un modul.

Folosește JDK 21 și Maven dintr-o copie izolată, cu directoare de ieșire și cache Maven proprii. Începe cu suita de guvernanță a întregului reactor; comanda include modulele necesare fără a cere aceeași suită modulelor care nu o dețin.

<details>
<summary><strong>Rulează guvernanța întregului reactor</strong></summary>

```powershell
mvn -B -ntp -pl atf-tests -am test '-Dtest=WholeAtfGovernanceSuiteTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

</details>

Apoi selectează modulul responsabil și suita necesară de componentă, API sau browser din ghidul său. Scenariile live cer endpointurile configurate și cerințele de browser; reușita guvernanței nu demonstrează singură acele scenarii. [Execuție sigură](docs/execution/ATF_Build_And_Execution_Safety.md)

### O schimbare guvernată

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Contract["Comportament<br/>cerut"]
    Owner["Responsabil"]
    Proof["Verificare<br/>delimitată"]
    Review["Revizuire<br/>dovezi"]
    Docs["Contract<br/>actual"]
    Gap["Feedback<br/>activ"]
    Contract -->|localizează| Owner
    Owner -->|verifică| Proof
    Proof -->|inspectează| Review
    Review -->|acceptat| Docs
    Review -->|lacună| Gap
    Gap -->|corectează| Owner
```

<details>
<summary>Legendă — dovezi și întreținerea documentației</summary>

- Guvernanța protejează limitele codului, convențiile testelor, linkurile, scopul local al documentației și paritatea EN/RO. Completează testele de comportament.
- O corecție finalizată actualizează contractul responsabil unde aduce valoare durabilă. Feedback-ul păstrează lacune acționabile, fără jurnale de rulări încheiate.
- Edițiile engleză și română păstrează aceleași căi, comenzi, topologie a diagramelor și informații tehnice. [Standardul de documentație](docs/practices/README_Atf_DocumentationBestPractices.md)

</details>

<a id="further-reading"></a>
<a id="lecturi-suplimentare"></a>

## Lecturi suplimentare

| Întrebare | Ghid responsabil |
|---|---|
| Cum sunt compuse modulele și adaptoarele de dovezi? | [Arhitectură](docs/architecture/ATF_Architecture.md) |
| Cum aleg testul și dovezile potrivite? | [Strategia de testare](docs/testing/ATF_TestingStrategy.md) |
| Unde sunt rezultatele publicate? | [Dovezi Shop și AutoEx](release/test-evidence/README.md) |
| Ce reguli de raportare și aserțiuni se aplică? | [Contract de raportare](docs/reporting/ATF_Reporting_Contract.md) · [Ghid de testare](docs/execution/ATF_Testing_Guide.md) |
| Cum trebuie să evolueze codul și ghidurile? | [Practici de cod](docs/practices/README_Atf_CodeBestPractices.md) · [Practici de documentație](docs/practices/README_Atf_DocumentationBestPractices.md) |
| Unde sunt ghidurile detaliate și lacunele rămase? | [Indexul documentației](docs/README.md) · [Feedback activ](docs/feedback/README.md) |

## Indexul bibliotecilor consumate

<a id="consumed-library-index"></a>
<a id="indexul-bibliotecilor-consumate"></a>

Contractele dependențelor, artefactele selectate și notele privind sursa lor sunt reunite în [indexul local al bibliotecilor](lib/README.md).

Debug UI este o dependență binară deținută de producător, declarată numai în scope-ul `test` al `atf-tests`; inspectează HTML existent, fără să creeze sau să califice rapoarte. Detaliile sunt în [ghidul local al bibliotecii](lib/README.DebugUi.md).


[Contractul bibliotecii](docs/governance/ATF_Governance_Library.md) și [ghidul de integrare](lib/README.Governance.md) separă regulile comune de politicile locale. Wrapper-ele JUnit ale proiectului păstrează selecția, fixture-urile negative și cerințele suplimentare.
