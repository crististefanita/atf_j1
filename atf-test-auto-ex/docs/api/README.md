# AutoEx — Contracte API

## Pe scurt

Cereri, valori așteptate independente, corelare și acceptanță API.

[Prezentarea modulului](../../README.md) · [Indexul documentației](../README.md)

## API direct și limita evidence-ului UI/API

<details>
<summary><strong>Contract, owneri și probe — API direct și limita evidence-ului UI/API</strong></summary>


Rutele publice sunt inventariate în [API List](https://automationexercise.com/api_list).

- Varianta purchase `UI_API` observă traficul produs de journey-ul din browser.
- Self-service-ul clientului existent pregătește separat contul prin
  `AutoExApiRequestFactory`, înainte de login UI.

Diagrama
separă fluxul browserului, contractele componente offline și cele două porți
API live; ele nu sunt variante ale aceluiași test.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-28px); overflow: visible; } .node rect { rx: 6px; ry: 6px; } .edgeLabel [data-id=\"L_Existing_Factory_0\"] foreignObject { transform: translate(0px, -18px); } .edgeLabel [data-id=\"L_ReadOnly_Factory_0\"] foreignObject { transform: translate(0px, -18px); } .edgeLabel [data-id=\"L_AccountApi_Factory_0\"] foreignObject { transform: translate(0px, -18px); } .edgeLabel [data-id=\"L_ReadOnly_ApiReport_0\"] foreignObject { transform: translate(0px, -18px); } .edgeLabel [data-id=\"L_AccountApi_ApiReport_0\"] foreignObject { transform: translate(0px, -18px); }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    E2E["Suită E2E"] -->|rulează| Journey["Journey"]
    Journey -->|conduce| Browser["Browser"]
    Browser -->|vizitează| Site["Site UI"]
    Browser -.->|UI_API observă| Inspector["Inspector"]
    Inspector -->|alimentează| UiReport["Raport E2E"]
    Components["Componente"] -->|verifică offline| Fixtures["Fixture-uri"]
    Existing["Client existent"] -->|pregătește| Factory
    Existing -->|login + delete| Browser
    ReadOnly["API read-only"] -->|folosește| Factory["Request factory"]
    AccountApi["API cont"] -->|folosește| Factory
    Factory -->|apelează| Api["API live"]
    ReadOnly -->|publică| ApiReport["Raport API"]
    AccountApi -->|publică| ApiReport
```

<details>
<summary><strong>Legendă — alegerea traseului API/UI</strong></summary>

- `UI_API` observă traficul pe care îl produce browserul și îl leagă de
  checkpoint-uri; pregătirea directă a contului nu este atribuită acelor acțiuni;
- `AutoExComponentSuite` verifică modele și adaptoare cu fixture-uri locale,
  fără serviciul public;
- `AutoExApiReadOnlyLiveContractTest` trimite request-uri directe, inclusiv `POST`
  pentru căutare, dar nu creează și nu modifică un cont;
- `AutoExApiLiveSuite` este separat deoarece creează și actualizează un cont
  sintetic, apoi încearcă cleanup-ul;
- rapoartele UI și API au sesiuni și directoare distincte.
Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Suită E2E | AutoExE2eSuite |
| Journey | Purchase journey |
| Browser | ATF Playwright |
| Site UI | Automation Exercise UI |
| Inspector | network inspector |
| Raport E2E | raport E2E partajat |
| Fixture-uri | contracte cu fixture |
| Client existent | Client existent E2E |
| Request factory | request factory |
| API read-only | API read-only live |
| API cont | API live cu cont |
| API live | Automation Exercise API |
| Raport API | raport API Extent |
| login + delete | login și ștergere UI |
| pregătește | pregătește separat |

</details>

| Suprafață | Comportament verificat | Limită / efect |
|---|---|---|
| Model request | `AutoExApiRoute`, `AutoExApiRequestFactory` și `AutoExApiAccount` descriu rutele și request-urile typed; reprezentarea contului redactează datele sensibile | verifică forma request-ului, nu comportamentul serviciului live |
| Contract component | fixture-ul verifică metoda, ruta, query/form, răspuns JSON reprezentativ și exchange-ul raportat | offline; nu certifică serviciul public și nici schema lui completă |
| API live read-only | `AutoExApiReadOnlyLiveContractTest`; `GET` products/brands și `POST` product search | cere `-Datf.autoex.api.readonly.live.enabled=true`; nu creează sau modifică conturi |
| API live cu cont | `AutoExApiLiveSuite`; contracte positive/negative și lifecycle-ul contului sintetic cu cleanup | cere `-Datf.autoex.api.live.enabled=true`; efect extern, opt-in |
| Raport API direct | `AutoExApiContractReportExtension` publică exchange-uri și assertions JSON; implicit `artifacts/reports/api/auto-ex`, override `atf.autoex.api.report-directory`; `@AtfReportPath` publică locația | publisher component verifică artifactul offline, dar nu substituie proba live |
| Traficul E2E `UI_API` | precondiția catalogului este publicată separat de fereastra cauzală | XHR/fetch first-party, inclusiv coșul fără prefix `/api/`; scope și completitudine în inspector |

### Eroare API cu istoric parțial

`AutoExApiFailureEvidence` din main convertește snapshot-ul Core în evidence
Reporting. Extensia JUnit îl cheamă la eșec și păstrează ownership-ul
clasă/suită, diagnosticul și închiderea raportului.

- Un 503 urmat de eroare de transport rămâne o singură operație cu două
  încercări în ordine; a doua are status indisponibil.
- Publicarea nu reexecută request-ul și nu extinde retry-ul API live,
  care păstrează politica single-attempt existentă.
- `AutoExTerminalExecutionComponentTest` verifică adaptorul pe transport
  controlat în Extent/fallback, fără a certifica serviciul public.
- Aserțiunile componente rămân în pasul standard colapsat; bugetul configurat și
  redactarea textului complet înaintea plafonului rămân obligatorii.

Contractul bibliotecii Core consumate ([ghid](../../../lib/README.Core.md)) definește
tipurile request/response; [contractul Reporting](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#schimb-api-și-identitate)
descrie proiecția lor în raport.

### De ce raportul API nu arată ca raportul UI

Ambele suite publică Extent HTML și folosesc setările Extent comune; sesiunea și evidence-ul depind de canal:

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-28px); overflow: visible; } .node rect { rx: 6px; ry: 6px; } .edgeLabel [data-id=\"L_UI_UISession_0\"] foreignObject { transform: translate(24px, -18px); } .edgeLabel [data-id=\"L_Config_UISession_0\"] foreignObject { transform: translate(0px, -18px); } .edgeLabel [data-id=\"L_Config_ApiSession_0\"] foreignObject { transform: translate(0px, -18px); }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    UI[UI suite] -->|partajează| UISession[Sesiune UI]
    UISession -->|publică| UIReport[Un raport Extent]
    API[API live suite] -->|selectează| Classes[Clase API opt-in]
    Classes -->|partajează în suită| ApiSession[Sesiune API]
    ApiSession -->|publică| ApiReports[Un raport Extent]
    Config[Setări comune] -->|configurează| UISession
    Config -->|configurează| ApiSession
```
<details>
<summary><strong>Legendă — sesiuni și evidence</strong></summary>

- sesiunea UI este partajată pe suită și publică evidence-ul browserului;
- suita API declară explicit scope `suite`; clasele active publică exchange-urile
  și aserțiunile JSON într-o singură sesiune, cu ownerii separați;
- o clasă API lansată individual păstrează scope `class` și raport propriu;
- ambele sesiuni citesc setările Reporting comune, dar API nu publică pași UI sau
  capturi de browser.

</details>

- `AutoExRunFactory` deține sesiunea UI; `AutoExApiContractReportExtension`
  deține raportul API direct;
- extensia API obține sesiunea în `BeforeAll` prin `TestRunScope`, finalizează
  faza/scenariul în `AfterEach`, iar Store-ul ownerului închide sesiunea o singură dată;
- read-only, mutativ și ambele păstrează opt-in-uri independente; un eșec într-o clasă
  rămâne în artifactul comun, fără să elimine evidence-ul celeilalte clase;
- agregatorul `AtfReportPathOptIn` include fiecare owner activ; execuțiile succesive
  nu reutilizează sesiunea închisă. `AutoExApiReportScopeComponentTest` probează
  selecțiile, lansarea individuală, failure-ul și izolarea între lansări;
- probele de lifecycle folosesc metadata `COMPONENT` și transport mock declarat;
  nu prezintă răspunsurile controlate ca execuții HTTP live;
- diagnosticul API redactează mesajul integral înaintea plafonului său; limita
  de afișare a aserțiunilor este configurabilă, implicit 240 de caractere;
- calea implicită este `artifacts/reports/api/auto-ex`, iar `@AtfReportPath`
  anunță locația.

Testele cu `@AutoExComponentTest` publică un raport Extent per owner:
clasa individuală are un raport, iar `AutoExComponentSuite` declară explicit
scope `suite` și grupează clasele într-un singur artifact.

- Auditul și scenariul rămân per metodă/invocare parametrizată; sesiunile nu
  se partajează între lansări și fixture-urile Reporting își păstrează artifactele proprii.
- Directorul implicit este `artifacts/reports/component/auto-ex`; override-ul
  `atf.autoex.component.report-directory` acceptă o cale relativă sub reactor,
  prin validarea comună Kit. Factory-ul de raport este în main la consumer.
- `@AtfReportPath` pe o clasă participantă poate activa notificarea unică după
  publicarea sesiunii comune; fără opt-in raportul se generează fără acea notificare.
- `AutoExComponentReportScopeComponentTest` probează metoda, clasa, suita,
  parametrizarea, lansările repetate, paralelismul și failure-urile de lifecycle.

Notificarea locației este independentă de generarea HTML.

| Owner | Politică și publicare |
|---|---|
| Clasă componentă | `@AtfReportPath` explicit; `AutoExExtentTestExtension` conectează evenimentul final, inclusiv FAIL/abort și eșec lifecycle |
| E2E | `@AutoExE2eTest` activează notificarea; declarația directă `@AtfReportPath(AtfReportPath.Policy.DISABLED)` permite opt-out |
| Raport E2E root | `AutoExRunFactory` include fiecare clasă; oricare owner activ cere o singură notificare, independent de ordine și mesaje lifecycle |
| YAML | `reporting.console.enabled: false` suprimă mesajul global |

- `AutoExReportPathComponentTest` probează politica, parametrizările și suita.
- Fixture-urile publicării folosesc directoare unice sub `target`; nu adaugă
  rapoarte de diagnostic lângă artifactul principal al suitei.
- `AutoExE2eReportPathComponentTest` probează resursa reală cu browser pe
  `about:blank`; această verificare nu certifică serviciul public.
- Politica rămâne pe clasa Jupiter la lansarea unei metode în IntelliJ;
  adnotarea pe launcherul `@Suite` nu se propagă claselor selectate.

| Caz | Dovadă în raport |
|---|---|
| Metodă componentă | comparații evaluate prin `AuditedAssertions` sau `RecordedAssertions`, cu operator/nume, sursă unde există, expected, actual și rezultat |
| Lifecycle JUnit | `Component assertions` în faza în care s-au evaluat verificările: `SETUP`, `TEST BODY` ori `TEARDOWN` |
| Timing componentă | badge-ul fazei arată suma callback-urilor executate, măsurată monoton; tooltip-ul separă publicarea snapshot-ului; totalurile nu dublează aserțiunile |
| Business API și E2E | exchange-uri și validări API, respectiv evidence de browser, în nodurile lor proprii |

- Pasul standard este închis inițial; redactarea precede trunchierea, iar
  textele păstrează plafonul implicit de 240 de caractere inclusiv `…`, și după expandare.
- Comparațiile care afișează numai numere ori booleeni au mesaje declarative în
  engleză. `AutoExCheckoutUiGateComponentTest` explică numărul verificărilor,
  ownerul înregistrat și activarea/ordinea checkout-ului, fără schimbarea expected-ului.
- O excepție așteptată produce verificarea așteptării; un FAIL neconsumat nu
  poate rămâne JUnit PASS. Abortul păstrează SKIP și motivul real, fără rânduri inventate.
- Guard-ul respinge un PASS fără verificări evaluate; un eșec anterior primei
  comparații păstrează diagnosticul. Testele unit rămân în afara obligației de raportare.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Test["Test"] -->|verifică| Kit["Audit Kit"]
    Kit -->|transportă| Adapter["Adaptor"]
    Adapter -->|mapează| Report["Assertion report"]
    Scope["Owner"] -->|deține| Run["Audit run"]
    Run -->|împrumută| Report
    Report -->|publică| Step["Assertions"]
```

<details>
<summary><strong>Legendă — auditul componentelor AutoEx</strong></summary>

- Muchiile sunt flux de date și ownership, nu dependențe Maven: Kit nu importă Reporting.
- Un handler JUnit nu poate ascunde o eroare deja capturată de audit. FAIL/SKIP,
  cauza și timing-ul rămân aliniate cu raportul, individual și prin suită.
- Comparațiile PASS nu sunt prezentate drept cauză pentru o excepție ulterioară;
  diagnosticul fără transport nu fabrică request ori durată HTTP.
- Durata fazei include callback-urile moștenite și parametrizate ale invocării;
  achiziția resursei și publicarea sunt excluse. Expandarea păstrează timpul execuției.
- Sumele fazelor/scenariilor nu sunt wall-clock al suitei; zero măsurat rămâne valid.
  Fixture-urile de clasă reușite nu sunt distribuite între scenarii.
- `AssertionAuditRun` închide sesiunea comună la owner; fiecare invocare
  primește de la acel owner bugetul configurat `reporting.assertionMaxDisplayCharacters`,
  înaintea colectării, inclusiv peste implicitul 240. Valoarea efectivă apare în
  `Overview → System`, la `Assertion preview`.
- Fiecare invocare închide numai scenariul său. Două suite au owneri separați
  chiar în același launcher.
- [Kit](../../../lib/README.TestKit.md#scope-și-integrare) deține delegarea,
  colectarea pe invocare și reconcilierea rezultatului; consumerul injectează redacția și configurația.
- [Reporting](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#verdict-și-aserțiuni) deține
  nodul, lifecycle-ul publicării și randările Extent/fallback.
- Metodele moștenite, parametrizarea și lifecycle-ul folosesc aceeași politică;
  scope-ul nu se propagă implicit pe alte thread-uri.
Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Test | Test componentă AutoEx |
| Adaptor | Adaptor AutoEx |
| Assertion report | AssertionAuditReport |
| Owner | Owner class / suite |
| Assertions | Component assertions |
| verifică | verifică integral |
| transportă | rânduri sigure + timing pe faze |
| împrumută | împrumută sesiunea |
| publică | publică colapsat |

</details>

`AutoExComponentPhaseTimingComponentTest` verifică legătura reală cu Kit/Reporting,
callback-urile moștenite, titlurile parametrizate identice și raportul unic,
atât prin suită, cât și la rularea unei metode individuale.

### Confirmarea căutării în catalog

`ProductsPage` cere activarea prin `AutoExCatalogPagePort`; portul nu expune
browserul sau jurnalul API. Runtime-ul main compune `AutoExCatalogSearch`.

- Un singur click nativ deține un răspuns GET în cadrul principal. Originea,
  calea și parametrul de căutare decodificat trebuie să corespundă termenului
  configurat; răspunsul HTTP trebuie să fie 2xx.
- Un document nou, parsat, trebuie să afișeze primul produs configurat, prin
  interogare nativă în bugetul comun original al acțiunii. Schimbările URL-ului
  doar în istoric, DOM-ul învechit și un API JSON sănătos separat nu pot certifica acel click.
- Un mesaj vizibil exact „queue full” sau un răspuns HTTP nereușit produce un
  eșec explicit, fără a consuma bugetul rămas așteptând produsul. Nu există
  repetarea căutării, cerere GET de recuperare sau creștere a timeout-ului.
- `Catalog search response` este o acțiune INFO care conține metoda/statusul/URL-ul
  deținute, numărul navigărilor, poarta așteptată și starea DOM observată.
  Clickul temporizat își păstrează PASS/FAIL; metadatele răspunsului nu inventează
  o aserțiune business.
- Observerul pasiv folosește `UiListenerScope` și se detașează la succes sau eșec.
  Ignoră XHR/subframe-uri și refuză un al doilea request main-frame în scope-ul său.
- `AutoExSearchReadinessComponentTest` păstrează oracolele pentru produs întârziat,
  document înlocuit, query/produs greșit și un singur click la bugetul original de 700 ms.
  `AutoExSearchResponseComponentTest` adaugă regresii pentru HTTP/DOM terminal,
  DOM vechi, API independent și transport eșuat.
- Ambele fixture-uri de browser pregătesc explicit viewportul nativ inițial în
  bugetul de navigare existent de 5 s, înainte de pornirea acțiunii de 700 ms.
  Dimensiunile PNG decodificate, URL-ul fixture-ului și activarea trusted rămân
  comparații auditabile.
- Pregătirea nu acordă timp suplimentar documentului produs de Search; tranziția
  păstrează același deadline al acțiunii. Runner-ul moștenește implicit runtime-ul
  Node selectat de SDK; regulile de configurare și override sunt în
  [siguranța build-ului și execuției](../../../docs/execution/ATF_Build_And_Execution_Safety.md).

Aceeași compoziție este folosită în UI și UI+API. Inspectorul rămâne pasiv;
postcondiția DOM nu inventează un răspuns HTTP și nu rescrie un FAIL deja publicat.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Page["ProductsPage"] -->|cere| Port["Page port"]
    Port -->|deleagă| Search["Search"]
    Search -->|activează| Click["Click unic"]
    Click -->|confirmă| Ready["Confirmare"]
```

<details>
<summary><strong>Legendă — responsabilitățile căutării</strong></summary>

Page object-ul exprimă intenția, runtime-ul deține browserul și semantica
produsului, iar UI execută acțiunea instrumentată. Profilul UI+API observă
aceeași operație; nu implementează altă căutare.
Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Page port | AutoExCatalogPagePort |
| Search | AutoExCatalogSearch |
| Click unic | Pointer strict |
| Confirmare | Owned GET 2xx + exact query + fresh DOM + configured first product |
| cere | cere prin port |
| deleagă | deleagă în main |
| activează | activează o dată |
| confirmă | confirmă în bugetul rămas |

</details>

### Boundary-ul cauzal pentru `UI_API`

Diagrama comună pentru captură, baseline și publicare este în
[arhitectura ATF](../../../docs/architecture/ATF_Architecture.md#capturarea-și-selecția-traficului-ui).

- `AutoExCatalogApiPrecondition` execută și publică o singură precondiție
  `GET /api/productsList` înainte să marcheze baseline-ul traficului browserului.
- Inspectorul agregă numai schimburile observate după baseline. Precondiția
  rămâne în checkpoint-ul ei de precondiție; nu este numărată din nou ca trafic UI/API
  cauzal.
- Politica implicită selectează XHR/FETCH first-party înainte de buget și body
  capture. `includingOtherRequests()` adaugă cererile first-party care nu sunt
  clasificate drept documente, XHR/FETCH sau asset-uri statice; body-ul `OTHER`
  rămâne exclus. XHR-ul real `GET /add_to_cart/1`, inclusiv răspunsul `text/html`,
  rămâne în checkpoint; selecția nu presupune prefixul `/api/`.
- Validarea API folosește exclusiv `UiApiValidationEvidence`, același contract
  ca Shop. Precondiția catalogului își publică checks sub exchange-ul propriu,
  nu în `UI validation`; verdictul UI nu este copiat pe request-uri.
- `apiCheckpoint` leagă assertions de exchange-ul GET selectat prin secvența
  capturii, metoda și calea. Un POST vecin sau un al doilea GET pe aceeași cale
  nu primește comparația; dacă exchange-ul selectat nu este capturat unic,
  raportul publică un check de corelare eșuat în validarea API.
- În Extent, pasul AutoEx conține un nod colapsabil `API validation`, iar GET-ul
  selectat are propriul grup colapsabil `API assertions`. Componenta
  [AutoExRuntimeBoundaryComponentTest](../../src/test/java/atf/autoex/tests/component/lifecycle/AutoExRuntimeBoundaryComponentTest.java)
  verifică ownership-ul, cardinalitatea și absența unui exchange sintetic.
  [AutoExCatalogReportPresentationE2eTest](../../src/test/java/atf/autoex/tests/e2e/reporting/AutoExCatalogReportPresentationE2eTest.java)
  deschide HTML-ul local în Playwright și verifică expandarea assertions și a
  requestului selectat.
- Numărul pașilor UI nu este un oracol pentru numărul de request-uri observate.
  `@AutoExNetworkDocuments({"/"})` selectează toate rutele DOCUMENT first-party
  pentru un profil UI+API, fără a activa documentele global pentru profilurile
  UI-only. Aceste profile păstrează separat setup-ul API de traficul browserului
  cauzal și publică doar observațiile reținute în fereastra fiecărui checkpoint.
- `UI_API` așteaptă pasiv, cu timeout bounded, schimbul GET XHR/FETCH exact
  pornit de click-ul unic pentru produs. Statusul 2xx, refuzul HTTP și
  `requestFailed` sunt atașate la checkpoint-ul `CART_ADD`; absența unui schimb
  în fereastra bounded este raportată ca lipsă de observație, niciodată ca 503.
- După 2xx, confirmarea vizibilă „Added!” este așteptată. Dacă transportul a
  eșuat ori nu s-a stabilizat, starea modalului este citită fără așteptare;
  absența confirmării este corelată cu verdictul transportului, iar un modal de
  succes prezentat după refuz rămâne contradicție UI/API. Timeout-ul modalului
  după 2xx este publicat în același checkpoint. Niciun caz nu reexecută click-ul
  sau request-ul pentru raport.
- Resursele statice și host-urile terțe rămân excluse. `Capture coverage` expune
  scope-ul, accepted/retained/excluded/dropped, plafonul și separarea setup/causal;
  capturarea este completă numai în acest scope, nu pentru tot traficul posibil
  al browserului. Un download cu răspuns 2xx și `Content-Disposition: attachment`
  poate raporta `requestfailed` cu `ERR_ABORTED` după ce serverul a trimis răspunsul;
  inspectorul păstrează statusul și headerele HTTP fără să citească bytes descărcați.
- Când există schimburi cauzale, acestea rămân legate de fereastra și
  checkpoint-ul observat; căutarea UI navighează la `/products?search=...` și
  nu este confundată cu endpoint-ul direct `POST /api/searchProduct`.

| YAML: `automationExercise.browser.networkInspection` | Implicit | Efect |
|---|---|---|
| `includeDocuments` | `false` | `true` include navigări/formulare, inclusiv checkout/payment; nu le numește automat API |
| `maxObservations` | `256` | plafon pentru traficul selectat; overflow-ul rămâne vizibil |
| `maxBodyPreviewCharacters` | `12000` | limita capturii; limita mai mică de afișare Reporting se aplică separat |

- Profilul UI-only păstrează inspectorul dezactivat; `UI_API` activează aceeași
  configurație validată, fără să-i înlocuiască limitele.
- Selecția adnotată adaugă rutele DOCUMENT declarate și păstrează XHR/FETCH/OTHER
  first-party pentru origin; asset-urile statice și terțe rămân excluse.
- Body-urile răspunsurilor DOCUMENT și OTHER nu sunt citite. Metoda, ruta, statusul,
  headerele și clasificarea auth rămân disponibile; request-urile form-urlencoded
  păstrează body-ul, cu parolele și tokenul CSRF mascate. Răspunsurile attachment cu
  `ERR_ABORTED` după un HTTP 2xx sunt înregistrate ca răspunsuri HTTP, fără bytes.
- Body-urile XHR/FETCH rămân disponibile în limita configurată. Headerele,
  autentificarea și proveniența observate sunt adaptate typed către Reporting.
- Capturile terminale pot publica și exchange-urile finale.
- În `POST /payment`, valorile sintetice `card_number` și `cvc` ale fixture-ului
  demo rămân vizibile în body/cURL, conform politicii acceptate pentru această
  probă; acțiunile UI păstrează mascarea existentă.

Probele de selecție, buget și cursor aparțin adaptorului local `atf-ui`.
Biblioteca Reporting selectată furnizează prezentarea și snapshot-urile; AutoEx
verifică local YAML-ul, ruta reală a coșului, precondiția catalogului și journey-ul business.

- `awaitCartExchange` așteaptă pasiv un GET XHR/FETCH pentru calea exactă a
  produsului. Query-ul de cantitate nu intră în egalitatea căii; produsul
  prefixat, altă metodă sau un document nu corespund.
- `cartAddCheckpoint` leagă acel status sau `requestFailed` de confirmarea UI în
  aceeași acțiune. Lipsa schimbului la expirarea așteptării rămâne explicit
  „neobservată”; nu se deduce un status HTTP și nu se repetă click-ul.

#### Profile UI+API și acoperirea Network Inspector

Izolarea adaptorului este verificată de [proba de componentă cu browser real](../../src/test/java/atf/autoex/tests/component/reporting/AutoExEvidenceProfileIsolationComponentTest.java).
Un GET loopback răspunde 500 pentru failure și 200 pentru scenariul următor;
extensia E2E reală păstrează cauza, captura și un HTML per lansare.

Markerii verdictului se verifică în markup, fără scripturi/stiluri, conform
[regulii comune a probelor](../../../docs/execution/ATF_Testing_Guide.md#auditul-componentelor-consumerilor).
Prezența selectorului FAIL în runtime nu substituie dovada publicată.

| Probă | Contract și limită |
|---|---|
| failure individual UI și UI_API | rezultatul original rămâne FAIL; UI_API publică inspectorul, UI nu îl moștenește |
| failure → succes în profil opus, ambele ordini | browser/context și localStorage proaspete; System agregă configurațiile efective, fără contaminarea verdictului |
| contor HTTP independent | un GET observat per invocare, fără retransmisia operației eșuate |
| suite business live | conturile, comenzile și factura se verifică separat; loopback-ul nu certifică disponibilitatea ori stabilitatea site-ului public |

- `AutoExE2eSuite` include variante UI+API pentru Account, Cart, Existing
  customer și Purchase; acestea selectează documentele first-party cu
  `@AutoExNetworkDocuments({"/"})`.
- Profilele UI+API păstrează capturarea XHR/FETCH și includ request-urile
  first-party OTHER fără body.
- Variantele UI-only nu pornesc Network Inspector; asset-urile statice și
  host-urile terțe sunt excluse explicit.

| Poveste / prezentare | Intrare comună | Diferența dintre profile |
|---|---|---|
| Account UI și UI+API | `AutoExAccountJourney.registersAndDeletesOwnAccount` | canalul adaugă observațiile browserului în UI+API |
| Cart UI și UI+API | aceleași două metode `AutoExCartJourney` | canalul adaugă observațiile browserului în UI+API |
| Purchase UI, UI+API și final screenshot | `AutoExPurchaseJourney.execute` | canalul sau politica de screenshot schimbă evidence-ul, nu acțiunile business |
| Existing customer UI+API | `AutoExExistingCustomerUiApiE2eTest` | precondiția API creează clientul existent; nu este echivalentă cu înregistrarea UI |

Wrapper-ele E2E aleg canalul și evidence-ul; journey-urile comune de Account,
Cart și Purchase păstrează același traseu business. Scenariul Existing customer
rămâne separat deoarece începe cu o identitate creată prin API.

Completitudinea capturii se interpretează în scope-ul declarat și cu contoarele
efective ale execuției. `OTHER` nu promite captură globală: se aplică limita
first-party și bugetele configurate; un run reușit nu dovedește echivalența tuturor profilelor.

### Acceptanța failure-urilor business

[AutoExBusinessFailureAcceptance](../../src/test/java/atf/autoex/tests/e2e/failures/AutoExBusinessFailureAcceptance.java)
este o intrare CLI explicită, cu fixture-uri JUnit E2E nested. Nu face parte din
gate-ul canonic și nu transformă intenționat suitele business în suite roșii.

| Punct | Observație alterată în fixture | Expected și cleanup reale |
|---|---|---|
| Account | numele citit după înregistrare | identitatea sintetică independentă; ștergere numai după reconfirmarea ownerului |
| Cart | cantitatea citită după relogare | cantitatea configurată; un singur add și aceeași identitate de cont |
| Purchase | heading-ul comenzii după plată | confirmarea business existentă; un singur payment și cleanup al contului deținut |

Modurile `individual`, `suite` și `all` cer separat
`-Datf.business.failures.live.enabled=true` și `-Datf.autoex.e2e.enabled=true`.
Flagurile API read-only/mutativ aparțin suitelor API directe; nu sunt un al
treilea gate al acestui CLI. Request-ul API explicit al journey-ului folosește
politica programatică `ApiTransportPolicy.explicitLive()` din `AutoExLiveApi`.
`-Datf.business.probe.root=<reactor TMP>` fixează directorul dovezilor; un caz
individual poate fi selectat prin `-Datf.business.probe.case=AccountUi` sau
`AccountApi`, `CartUi`, `CartApi`, `PurchaseUi`, `PurchaseApi`.

- Fiecare fault UI/UI_API păstrează FAIL în JUnit și Extent; CLI-ul acceptă
  numai cauza exactă a checkpoint-ului, mutațiile numărate și cleanup-ul confirmat.
- Individual, fault-ul este urmat de aceeași poveste sănătoasă în profil opus.
  Suita fixture păstrează browser proaspăt per invocare și un singur HTML comun.
- Captura originală conține marcajul vizual al fixture-ului înaintea cleanup-ului.
  Restaurarea DOM precede callback-ul original de ștergere, fără navigare proprie.
- Contorul creării separă formularul complet de submit-ul inițial nume/email,
  deși ambele folosesc `POST /signup`. Ștergerea cere exact o navigare GET DOCUMENT;
  evenimentele suplimentare OTHER rămân diagnostice distincte, fără verdict de replay inventat.
- Rezultatul acceptanței nu măsoară stabilitatea în multe repetări și nu
  autorizează automat eliminarea selecțiilor business protejate.

CLI-ul verifică fiecare invocare în Tests/Fails/Overview: owner și scenariu
exacte, fază, verdict, checkpoint, cauza originală și captura cu marcaj cromatic
propriu. `UiCheckpointFailure` păstrează comparația deja publicată; proba cere
o captură originală, inclusiv la failure-ul final al coșului gol. Vecinul sănătos
nu moștenește cauza ori evidence-ul FAIL.

Oracolul degradează numai DOM-ul raportului încărcat în browserul de audit:
elimină o captură, o reasociază, schimbă verdictul, elimină cauza și introduce
o cauză străină în vecinul sănătos. Fiecare refuz indică invocarea și câmpul;
artifactul salvat și aplicația nu se modifică. HTML-ul este servit printr-o
rută interceptată local, fără limita căii Windows și fără request extern.

`artifact-expectations.json` este scris din observațiile execuției înaintea
verificării HTML. Modul `audit <artifact-expectations.json>` reverifică acel
raport și mutanții fără opt-in live, cont nou sau replay. Lansarea și colectarea
neutre folosesc [ScopedAcceptanceRun](../../../lib/README.TestKit.md#scope-și-integrare);
launcherul, politica contului și oracolul AutoEx rămân în test scope la consumer.
Auditul TAB și componentele locale rămân dovezi distincte.

Componentele locale verifică numai injecția și restaurarea fără serviciu public.
Fixture-ul de browser rămâne în suportul testelor; portul journey-ului este în main.

### Pregătirea clientului existent

`AutoExCustomerApiSetup` creează o singură identitate sintetică prin API-ul
public, înainte de Home/login UI. `AutoExLiveApi` furnizează transportul LIVE
comun cu suitele API, cu o singură încercare; nu există retry de creare ascuns.
Setup-ul folosește exact același origin configurat ca browserul.

- `AccountPage.trackDisposableAccountCreation` armează cleanup-ul înainte de
  request, inclusiv pentru rezultatul de creare incert; cleanup-ul păstrează
  verificarea identității și refuzul replay-ului unei ștergeri deja începute.
- `GIVEN` este un checkpoint API-only: HTTP 200, JSON `responseCode: 201` și
  mesajul sunt verificate sub exchange-ul real; nu publică validare UI sau
  un disclosure `Setup evidence` fără checks.
- Parola form-encoded este redactată de Reporting. Body-ul este form-urlencoded,
  conform API-ului public, nu convertit artificial în JSON; răspunsul JSON este
  validat independent de headerul MIME primit.
- Baseline-ul inspectorului este marcat după setup. Login și Delete account
  sunt request-uri DOCUMENT, nu endpoint-uri `/api/*` sau XHR/FETCH. Clasa
  declară `@AutoExNetworkDocuments({"/login", "/delete_account"})`, astfel
  raportul le leagă de checkpoint-urile de login și ștergere; pagina Home,
  asset-urile și celelalte documente rămân excluse. Răspunsurile HTML nu sunt
  citite. Login-ul form-urlencoded păstrează parola și `csrfmiddlewaretoken`
  redactate. `POST /api/createAccount` rămâne schimbul API explicit din GIVEN,
  separat de baseline-ul traficului browserului și de summary-ul cauzal.
- Confirmarea UI cere identitatea exactă, ruta de ștergere, heading-ul dedicat
  și un singur request; succesul API de creare nu certifică ștergerea UI.

### Acoperirea celor 14 cazuri publicate în API List

`AutoExApiContractComponentTest` modelează offline cazurile de mai jos. Valorile
din coloana a treia sunt câmpul JSON `responseCode` publicat de API List, nu
statusul HTTP al transportului. Componenta verifică aceste două dimensiuni
separat și folosește corpuri fixture; tabelul nu este dovadă a serviciului live.

| Caz | Request / condiție | `responseCode` publicat | Efect / izolare |
|---|---|---:|---|
| API 1 | `GET /api/productsList` | 200 | read-only |
| API 2 | `POST /api/productsList` | 405 | metodă neacceptată |
| API 3 | `GET /api/brandsList` | 200 | read-only |
| API 4 | `PUT /api/brandsList` | 405 | metodă neacceptată |
| API 5 | `POST /api/searchProduct`, `search_product` prezent | 200 | căutare fără mutație |
| API 6 | `POST /api/searchProduct`, parametru lipsă | 400 | validare input |
| API 7 | `POST /api/verifyLogin`, credențiale valide | 200 | cont sintetic creat de test |
| API 8 | `POST /api/verifyLogin`, email lipsă | 400 | validare input |
| API 9 | `DELETE /api/verifyLogin` | 405 | metodă neacceptată |
| API 10 | `POST /api/verifyLogin`, credențiale invalide | 404 | folosește contul sintetic al testului |
| API 11 | `POST /api/createAccount` | 201 | creează un cont sintetic unic |
| API 12 | `DELETE /api/deleteAccount` | 200 | cleanup numai pentru contul testului |
| API 13 | `PUT /api/updateAccount` | 200 | actualizează numai contul testului |
| API 14 | `GET /api/getUserDetailByEmail` | 200 | citește identitatea sintetică a testului |

- API 11 armează cleanup-ul înaintea încercării de creare; API 7, 13 și 14
  folosesc aceeași identitate sintetică în suita live mutabilă.
- Testele componente nu creează conturi și nu accesează serviciul public.
- `responseCode` din API List este un rezultat JSON al aplicației, nu statusul
  HTTP. Suitele live asertează separat ambele valori.
- Serviciul observat a răspuns cu HTTP 200 și pentru rezultate precum
  `responseCode: 405` sau `201`. Este comportamentul probat în execuția curentă,
  nu o garanție permanentă; rerulează suitele live după schimbări upstream.
- `AutoExApiLiveContractTest` armează `AutoExApiAccountCleanup` înainte de
  încercarea de create; scope-ul încearcă ștergerea și la eșec. Proba componentă
  verifică nearmarea, cleanup-ul după failure și păstrarea cauzei inițiale când
  ștergerea eșuează; suita live confirmă cleanup-ul după succes.
- Păstrează `Content-Type` ca header de transport în evidence și validează body-ul
  JSON independent. Upstream-ul observat returnează uneori JSON valid cu
  `text/html; charset=utf-8`; nu impune `application/json` până când contractul
  public nu îl cere explicit.

Precondiția E2E citește `/api/productsList` și este publicată în checkpoint-ul
propriu. După acel checkpoint, journey-ul marchează baseline-ul; căutarea din
pagina UI folosește `/products?search=...`, nu endpoint-ul direct
`POST /api/searchProduct`. Astfel raportul nu amestecă setup-ul API cu traficul
cauzal al interacțiunilor browserului.


</details>

### Credentiale în aserțiunile componente API

Oracolul formularului compară integral map-urile originale, inclusiv valoarea,
prezența și casing-ul cheii `password`. Raportul primește proiecția câmpurilor
nesensibile și rezultatul boolean al egalității complete; nu primește parola
fixture-ului, nici când comparația eșuează.

[AutoExApiContractComponentTest](../../src/test/java/atf/autoex/tests/component/api/AutoExApiContractComponentTest.java)
păstrează round-trip-ul pentru caractere rezervate și Unicode. Negativele
refuză mismatch-ul, câmpul lipsă, câmpul gol neașteptat și cheia cu casing greșit;
diagnosticul JUnit și pasul standard colapsabil rămân fără credentiale brute.

## Politica BE a catalogului

`automationExercise.browser.recovery` este OFF implicit, cu allowlist gol și captură pasivă OFF.
Operația semantică inițială este numai `catalog-readiness`, mapată de
`AutoExBackendRecovery` din main la GET `/api/productsList`.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Yaml["YAML + adnotare"] -->|restrânge| Adapter["Adaptor"]
    Adapter -->|clasifică| Scope["Scope UI"]
    Scope -->|publică| Evidence["Decizie INFO"]
```

<details>
<summary><strong>Legendă — opt-in și folosire explicită</strong></summary>

- Blocul recovery aparține browserului AutoEx; politica storeAvailability rămâne separată.
- Extensia JUnit aplică `AtfUiRecoveryResolver` înaintea resurselor.
  Adnotarea poate restrânge, fără a activa YAML OFF sau a adăuga rute.
- `run.backendRecovery()` oferă controllerul;
  `begin(CATALOG_READINESS)` precedă acțiunea unică, apoi `await` primește numai
  o probă DOM read-only. Deschiderea run-ului nu introduce retry în journey-uri.
- Scope-ul și listener-ele se închid înaintea browserului, inclusiv pe eșec.
  Nu sunt reluate signup, cont, coș, checkout, payment sau cleanup.
- Semnalul BE este metadata-only, independent de prezentarea UI/UI_API;
  UI-only nu activează apeluri API suplimentare sau precondiții API.
- Deciziile publicate sunt INFO: politică, sursă, buget, încercare, motiv,
  receipt și timpi separați. Un FAIL deja publicat nu devine PASS.
Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Adaptor | Adaptor AutoEx din main |
| Scope UI | Scope UI înaintea acțiunii |
| Decizie INFO | Observații INFO în secvența UI |
| clasifică | clasifică citirea |
| publică | înregistrează decizia |

</details>

<details>
<summary><strong>Exemplu de bloc recovery și verificare</strong></summary>

Exemplul se inserează la `automationExercise.browser.recovery`, fără schimbarea engine-ului.
Valorile de mai jos sunt un opt-in explicit pentru catalog în documentul curent.

```yaml
recovery:
  enabled: true
  profile: read-only
  operations: [catalog-readiness]
  maxAttempts: 4
  totalTimeout: PT5S
  backoff: PT0.1S
  captureBackendSignals: true
```

`AutoExBackendRecoveryComponentTest` verifică încărcarea, restricția adnotării,
catalogul întârziat, epuizarea și captura lipsă. Scrierile prin GET și operațiile
necunoscute sunt refuzate înaintea browserului.

Aserțiunile acestor componente rămân în pasul standard `Component assertions`,
colapsat implicit, cu redactare înaintea plafonului configurat de 240 de
caractere. Ownerul consumerului
[AutoExRecoveryReportObservation](../../src/test/java/atf/autoex/tests/support/reporting/AutoExRecoveryReportObservation.java)
proiectează fiecare `UiRecoveryTrace` tipizat lângă înregistrarea sa INFO.
`Operation` afișează `catalog-readiness`; `Event` afișează separat
`Backend observation #N`. Decizia, motivul, semnalul, cele trei valori
`Duration` măsurate, politica și rezultatul INFO rămân în ordinea încercărilor.
Timpii folosesc valorile tipizate și nu sunt parsați din textul acțiunii.

`AutoExExtentTestExtension` publică observația prin fazele Test Kit K3 și
Reporting J26. În raportul component randat, `TEST BODY` conține pașii
expandabili separați `Component assertions` și trace-ul INFO. Aserțiunile
normale, verdictul și numărul testelor rămân intacte. Proba Playwright sintetică verifică
ținta tabelului de acțiuni și disclosure-ul local colapsat. Testul opt-in
`AutoExRecoveryActualReportAcceptanceTest` deschide un raport real al suitei,
extinde rezultatul component și `TEST BODY`, extinde pasul standard de
aserțiuni și verifică independent disclosure-ul recovery după `Expand all
nodes`. Verifică urmele complete recovered și exhausted, operația semantică,
eticheta evenimentului, timpii ISO-8601, rezultatul INFO și redactarea body/URL.
Salvează o captură a viewport-ului sub `target`. Contractul este în
[AutoExRecoveryActualReportAcceptanceTest](../../src/test/java/atf/autoex/tests/component/recovery/AutoExRecoveryActualReportAcceptanceTest.java).

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Trace["Trasă și<br/>acțiune INFO"] -->|proiectează| Projection["Proiecție<br/>recovery"]
    Projection -->|publică| Phase["Adaptor ciclu<br/>de viață"]
    Assertions["Component<br/>assertions"] -->|se alătură| Phase
    Phase -->|randează| Html["Reporting J26<br/>· HTML Extent"]
    Acceptance["Acceptanță<br/>în browser"] -->|deschide| Html
```
<details>
<summary><strong>Legendă — fluxul raportului recovery</strong></summary>

Consumerul proiectează local încercările tipizate; K3 publică pașii separați ai
aserțiunilor și trace-ului în `TEST BODY`, Reporting randează HTML-ul, iar
acceptanța opt-in deschide artefactul.

</details>

Generează raportul suitei și rulează acceptanța raportului real în două zone de
staging proaspete, conform [procedurii de build](../../../docs/execution/ATF_Build_And_Execution_Safety.md):

```powershell
mvn -B -ntp -pl atf-test-auto-ex -am "-Dtest=AutoExBackendRecoveryComponentTest" "-Datf.autoex.component.report-directory=target/recovery-suite-report" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-auto-ex -am "-Dtest=AutoExRecoveryActualReportAcceptanceTest" "-Datf.autoex.recovery.actual-report=<configured-report-file>" "-Datf.autoex.component.report-directory=target/recovery-report-acceptance" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Acceptanța este inactivă dacă `atf.autoex.recovery.actual-report` nu este
setată. Verificarea folosește un raport component generat de Maven; nu afirmă
verificarea unui raport lansat din IntelliJ sau acceptanța E2E pe site-ul public.

</details>

Deadline-ul, refuzurile și limitele sunt în [UI](../../../atf-ui/README.md#recuperare-be-prin-observație-pasivă).
