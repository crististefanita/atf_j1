# ATF J1 — sincronizarea artefactelor bibliotecilor

Acest ghid descrie cum reactorul J1 selectează, instalează și verifică cele șapte
biblioteci consumate. Reactorul și criteriile sale de acceptanță rămân locale;
dependențele sunt identificate prin coordonate Maven și octeții artifactelor.

## Pe scurt

POM-ul rădăcină fixează versiunea fiecărei biblioteci, iar `lib` păstrează
perechea JAR/POM corespunzătoare. `mvn validate` instalează acele fișiere în
repository-ul Maven selectat, iar modulele consumer compilează și rulează cu
ele. `lib/library-provenance.json` înregistrează hash-urile artefactelor și
proveniența pachetelor.

<a id="consumed-library-catalog"></a>

## Catalogul bibliotecilor consumate

| Bibliotecă | Coordonată Maven | JAR | POM |
|---|---|---|---|
| Core | `atf.api:atf-core:1.0.0-c6` | `lib/atf-core-1.0.0-c6.jar` | `lib/atf-core-1.0.0-c6.pom` |
| Governance Kit | `atf.api:atf-governance-kit:1.0.0-g20` | `lib/atf-governance-kit-1.0.0-g20.jar` | `lib/atf-governance-kit-1.0.0-g20.pom` |
| Reporting | `atf.api:atf-reporting:1.0.0-j35` | `lib/atf-reporting-1.0.0-j35.jar` | `lib/atf-reporting-1.0.0-j35.pom` |
| Console | `atf.api:atf-console:1.0.0-c3` | `lib/atf-console-1.0.0-c3.jar` | `lib/atf-console-1.0.0-c3.pom` |
| Mock | `atf.api:atf-mock:1.0.0-m3` | `lib/atf-mock-1.0.0-m3.jar` | `lib/atf-mock-1.0.0-m3.pom` |
| Test Kit | `atf.api:atf-test-kit:1.0.0-k6` | `lib/atf-test-kit-1.0.0-k6.jar` | `lib/atf-test-kit-1.0.0-k6.pom` |
| Debug UI | `atf.api:atf-debug-ui:1.0.0-d2` | `lib/atf-debug-ui-1.0.0-d2.jar` | `lib/atf-debug-ui-1.0.0-d2.pom` |

Versiunile de mai sus trebuie să corespundă proprietăților din POM-ul rădăcină
și numelor de fișier din `lib`. Utilizarea bibliotecilor și limitele
dependențelor sunt descrise în [indexul local al bibliotecilor](../../lib/README.md).

## Fluxul artefactelor

~~~mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":20,"rankSpacing":20,"padding":6}}}%%
flowchart LR
    POM["POM root"] -->|fixează| Pair["JAR/POM lib"]
    Pair -->|validate instalează în| Repo["Cache Maven"]
    Repo -->|rezolvă| Modules["Module J1"]
    Modules -->|verifică| Evidence["Acceptanță"]
    Pair -. identifică .-> Provenance["Proveniență"]
    Governance["Integritate"] -. verifică .-> Pair
~~~

<details>
<summary><strong>Legendă — coordonate, octeți și dovada consumerului</strong></summary>

- POM-ul rădăcină selectează versiunile bibliotecilor folosite de acest reactor.
- Fișierele JAR/POM alăturate sunt artifactele rezolvate; testele consumerului folosesc acești octeți publicați, nu sursă de bibliotecă copiată.
- Proveniența identifică fiecare artifact prin coordonate și hash-uri și păstrează dovezile originii pachetului.
- Acceptanța consumerului dovedește numai integrările și scenariile locale care au fost executate. Nu afirmă că aici s-au rulat teste separate ale bibliotecii.

</details>

## Instalare și verificare

Rulează dintr-o copie TMP temporară, cu aceleași setări Maven și același
repository local ca în IntelliJ:

~~~powershell
mvn -B -ntp -N validate
mvn -B -ntp -DskipTests test-compile
~~~

Faza `validate` a POM-ului rădăcină instalează perechile JAR/POM din [catalog](#consumed-library-catalog). Reîncarcă POM-ul rădăcină în IntelliJ după selectarea aceluiași JDK,
fișier de setări și repository local. Nu adăuga modulele-sursă ale bibliotecilor
în reactor pentru a satisface importurile.

Debug UI este selectat numai în scope-ul `test` al `atf-tests`. Producătorul
deține sursa și feedback-ul comun; J1 deține dependența selectată și acceptanța
artifactului fizic. Shop și AutoEx nu depind de inspector.

<a id="runtime-configuration"></a>
<a id="configuratia-de-executie"></a>

## Configurația de execuție

[config/atf.yaml](../../config/atf.yaml) este configurația comună a proiectului. Core, Reporting, Console și Test Kit o descoperă din rădăcină sau dintr-un modul, inclusiv la lansarea directă din IntelliJ.

~~~mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":20,"rankSpacing":20,"padding":6}}}%%
flowchart LR
  Start["Director lansare"] -->|descoperă| Yaml["config/atf.yaml"]
  Yaml -->|selectează| Project["Rădăcină proiect"]
  Project -->|limitează| Report["Rapoarte"]
  Project -. limitează .-> Kit["Căi Test Kit"]
~~~

<details>
<summary><strong>Legendă — descoperire și căi limitate la proiect</strong></summary>

- Bibliotecile verifică fiecare director și apoi subdirectorul său `config`, înainte de a urca spre părinte; căile explicite păstrează prioritatea. J1 păstrează un singur YAML comun în `config`, fără copii `atf.yaml` sau `atf.yml` în rădăcină.
- `ConsoleDefaultsGovernanceTest` verifică fișierul efectiv descoperit din fiecare modul, baza rapoartelor și a Test Kit, copiile greșite și reparările. Verificările folosesc perechile binare selectate de POM, fără surse paralele ale bibliotecilor.

| Configurație | Contract J1 |
|---|---|
| `reporting.extent.outputDirectoryBase: project` | Rezolvă `artifacts/reports` față de rădăcina proiectului, independent de directorul lansării. |
| `testKit.baseDirectory: project` | Păstrează căile surselor și resurselor relative la proiect. |
| Limitele căilor | Ieșirile prin `..` rămân respinse; nu muta rapoartele sub `config` pentru a ocoli validarea. |
| Configurații explicite | Proprietățile și variabilele de mediu ale loaderului păstrează precedența; implicit, căile rămân relative la YAML. |

</details>

## Modificări și păstrarea dovezilor

1. Identifică dependența după grup, artifact și versiunea din POM-ul rădăcină.
2. Reprodu comportamentul în cel mai mic test afectat al consumerului J1.
3. Înregistrează comportamentul așteptat și observat, scenariul exact și
   valorile SHA-256 relevante pentru JAR/POM.
4. Păstrează constatările despre adaptor lângă modulul local și descrie
   comportamentul artifactului prin contractul publicat al bibliotecii.
5. Păstrează istoricul provenienței; adaugă dovezi de pachet numai dacă se
   schimbă octeții artifactului sau execuția de verificare.

Build-urile, cache-urile, rapoartele generate și notele temporare de verificare
rămân în staging-ul TMP deținut. Păstrează preview-ul implicit de 240 de
caractere și grupurile de aserțiuni component/E2E colapsabile și auditabile.
