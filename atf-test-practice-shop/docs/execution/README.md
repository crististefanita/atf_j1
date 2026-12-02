# Shop — Execuție și responsabilități

## Pe scurt

Responsabilitățile surselor, configurare, identitatea lansării și selecția testelor.

[Prezentarea modulului](../../README.md) · [Indexul documentației](../README.md)

## Ce deține modulul

<details>
<summary><strong>Detalii — ce deține modulul</strong></summary>

| Suprafață | Owner în modul | Limită |
|---|---|---|
| Configurație | `src/test/resources/atf-practice-shop.yaml`, `ShopConfigurationLoader` | valori și fixture-uri Practice Shop, nu configurare globală ATF |
| UI | `routes`, `locators`, `pages`, `flow` în `src/main/atf/shop` | semantică a aplicației; browserul generic rămâne în `atf-ui` |
| API | `api` și `support/api` în același source root | contractele wire și maparea către dovezile Shop; transportul generic rămâne în `atf-core` |
| Evidence runtime | `src/main/.../{runtime,evidence,reporting}` | achiziție browser/journal, capturi, factory de raport și proiecție metadata Shop, fără JUnit/Kit |
| Harness consumer | `src/test/.../support/{lifecycle,reporting}` | ownership al resurselor dobândite, composition root și integrare JUnit; rendererul rămâne în Reporting |
| Teste | `src/test/atf/shop/tests` | compun și verifică Shop; testele reutilizabile ATF aparțin modulului care deține contractul generic |

Comportamentele Shop folosesc `atf-core`, `atf-console`, `atf-reporting` și
`atf-ui`; `atf-test-kit` este declarat în `test` scope pentru adnotările și
contractele folosite numai de testele consumerului. Niciun modul generic ATF nu
depinde de Practice Shop.

<details>
<summary><strong>Harta source roots și a responsabilităților locale</strong></summary>

```text
POM source roots: src/main, src/test

src/main/atf/shop
├── config/       YAML, modele typed și profile
├── api/          request factory, operații, rute și screen APIs
├── routes/       rute UI relative
├── locators/     CSS selectors și selecția exactă a produsului
├── pages/        page objects, inclusiv account flows
├── flow/         journey-ul semantic și stage-urile lui
├── evidence/     capture provider cu mascarea câmpurilor sensibile Shop
├── reporting/    politica de screenshot și proiecția metadata din configurația Shop
├── runtime/      achiziția browserului și a sesiunii de raport, cu intrări explicite
└── support/      checkpoint, validation, API report mapping și network journal Shop

src/test/atf/shop/tests
├── e2e/          composition roots pentru journey-uri reale
├── suites/       selecția și ordinea suitei
├── component/    config, catalog, evidence, purchase și adaptoare Shop
├── api/
│   ├── component/{contract,exchange,lifecycle,reporting}
│   ├── unit/{auth,contract,exchange,reporting}
│   ├── integration/  API live opt-in
│   ├── network/      observație UI și settlement controlat
│   ├── reporting/    auditul exchange-urilor de componentă
│   └── support/      fixture-uri și transporturi locale test-only
└── support/
    ├── lifecycle/  context browser/report per scenariu și probele sale
    ├── reporting/ adaptorul JUnit pentru raportare; mapping-ul metadata rămâne în main
    └── ...         fixture-uri, extension și probe E2E
```

`src/main` păstrează modelul de aplicație, locatoarele, paginile, flow-urile și
contractele Shop care pot fi reutilizate de consumer, inclusiv factory-urile
pure pentru captură și politica de screenshot. `runtime.ShopBrowserRuntime`,
`ShopRunReportFactory` și `reporting.environment.ShopReportSystemMetadata` dețin achiziția și proiecția
configurației în main, cu sink și environment explicite.
Store-ul, extensiile și rezolvarea JUnit rămân în test,
iar `atf-test-kit` păstrează scope de test.

`ShopE2eContext` rezolvă `AtfConsoleTestContext` numai la boundary-ul de test și
deleagă celor două factory-uri main. Resursele returnate aparțin harness-ului;
eșecul achiziției închide browserul deja deschis și păstrează cauza primară.
Contextul per scenariu compune cleanup-ul Kit și protocolul de publicare;
nu exportă JUnit/Kit în artifactul runtime.
Suita consumatorului rămâne concentrată pe `e2e`, `component` și `api`; `support`
este infrastructură de test, nu un al treilea tip de test.

