# Shop — Contracte API

## Pe scurt

Cereri, valori așteptate independente, corelare și acceptanță API.

[Prezentarea modulului](../../README.md) · [Indexul documentației](../README.md)

## Politica BE a catalogului

`practiceShop.recovery` este OFF implicit, cu allowlist gol și captură pasivă OFF.
Operația semantică inițială este numai `catalog-readiness`, mapată de
`ShopBackendRecovery` din main la GET `/products`.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Yaml["YAML + adnotare"] -->|restrânge| Adapter["Adaptor"]
    Adapter -->|clasifică| Scope["Scope UI"]
    Scope -->|publică| Evidence["Decizie INFO"]
```

<details>
<summary><strong>Legendă — opt-in și folosire explicită</strong></summary>

- Schema Shop rămâne flat: `practiceShop.browser` este numele engine-ului, iar recovery este un bloc separat.
- Extensia JUnit aplică `AtfUiRecoveryResolver` înaintea resurselor. Adnotarea poate restrânge, fără a activa YAML OFF sau a adăuga rute.
- `context.backendRecovery(actions)` oferă controllerul; `begin(CATALOG_READINESS)` precedă acțiunea unică, apoi `await` primește numai o probă DOM read-only. Deschiderea run-ului nu introduce retry în journey-uri.
- Scope-ul și listener-ele se închid înaintea browserului, inclusiv pe eșec. Nu sunt reluate signup, cont, coș, checkout, payment sau cleanup.
- Contextul păstrează un controller și același recorder; o a doua achiziție nu poate crea alt owner de deadline pentru aceeași invocare.
- Semnalul BE este metadata-only, independent de prezentarea UI/UI_API; UI-only nu activează apeluri API suplimentare sau precondiții API.
- Deciziile publicate sunt INFO: politică, sursă, buget, încercare, motiv, receipt și timpi separați. Un FAIL deja publicat nu devine PASS.

| În schemă | Sens complet |
|---|---|
| Adaptor | Adaptor Shop din main |
| Scope UI | Scope UI înaintea acțiunii |
| Decizie INFO | Observații INFO în secvența UI |
| clasifică | clasifică citirea |
| publică | înregistrează decizia |

</details>

<details>
<summary><strong>Exemplu de bloc recovery și verificare</strong></summary>

Exemplul se inserează la `practiceShop.recovery`, fără schimbarea engine-ului.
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

`ShopBackendRecoveryComponentTest` verifică încărcarea, restricția adnotării,
catalogul întârziat, epuizarea și captura lipsă. Scrierile prin GET și operațiile
necunoscute sunt refuzate înaintea browserului.

Aserțiunile acestor componente rămân în pasul standard `Component assertions`,
colapsat implicit, cu redactare înaintea plafonului configurat de 240 de
caractere. Ownerul consumerului
[ShopRecoveryReportObservation](../../src/test/atf/shop/tests/support/reporting/ShopRecoveryReportObservation.java)
proiectează fiecare `UiRecoveryTrace` tipizat lângă înregistrarea sa INFO.
`Operation` afișează `catalog-readiness`; `Event` afișează separat
`Backend observation #N`. Decizia, motivul, semnalul, cele trei valori
`Duration` măsurate, politica și rezultatul INFO rămân în ordinea încercărilor.
Timpii folosesc valorile tipizate și nu sunt parsați din textul acțiunii.

`ShopExtentTestExtension` publică observația prin fazele Test Kit K3 și
Reporting J26. În raportul component randat, `TEST BODY` conține pașii
expandabili separați `Component assertions` și trace-ul INFO. Aserțiunile
normale, verdictul și numărul testelor rămân intacte. Proba Playwright sintetică verifică
ținta tabelului de acțiuni și disclosure-ul local colapsat. Testul opt-in
`ShopRecoveryActualReportAcceptanceTest` deschide un raport real al suitei,
extinde rezultatul component și `TEST BODY`, extinde pasul standard de
aserțiuni și verifică independent disclosure-ul recovery după `Expand all
nodes`. Verifică urmele complete recovered și exhausted, operația semantică,
eticheta evenimentului, timpii ISO-8601, rezultatul INFO și redactarea body/URL.
Salvează o captură a viewport-ului sub `target`. Contractul este în
[ShopRecoveryActualReportAcceptanceTest](../../src/test/atf/shop/tests/component/recovery/ShopRecoveryActualReportAcceptanceTest.java).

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

- Consumerul proiectează local încercările tipizate; K3 publică pașii separați ai aserțiunilor și trace-ului în `TEST BODY`, Reporting randează HTML-ul, iar acceptanța opt-in deschide artefactul.

</details>

Generează raportul suitei și rulează acceptanța raportului real în două zone de
staging proaspete, conform [procedurii de build](../../../docs/execution/ATF_Build_And_Execution_Safety.md):

