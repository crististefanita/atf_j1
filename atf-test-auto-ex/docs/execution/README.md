# AutoEx — Execuție și responsabilități

## Pe scurt

Responsabilitățile surselor, configurare, identitatea lansării și selecția testelor.

[Prezentarea modulului](../../README.md) · [Indexul documentației](../README.md)

## Boundary-ul AutoEx

<details>
<summary><strong>Contract, owneri și probe — Boundary-ul AutoEx</strong></summary>


| Zonă | Conținut specific acestui consumer |
|---|---|
| `src/main` | Configurația site-ului, catalogul de rute/selectori, page objects, purchase journey și cleanup-ul contului sintetic |
| `src/test` | Gate business E2E, selecții manuale de evidence, contracte componente AutoEx și adaptorul JUnit |
| Rulare | Site-ul public; E2E-ul este opt-in în Maven, iar rularea directă din IntelliJ este suportată |

Configurația implicită este [`atf-auto-ex.yaml`](../../src/test/resources/atf-auto-ex.yaml)
și aparține profilului de test, nu unei biblioteci publicate:

- `AutoExConfigurationLoader` o citește din classpath, cu fallback la fișierul
  modulului pentru lansările IDE;
- un YAML alternativ se selectează prin `-Datf.autoex.config=<path>`; căile
  relative se rezolvă față de working directory-ul procesului;
- URL-ul, browserul, timeout-urile, produsul demo, identitatea sintetică, plata
  demo și directorul raportului sunt configurate acolo;
- YAML-ul dezactivează E2E-ul implicit pentru rulările Maven obișnuite; extensia
  recunoaște markerul IntelliJ și îl poate activa chiar dacă `e2eEnabled: false`.
- `AutoExE2eExtension` extrage semnalele specifice AutoEx (proprietate JVM,
  `e2eEnabled` din YAML și marker IntelliJ) și le transmite resolverului neutru
  `AtfE2eActivationPolicy` din `atf-test-kit`.
- Precedența comună este override JVM explicit → opt-in configurat → fallback
  IDE → dezactivat; `false` explicit oprește testul în orice runner, iar valorile
  invalide eșuează închis. Test Kit probează politica, iar guvernanța whole-ATF
  protejează wiring-ul consumatorilor.

Profilul conține numai date sintetice și date de plată demonstrative; nu introduce
în YAML date personale reale, parole sau instrumente de plată reale. Modelul
redactează câmpurile de înregistrare și plată din reprezentarea textuală.

- `AutoExPurchaseJourney` folosește `AutoExPurchaseSession` pentru achiziția care

  poate avea precondiție API; aceasta rămâne înaintea căutării UI. `AutoExCartJourney`

  primește `AutoExCartJourneyPort`, fără operații de checkout sau inspector API.

  Catalogul UI comun este expus separat prin `AutoExCatalogSearchPort`.

- `AutoExAccountJourneyPort` compune numai capabilitățile de cont, Home și
  captura terminală. Account nu primește catalog, checkout ori inspector API;
  Cart adaugă explicit căutarea, iar Purchase adaugă checkout-ul.
- `HomePage`, `CheckoutPage` și `AccountPage` primesc porturile lor de capabilități

  (`AutoExHomePagePort`, `AutoExCheckoutPagePort`, `AutoExAccountPagePort`), iar

  căutarea și deschiderea produsului folosesc `AutoExCatalogPagePort` și numele

  așteptat explicit. `AutoExPagePortsComponentTest` verifică ordinea checkpoint-urilor,

  căutarea UI fără capabilități API și oprirea la eșec fără runtime complet.

- Citirea unui heading absent, un rezultat de căutare care nu apare la timp sau

  identitatea de sesiune ori confirmarea plății absente opresc tranziția înaintea

  acțiunii următoare; page objects nu repetă automat operația. Heading-ul paginii

  de plată este verificat înainte de completarea cardului. Dacă heading-ul de

  rezultat al înregistrării lipsește, cauza se propagă, identitatea rămâne marcată

  pentru cleanup și checkpoint-ul/Continue nu rulează. Probele fail-fast sunt în

  aceeași componentă.

- `AutoExE2eRun` îl implementează în pachetul `runtime` din `src/main/java`,

  fără JUnit sau Test Kit.

