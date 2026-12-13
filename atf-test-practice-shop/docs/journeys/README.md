# Shop — Parcursuri și sincronizare

## Pe scurt

Tranziții de pagină, ciclul contului, observații cauzale și condiții de business.

[Prezentarea modulului](../../README.md) · [Indexul documentației](../README.md)

## Traseul de achiziție

<details>
<summary><strong>Detalii — traseul de achiziție</strong></summary>

Journey-ul guest folosește produsul și datele declarate în YAML:

```text
catalog → product → cart → guest checkout → billing → payment → confirmation
```

`ShopPurchaseFlow` compune ecranele și checkpoint-urile. Testul E2E afirmă
rezultatul observat; nu duplică selectorii, request factory-ul sau lifecycle-ul
raportului.

### Gate-uri de checkout

`ShopCheckoutFlow` coordonează fazele fără Playwright; adaptorul Shop deține
citirile UI și API evidence.

```text
observe screen → publish checkpoint → PASS gate → grouped transition
                                      └─ FAIL → stop before next transition
payment check → PASS gate → explicit Confirm → order confirmation + INV number
```

`ShopCheckoutFlowComponentTest`, `ShopPurchaseCheckpointPublisherTest` și
`ShopPurchaseStageInputsComponentTest` probează ordinea, gate-ul, propagarea
erorilor și granițele stage-urilor fără browser.

- `ShopPurchaseCheckpointPublisher` construiește și publică checkpoint-urile.
- `ShopConfiguration.CatalogSelection` și `ShopCheckoutConfiguration` furnizează
  datele strict necesare fiecărui stage; Home/Product/Cart primesc URI, nume și
  cantitate, iar Login/Registration primesc URI-ul rezolvat la composition root,
  nu configurația globală. `ShopCatalogFlow` consumă aceeași proiecție Catalog.
- Contextul per journey oferă intrări imutabile separate; checkout-ul nu primește
  validatorul de home.
- Coordinatorul păstrează gate-ul PASS/FAIL, separat de observația UI/API.
- `POST /payment/check` verifică metoda demo. Confirmarea explicită plasează comanda.
- Checkpoint-ul `THEN` leagă mesajul de confirmare de numărul `INV-`; profilul `UI_API`
  corelează răspunsul API cu numărul afișat.

### Încărcarea inițială a catalogului

Journey-ul proiectează către `CatalogInputs` numai endpointul colecției din
configurația API. `ShopHomePage.open(homeUrl, catalogEndpoint)` leagă explicit
această citire de `ShopCatalogReadiness`; overload-ul de compatibilitate cu un
singur URI păstrează așteptarea nativă existentă.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Read["Citire catalog"] -->|tranzitoriu confirmat| Refresh["Un GET home"]
    Read -->|2xx| Dom["Verificare DOM"]
    Refresh -->|același deadline| Dom
    Read -->|refuz sau epuizare| Fail["FAIL"]
    Dom -->|produs vizibil| Next["Gate-uri catalog"]
    Dom -->|absent la termen| Fail