```powershell
mvn -B -ntp -pl atf-test-practice-shop -am "-Dtest=ShopBackendRecoveryComponentTest" "-Datf.practice.api-report-directory=target/recovery-suite-report" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-test-practice-shop -am "-Dtest=ShopRecoveryActualReportAcceptanceTest" "-Datf.shop.recovery.actual-report=<configured-report-file>" "-Datf.practice.api-report-directory=target/recovery-report-acceptance" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Acceptanța este inactivă dacă `atf.shop.recovery.actual-report` nu este setată.
Verificarea folosește un raport component generat de Maven; nu afirmă verificarea
unui raport lansat din IntelliJ sau acceptanța E2E pe site-ul public.

</details>

Deadline-ul, refuzurile și limitele sunt în [UI](../../../atf-ui/README.md#recuperare-be-prin-observație-pasivă).

## Cum se verifică modulul

<a id="shop-offline-selection"></a>

### Rularea componentelor Shop offline

Din rădăcina reactorului, rulează `ShopComponentSuite` pentru contractele locale. Testele nu cer cont Shop. Pregătește [mediul pentru browser](../execution/README.md#isolated-ui-execution) pentru componentele care folosesc un browser local.

<details>
<summary><strong>Comanda Maven</strong></summary>

```text
mvn -pl atf-test-practice-shop -am "-Dtest=ShopComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

<details>
<summary><strong>Detalii — cum se verifică modulul</strong></summary>

Comenzile de mai jos rulează suitele definite în `src/test`; `-am` construiește
și modulele ATF de care depinde consumerul.

`ShopComponentSuite` este gate-ul rapid agregat: include suportul consumer,
contractele API `unit` și `component` și evidence, dar exclude
journey-urile E2E și integrarea live. Contractele de captură și fidelitate HTTP
sunt în `atf.shop.tests.api.network`, deja selectat de suită.
Diagnoza punctuală selectează clase concrete, fără suite paralele.

| Source-set / pachet | Responsabilitate |
|---|---|
| main `atf.shop.support.api` | jurnal, selectare, validări și mapping folosite de runtime-ul UI+API și publisher |
| test `atf.shop.tests.api.network` | contractele jurnalului și fidelității metodei; fixture-uri locale separate de teste |

- Captură: observațiile intră prin `UiNetworkInspector.capture` și abonamentul
  public; recorderul și aliasul intern de serviciu rămân încapsulate.
- Conversie: `ShopApiEvidenceMapper` acceptă valori observate și execuții Core,
  fără să dețină captură sau selecție.
- Query: inspectorul îl redactează înainte de abonament; proba converterului
  păstrează separat path-ul și decodarea valorii primite.
- Fixture-uri: fără rețea; rapoartele declară proveniența controlată.

Guvernanța arhitecturii consumerului rulează separat în `atf-tests`, prin
`ConsumerModuleArchitectureGovernanceTest`; ea nu mai este un test de business
selectat de `ShopComponentSuite`. `ConsumerSuiteCoverageGovernanceTest` cere
ca fiecare clasă executabilă să aparțină exact unei suite principale.

API unit contracts, fără client sau transport:

```text
mvn -pl atf-test-practice-shop -am "-Dtest=ShopApiRoutesTest,ShopApiRequestFactoryTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

### Boundary-ul probelor API

Tabelul descrie selecția și contractul exercitat; dovada comportamentului
provine din rularea efectivă, cu sursele și profilul folosite atunci.

| Probă | Contract exercitat | Nu dovedește |
|---|---|---|
| `ShopComponentSuite` | toate contractele locale de business și adaptoare, inclusiv unit/component și suportul package-private | comportamentul serviciului real |
| `ShopE2eSuite` | toate variantele UI păstrate, cu purchase până la confirmarea comenzii și factură | nu înlocuiește contractele API directe |
| `ShopApiLiveSuite` | `ShopStandaloneApiReportTest`, cu opt-in-ul autentificat existent | nu intră în gate-ul local |
| `ShopStandaloneApiReportTest` | login, catalog, filtrare/sortare din răspuns și mutații/read-back pe un coș izolat, adresă/payment prin HTTP live | invoice final, validitatea permanentă a fixture-ului sau autentificarea sesiunii UI |

`ShopUiNetworkSettlementComponentTest` verifică numai selecția read-back-ului
Shop după cursor, cantitatea/produsul observate și lipsa dovezii la timeout.
Fixture-ul livrează observații; nu execută o mutație și nu dovedește no-replay.

Compactarea generică are [probă la UI](../../../atf-ui/src/test/java/atf/ui/network/UiNetworkPresentationStreamComponentTest.java).
Activarea unică este verificată la [portul Shop real](../../src/test/atf/shop/tests/component/cart/ShopCartAcknowledgementComponentTest.java),
prin contoare browser/request și refuzuri pentru răspunsuri vechi, străine sau eșuate.

### Corelarea payment și coș cu observația curentă

Journey-ul capturează `sequenceMarker()` înaintea verificării payment și
înaintea adăugării produsului în coș. Journal-ul selectează ultima captură
eligibilă după marcaj, apoi `ShopApiAssertions` evaluează statusul și JSON-ul.
Un răspuns 400/500 rămâne dovada curentă, inclusiv când body-ul seamănă cu un succes.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Marker["Marcaj captură"] -->|precedă| Action["Un click UI"]
    Action -->|produce| Observed["Răspuns observat"]
    Observed -->|selectează| Current["Metodă +<br/>rută + ordine"]
    Current -->|evaluează| Verdict["Validare API"]
    Verdict -->|publică| Report["Checkpoint<br/>auditabil"]
```