- `AutoExRunFactory` și `AutoExE2eExtension` din `src/test/java`, pachetul `extension`, rezolvă

  declarațiile JUnit și dețin achiziția resurselor.

- `AutoExConsoleBridge` mapează câmpurile Reporting prin
  `AtfConsoleEvent.fromExternalEnums(...)`; adaptorul folosește contractele
  bibliotecilor selectate fără a adăuga aici un modul-sursă de teste pentru biblioteci.

- Separarea păstrează suportul specific site-ului testabil, fără ca sursele de

  producție să depindă de runner sau de Test Kit.

- La eșec, inspectorul și captura `Failure evidence` sunt publicate cât pagina

  Playwright este încă disponibilă; browserul se închide apoi, iar faza și

  scenariul se finalizează independent.

- `FailureAwareCleanupTest` verifică ordinea generică a capturii, cleanup-ului,

  diagnosticului și close-ului; `AutoExE2eRun` furnizează numai callback-urile

  business/UI ale consumerului.

- Dacă testul a eșuat înainte de teardown, `AutoExE2eRun.finish` capturează
  viewport-ul și redactează câmpurile sensibile înainte ca cleanup-ul contului
  să poată naviga pagina.
- Apoi rulează cleanup-ul și publică inspectorul de rețea. Dacă primul eșec apare
  chiar în teardown, captura se face după diagnostic și înainte de browser close.
- Faza și scenariul se finalizează independent; cauza inițială rămâne primară, iar
  erorile ulterioare sunt atașate ca `suppressed`.
- `FailureEvidenceCleanup` din Test Kit deține orchestrarea generică. Testele
  componente AutoEx verifică profilul și wiring-ul adaptorului, fără să dubleze
  primitivele generice.

`AutoExRunFactory` folosește `TestRunInitialization` din Test Kit pentru
achiziția cu factory-uri injectabile. Runtime-ul primește portul
`AutoExRunLifecycle`; `AutoExRunLifecycleAdapter` îl leagă în test de cleanup-ul
neutru din Kit. `TestRunInitializationTest` protejează ordinea și cauza:

- eșec după fiecare handle dobândit: doar faza/scenariul disponibile sunt
  marcate FAIL, apoi browserul este închis;
- toate etapele de rollback sunt încercate; eroarea setup rămâne primară, iar
  eșecurile rollback sunt `suppressed`;
- nodurile Extent create intern înainte ca un factory să returneze handle-ul
  țin de atomicitatea contractului `atf-reporting`, nu de consumer.

**Decizie de boundary:** `AutoExPurchaseSession` rămâne în `src/main` ca API
intern al runtime-ului consumer, deoarece journey-ul de producție îl folosește.
Nu este API generic ATF; JUnit și rezolvarea adnotărilor rămân în `src/test`,
iar browserul și publicarea sunt în runtime-ul main. Reevaluați decizia dacă
se schimbă apelanții runtime sau dacă
testul de arhitectură nu mai confirmă acest ownership; orice extracție generică
trebuie demonstrată comportamental în ambii consumatori.


</details>

## Suite și variante de evidence

Rularea uzuală selectează `AutoExPurchaseUiE2eTest`: un cont, o comandă demo,
o factură și cleanup.

Adnotarea locală `@AutoExE2eTest` compune infrastructura identică a celor opt
clase: marker E2E, extensiile de consolă și runtime, directorul `auto-ex`,
publicarea căii raportului și execuția secvențială. Canalul `UI`/`UI_API`,
`@Order` și orice `@AtfUiEvidence` rămân pe clasa concretă; compoziția nu
selectează scenariul, nu schimbă activarea IntelliJ și nu ascunde politica
specifică testului. `AutoExEvidenceProfileComponentTest` verifică adnotarea
reală și lista exactă a suitei.

Celelalte clase se aleg explicit din IntelliJ sau prin `-Dtest=<clasă>` atunci
când este necesară altă politică de evidence:

| Clasă | Canal și evidence | Contribuție |
|---|---|---|
| `AutoExPurchaseUiE2eTest` | UI; checkpoint-uri și capturi standard | journey business pe UI |
| `AutoExPurchaseUiApiE2eTest` | UI + trafic first-party observat | precondiție API de catalog și integrarea traficului cu journey-ul real |
| `AutoExPurchaseUiFinalScreenshotE2eTest` | UI; flow consolidat, captură finală și la failure | profil de evidence pentru același journey UI |