```

<details>
<summary><strong>Legendă — citire repetată bounded și dovadă originală</strong></summary>

- `Await visible` păstrează bugetul configurat de 20 s pentru grilă: pauza `Retry-After`, GET-ul documentului și observația finală consumă același rest. Navigarea inițială și așteptarea search-ului își păstrează contractele existente.
- Numai răspunsul cererii curente, din frame-ul principal și de la endpointul exact `/products`, poate autoriza o reîncărcare. Sunt eligibile 429/502/503/504 și resetarea/închiderea conexiunii, schimbarea rețelei ori timeout-ul de transport confirmate de Chromium.
- Un răspuns absent sau o eroare necunoscută nu autorizează retry.
- Reîncărcarea este un GET al paginii home. Aplicația reface citirea sa nativă `GET`/`QUERY`, cu metoda și corpul originale; nu se trimite un GET API substitut.
- Nu se reiau search-ul business, clickul produsului, coșul, checkout-ul sau comanda.
- HTTP 200 nu înlocuiește produsul vizibil. Un refuz permanent, a doua eroare, `Retry-After` peste buget sau alt document opresc încărcarea.
- Un reload extern la același URL este tot alt document; scope-ul nu poate primi un nou deadline.
- `Catalog response`, `Retry catalog home GET` și diagnosticul terminal sunt observații INFO. Verdictul final aparține verificării DOM; cauza și FAIL-ul original sunt păstrate.

</details>

<details>
<summary><strong>Detalii — citire repetată bounded și dovadă originală</strong></summary>

- Diagnosticul include URL, document, număr de produse, cereri observate și ultimul răspuns, fără corpul ori headerele de autentificare. Fără răspuns HTTP, statusul este `unavailable`, separat de eroarea de transport.

- Listener-ele se închid înainte de gate-urile de business. Acest protocol explicit al încărcării home este separat de controllerul BE pasiv de mai jos; nu îi schimbă alegerea explicită și nu activează reluări generale ale testului ori un client API în rularea doar UI.

- `ShopCatalogReadinessComponentTest` verifică GET și QUERY pe HTTP loopback real: succes întârziat, 503→200, conexiune resetată, epuizare, 200 fără produse, 403, `Retry-After`, buget comun, document înlocuit și rute/metode neeligibile. Comparațiile folosesc pasul standard `Component assertions`, colapsat implicit, cu bugetul configurat, implicit 240.

- Fixture-ul artificial și serverul deținute de probă rămân în test.

- Verificarea live compară aceeași clasă individual și prin `ShopE2eSuite` filtrată, cu un singur HTML pe lansare. Un PASS eșantionat nu demonstrează disponibilitate continuă și nu atribuie retrospectiv incidentul vechi unui 503; acel artifact nu conținea clasificarea necesară.

- Noile diagnostice permit această distincție la owner, fără creșterea timeout-ului sau verdict PASS fabricat.

</details>

### Gate-urile catalogului

`ShopCatalogPurchaseFlow` coordonează home, filters, product grid și produsul
selectat printr-un port semantic. Adaptorul per journey
`ShopCatalogPurchaseStage` citește browserul folosind `CatalogInputs` imutabil;
coordinatorul publică fiecare `ShopPurchaseCheckpoint` înaintea gate-ului și
permite add-to-cart numai după toate cele patru verdicte PASS.

Checkout primește `CheckoutInputs`, inclusiv endpoint-ul lookup-ului de adresă,
fără `ShopConfiguration`, `CatalogSelection` ori `ShopHomeScreenValidator`.
[Proba capabilităților](../../src/test/atf/shop/flow/ShopPurchaseStageInputsComponentTest.java)
verifică setul de intrări și tipurile interzise, independent de ordinea reflecției.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Inputs["Inputs"] -->|alimentează| UI["Catalog stage"]
    Flow["Catalog flow"] -->|cere ecranul| UI
    UI -->|returnează| Checkpoint["Checkpoint"]
    Checkpoint -->|publică| Report["Observer"]
    Report -->|publicat| Gate{"Verdict"}
    Gate -->|PASS| Next["Tranziție"]
    Gate -->|FAIL| Stop["Stop"]
```

<details>
<summary><strong>Legendă — observație, publicare și tranziție</strong></summary>

- `ShopCatalogPurchaseFlowComponentTest` verifică fiecare ecran cu valoare greșită sau absentă, timeout și eșec de publicare: fără retry, add-to-cart ori o observație următoare după eroare. Checkpoint-ul păstrează separat UI și API; validatorii, așteptările din configurație și ordinea traficului nu se reconstruiesc în coordinator.
- Un timeout înaintea observației nu inventează un checkpoint cu date inexistente. Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Inputs | CatalogInputs · selecție + capabilități |
| Catalog stage | Catalog stage · observații UI/API |
| Checkpoint | checkpoint imutabil |
| Observer | observer raport |
| Tranziție | următorul ecran / add |
| Stop | oprire înaintea mutației |
| publicat | publicare reușită |

</details>
### Contracte de ecran și locatori

`ShopScreen` stabilește identitățile semantice, iar `@ShopPageContract` leagă
page objects de rute și controale obligatorii. Ecranele de checkout au rute
identice în aplicație; diferența dintre cart, guest identity, billing, payment
și confirmation este dată de contractul observat, nu de URL.