<details>
<summary><strong>Legendă — selecție, validare și lipsa răspunsului</strong></summary>

- Corelarea folosește ordinea capturilor aceleiași sesiuni browser. Payment cere `POST /payment/check` după marcaj și păstrează secvența selectată în `API trace`, împreună cu event ID-ul din evidence.
- Payment trece numai cu metoda așteptată, HTTP 200, JSON-ul de succes și content type-ul corect. Mesajul UI deja vizibil este evaluat separat de API.
- În checkpoint-ul API activ, capturarea payment se așteaptă pasiv în limita timeout-ului paginii, inclusiv când textul UI vechi este deja vizibil. Expirarea produce comparații FAIL pentru lipsa dovezii curente.
- Pentru coș, marcajul trece explicit din etapa catalog în etapa checkout. Add-ul trebuie să conțină exact produsul selectat; read-ul aparține aceleiași resurse și trebuie capturat după ultimul add selectat.
- Statusul HTTP al add-ului și al read-ului se verifică după selecție. Un read anterior ultimului add sau unul pentru alt coș nu confirmă operația.
- Lipsa capturii curente elimină selecția veche a checkpoint-ului. Comparațiile lipsă apar ca FAIL la validarea API; se publică numai exchange-urile observate, păstrând add-ul când lipsește doar read-ul.
- Suprasarcinile fără marcaj rămân pentru compatibilitatea apelanților existenți. Journey-ul folosește variantele cu marcaj explicit; `UI_ONLY` păstrează checkpoint-urile API dezactivate.
- Se execută acțiunea UI existentă o singură dată. Selecția, validarea și publicarea sunt pasive și nu repetă payment, add sau read.

</details>

<details>
<summary><strong>Detalii — selecție, validare și lipsa răspunsului</strong></summary>

- Valorile de aserțiune păstrează redactarea integrală înaintea plafonului configurat, implicit 240 de caractere inclusiv elipsa, în Tests, Fails și după expandare.

</details>

`ShopCurrentOperationEvidenceComponentTest` verifică jurnalul prin subscripția
publică a inspectorului. `ShopCheckoutPaymentCorrelationComponentTest` exercită
adaptorul checkout, un click real și HTTP loopback, inclusiv UI vechi de succes,
răspuns 500 și lipsa unei cereri noi; raportul negativ păstrează verdictul FAIL.

### Validarea independentă a totalului și facturii

`ShopOrderExpectation` păstrează prețul unitar citit din pagina produsului și
cantitatea configurată, înaintea adăugării în coș. Același snapshot imutabil
ajunge la checkout și la validarea răspunsului comenzii.

- Calculul este exact: `BigDecimal`, preț × cantitate, fără `double`, toleranță,
  rotunjire implicită, taxe presupuse sau conversie valutară. UI-ul curent
  afișează `$`; elementul `unit-price` expune separat valoarea zecimală.
- Coșul compară prețul unitar, totalul liniei și totalul coșului cu snapshot-ul,
  alături de produs/cantitate. Diferența se publică și oprește checkout-ul.
- API-ul cere un `total` numeric egal cu suma așteptată, ID și factură textuale.
  Confirmarea UI trebuie să conțină exact un token complet de factură, egal cu
  cel creat de server; `INV-12` nu corespunde lui `INV-123`, unui sufix sau mai multor facturi.

Rândurile expected/actual păstrează bugetul configurat după redactare. UI-only verifică
sumele coșului fără a fabrica evidence API; UI+API adaugă aceeași comparație
pentru comanda guest ori autentificată și păstrează fereastra cauzală existentă.

`ShopOrderValidationComponentTest` acoperă diferențe monetare și de identitate,
tipuri/câmpuri invalide și diferențe după preview.
`ShopCheckoutOrderCorrelationComponentTest` folosește browser și HTTP loopback:
snapshot anterior plății, refuz înaintea checkout-ului, un singur Confirm și
verdictul API proiectat în checkpoint.

### Dovada comenzii curente

`ShopApiNetworkJournal.orderCreated()` selectează ultima observație `ORDER_CREATE`
a cărei cerere a început după marcajul anterior lui Confirm, în același scope,
pentru `POST /invoices/guest` sau `POST /invoices`.
Statusul și body-ul sunt evaluate după selecție; nu filtrează candidatul curent.