`ShopE2eTestSupport` compune testele, iar
[`ShopE2eContext`](../../src/test/atf/shop/tests/support/lifecycle/ShopE2eContext.java)
deține resursele browser/report doar pentru rulări E2E. Guvernanța whole-ATF
verifică source-set-ul harness-ului și al adaptoarelor, limitele locatorilor,
suitele și dependențele consumerului; paginile, flow-urile și locatoarele rămân
în `src/main`.

Cleanup-ul generic failure-aware este furnizat de `atf-test-kit` și consumat
numai din test scope; contextul, browserul, raportarea și ownership-ul rămân
adaptoare locale Shop. `ShopE2eActivationExtension` păstrează detecția IntelliJ
și transmite override-ul JVM către `AtfE2eActivationPolicy` din `atf-test-kit`.
Resolverul generic aplică precedența override explicit → opt-in configurat →
fallback IDE → dezactivat; `false` prevalează asupra IDE, iar o valoare invalidă
eșuează închis. Test Kit probează politica, iar guvernanța whole-ATF verifică
wiring-ul Shop.

Testele locale rămase verifică contracte specifice Shop: raportarea proprie,
captura, profilele, maparea API și regulile de business. Primitivele neutre nu
se dublează aici: escaping-ul selectorilor este în `atf-ui`, iar diagnosticul
generic pentru body API indisponibil este în `atf-core`.

`reporting.environment.ShopReportSystemMetadata` din main proiectează
configurația rulării în allowlist-ul System. `ReportUiEnvironment` din Reporting
formatează câmpurile comune AutoEx/Shop, iar consumerul adaugă politica sa API.

- `atf.shop.reporting.ShopScreenshotPolicy` transformă politica YAML în
  `ReportEvidenceProfile`; `evidence.ShopBrowserCaptureProvider` aplică mascarea
  Shop înaintea capturii generice UI. Aceste adaptoare runtime nu importă JUnit/Kit.
- Contextul folosește direct `ReportModelAdapters.uiActions(...)`, fără un
  bridge local care doar retransmite apelul.
- Auditul comun al ecranului aparține `UiScreenAudit` din `atf-ui`, iar
  închiderea resursei aparține `CloseOnceResource` din Kit.

Compoziția test-scoped transmite câmpurile evenimentului Reporting către
`AtfConsoleEvent.fromExternalEnums(...)` din Core, apoi publică în sink-ul
configurat; Console nu depinde de Reporting. Contractele bibliotecilor
selectate definesc vocabularul comun, iar browserul și regulile Shop rămân locale.

</details>

</details>

## Identitatea lansării JUnit

O fază INFO colapsată `Launch context` păstrează clasa/metoda canonică și suita
exterioară expusă de ascendența JUnit. `ShopLaunchMetadata` proiectează snapshot-ul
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
    Kit -->|furnizează| Adapter["Adapter Shop"]
    Adapter -->|publică| Reporting["Reporting"]
    Reporting -->|randează| Tests["Tests ·<br/>Launch context"]