| Ecran | Rută UI | Contract observat |
|---|---|---|
| `HOME` | `/` | navigare, banner, filtre, grilă, paginare și footer |
| `PRODUCT` | `/product/*` | produs, preț, descriere, cantitate și add-to-cart |
| `CART` | `/checkout` | produsul selectat, cantitate și continuarea checkout-ului |
| `GUEST_CHECKOUT` / `BILLING` | `/checkout` | identitate guest, adresă și continuarea formularului |
| `AUTHENTICATED_CHECKOUT` | `/checkout` | acțiunea de continuare pentru sesiunea autentificată |
| `PAYMENT` / `CONFIRMATION` | `/checkout` | metoda demo, verificarea plății și confirmarea comenzii |
| `LOGIN` / `ACCOUNT` / `REGISTRATION` | `/auth/login`, `/account`, `/auth/register` | controale de autentificare, identitatea contului și formularul de înregistrare |

`ShopLocators` este ownerul selectorilor folosiți de page objects. Pentru
catalog, `ShopProductSelector` identifică produsul după numele complet, în
cardul lui, și escape-uiește valoarea dinamică; astfel testul nu depinde de ID-ul
rotativ al produsului sau de potrivire parțială. Hook-urile stabile (`data-test`,
`id`, `name`, `href`) sunt preferate claselor vizuale sau selectorilor ambigui;
convenția CSS generică este în [`atf-ui`](../../../atf-ui/README.md).

### Vocabularul Gherkin și cardinalitatea journey-ului

`ShopPurchaseTraceStep` este dicționarul local al propozițiilor statice. El nu
ține produsul, cantitatea, URL-ul ori exchange-urile în enum; acestea sunt
observații/evidence runtime. Pentru guest, vocabularul publicat este:

| Ordine | Keyword | Checkpoint |
|---:|---|---|
| 1 | `GIVEN` | catalog home |
| 2–4 | `AND` | filtre, product grid și product page |
| 5 | `WHEN` | cart-ul conține produsul și cantitatea configurată |
| 6–9 | `AND` | guest checkout, billing, payment method și payment check |
| 10 | `THEN` | confirmarea comenzii |

Detaliile care definesc contractul consumerului sunt:

- `SETUP` pentru autentificare rămâne în afara celor zece checkpoint-uri guest;
- ramura autentificată folosește `AUTHENTICATED_CHECKOUT` în loc de guest checkout;
- `ShopPurchaseTraceStepTest` protejează vocabularul, iar
  `ShopPurchaseCheckpoint` separă aserțiunile UI de `UiApiValidationEvidence`;
- când există ambele dovezi, ele apar sub aceeași propoziție Gherkin, fără un al
  doilea pas cu titlu duplicat.