Self-service-ul contului poate fi selectat separat, fără plată sau factură:

| Clasă | Starea inițială | Business verificat |
|---|---|---|
| `AutoExAccountUiE2eTest` | vizitator neînregistrat | înregistrare UI, ștergerea propriei identități, întoarcere în magazin |
| `AutoExExistingCustomerUiApiE2eTest` | cont sintetic pregătit prin API-ul real | login UI, ștergerea propriei identități, întoarcere în magazin |

Ambele clase sunt incluse în `AutoExE2eSuite` și pot fi lansate individual.
Nu sunt teste de reclamă: verifică self-service-ul clientului și tratează vignette-ul numai dacă
site-ul îl afișează natural. Nu îl solicită, nu îl fabrică și nu întârzie flow-ul
pentru a-l provoca.

- Varianta final-screenshot nu adaugă altă regulă business; reducerea repetării
  live cere proba locală a adnotării până la publicare.
- Clasa este folosită de `AutoExEvidenceProfileComponentTest`, iar selecția
  suitei este protejată de guvernanță; criteriile sunt în
  [contractul acceptanței business](../../../docs/execution/ATF_Testing_Guide.md#acceptanța-business-individual-și-prin-suită).

Aceste trei selecții folosesc aceeași implementare `AutoExPurchaseJourney`;
variantele de purchase pentru combinații de captură sau layout nu ar demonstra
mai mult business. Biblioteca Reporting selectată deține formatarea, navigarea
și redarea generică, iar testele AutoEx care publică rapoarte verifică dovezile
scenariilor lor locale.

`AutoExE2eSuite` include:

- cele opt journey-uri E2E ale site-ului;
- [auditul UI al raportului Extent local](../../src/test/java/atf/autoex/tests/e2e/reporting/AutoExCatalogReportPresentationE2eTest.java).

Testul de raport deschide numai artifactul generat din observații controlate și
nu navighează către site-ul public. Poveștile pentru cont nou/existent,
coș/sesiune și profilele de purchase rămân aceleași.
Clasele concrete rămân selecția pentru un singur flow, fără suite suprapuse.

`AutoExComponentSuite` verifică local fără a deschide site-ul public:

Aplică [regula comună de ownership](../../../docs/execution/ATF_Testing_Guide.md#owner-ul-testului-business-adaptor-sau-infrastructură);
punctele următoare descriu numai ce afirmă testele specifice Automation Exercise.

- selectează testele componente din `atf.autoex.tests.component`;
- acestea acoperă decizii și adaptoare specifice consumerului;
- testele de catalog, contract API, cleanup de cont, răspunsuri și traffic window
  rămân aici chiar dacă folosesc fixture-uri, fiindcă afirmă reguli Automation
  Exercise, nu comportament generic ATF;
- `AutoExApiContractReportPublisherComponentTest` verifică adaptorul AutoEx:
  contractul `responseCode`/mesaj, titlul API și diagnosticarea eșecului JUnit.
  Cazurile negative resping JSON invalid, cod/mesaj diferit și HTTP nereușit
  chiar când body-ul declară succes; DTO-ul păstrează form-encoding și MIME-ul
  upstream. Artifactele Extent și fallback sunt verificate pentru lipsa parolei,
  iar formatarea și redactarea comune sunt furnizate de biblioteca Reporting
  selectată;
- această verificare locală se limitează la absența parolei din artifactul
  AutoEx real; nu pretinde acoperirea generică a proiecției replay;
- directorul default și override-ul raportului API sunt specifice consumerului;
  validarea reutilizabilă a unui path relativ sub rădăcina proiectului, inclusiv
  prevenirea ieșirii prin traversal/reparse-point, aparține
  [`atf-test-kit`](../../../lib/README.TestKit.md#scope-și-integrare);
- `AutoExEvidenceProfileComponentTest` verifică numai cum consumerul aplică
  adnotarea `@AtfUiEvidence` peste configurația lui. Test Kit deține declarația
  neutră și Reporting deține profilele/lifecycle-ul generic; nu se introduce o
  dependență Test Kit → Reporting pentru a elimina un adaptor al consumerului;
- factory-urile și rollback-ul neutru sunt implementate și probate în Test Kit;
  AutoEx păstrează alegerea browserului, crearea scenariului și marcarea FAIL.
  Guvernanța verifică folosirea primitivei comune și absența copiei locale;
- ownership-ul cross-consumer este definit în [arhitectura ATF](../../../docs/architecture/ATF_Architecture.md#ui-traffic-capture-and-selection)
  și în [ghidul de testare](../../../docs/execution/ATF_Testing_Guide.md);
- limita de opt clase per pachet este definită în
  [bunele practici de cod](../../../docs/practices/README_Atf_CodeBestPractices.md#coeziunea-pachetelor--pragul-de-opt-clase).
Contractele generice pentru browser și renderer sunt descrise în
[README-ul `atf-ui`](../../../atf-ui/README.md) și
[atlasul integrării Reporting](../../../docs/reporting/ATF_Reporting_Library_Atlas.md).

## Coeziunea suportului AutoEx

<details>
<summary><strong>Contract, owneri și probe — Coeziunea suportului AutoEx</strong></summary>

Codul din `src/main` este suport de producție specific site-ului, nu cod de
runner. Suportul este separat pe motive de schimbare, iar fiecare pachet rămâne
sub pragul comun de opt clase:

| Pachet | Responsabilitate |
|---|---|
| `runtime`, `runtime.config`, `runtime.account` în main | sesiunea raportului, run-ul, maparea observațiilor și capabilitățile specifice aplicației; fără JUnit/Kit |
| `extension` în test | Store, activare, achiziție prin Kit și adaptarea adnotărilor; nu dublează rendererul sau cleanup-ul generic |
| `support.journey` | coordonarea purchase-ului, trace și precondiția API read-only a catalogului |
| `support.account` | cont sintetic și cleanup |
| `support.catalog` | snapshot și aserțiuni de catalog |
| `support.checkout` | observații de adresă/comandă și mapping-ul rezultatelor business în aserțiuni |
| `business.cart` / `business.invoice` / `business.purchase` | snapshot-uri, gate-uri și ordinea purchase, fără UI, Reporting sau JUnit |
| `flow.cart` / `flow.checkout` / `flow.purchase` | adaptoarele UI, intrările purchase și citirea artifactului facturii |
| `ui.AutoExUiActions` | port local de operații UI instrumentate |
| `support.browser` | consimțământ și tratarea vignette-ului |
| `api` | rute, request factory și cont API typed; folosit de probele API directe |

`ConsumerModuleArchitectureGovernanceTest` din `atf-tests` protejează boundary-ul
source-set-ului și compoziția entry-point-urilor Shop/AutoEx; nu verifică
inventory-ul exact al claselor de producție. Inventarul este verificat separat
de guvernanța whole-ATF, iar
`AutoExCatalogApiPrecondition` și proba sa sunt acum incluse în package-urile
owner corespunzătoare. Testele componente sunt împărțite pe subpachete tematice;
pragul de coeziune este regula ATF comună din
[bunele practici de cod](../../../docs/practices/README_Atf_CodeBestPractices.md#coeziunea-pachetelor--pragul-de-opt-clase),
nu un număr de clase duplicat aici.

Rutele, payload-urile, browser handlers, trace-ul și purchase journey-ul rămân
specifice AutoEx. Primitivele comune se promovează numai după demonstrarea
aceluiași contract în consumatorii relevanți și păstrarea unui API neutru;
boundary-ul Test Kit este descris în [README-ul ownerului](../../../lib/README.TestKit.md#scope-și-integrare)
și în [arhitectura ATF](../../../docs/architecture/ATF_Architecture.md).

### Limita disponibilității serviciului public

Mesajul vizibil exact `This website is under heavy load (queue full)` indică
indisponibilitatea documentului, nu schimbarea locatorilor.

| Control | Contract |
|---|---|
| Recunoaștere | mesajul queue-full vizibil sau HTTP 520/525 al documentului principal observat; fără catch general de timeout |
| Document | navigare observată în frame-ul principal: GET, același origin și același path/query |
| Rute eligibile | Home, Products/search și un detaliu de produs |
| Excluderi | POST, cont, logout, checkout, adăugare în coș, origin diferit sau metodă necunoscută |
| Buget YAML | `browser.storeAvailability.maxAttempts` include prima încărcare; modulul configurează 3 și backoff PT2S |
| Opt-in | secțiune absentă sau `maxAttempts: 1`: diagnostic explicit, fără repetare |
| Evidence | observație Store availability; în acțiunea bounded, Store GET recovery și durata unică a tranziției; UI-only nu activează inspectorul API |
| Epuizare | `AutoExStoreUnavailableException`, FAIL și captura reală; fără PASS/SKIP fabricat |
| Search button | Separate one-click contract below: no recovery GET or pointer replay; its own HTTP/DOM result remains authoritative |

- Politica tipizată `UiRetryPolicy` este separată de retry-ul acțiunilor obișnuite;
  nu reexecută click-uri, căutarea, testul, crearea contului ori plata.

<a id="cart-request-evidence"></a>

- **Confirmarea coșului AutoEx.** Un HTTP 200 întârziat poate aparține unei cereri vechi. UI+API verifică un GET pornit după activare și confirmarea vizibilă în același pas `CART_ADD`. [Proba locală](../../src/test/java/atf/autoex/tests/component/lifecycle/AutoExRuntimeBoundaryComponentTest.java) acoperă cele două cazuri de eșec.
- Compară `Cart add response` și `Add-to-cart confirmation` în același pas. [Testul UI+API](../../src/test/java/atf/autoex/tests/e2e/AutoExCartUiApiE2eTest.java) · [Recipisa rulării](../../../release/test-evidence/autoex-cart-confirmation/receipt.json) · [Raportul din magazin](../../../release/test-evidence/autoex-cart-confirmation/extent-1.html).
- [Recipisa locală Chromium](../../../release/test-evidence/autoex-cart-local.md) consemnează domeniul fixture-ului.
- `AutoExStoreAvailabilityComponentTest` folosește documente interceptate în
  browser: recuperare, epuizare, GET cu efect lateral, POST, origin străin și
  element absent. Proba live rămâne în suita E2E.

</details>

## Identitatea lansării JUnit

O fază INFO colapsată `Launch context` păstrează clasa/metoda canonică și suita
exterioară expusă de ascendența JUnit. `AutoExLaunchMetadata` proiectează snapshot-ul
imuabil `TestLaunchContext.capture(context)` furnizat de Test Kit K4. Publică
selectorii reali, inventarul filtrat și numărul exact de teste descoperite prin
contractul existent de observații Reporting.

Numărul este măsurat la începutul planului, include teste dezactivate și exclude
înregistrările dinamice ulterioare. Numărul lor la captură este un câmp separat.
Valorile nu sunt reconstruite din teste terminate sau trecute.

Un plan executat în altă sesiune păstrează inventarul/numărul și marchează explicit lipsa cererii;
dezactivarea observerului SPI produce metadate indisponibile.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Request["Cererea lansării"] -->|descoperă| Plan["TestPlan filtrat"]
    Plan -->|capturează| Kit["Test Kit"]
    Kit -->|furnizează| Adapter["Adapter AutoEx"]
    Adapter -->|publică| Reporting["Reporting"]
    Reporting -->|randează| Tests["Tests ·<br/>Launch context"]
```

<details>
<summary><strong>Legendă — interacțiunea modulelor și semantica numărării</strong></summary>

- Kit observă callback-urile publice; nu pornește teste, browser sau raport.
- Consumerul deține proiecția imuabilă în raport și fațada selectorilor săi.
- Selectorii păstrează sursa reală; titlurile și numele fișierelor nu definesc selecția.
- `AutoExLaunchMetadataComponentTest` verifică lansări de clasă/metodă și suite canonice sau filtrate prin tag, titluri identice, lansări repetate, numere exacte, selectorii originali, sursele selectate și expandarea în browser a fiecărui câmp.

</details>

## Rulare

### Cele trei suite principale

| Suită | Nivel și perimetru | Activare / efect extern |
|---|---|---|
| `AutoExComponentSuite` | toate contractele locale de business și adaptoare | fără contact cu magazinul public |
| `AutoExE2eSuite` | povești UI și profilele de evidence păstrate | opt-in E2E; fiecare clasă intră o singură dată |
| `AutoExApiLiveSuite` | contracte read-only și lifecycle sintetic de cont | opt-in-uri independente; read-only nu activează mutațiile |

Nu se adaugă o suită unit goală pentru simetrie cu Shop. Componentele API
existente au acest nivel declarat; o suită unit separată se justifică numai
când apar teste unit reale. Suitele live nu selectează teste UI/E2E.

<a id="autoex-offline-selection"></a>

### Rularea componentelor AutoEx offline

Rulează din rădăcina reactorului. Suita de componente folosește intrări controlate.

<details>
<summary><strong>Comanda Maven</strong></summary>

```powershell
mvn -pl atf-test-auto-ex -am "-Dtest=AutoExComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

<a id="autoex-live-api-selection"></a>

### Verificarea API-ului live AutoEx

Alege proba de citire pentru o observație pe serviciul live sau proba de cont pentru înregistrare sintetică și curățare.

<details>
<summary><strong>Comenzi și condiții de rulare</strong></summary>

Proba API live read-only este separată și nu creează conturi:

```powershell
mvn -pl atf-test-auto-ex -am "-Dtest=AutoExApiReadOnlyLiveContractTest" "-Datf.autoex.api.readonly.live.enabled=true" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Contractele API live cu lifecycle de cont formează un gate distinct și explicit:

```powershell
mvn -pl atf-test-auto-ex -am "-Dtest=AutoExApiLiveSuite" "-Datf.autoex.api.live.enabled=true" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Ambele probe API folosesc configurarea `baseUrl` din `atf-auto-ex.yaml`; override-
urile opționale sunt `-Datf.autoex.api.base-url=<url>` și
`-Datf.autoex.api.timeout=PT20S`. Proprietățile lor de opt-in sunt independente
de `e2eEnabled`: read-only folosește
`atf.autoex.api.readonly.live.enabled`, iar proba cu cont folosește
`atf.autoex.api.live.enabled`. Numai a doua creează și șterge un cont sintetic
pe serviciul selectat.

</details>

<a id="autoex-browser-selection"></a>

### Rularea scenariilor AutoEx în browser

Pregătește [mediul izolat pentru browser](#isolated-ui-execution). Maven cere activarea explicită a probei E2E pe serviciul ales.

<details>
<summary><strong>Comenzi și condiții de rulare</strong></summary>

Testul live [AutoExPurchaseUiE2eTest](../../src/test/java/atf/autoex/tests/e2e/AutoExPurchaseUiE2eTest.java) execută o cumpărare și publică un raport.

```powershell
mvn -pl atf-test-auto-ex -am "-Dtest=AutoExPurchaseUiE2eTest" "-Datf.autoex.e2e.enabled=true" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Pentru recipisa lansării standard și fișierele ei JUnit și Extent, urmează [contractul dovezii din aceeași rulare](../reporting/README.md#autoex-same-run-evidence).

Gate-ul UI complet, cu poveștile business și profilele de evidence păstrate:

```powershell
mvn -pl atf-test-auto-ex -am "-Dtest=AutoExE2eSuite" "-Datf.autoex.e2e.enabled=true" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Clasele și cele trei suite principale pot fi lansate direct din IntelliJ.

- În IntelliJ se poate rula direct `AutoExE2eSuite` sau o clasă E2E; markerul
  runner-ului activează implicit testul când proprietatea JVM lipsește, chiar
  dacă YAML-ul spune `e2eEnabled: false`. `-Datf.autoex.e2e.enabled=false` are
  precedență și îl dezactivează.
- În Maven, rularea obișnuită rămâne dezactivată de YAML-ul implicit. Opt-in-ul se
  face prin `e2eEnabled: true` sau `-Datf.autoex.e2e.enabled=true`; `false` explicit
  dezactivează în orice runner. Diagnosticul distinge YAML, proprietate JVM și
  detectarea IDE; markerul IDE nu este raportat ca opt-in explicit.
- Rapoartele sunt publicate sub `artifacts/reports/ui/auto-ex/`; execuția suitei
  finalizează sesiunea de raportare la închiderea root-ului JUnit.
  Overview/System declară `Client = Playwright browser`; fallback-ul generic
  Reporting rămâne neutru pentru consumerii care nu furnizează acest context.
- TEST BODY folosește timing monoton explicit prin `UiPhase.measureExecution()`.
  Capturile și publicarea dovezilor sunt separate; execuția se oprește înaintea
  cleanup-ului final și eliberării browserului. Flush-ul sesiunii rămâne separat,
  conform [contractului Reporting](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#timing-măsurat-de-caller).

Contractele API și precondiția pentru `UI_API` sunt normate în acest README.
`AutoExPurchaseSession` rămâne boundary intern al runtime-ului consumer; nu
există un TODO activ de extracție generică. Adnotările și lifecycle-ul JUnit
rămân în adaptorul test-scoped; browserul și publicarea aparțin runtime-ului main.

</details>

### Suport partajat și source-set-uri

| Owner | Contract |
|---|---|
| AutoEx `src/main/java` | pagini, journey-uri, API și `runtime`: browser, raport, profil rezolvat, mapping network și pregătirea clientului; fără JUnit/Kit |
| AutoEx `src/test/java` | teste business și suite în `atf.autoex.tests`; adaptoarele JUnit sunt în `atf.autoex.tests.extension`; testele nu apelează alte clase de test |
| `atf-test-kit.lifecycle` | `TestRunInitialization`, cleanup și compensare; este pachet în Kit-ul existent, nu modul nou |
| `atf-ui` | `UiNetworkInspector.observationCursor()` / `observationsSince(...)` și `UiScreenAudit`: observație terminală și validare PNG comune; nu calculează verdictul aplicației |

### Runtime în main și granița JUnit

`atf.autoex.support` nu mai găzduiește clase în test. Capabilitățile
reutilizabile au inputuri explicite și sunt publicate în main:

| Pachet / clasă | Responsabilitate |
|---|---|
| `runtime.AutoExE2eRun` | fațada browser/checkpoint, fără context de runner |
| `runtime.AutoExReportSession` | sesiunea de raport și metadata mediului; callerul deține durata ei |
| `runtime.AutoExObservedExchangeMapper` | bridge explicit UI → Reporting, cu headere observate și disponibilitatea body-ului |
| `runtime.AutoExRunLifecycle` | port de finalizare cu callback-uri tipizate; păstrează runtime-ul independent de Kit |
| `runtime.config` | rădăcina proiectului și profilul cu enum-uri Reporting deja rezolvate |
| `runtime.account.AutoExCustomerApiSetup` | pregătirea API a clientului cu cleanup armat înaintea mutației |

`extension.AutoExE2eExtension` păstrează condiția, Store-ul și ParameterResolver-ul.
`AutoExRunFactory` rezolvă adnotările și folosește `TestRunInitialization`;
`AutoExRunLifecycleAdapter` deleagă ordinea captură/cleanup/close către Kit.
`AutoExEvidenceProfileAdapter` convertește declarațiile Kit înainte de main.

Dependențele Kit și Console rămân test-scoped; nu există JUnit/Kit în main.

`AutoExRunLifecycleAdapterComponentTest` verifică eroarea primară, toate erorile
suprimate și închiderea după eșec. `AutoExRuntimeBoundaryComponentTest` probează
mapperul și publică prin runtime un raport cu DOM local, acțiuni și captură reală;
aceasta nu este o execuție a site-ului remote.

- Journey-ul nu se copiază pentru alt profil; UI+API adaugă dovezi și precondiții

  explicite, nu înlocuiește confirmarea comenzii/facturii.

- `AutoExAccountCleanupRecoveryComponentTest` verifică local confirmarea de

  comandă respinsă în UI/UI_API: validatorul și checkpoint-ul reale păstrează

  expected-ul, POST-ul unic, captura originală înaintea cleanup-ului și ștergerea

  contului deținut. Următoarea invocare primește un context browser independent.

  Fixture-ul armează proprietatea contului; nu certifică înregistrarea remote

  sau failure-urile celorlalte puncte ale journey-ului.
- [Proba de coș UI/UI_API](../../src/test/java/atf/autoex/tests/component/navigation/AutoExAccountCleanupRecoveryComponentTest.java)
  trece prin `CartPage`, `AutoExCartUiFlow` și `AutoExCartFlow.checkout` reale.
  Un preț DOM greșit păstrează `AutoExCartValidationException` și cauza checkpoint-ului;
  checkout-ul nu este activat și POST-ul local nu este reluat. Captura coșului
  precede cleanup-ul owned; următoarea invocare validează un coș corect și intră
  în checkout o singură dată, într-un context proaspăt. Fixture-ul nu certifică
  înregistrarea remote, adăugarea publică din catalog sau toate ramurile Cart.

- [Failure după setup-ul contului](../../src/test/java/atf/autoex/tests/component/navigation/AutoExAccountCleanupRecoveryComponentTest.java)
  folosește înregistrarea nativă prin `AccountPage`, fără armare manuală în fixture.
  Aceeași eroare controlată după Continue rămâne primară în UI/UI_API; signup și
  creare sunt unice. Cleanup-ul șterge numai identitatea deținută; identitatea
  străină refuză ștergerea și adaugă diagnosticul secundar. Captura inițială,
  verdictul FAIL și contextul proaspăt al vecinului sănătos se păstrează.
  Rutele/formularele sunt locale: proba nu certifică înregistrarea remote ori
  alternarea completă a profilelor E2E. Succesul setup-ului nu implică PASS al scenariului.
- `AutoExE2eSuite` păstrează selecția completă. Reducerea purchase-urilor

  repetate pentru evidence cere întâi probe de adaptor pe succes și failure.

Restul migrării urmează [ghidul de testare](../../../docs/execution/ATF_Testing_Guide.md#separarea-flow-urilor-business-ui-și-a-validărilor),
păstrând confirmarea comenzii, factura și cleanup-ul contului.

### Readiness înainte de checkout

`CartPage.proceedToCheckout` așteaptă bounded vizibilitatea controlului prin
portul instrumentat `AutoExUiActions.waitForVisible`, apoi execută clickul
normal, cu verificarea de unicitate existentă. Nu condiționează sincronizarea
de textul butonului și nu repetă mutația. Absența permanentă ori două controale
opresc tranziția și rămân în secvența raportată.

- Identitatea/coșul după înregistrare sunt recitite de gate-ul business înaintea
  acestei acțiuni, conform [contractului explicit](../journeys/README.md#gate-ul-coșului-și-ownerul-contului).
  Sincronizarea locatorului și comparațiile business au owneri și probe distincte.

`AutoExCheckoutReadinessComponentTest` probează un control inserat după
navigare, unul absent și unul ambiguu, prin browser și recorder reale. Oracolele
coșului rămân independente; această sincronizare locală nu implementează
[politica BE a catalogului](../api/README.md#politica-be-a-catalogului), care nu reexecută checkout-ul.

<a id="isolated-ui-execution"></a>
## Execuție UI izolată

[AutoExIsolatedUiLauncher](../../src/test/java/atf/autoex/tests/component/worker/AutoExIsolatedUiLauncher.java) rulează suita JUnit completă selectată
sau metoda fără argumente în [procesul de lucru izolat](../../../atf-ui/src/main/java/atf/ui/worker/README.md).
Suita E2E canonică rămâne implicită; selectorii, starea comună și extensiile sale
rămân neschimbate.

Călătoriile externe necesită în continuare activarea explicită
`-Datf.autoex.e2e.enabled=true`. Selecțiile dezactivate, goale, numai omise sau eșuate nu pot trece.

```powershell
mvn -pl atf-test-auto-ex -am -Pisolated-ui -DskipTests "-Datf.ui.selection=atf.autoex.tests.component.purchase.AutoExCheckoutReadinessComponentTest#delayedCheckoutBecomesVisibleBeforeExactlyOneClick" verify
```

- Exemplul folosește o componentă existentă cu browser local. Pregătiți browserul
  înainte; `atf.ui.playwright.executablePath` selectează un executabil instalat.
- Maven transmite selecția, setările izolării, configurarea consumerului,
  activarea E2E și calea browserului. Java main acceptă suplimentar suprascrierile ATF ale gazdei.
- IntelliJ folosește această clasă main cu classpath-ul de test și directorul de
  lucru al modulului. Lansările JUnit directe obișnuite rămân în același proces.

| Artefact | Responsabil și semnificație |
|---|---|
| `target/isolated-ui/worker-<run>/worker-boundary_<timestamp>.html` | Gazda; aserțiune expandabilă a finalizării și faptele cauzei eșecului. |
| Raportul detaliat existent al consumerului | Procesul de lucru; destinația configurată originală, pași reali ai testului și verdicte ale aplicației. |

Gazda nu pretinde pași reușiți ai corpului testului după depășirea termenului.
Valorile implicite sunt 90 de secunde per inițializare, 1.200 de secunde pentru
sarcina completă și cel mult 10 secunde pentru eliberarea grupului de procese.