```

<details>
<summary><strong>Legendă — interacțiunea modulelor și semantica numărării</strong></summary>

- Kit observă callback-urile publice; nu pornește teste, browser sau raport.
- Consumerul deține proiecția imuabilă în raport și fațada selectorilor săi.
- Selectorii păstrează sursa reală; titlurile și numele fișierelor nu definesc selecția.
- `ShopLaunchMetadataComponentTest` verifică lansări de clasă/metodă și suite
  canonice sau filtrate prin tag, titluri identice, lansări repetate, numere exacte,
  selectorii originali, sursele selectate și expandarea în browser a fiecărui câmp.

</details>

## Configurația modulului

<details>
<summary><strong>Detalii — configurația modulului</strong></summary>

Sursa canonică este
[`atf-practice-shop.yaml`](../../src/test/resources/atf-practice-shop.yaml). Loaderul
o citește din classpath și are fallback pentru lansarea din IntelliJ sau din
checkout-ul modulului.

| Cheie YAML | Valoare implicită relevantă | Efect în acest consumer |
|---|---|---|
| `baseUrl` | `https://practicesoftwaretesting.com` | singurul host de bază pentru rutele UI |
| `browser`, `headless`, `timeout`, `navigationTimeout`, `viewport`, `zoomPercent` | Chromium, headed, 20 s, 45 s, ieșire cerută 1440×1000, 70% | context nativ cu viewport CSS 2057×1429 și DPR 0.70 |
| `validation.profile` | `ui-api` | profilul de bază; adnotarea `@AtfTestChannel` a E2E-ului selectează explicit `UI` sau `UI_API` |
| `validation.apiEvidence` | `product`, `registration`, `login`, `cart`, `payment`, `order` | checkpoint-urile cărora li se poate atașa API evidence |
| `networkInspector` | enabled; allowlist `api.practicesoftwaretesting.com` | observă traficul real relevant; nu retrimite request-uri |
| `retry` | `maxAttempts: 1`, fără operații eligibile | nu reia acțiunile mutative ale browserului |
| `api.endpoint`, `api.mode`, `api.precondition`, `api.timeout` | API Practice Shop, `live`, `authenticated`, 20 s | configurarea API standalone; precondiția aceasta nu autentifică sesiunea UI |
| `reports.ui`, `reports.api` | `artifacts/reports/ui`, `artifacts/reports/api` | destinații distincte, relative la rădăcina reactorului |
| `reporting.systemBodyPreviewCharacters` | `100` | limita preview-ului furnizat de Shop pentru Overview/System |
| `reporting.screenshotPolicy` | `each-checkpoint` | profilul de captură de bază; limita profilurilor class-level în raportul partajat este descrisă mai sus |
| `reporting.flowMode` | `screen-checkpoints` | baza pentru `CONFIGURED`; alternativ `unified-flow` |
| `reporting.actionDetailsMode` | `included-collapsed` | baza pentru `CONFIGURED`; alternativ `summary-only` |
| `checkout.billingStrategy` | `configured-fields` | `configured-fields` sau `postal-lookup`; alegere business independentă de canal |
| `authenticatedE2eEnabled` | `false` | default-ul YAML rămâne guest; profilul `@AuthenticatedE2e` activează explicit clasa autentificată |
| `productName`, `productPath`, `checkout` | `Pliers`, `auto`, cantitate 2, Cash on Delivery | fixture-ul business al demo-ului; produsul este căutat după nume, nu după ID rotativ |