Forma vizuală generică este în
[contractul Reporting](../../../docs/reporting/ATF_Reporting_Contract.md#dovezile-unei-cereri).

</details>

## Variantele E2E

<details>
<summary><strong>Detalii — variantele e2e</strong></summary>

`ShopE2eSuite` declară prin `@ConfigurationParameter` scope-ul `suite`,
ordonarea engine-ului Jupiter prin `ClassOrderer.OrderAnnotation` și dezactivarea
paralelismului. Clasele rulează în ordinea `@Order` de mai jos. Rularea suitei
creează efecte externe în demo-ul Practice Shop; folosește testele component
pentru variații care nu au nevoie de browser sau de server.

| Ordine | Clasă | Contract specific |
|---:|---|---|
| 1 | `ShopNewAccountPurchaseE2eTest` | înregistrează un cont sintetic și confirmă login-ul în `SETUP`, apoi finalizează achiziția autentificată |
| 2 | `ShopAuthenticatedPurchaseE2eTest` | login cu un cont existent în `SETUP`, apoi achiziție autentificată; în suită reutilizează contul creat la pasul 1 |
| 3 | `ShopPurchaseE2eTest` | achiziție guest cu validări UI și API evidence selectată |
| 4 | `ShopUiOnlyPurchaseE2eTest` | același business journey guest, fără publicarea API evidence |
| 5 | `ShopUiOnlySingleFlowPurchaseE2eTest` | UI-only, declară `UNIFIED_FLOW`; la configurația YAML curentă agregă flow-ul și păstrează captura reușită la final |

### Baseline pentru separarea flow-ului

Toate cele cinci selecții păstrează aceeași ordine business în
`ShopPurchaseTraceStep`; diferă numai identitatea/setup-ul contului și politica
de evidence. Această hartă este baseline-ul pentru migrarea incrementală a
observației, gate-urilor și publicării:

| Fază | Operații și observații | Gate înainte de continuare | Variație de ownership |
|---|---|---|---|
| Setup | configurația guest sau fixture-ul autentificat; login-ul UI este confirmat separat | fixture valid și identitate confirmată înainte de purchase | fixture existent împrumutat; cont sintetic nou doar în `ShopNewAccountPurchaseE2eTest` |
| Catalog | home, filtre, grid, produs selectat și ruta efectivă | structură, controale și produs/rută corespund configurației | API evidence este observată pasiv doar când canalul și binding-ul o cer |
| Coș și identitate | produsul și cantitatea din coș; checkout guest sau acțiunea de continuare autentificată | produs/cantitate și forma checkout-ului sunt validate înainte de billing | `ShopPurchaseFlow` conduce UI; `ShopApiNetworkJournal` corelează schimburile observate, fără replay |
| Billing și payment | adresa configurată sau lookup-ul postal; metoda demo și confirmarea payment check | câmpurile observate și răspunsul business sunt validate înainte de order confirmation | strategia billing este configurație business, independentă de canalul evidence |
| Order | confirmarea finală și numărul comenzii | pagina și confirmarea order-ului sunt validate | emiterea comenzii rămâne mutație UI reală; nu se compensează prin retrimitere |

`ShopNewAccountPurchaseE2eTest` adaugă o mutație remote de registration înaintea
flow-ului; `ShopAuthenticatedPurchaseE2eTest` împrumută identitatea existentă.
Cele trei teste guest păstrează aceeași poveste și diferă doar canalul sau
prezentarea raportului. Nu se elimină selecții până când adaptorul de fiecare
variantă și contractele Reporting echivalente sunt probate.

Profilele sunt compuse pe axe distincte, nu prin schimbarea journey-ului:

| Axă | Owner / valoare live | Efect |
|---|---|---|
| Canal | `@AtfTestChannel(UI)` sau `UI_API` pe clasă | `UI` nu publică API evidence; `UI_API` cere inspector allowlisted și checkpoint-uri selectate înainte de deschiderea browserului |
| Formă | `reporting.flowMode` furnizează baza; `@AtfUiEvidence(flow = UNIFIED_FLOW)` o poate suprascrie | schimbă gruparea evidence-ului, nu pașii business sau verdictul; `CONFIGURED` moștenește baza reală |
| Capturi | YAML `reporting.screenshotPolicy: each-checkpoint`; `@AtfUiEvidence(screenshots = ...)` poate suprascrie explicit valoarea pentru scenariul propriu | politica efectivă determină capturile admise, fără scurgere între scenarii-surori |
| Detalii acțiuni | `reporting.actionDetailsMode`, apoi override explicit din harness ori `@AtfUiEvidence` | valorile explicite contradictorii eșuează înainte de resurse; alegerea nu oprește capturarea acțiunilor |

`UI_ONLY` oprește capturarea/publicarea API evidence, nu request-urile browserului.
`@AtfUiEvidence` declară intenția clasei; consumerul rezolvă axele lăsate
`CONFIGURED`. Modelul generic al adnotărilor este în
[`atf-test-kit`](../../../lib/README.TestKit.md#scope-și-integrare).

### Conturile autentificate

`ShopAuthenticatedPurchaseE2eTest` poate fi pornit individual din IntelliJ.
Adnotarea clasei selectează un fixture local existent; VM options nu sunt
necesare.

```text
atf-test-practice-shop/src/test/resources/
└── practice-software-testing-account.local.properties
```

Formatul fixture-ului local ignorat de Git:

```properties
email=<registered-test-account-email>
password=<registered-test-account-password>
firstName=<test-first-name>
lastName=<test-last-name>
```

Preflight-ul cere fixture complet, înregistrat, cu email ne-rezervat și aflat
sub `src/test/resources`. Credențialele nu sunt incluse în aserțiuni, consolă,
Overview/System sau mesajele de skip. Testele guest nu inspectează și nu cer
fixture-ul local de cont; acesta este încărcat numai de profilurile care aleg
autentificare.

| Mod de cont | Utilizare în codul curent | Reguli locale |
|---|---|---|
| `REUSE_FIXTURE` | `ShopAuthenticatedPurchaseE2eTest`; în suită reutilizează contul creat de testul anterior | folosește `practice-software-testing-account.local.properties` |
| `REGISTER_PER_RUN + SYNTHETIC` | `ShopNewAccountPurchaseE2eTest` | `@AllowsRegistrationPerRun`; email `atf.invalid` și parolă generate |
| `REGISTER_PER_RUN + LOCAL` | suportat de `@AuthenticatedE2e`, dar nefolosit de suita curentă | copiază exemplul în `practice-software-testing-registration.local.properties`; `{runId}` apare exact o dată și domeniul este controlat de owner |

- Registration este o mutație remote; nu se reîncearcă automat.
- Politica remote este păstrarea contului creat: teardown-ul nu execută DELETE.
- Un fixture existent este împrumutat și nu se șterge.
- Preflight-ul nu afișează valorile.

| Ownership | Comportament |
|---|---|
| Clasă lansată separat | scope `class` implicit; Store-ul clasei deține referința. `REUSE_FIXTURE` cere fixture propriu; `REGISTER_PER_RUN` pregătește un cont o dată în clasă. |
| `ShopE2eSuite` | scope `suite` explicit; Store-ul root deține contul creat și reutilizat de clasele autentificate. Nu se deduce modul din numele sau ID-ul suitei. |
| Sesiune browser | login UI confirmat în `SETUP` pentru fiecare metodă; partajarea contului nu partajează browserul. |
| Setup incert | starea eșuată blochează reînregistrarea și fallback-ul automat; consumerul dependent indică setup-ul nereușit. |
| Închidere | referința este eliberată și când publicarea raportului eșuează; uitarea referinței nu înseamnă ștergerea contului remote. |

În `SETUP` sunt distincte contul nou, fixture-ul existent și contul reutilizat;
credențialele rămân redactate. Primitiva neutră este
[`TestRunScope`](../../../lib/README.TestKit.md#scope-și-integrare).
`ShopAccountScopeComponentTest` probează adaptorul cu Jupiter real, inclusiv
publicare eșuată și două lansări succesive; aceste probe locale nu înlocuiesc
înregistrarea și purchase-ul prin aplicația reală.

### Raport partajat — starea consumerului

| Parte a contractului | Stare și owner |
|---|---|
| Profilul scenariului | `ShopE2eContext` transmite profilul rezolvat la publicarea în sesiunea comună; config-ul furnizează baza, iar adnotarea poate suprascrie axele declarate. |
| Izolarea scenariilor-surori | `ShopE2eContextEvidenceProfileTest` publică frați cu profile diferite pe succes și failure; probele neutre Reporting protejează proiecția și capturile. |
| Overview/System | Fiecare scenariu contribuie cu snapshot-ul rezolvat. Valorile comune rămân exacte; un câmp diferit ori absent la un frate devine `Mixed — varies by scenario`. Mapperul primește explicit environment-ul capturat de composition root și nu citește starea JVM. |
| Agregarea fazelor | În profilul `UNIFIED_FLOW`, Shop activează acumularea pe scenariu. Guest UI-only publică verificările configurației direct în `TEST BODY`, fără fază `SETUP`. Setup-ul autentificat păstrează faza și statusul propriu; un singur nod Gherkin terminal redă checkpoint-urile în ordine, cu provenance, assertions și API validation lângă checkpoint-ul lor. Un setup autentificat eșuat finalizează flow-ul în `SETUP`, fără `TEST BODY` sau captură terminală inventată. Profilurile `SCREEN_CHECKPOINTS` păstrează publicarea pe faze. |

Contractul generic de lifecycle și randare este deținut de
[`atf-reporting`](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#capturi-și-profiluri).

- Probele generice verifică izolarea profilurilor; probele Shop verifică
  mapping-ul și integrarea. Lifecycle-ul, ordinea fazelor și setup-ul eșuat
  fără `TEST BODY` sunt descrise la [owner](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#arbore-și-scope-uri).
- `ShopUiOnlySingleFlowPurchaseE2eTest` păstrează aceeași adnotare și același
  flow business. La succes UI-only, ownerul Reporting proiectează acțiunile,
  observațiile și aserțiunile cross-phase într-o validare UI comună, cu o
  captură terminală permisă sub tabelul Playwright. Proveniența fazelor rămâne
  într-un disclosure UI; eșecul de setup și scenariile UI+API nu sunt compactate.

</details>

## Confirmarea lookup-ului de adresă

`ShopBillingPage` primește endpoint-ul explicit din contextul checkout-ului.
`ShopPostalLookup` observă numai traficul browserului și compară răspunsul cu
street/city/state citite independent; nu trimite HTTP suplimentar și nu reia input-uri.

| Semnal | Rezultat |
|---|---|
| Cerere începută înaintea armării, alt frame/origin sau alți parametri | nu confirmă lookup-ul curent |
| Răspuns curent 2xx, adresă non-empty și DOM concordant, fără cereri de lookup deținute pending | confirmare în bugetul observației |
| HTTP eșuat, JSON invalid, adresă incompletă ori transport întrerupt | FAIL; datele private din JSON invalid nu intră în diagnosticul textual |
| Nicio finalizare corelată, document schimbat ori DOM divergent | refuz sau deadline epuizat; fără PASS bazat pe câmpuri preexistente |

Observația folosește [scope-ul UI](../../../atf-ui/README.md#scope-ul-listener-elor-de-observație)
și bugetul existent `awaitVisible`; nu primește un timeout suplimentar.
`ShopPostalLookupComponentTest` verifică metoda reală a paginii, iar
`ShopBillingLookupTest` păstrează separat contractul recordului de adresă.
`ShopBillingSynchronizationComponentTest` măsoară stabilizarea după
`inputsApplied`, separat de pornirea browserului și navigarea fixture-ului, și
păstrează stabilizarea cu succes în bugetul configurat de 1,1 secunde.

Un [test separat al fixture-ului](../../src/test/atf/shop/tests/support/billing/ShopBillingLookupSiteLifecycleComponentTest.java) folosește o pagină simulată și verifică dacă închiderea fixture-ului elimină o singură dată listenerul înregistrat.

### Sincronizarea input-urilor

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Inputs["Țară + cod<br/>+ număr"] -->|o singură introducere| Settle["Debounce<br/>+ pending"]
    Settle -->|configured-fields| Fill["Completează<br/>fixture-ul"]
    Settle -->|postal-lookup| Read["Răspuns<br/>curent + DOM"]
    Fill -->|compară independent| Audit["Expected<br/>/ actual"]
    Read -->|observă independent| Audit
```

<details>
<summary><strong>Legendă — două strategii, același scope</strong></summary>

- **Debounce + pending** acoperă temporizarea de 300 ms a aplicației și finalizarea cererilor urmărite în același termen.
- `configured-fields` așteaptă și dispariția indicatorului de încărcare, apoi introduce street/city/state o singură dată; absența lookup-ului este legitimă.
- `postal-lookup` cere răspunsul curent complet și concordanța DOM. Valori vechi identice sunt acceptate numai după acea dovadă, fără tastare peste autofill.
- Callback-urile urmăresc cererile. Răspunsul și formularul se citesc după încheierea așteptării evenimentelor. O cerere nouă în curs sau un alt răspuns invalidează comparația.
- `ShopBillingSynchronizationComponentTest` verifică cererile duplicate sau întârziate, înlocuirea documentului, cursa la completarea statului și introducerea manuală fără lookup.

</details>