| Fereastra curentă | Selecție și verdict | Publicare |
|---|---|---|
| 201 urmat de 500 | ultimul 500, inclusiv cu body de forma unui succes; FAIL | status, body și trace ale aceleiași capturi |
| Checkpoint evaluat anterior, apoi 500 | noua captură înlocuiește selecția veche | event ID-ul curent, fără împrumutarea unui 201 |
| Nicio captură după marcaj | selecție goală; cele cinci comparații rămân FAIL | corelări API fără request/response fabricat |
| Cerere observată eșuată înainte de răspuns | captura rămâne selectată, cu `Unavailable` și cauza transportului | nu inventează HTTP 0/200 ori JSON |
| Altă metodă/rută ori captură anterioară marcajului | nu înlocuiește operația eligibilă curentă | traficul rămâne în journal, fără a fi atribuit comenzii |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Fence["Marcaj Confirm"] -->|delimitează| Window["Observații<br/>eligibile"]
    Window -->|alege ultima| Capture["Captură curentă"]
    Window -->|fără captură| Empty["Selecție goală"]
    Capture -->|înlocuiește| Selection["Checkpoint ORDER"]
    Empty -->|golește| Selection
    Selection -->|evaluează| Checks["Comparații"]
    Checks -->|publică| Report["Extent /<br/>fallback"]
```

<details>
<summary><strong>Legendă — selecție curentă înaintea evaluării</strong></summary>

- Journal-ul reutilizează selectorul operației și `storeObserved`; lista goală elimină numai selecția ORDER.
- `requestMarker()` delimitează începutul cererilor; o cerere veche terminată ulterior rămâne numai în raw.
- Identitatea absentă sau din alt scope nu satisface ORDER. Ambele adaptoare, Page și inspector, păstrează aceeași regulă.
- `sequenceMarker()` citește contorul recepțiilor după bariera pasivă și salvează fence-ul typed la aceeași cheie returnată; capturile pending intră în snapshot. Recepția brută, registration și payment își păstrează semantica numerică.
- Două citiri cu aceeași recepție și același fence sunt idempotente. Dacă între ele începe o cerere fără răspuns, numărul egal nu poate reprezenta două ferestre: asocierea numerică devine ambiguă și ORDER o refuză, fără suprascriere tăcută.
- Flow-ul Confirm folosește `requestMarker()` typed, independent de coliziunile legacy. `ShopLegacyMarkerComponentTest` probează snapshot-ul, idempotența și refuzul coliziunii prin adaptoarele Page și inspector.
- Trace-ul, ordinea și identitatea capturii sunt păstrate; istoricul brut și checkpoint-urile surori nu se șterg.
- `ShopApiAssertions` evaluează aceeași captură; `ShopApiValidationResult.order` păstrează verificările lipsă ca aserțiuni, fără exchange inventat.

</details>

<details>
<summary><strong>Detalii — selecție curentă înaintea evaluării</strong></summary>

- Corelarea fără factură API păstrează un expected explicit și separă lipsa API de valoarea UI; totalul folosește oracolul independent.

- UI poate afișa o factură veche de succes; aceasta nu transformă 500-ul sau lipsa dovezii API în PASS.

- `awaitOrderCreated` așteaptă pasiv captura în timeout-ul Page, inclusiv când UI afișează deja confirmarea veche.

- Dacă UI aruncă, captura deja observată se leagă înaintea propagării aceleiași cauze; erorile secundare rămân suppressed.

- Selecția și publicarea nu retrimit Confirm, nu recuperează order-ul prin alt transport și nu modifică timeout-ul.

- `UI_ONLY` păstrează canalul API dezactivat; limitele de redactare și preview 240 se aplică valorilor din raport.

</details>

- `ShopOrderEvidenceComponentTest`: selecție și lipsa capturii;
- `ShopOrderEvidenceSelectionComponentTest`: body de succes cu status 500,
  cache precedent, lipsa capturii, transport și izolarea scenariilor;
- `ShopCheckoutOrderCorrelationComponentTest`: un Confirm în browser, HTTP
  loopback și proiecția checkpoint-ului în Extent/fallback, inclusiv Fails și backlink.

Fereastra 201→500 folosește observații controlate; nu afirmă două răspunsuri HTTP
la un singur POST. Proba adaptorului introduce captura veche în fixture înaintea
marcajului și execută o singură cerere curentă; eșecul pre-HTTP nu ajunge la server.

`ShopRequestStartComponentTest` menține un POST anterior în zbor și probează
cererea curentă absentă/201/500 pentru ambele rute și adaptoare, cu un singur
Confirm și fără dispatch suplimentar. Răspunsul vechi nu dovedește comanda
curentă; identitatea necunoscută sau străină este refuzată explicit.

### Eroare API cu istoric parțial

`ShopApiRunReport` consumă snapshot-ul Core prin `ShopApiEvidenceMapper`,
în main. Request-ul eșuat primește istoricul typed înaintea finalizării
raportului, păstrând cauza primară și celelalte exchange-uri observate.

- Ultimul răspuns din altă încercare nu devine răspuns terminal.
  Un timeout sau transport eșuat nu primește HTTP 0 ori un body inventat.
- Anularea în backoff păstrează apelurile efectuate și retry-ul planificat,
  fără încă un dispatch. Publicarea nu reexecută operația business.
- `ShopTerminalExecutionComponentTest` verifică adaptorul în Extent/fallback;
  `ShopApiBusinessRunComponentTest` păstrează probele succes/FAIL și cleanup.
- Aserțiunile componente rămân în pasul standard colapsat, cu redactare înaintea
  plafonului 240. Transportul controlat rămâne distinct de verdictul live.

Producerul și disponibilitatea sunt la [Core](../../../docs/architecture/ATF_Core_Consumer.md),
iar randarea este la [Reporting](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#schimb-api-și-identitate).

### De ce raportul API nu arată ca raportul UI

API și UI folosesc aceleași setări Extent și aceeași redactare; evidence-ul
și ownership-ul resurselor diferă. `ShopApiBusinessRun`, în main, primește
intrări tipizate, factory-ul clientului și factory-ul auditului.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px","actorFontSize":"15px","messageFontSize":"12px","noteFontSize":"12px"},"themeCSS":".actor { font-size: 15px !important; } .messageText, .labelText, .loopText, .noteText { font-size: 12px !important; }","sequence":{"actorFontSize":15,"messageFontSize":12,"noteFontSize":12,"width":120,"height":42,"actorMargin":40,"messageMargin":24,"mirrorActors":false,"wrap":true,"wrapPadding":6}}}%%
sequenceDiagram
    participant Test as Test API Shop
    participant Run as Runtime main
    participant Audit as Audit per run
    participant API as Serviciu HTTP
    Test->>Run: intrări și oracol
    Run->>Audit: deschide înaintea clientului
    Run->>API: login și flow business
    alt răspuns HTTP primit
        API-->>Run: exchange observat
        Run->>Audit: păstrează exchange și validări
    else transport fără răspuns
        Run->>Audit: păstrează request și cauza originală
    end
    Run->>Run: închide coșul și clientul
    Run->>Audit: publică la finalizare inclusiv eșecul
    Audit-->>Test: artifact PASS sau FAIL
```