Rândul `Viewport` din Overview/System folosește același calcul ca sesiunea:
ieșire cerută, viewport CSS efectiv și DPR. Rotunjirea capturii și semantica
full-page au contract la [ownerul UI](../../../atf-ui/README.md#geometria-nativă-a-contextului).
[ShopPointerGeometryComponentTest](../../src/test/atf/shop/tests/component/geometry/ShopPointerGeometryComponentTest.java)
verifică configurația Shop, pointerul trusted și refuzul overlay-ului cu browser
headless local și assertions auditabile; nu simulează un checkout public.

Inspectorul este bounded de setările consumerului din YAML: maximum `256`
observații, preview de body de maximum `12000` caractere și compactarea numai a
semnăturilor consecutive în stream-ul de prezentare. Settlement-ul după acțiune
este dezactivat implicit (`10 s` timeout, `100 ms` polling dacă este activat).
Cursorul de observație permite un read-back ulterior unei mutații; nu reexecută
acțiunea și nu transformă timeout-ul în succes.

### Disponibilitatea produsului și cantitatea

Stocul demo poate varia între lansări. Selecția păstrează numele/ruta configurate;
nu substituie produsul și nu modifică stocul prin API pentru a obține PASS.

| Stare observată | Comportament | Dovadă |
|---|---|---|
| Quantity încă dezactivat, fără verdict de stoc | așteaptă quantity activ ori markerul vizibil `out-of-stock`, în timeout-ul existent | acțiune native read-only, fără retry mutativ |
| Marker `out-of-stock` vizibil | publică checkpoint-ul produsului FAIL înainte de quantity/cart | comparația `Product availability`, expected/actual și captura |
| Quantity și Add to cart active, fără marker | aplică valoarea configurată și verifică `inputValue` înaintea clickului unic | `Fill`, `Expect value`, `Click` în aceeași secvență |
| Valoare ajustată de aplicație ori stoc pierdut | oprește înainte de Add to cart; stocul este recitit și înainte de Fill | cauza originală și failure evidence |
| Stare nesoluționată până la deadline | păstrează timeout-ul nativ; nu inventează verdictul „out of stock” | FAIL de infrastructură/încărcare distinct de stoc |

`ShopProductAvailability` este snapshot-ul imutabil comun validatorului ecranului
și guard-ului anterior mutației. `ShopLocators` deține selectorii, iar
`ShopProductPage` compune acțiunile UI existente; Reporting și timeout-urile nu se modifică.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Product["Produs<br/>configurat"] -->|observă| Stock["Stoc și<br/>controale"]
    Stock -->|publică| Check["Comparație"]
    Check -->|FAIL| Stop["Oprire<br/>auditabilă"]
    Check -->|PASS| Quantity["Cantitate<br/>observată"]
    Quantity -->|confirmă valoarea| Cart["Add to cart unic"]
```

<details>
<summary><strong>Legendă — disponibilitate și cantitate înaintea mutației</strong></summary>

- UI-ul stabilit furnizează verdictul; un input dezactivat singur nu dovedește lipsa stocului.
- Checkpoint-ul produsului se publică înaintea deciziei de continuare; FAIL păstrează comparațiile colapsabile standard.
- Între checkpoint și Fill, snapshot-ul se recitește; o schimbare de stoc oprește mutația.
- Verificarea valorii observate oprește clickul dacă aplicația ajustează cantitatea.
- `ShopProductQuantityComponentTest` probează încărcarea întârziată, stocul epuizat, deadline-ul, valoarea ajustată și pierderea stocului.
- Componentele folosesc `ShopComponentTest` și `AuditedAssertions`; biblioteca Reporting selectată furnizează randarea comună.

</details>

### Override-uri suportate

Loaderul expune numai override-urile de mai jos; celelalte valori se schimbă
în YAML-ul modulului. Proprietățile de proces nu înlocuiesc adnotările de canal
ale claselor E2E.

<details>
<summary>System properties și variabila de mediu acceptate</summary>

| System property | Variabilă de mediu | Valoare controlată |
|---|---|---|
| `atf.practice.base-url` | — | host UI |
| `atf.practice.account-file` | `ATF_PRACTICE_ACCOUNT_FILE` | fixture local de cont, restricționat la `src/test/resources` |
| `atf.practice.product-name` | — | produsul selectat după nume |
| `atf.practice.product-path` | — | rută exactă sau `auto` |
| `atf.practice.validation-profile` | — | `ui-only` sau `ui-api` pentru harness-ul configurat |
| `atf.practice.config` | YAML-ul modulului | fișier YAML alternativ explicit; lipsa lui eșuează, fără fallback la fixture-ul implicit |
| `atf.practice.api-evidence-checkpoints` | — | listă CSV de checkpoint-uri API |
| `atf.practice.api-endpoint` | — | host API |
| `atf.practice.api-mode` | — | modul de transport API |
| `atf.practice.api-precondition` | — | precondiția API standalone |
| `atf.practice.ui-report-directory` | — | director raport UI |
| `atf.practice.api-report-directory` | — | director raport API |
| `atf.practice.authenticated-e2e` | — | activarea explicită a fixture-ului autentificat pentru consumatorii care o cer |

</details>

</details>

### Confirmarea cauzală a adăugării în coș

`ShopProductPage` compune `ShopCartAdditionConfirmation` cu originea API din
configurația journey-ului. Observatorul se armează înainte de unicul click;
request-ul deține confirmarea, iar toast-ul este numai diagnostic.

| Criteriu | Dovada cerută |
|---|---|
| Apartenență | POST început după armare, pe resursa `/carts/{id}` a originii configurate |
| Intenție | `product_id` din produsul deschis și cantitatea observată/configurată coincid cu payload-ul |
| Acceptare | răspuns 2xx al aceluiași obiect Request, în deadline-ul clickului și al postcondiției |
| Refuz | răspuns vechi/străin, payload diferit, eroare HTTP/network sau absența răspunsului nu confirmă mutația |

- `clickAndAwait` înregistrează activarea și confirmarea în același buget;
  nu reia clickul sau POST-ul, nici când retry-ul read-only este activ.
- După acceptare se citește coșul: produsul, cantitatea și totalurile sunt
  validate independent înainte de checkout. Un răspuns acceptat nu înlocuiește acest gate.
- `ShopCartAcknowledgementComponentTest` acoperă toast normal/scurt/absent,
  ownership-ul și refuzurile. Probele quantity existente păstrează aserțiunile.

## Modificări și întreținere

- Schimbarea de produs sau checkout începe în configurația/fixture-ul Shop;
  schimbarea rutei, selectorului sau contractului de ecran începe în ownerul
  dedicat din `src/main`.
- Variațiile deterministe se adaugă în component/API component; API live rămâne
  opt-in, iar E2E-ul se păstrează pentru wiring-ul și efectul real în browser.
- `ShopApiEndpointMatrixTest` păstrează invariants comune de transport, iar
  `ShopApiContractVariantTest` verifică forme și rezultate semantice distincte;
  unit/component ownership-ul și suitele sunt documentate mai sus.
- Schimbările generic Playwright, reporting, console sau TestKit se fac la
  ownerul ATF respectiv, nu prin fork local în Practice Shop.
- Un contract stabil intră aici; registrul de feedback păstrează doar gap-ul
  încă deschis și criteriul său de închidere.

Pentru convențiile transversale de test și cod vezi
[bunele practici de cod ATF](../../../docs/practices/README_Atf_CodeBestPractices.md); nu sunt
copiate aici ca reguli paralele.

## Documentație owner

- [Arhitectura ATF](../../../docs/architecture/ATF_Architecture.md) — limite între module și ownership;
- [Ghidul de testare ATF](../../../docs/execution/ATF_Testing_Guide.md) — niveluri de verificare și traseul canonic;
- [Contractul adnotărilor](../../../docs/execution/ATF_Test_Infrastructure_Annotations.md) — declarațiile de nivel, canal, fixture și output;
- [Contractul de captură](../../../docs/reporting/ATF_Evidence_Capture_Contract.md) — axele generice pentru flow, acțiuni și screenshot;
- [`atf-core`](../../../docs/architecture/ATF_Core_Consumer.md) — contracte neutre și transport;
- [`atf-console`](../../../lib/README.Console.md) — politica diagnosticelor și afișarea căii raportului;
- [`atf-ui`](../../../atf-ui/README.md) — contractul browserului, locatorilor și inspectorului;
- [`atf-reporting`](../../../docs/reporting/ATF_Reporting_Library_Atlas.md) — modelul și randarea raportului;
- [`atf-test-kit`](../../../lib/README.TestKit.md#scope-și-integrare) — adnotările și selecția testelor;
- [Bune practici de documentație](../../../docs/practices/README_Atf_DocumentationBestPractices.md) — structură și guvernanța README-urilor;
- [Registrul feedback-ului](../../../docs/feedback/README.md) — numai gap-urile active.

### Acceptanța failure-urilor business

[ShopBusinessFailureAcceptance](../../src/test/atf/shop/tests/e2e/failures/ShopBusinessFailureAcceptance.java)
lansează explicit fixture-uri JUnit E2E pentru Account, Cart și Purchase în UI
și UI_API. Suitele business canonice își păstrează selecțiile și expected-urile.

| Punct | Fault după setup real | Oprire verificată |
|---|---|---|
| Account | heading-ul contului devine invizibil | contractul paginii eșuează; nu începe add-ul sau checkout-ul |
| Cart | totalul liniei observate devine `0.01` | cantitatea și produsul rămân reale; gate-ul totalului oprește emiterea comenzii |
| Purchase | tokenul facturii este înlocuit după confirmare | mesajul terminal rămâne vizibil; oracle-ul facturii refuză succesul incomplet |

CLI-ul cere `-Datf.business.failures.live.enabled=true` și opt-in-ul E2E Shop.
Modurile `individual`, `suite` și `all` folosesc
`-Datf.business.probe.root=<reactor TMP>` pentru dovezi; selecția opțională
`-Datf.business.probe.case=AccountUi` acceptă și `AccountApi`, `CartUi`,
`CartApi`, `PurchaseUi`, `PurchaseApi`; filtrul afectează lansările individuale,
iar suita rămâne completă.

- Negativele rămân FAIL în JUnit/Extent; acceptanța cere cauza exactă,
  injecția unică, request-urile numărate și captura originală cu marcajul fixture-ului.
- Povestea sănătoasă următoare rulează în profil opus și context proaspăt.
  Suita fixture împarte raportul și referința scoped a contului, nu browserul.
- Shop eliberează referințele contului la owner close; nu șterge conturi
  împrumutate. Această politică nu se înlocuiește cu ștergerea contului AutoEx.
- Componentele locale probează exclusiv injecția; rularea externă și auditul
  raportului rămân probe distincte, fără retry de mutație sau timeout mărit.

CLI-ul asociază fiecare invocare cu ownerul, scenariul și faza ei în HTML,
apoi verifică verdictul, checkpoint-ul, cauza și fiecare captură originală.

| Dovadă | Criteriu |
|---|---|
| Capturi | Cart/Purchase: checkpoint respins și diagnostic ulterior; Account/AfterSetup: failure fără acțiuni business intermediare |
| Apartenență | marcaj cromatic propriu; captura unui sibling este refuzată |
| Coerență | Tests/Fails/Overview păstrează totalurile JUnit și vecinul sănătos fără cauză moștenită |

<details>
<summary><strong>Detalii — degradări controlate și audit fără aplicație</strong></summary>

Controalele negative elimină sau reasociază o singură captură, schimbă un
verdict, elimină cauza și contaminează vecinul sănătos. Mută numai DOM-ul din
browserul auditului, păstrând artifactul salvat și request-urile business.
Raportul este încărcat printr-o rută locală interceptată, fără request extern.

`artifact-expectations.json` păstrează observațiile execuției înaintea auditului
HTML. Modul `audit <artifact-expectations.json>` reverifică raportul existent
fără opt-in E2E și fără registration nou. Partea neutră de lansare/colectare
folosește [ScopedAcceptanceRun](../../../lib/README.TestKit.md#scope-și-integrare);
launcherul și oracolul rămân la consumer, în test scope.

</details>

### Limita suportului partajat

Izolarea UI/UI_API are [probă prin harness-ul E2E real](../../src/test/atf/shop/tests/component/reporting/ShopEvidenceProfileIsolationComponentTest.java),
cu HTTP loopback 500/200 și browser real. Failure-ul individual și failure-ul
urmat de succes în profil opus păstrează cauza, captura și un HTML per lansare.
Markerii verdictului se verifică în markup, fără scripturi/stiluri, conform
[regulii comune a probelor](../../../docs/execution/ATF_Testing_Guide.md#auditul-componentelor-consumerilor).

| Axă | Contract verificat |
|---|---|
| browser și stare | fiecare invocare pornește pe `about:blank`; localStorage-ul scenariului anterior nu există |
| evidence și rezultat | UI_API păstrează inspectorul; UI nu îl moștenește, iar scenariul sănătos rămâne PASS după failure-ul vecin |
| operații executate | contorul serverului numără un singur GET per invocare; failure-ul nu autorizează replay |
| captură configurabilă | factory-ul main transmite originea API configurată capturii de răspuns; UI_API cere exchange-ul real, iar UI cere zero exchange-uri în jurnal; livrarea necesară gate-urilor nu se mută automat la request-finished |
| raport comun | scenariile selectate apar într-un HTML, cu configurațiile System agregate și comparația eșuată inspectabilă |

Această probă verifică boundary-ul local al adaptorului. Înregistrarea, billing-ul,
plata și izolarea suitei business cer în continuare execuția scenariilor reale;
selecția canonică nu se reduce pe baza asemănării celor două profile.

`ShopBrowserRuntime.open` păstrează achiziția în main și transferă resursele
numai după asamblarea completă. La failure după deschiderea browserului, acesta
este închis o dată; cauza inițială rămâne primară, iar cleanup-ul distinct este suppressed.

- Seama factory-ului este package-private, pentru provocarea eșecurilor pe etape;
  API-ul public, configurația și sink-ul rămân aceleași.
- [ShopBrowserAcquisitionComponentTest](../../src/test/atf/shop/runtime/ShopBrowserAcquisitionComponentTest.java)
  folosește browserul real și evenimentul nativ de close, inclusiv failure după atașarea journal-ului.

- La succes, callerul deține browserul; factory-ul nu îl închide implicit.
- Repetarea aceluiași throwable nu produce self-suppression, iar un `Error`
  nu este înlocuit de o eroare ulterioară de cleanup.

| Owner | Conține |
|---|---|
| Shop `src/main` | pagini, flow-uri, payload-uri, captură/politică Shop și validarea terminală `ShopPurchaseConfirmation`; fără JUnit/Test Kit |
| Shop `src/test` | teste business, fixture-uri și adaptoare JUnit/report specifice Shop |
| `atf-test-kit` | lifecycle neutru; nu primește browser, Reporting sau business |
| atf-ui / testele consumatorilor Shop și AutoEx | audit neutru al ecranului / verificări locale de integrare a randării |

### Ținta refactorizării suportului Shop

Ținta este mai puțin cod auxiliar în test, nu mutarea întregului harness în
main. Source-set-urile din tabelul de mai sus descriu implementarea curentă.

- Scope-ul contului și cele două factory-uri runtime au ownerii descriși mai
  sus; nu lărgim dependența Kit ca scurtătură pentru alte mutări.
- Publisherul checkpoint-urilor și intrările stage-urilor sunt separate; fiecare
  observație Catalog/Checkout devine checkpoint imutabil, publicat înaintea
  gate-ului. Contextul păstrează compoziția resurselor comune Page/acțiuni/API/
  locatori/validare; nu extragem wrapper-e per click.
- Un journey complet rămâne comun pentru UI pe pași, UI compact cu poză finală
  și UI+API; configurația YAML furnizează acum separat flow-ul și detaliile acțiunilor.
- Cele trei gate-uri rămân complete până la probele de echivalență; politica
  capturilor nu justifică o a doua poveste business.

[Contractul acceptanței business](../../../docs/execution/ATF_Testing_Guide.md#acceptanța-business-individual-și-prin-suită)
descrie dovada cerută și review-ul separat înaintea reducerii selecției.

Etapele catalog/checkout din `ShopPurchaseFlow` sunt implementate; separarea
business → flow UI → acțiuni compuse → Playwright este încă țintă de design.
[Ghidul de testare](../../../docs/execution/ATF_Testing_Guide.md#separarea-flow-urilor-business-ui-și-a-validărilor)
definește boundary-urile și proba de componentă pentru primul increment.

## Verificare rapidă

| Decizie | Sursă și limită |
|---|---|
| Selecție și verificare a dovezii order | [sursa ownerului](../../src/main/atf/shop/support/api/ShopApiNetworkJournal.java); probă: [ShopOrderEvidenceComponentTest](../../src/test/atf/shop/tests/component/api/ShopOrderEvidenceComponentTest.java) |
| Dependențe și source-set-uri | [POM](../../pom.xml); scope-ul declarat este autoritatea pentru integrare |
| Ce nu demonstrează această probă | Captura recepționată după marcaj nu dovedește singură începutul cererii curente. |

<details>
<summary><strong>Comandă pentru proba locală</strong></summary>

Rulați din rădăcina unui [staging extern](../../../docs/execution/ATF_Build_And_Execution_Safety.md), cu JDK 21 și Maven.

```powershell
mvn -B -pl atf-test-practice-shop -am "-Dtest=ShopOrderEvidenceComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Comanda selectează proba numită și construiește dependențele; nu declară
trecerea întregului modul. Captura recepționată după marcaj nu dovedește singură începutul cererii curente.

</details>

<a id="isolated-ui-execution"></a>
## Execuție UI izolată

[ShopIsolatedUiLauncher](../../src/test/atf/shop/tests/support/worker/ShopIsolatedUiLauncher.java) rulează suita JUnit completă selectată
sau metoda fără argumente în [procesul de lucru izolat](../../../atf-ui/src/main/java/atf/ui/worker/README.md).
Suita E2E canonică rămâne implicită; selectorii, starea comună și extensiile sale
rămân neschimbate.

Călătoriile externe necesită în continuare activarea explicită
`-Datf.practice.shop.e2e.enabled=true`. Selecțiile dezactivate, goale, numai omise sau eșuate nu pot trece.

```powershell
mvn -pl atf-test-practice-shop -am -Pisolated-ui -DskipTests "-Datf.ui.selection=atf.shop.tests.component.geometry.ShopPointerGeometryComponentTest#anOverlayCannotBeBypassedToMakeGeometryPass" verify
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