<details>
<summary><strong>Legendă — publicare după succes sau eșec</strong></summary>

- Auditul există înaintea clientului, încărcării credentialelor și primei cereri; păstrează și schimburile primite înaintea unui eșec catalog/cart/checkout.
- Un login HTTP respins produce exchange și validare FAIL; absența răspunsului produce request-ul cunoscut și diagnostic, fără status sau body de response inventat.
- Observația business a login-ului distinge body gol, body necapturat și JSON primit; nu atribuie automat o limitare Playwright unui răspuns HTTP respins.
- Colectarea nu face I/O de raportare în mijlocul cleanup-ului; publicarea se face după închiderea resurselor API, iar erorile secundare rămân `suppressed`.
- Eșecul inițializării/publicării raportului rămâne eroare de infrastructură; nu este declarat un artifact valid dacă publicarea atomică nu reușește.
- `ShopApiBusinessRunComponentTest` probează succesul, 401 cu/fără body, timeout la login/cart, catalog invalid, contract business FAIL, cleanup și erori de publicare.

</details>

- UI: `ShopE2eTestSupport` partajează `UiExtentReportSession`, cu acțiuni și capturi.
- SETUP și TEST BODY folosesc timing monoton explicit prin `UiPhase.measureExecution()`;
  capturile și publicarea dovezilor rămân separate. Setup-ul incomplet nu creează
  TEST BODY; flush-ul HTML și eliberarea browserului rămân în afara execuției,
  conform [contractului Reporting](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#timing-măsurat-de-caller).
- API: `ShopApiLiveSuite` selectează `ShopStandaloneApiReportTest`; testul păstrează
  oracolul și opt-in-ul, iar runtime-ul main deține execuția și artifactul.
- `reports.api` stabilește directorul; numele folosește prefixul
  `api-atf-practice-shop-standalone_`. Clasele lansate individual păstrează același lifecycle.
- Transportul controlat este declarat componentă/acceptance; nu certifică un PASS live.

Testele marcate `@ShopComponentTest` publică un raport Extent per owner, în
subdirectorul `component` din `reports.api`. Clasa individuală are un raport;
`ShopComponentSuite` declară scope `suite` și grupează clasele într-un singur artifact.

- Auditul, scenariul și verdictul rămân per invocare; parametrizările cu același
  display name nu sunt deduplicate. Două lansări nu reutilizează o sesiune închisă.
- Factory-ul de configurare și metadata este în main; Kit deține scope-ul,
  iar Reporting deține sesiunea și publicarea pe thread-ul ei.
- `@AtfReportPath` pe un participant poate activa o singură notificare după
  publicarea artifactului comun; politica nu activează și nu dezactivează auditul.
- `ShopComponentReportScopeComponentTest` probează metoda, clasa, suita,
  parametrizarea, lansările repetate, paralelismul și failure-urile de lifecycle.

Notificarea locației este independentă de generarea HTML.

| Owner | Politică și publicare |
|---|---|
| Clasă componentă | `@AtfReportPath` explicit; `ShopExtentTestExtension` conectează evenimentul final, inclusiv FAIL/abort și eșec lifecycle |
| E2E | declarația directă `@AtfReportPath(AtfReportPath.Policy.DISABLED)` suprascrie default-ul `@WithE2eHarness`, păstrând infrastructura |
| Raport comun | oricare owner activ cere o singură notificare finală |
| YAML | `reporting.console.enabled: false` suprimă mesajul global |

- `ShopReportPathComponentTest` probează politica, publicarea înaintea mesajului,
  parametrizările și lansarea prin suită.
- Fixture-urile publicării folosesc directoare unice sub `target`; nu adaugă
  rapoarte de diagnostic lângă artifactul principal al suitei.
- Declarația aparține clasei Jupiter, inclusiv la lansarea unei metode în IntelliJ;
  o adnotare pe `@Suite` nu se propagă claselor selectate.
- Detaliile lifecycle și bugetul configurabil al aserțiunilor, implicit 240,
  rămân politici separate.

[Observațiile auditului](../../src/test/atf/shop/tests/component/evidence/ShopAuditObservationsTest.java)
primesc un request capturat și verdict explicit când lipsește răspunsul HTTP.
FAIL-ul și evidence-ul terminal rămân în checkpoint; rândul `Audit API exchange`
nu este inventat. Un ecran valid nu promovează transportul eșuat la PASS.
Aceste probe locale nu folosesc browser ori serviciu extern real.

- `ShopCartAcknowledgementFixture` pregătește prima randare bounded, apoi măsoară
  acțiunea de 600 ms. Contorul DOM și cauza transportului disting refuzul
  postcondiției de un timeout anterior injecției; pointerul și zero replay rămân obligatorii.
- `ShopQuantityFixture` separă navigarea/instalarea documentului de disponibilitatea
  produsului, al cărei timeout nativ rămâne 500 ms. Stările întârziate se armează
  după pregătire; un refuz al inițializării închide resursele, păstrând cauza.

| Caz | Dovadă în raport |
|---|---|
| Metodă componentă | comparații evaluate prin `AuditedAssertions` sau `RecordedAssertions`, cu operator/nume, sursă unde există, expected, actual și rezultat |
| Lifecycle JUnit | `Component assertions` în faza în care s-au evaluat verificările: `SETUP`, `TEST BODY` ori `TEARDOWN` |
| Timing componentă | badge-ul fazei arată suma callback-urilor executate, măsurată monoton; tooltip-ul separă publicarea snapshot-ului; totalurile nu dublează aserțiunile |
| Business API și E2E | exchange-uri și validări API, respectiv evidence de browser, în nodurile lor proprii |

- Pasul standard este închis inițial; redactarea precede trunchierea, iar
  textele păstrează plafonul implicit de 240 de caractere inclusiv `…`, și după expandare.
- Comparațiile numerice ori booleene explică invariantul în engleză.
  `ShopOrderRequestStartComponentTest` distinge request-ul vechi, activarea unică
  și exchange-ul curent, inclusiv statusul HTTP de eșec, fără schimbarea oracolului.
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
<summary><strong>Legendă — auditul componentelor Shop</strong></summary>

- Muchiile sunt flux de date și ownership, nu dependențe Maven: Kit nu importă Reporting.
- Un handler JUnit nu poate ascunde o eroare deja capturată de audit. FAIL/SKIP, cauza și timing-ul rămân aliniate cu raportul, individual și prin suită.
- Comparațiile PASS nu sunt prezentate drept cauză pentru o excepție ulterioară; diagnosticul fără transport nu fabrică request ori durată HTTP.
- Durata fazei include callback-urile moștenite și parametrizate ale invocării; achiziția resursei și publicarea sunt excluse. Expandarea păstrează timpul execuției.
- Sumele fazelor/scenariilor nu sunt wall-clock al suitei; zero măsurat rămâne valid. Fixture-urile de clasă reușite nu sunt distribuite între scenarii.
- `AssertionAuditRun` închide sesiunea comună la owner; fiecare invocare primește de la acel owner bugetul configurat `reporting.assertionMaxDisplayCharacters`, înaintea colectării, inclusiv peste implicitul 240. Valoarea efectivă apare în `Overview → System`, la `Assertion preview`.
- Fiecare invocare închide numai scenariul său. Două suite au owneri separați chiar în același launcher.
- [Kit](../../../lib/README.TestKit.md#scope-și-integrare) deține delegarea, colectarea pe invocare și reconcilierea rezultatului; consumerul injectează redacția și configurația.

| În schemă | Sens complet |
|---|---|
| Test | Test componentă Shop |
| Adaptor | Adaptor Shop |
| Assertion report | AssertionAuditReport |
| Owner | Owner class / suite |
| Assertions | Component assertions |
| verifică | verifică integral |
| transportă | rânduri sigure + timing pe faze |
| împrumută | împrumută sesiunea |
| publică | publică colapsat |

</details>

<details>
<summary><strong>Detalii — auditul componentelor Shop</strong></summary>

- [Reporting](../../../docs/reporting/ATF_Reporting_Library_Atlas.md#verdict-și-aserțiuni) deține nodul, lifecycle-ul publicării și randările Extent/fallback.

- Mesajul final urmează închiderea ownerului comun; schimbarea preview-ului aserțiunilor nu modifică numărul artifactelor sau politica opt-in a căii.

- Metodele moștenite, parametrizarea și lifecycle-ul folosesc aceeași politică; scope-ul nu se propagă implicit pe alte thread-uri.

</details>

`ShopComponentPhaseTimingComponentTest` verifică legătura reală cu Kit/Reporting,
callback-urile moștenite, titlurile parametrizate identice și raportul unic,
atât prin suită, cât și la rularea unei metode individuale.

În component suite, `ShopApiEndpointMatrixTest` verifică invariants comune de
transport; `ShopApiContractVariantTest` și `ShopApiScreenFlowTest` adaugă
aserțiunile semantice distincte pentru payload și propagarea datelor. Suprapunerea
unei rute este intenționată când dovada diferă; matricea nu substituie testul
semantic și niciun fixture mock nu este prezentat ca dovadă de comportament live.

Contractul live păstrează următoarele protecții:

- filtrarea verifică apartenența fiecărui produs la categoria cerută, iar
  sortarea compară prețurile numeric, nu lexicografic;
- `ShopApiCartScope`, în main, deține coșul izolat, verifică read-back după update și
  remove și confirmă coșul gol la cleanup; DELETE-ul nu este repetat;
- operațiile mutative au o singură încercare; cleanup-ul pe succes și după
  întrerupere are probe deterministe, fără a fabrica o eroare remote;
- fixture-ul autentificat este precondiție, nu garanție permanentă; un 401
  oprește flow-ul, iar credentialele nu ajung în documentație sau raport.

Auditul interactiv folosește artifactul nou produs de adaptorul Shop cu
transport controlat, fără a repeta mutații remote pentru a verifica rendererul.
Se compară cu UI+API schema `Request → Response → Execution`,
`AUTH PROFILE`/`AUTH TYPE`, JSON-ul redactat și starea disclosures.

Scroll-ul local, glyph/ARIA, redeschiderea părinților și Fails → Tests se verifică
în MCP/ATF Debug. Lizibilitatea la lățime mică este un contract al layout-ului
Reporting, separat de succesul HTTP și de mapping-ul Shop.

### Limita dintre testele Shop și biblioteca Reporting

Aplicăm [regula comună de ownership](../../../docs/execution/ATF_Testing_Guide.md#owner-ul-testului-business-adaptor-sau-infrastructură);
secțiunea de mai jos fixează numai exemplele și limitele specifice Shop. Owner-ul
se stabilește după invariantul afirmat, nu după faptul că testul publică un raport.

| Invariant | Owner și exemplu | Nu se mută aici |
|---|---|---|
| Intenție, rute, ordine și redactare business Shop | Shop; `ShopApiContractReportComponentTest` și `ShopApiCallAuditReportComponentTest` verifică semantica adaptorului și asocierea exchange-urilor | markup Extent sau implementarea rendererului |
| contractul Reporting selectat: ierarhie HTML, tabele, disclosure și randare | ghidul bibliotecii descrie contractul; Shop verifică adaptorul local de raport | politica Shop pentru înregistrare/adresă |
| Adnotări, resolver-e și cleanup generic, exclusiv pentru teste | JAR-ul bibliotecii Test Kit selectate | screenshot policy, profilul Shop sau browser harness |

Fiecare consumer își verifică ownership-ul request-urilor și maparea business
față de biblioteca Reporting selectată. Shop păstrează aserțiunile sale despre
intenții și apeluri distincte `/users/login`.

<details>
<summary><strong>Delimitarea probelor locale și a celor reutilizabile</strong></summary>

| Probă curentă | Contract care rămâne Shop | Contract comun din biblioteca consumată de J1 |
|---|---|---|
| `ShopApiAuthenticationSchemaTest` | profilul/mecanismul prin mapper și browser journal; lipsa credentialelor din ambele artifacte | contractul Reporting selectat descrie etichetele canonice și proiecția; Shop verifică maparea locală |
| `ShopApiCallAuditReportComponentTest` | asocierea intenției/statusului la exchange, lipsa contractului explicit și diagnosticul auditului | contractul Reporting selectat descrie randarea retry-ului și proiecția diagnosticelor |
| `ShopApiBodyRedactionReportTest` | politica Shop pentru înregistrare/adresă, body malformed și ieșirea efectivă a adaptorului | contractul Reporting selectat descrie redactarea generică; Shop verifică ieșirea sa efectivă |
| `ShopE2eFailureBoundaryTest` | eroarea business rămâne primară când publicarea dovezii și close eșuează; secundarele sunt suprimate în ordine | închiderea inversă prin `FailureAwareCleanup` este probată direct în Test Kit |
| `ShopScreenshotPolicyTest` | maparea politicii și precedența YAML față de opțiunea legacy | contractul Reporting selectat descrie filtrarea providerului înainte de captură |

Proba retry locală verifică attempts/history/provenance prin mapper și modelul
publicat de Shop, inclusiv contractul login inițial. Contractul Reporting
selectat descrie pipeline-ul în Extent, fallback și UI+API, inclusiv retry-ul
epuizat. Lifecycle-ul cleanup și filtrarea capturii sunt descrise de contractul
bibliotecii, nu duplicate în Shop.

Probele pentru asocierea intenției/statusului, eșecul JUnit și datele personale
rămân locale: verifică apelarea adaptorului și politica Shop, nu layout-ul.
Un gate neutru nu poate înlocui siguranța artifactului produs de aplicație.

</details>

Diagnoză punctuală a componentelor cu API exchanges prin transport controlat:

```text
mvn -pl atf-test-practice-shop -am "-Dtest=ShopApiClientContractTest,ShopApiContractVariantTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

<a id="shop-browser-selection"></a>

### Rularea scenariilor Shop în browser

Pregătește [mediul izolat pentru browser](../execution/README.md#isolated-ui-execution). Suita poate crea un cont sintetic pe serviciul ales. Scenariul cu un cont existent cere datele locale de test.

Un singur journey guest UI + API:

```text
mvn -pl atf-test-practice-shop -am "-Dtest=ShopPurchaseE2eTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.practice.shop.e2e.enabled=true" test
```

Toate cele cinci variante E2E în ordinea suitei, cu setup-urile autentificate și
efectele remote aferente:

```text
mvn -pl atf-test-practice-shop -am "-Dtest=ShopE2eSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.practice.shop.e2e.enabled=true" test
```

- `ShopUiOnlySingleFlowPurchaseE2eTest` repetă journey-ul guest UI-only cu altă
  grupare a evidence-ului; nu reprezintă un caz business nou.
- Suita păstrează deocamdată această variantă; criteriile pentru reducerea
  rulării sale live sunt în
  [Contractul acceptanței business](../../../docs/execution/ATF_Testing_Guide.md#acceptanța-business-individual-și-prin-suită).

E2E autentificat cu cont existent necesită fixture-ul local descris mai sus.
`ShopNewAccountPurchaseE2eTest` și `ShopE2eSuite` pot crea conturi în demo-ul
extern; rulează-le numai când accepți acel efect remote.

Pornirea unei clase sau suite E2E din IntelliJ deschide browserul către aplicația
live; nu există un opt-in prin property pentru această execuție. Pentru
verificări fără browser și fără mutații în serviciul demo, pornește una dintre
suitele component. `ShopAuthenticatedPurchaseE2eTest` rulat singur cere fixture-ul
local, în timp ce `ShopNewAccountPurchaseE2eTest` face înregistrarea sintetică
remote.

Pentru rulare individuală din Maven cu un cont existent:

```text
mvn -pl atf-test-practice-shop -am "-Dtest=ShopAuthenticatedPurchaseE2eTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

<a id="shop-live-api-selection"></a>

### Rularea suitei Shop pe API-ul live

Pregătește [datele de autentificare pentru test](../execution/README.md#override-uri-suportate). Suita contactează serviciul Shop ales și poate modifica un coș izolat.

<details>
<summary><strong>Comanda Maven</strong></summary>

~~~powershell
mvn -pl atf-test-practice-shop -am "-Dtest=ShopApiLiveSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.practice.authenticated-e2e=true" test
~~~

</details>

| Proba | Boundary și efect | Criteriu de verificare |
|---|---|---|
| `ShopStandaloneApiReportTest` | Opt-in prin `atf.practice.authenticated-e2e=true` și fixture autentificat în `src/test/resources`; verifică sort/filter, update/remove cu read-back pe coș izolat și checkout/payment, fără invoice final. | Rulare autentificată `LIVE / HTTP`, contracte business trecute și cleanup confirmat; un login eșuat publică diagnosticul și nu validează mutațiile ulterioare. |
| Suitele unit/component | Variații de request, validator și lifecycle cu vecini controlați; fără cont și fără trafic către serviciul extern. | Deterministe; nu sunt prezentate ca dovadă a semanticii serverului. |

Probele componente verifică runtime-ul, contractele și artifactele pentru succes,
HTTP respins, transport fără răspuns și cleanup eșuat. Rularea autentificată live
verifică separat comportamentul serverului; un raport 401 auditabil nu certifică un flow reușit.

Testele locale Shop inspectează ieșirea raportului cerută de scenariile lor;
[contractul bibliotecii Reporting selectate](../../../docs/reporting/ATF_Reporting_Library_Atlas.md) descrie interacțiunea comună.
Maparea business rămâne în Shop.
Login-ul API nu dovedește automat autentificarea UI a aceluiași cont.

</details>

## Observații de catalog absente

Proiecția aserțiunilor de produs păstrează cele șase rânduri denumite când captura căutării sau a detaliului lipsește. Observațiile absente produc eșecul verificărilor proprii; nu se inventează un schimb sau un răspuns reușit. [Regresia proiecției](../../src/test/atf/shop/tests/api/unit/exchange/ShopApiAssertionsTest.java) păstrează comportamentul existent pentru capturile prezente.
