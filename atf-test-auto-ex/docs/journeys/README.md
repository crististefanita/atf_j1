# AutoEx — Parcursuri și sincronizare

## Pe scurt

Tranziții de pagină, ciclul contului, observații cauzale și condiții de business.

[Prezentarea modulului](../../README.md) · [Indexul documentației](../README.md)

## Contractul testelor AutoEx

<details>
<summary><strong>Contract, owneri și probe — Contractul testelor AutoEx</strong></summary>


- `@AtfE2eTest` și `@AtfTestChannel(UI/UI_API)` clasifică testele după
  boundary și canal; varianta UI este selecția uzuală de business.
- Contractul comun `@AtfUiEvidence` din Test Kit declară separat forma flow-ului
  și politica de captură; adaptorul AutoEx îl mapează în profilul Reporting.
  Varianta cu o captură la succes folosește `FINAL_AND_FAILURE`: nu adaugă
  capturi la checkpoint-uri, dar păstrează captura terminală și una la failure.
  `CONFIGURED` moștenește axa reală din `reports.evidence`; capturile absente
  acolo moștenesc politica Reporting. Declarațiile directe și compuse sunt
  rezolvate înainte de resurse, cu diagnostic de conflict; metadata nu pornește
  singură browserul sau lifecycle-ul.
- `@UiReportSubdirectory("auto-ex")` și `@AtfConsoleMessages(DETAILS)` păstrează
  output-ul și diagnosticul consumerului în locația/politica stabilite.
- `AutoExE2eExtension` compune sesiunea per test; `AutoExE2eSuite` rulează
  clasele secvențial și partajează raportul.

### Configurarea evidence-ului

| Cheie sub `automationExercise.reports.evidence` | Default | Efect |
|---|---|---|
| `flowMode` | `screen-checkpoints` | `screen-checkpoints` sau `unified-flow` |
| `screenshotPolicy` | moștenește Reporting | `each-checkpoint`, `final-only`, `failure-only`, `final-and-failure`, `none` |
| `actionDetailsMode` | `included-collapsed` | `included-collapsed` sau `summary-only` |

Precedența este configurație → axă explicită din `@AtfUiEvidence`, directă ori
compusă. Alegerea canalului rămâne separată; configurația evidence-ului nu
activează API-ul, nu alege pași business și nu permite replay-ul unei mutații.
Cheile și valorile necunoscute sunt respinse înaintea browserului.

### Gate-ul coșului și ownerul contului

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-28px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Journey["Journey"] -->|cere checkout| Business["Cart flow"]
    Business -->|observă| Port["Cart port"]
    Port -->|implementat de| UI["Adaptor UI"]
    UI -->|așteaptă bounded| Identity["Identitate<br/>vizibilă"]
    Identity -->|observă| Snapshot
    UI -->|operează| Page["CartPage"]
    Page -->|instrumentează| Recorder["Recorder"]
    Business -->|compară| Snapshot["Expected<br/>/ observed"]
    Business -->|publică| Adapter["Assertions"]
```

<details>
<summary><strong>Legendă — gate și lifecycle fără ownership în pagini</strong></summary>

- `AutoExCartFlow` nu importă browser, JUnit, configurație sau Reporting. Citește un snapshot, compară produs/preț/cantitate/total și permite checkout-ul numai după gate PASS și publicarea rezultatului.
- Lipsa observației eșuează.
- `AutoExCartUiFlow` implementează portul prin `CartPage`; mapperul de evidence păstrează cele patru aserțiuni și checkpoint-ul existent. Timeout-ul ori publicarea eșuată nu autorizează continuarea sau repetarea mutației.
- `AutoExAccountLifecycle` aparține `AutoExE2eRun`. Toate instanțele `AccountPage` și cleanup-ul văd aceeași identitate și aceeași stare de ștergere.
- O creare incertă rămâne urmărită; altă identitate sau un cont împrumutat nu primește drept de ștergere. O ștergere începută fără confirmare nu se repetă.
- După înregistrare, `AutoExCheckoutFlow` recitește identitatea și coșul curent înainte de checkout. Expected-ul identității este `signupName()` al contului creat de acest test; expected-ul coșului vine din configurația produsului.
- `AutoExCheckoutAccess` publică cinci comparații în `CHECKOUT_PRECONDITIONS`: client, produs, preț, cantitate și total. Un cont absent/străin, o diferență sau publicarea eșuată blochează unica activare; fără refacerea contului/coșului.
- Gate-ul business nu importă browser, configurație sau Reporting. Adaptorul `AutoExCheckoutUiFlow` observă paginile, iar mapperul păstrează comparațiile complete înaintea preview-ului configurat.

| În schemă | Sens complet |
|---|---|
| Journey | Purchase journey |
| Cart port | AutoExCartPort |
| Recorder | PlaywrightActionSequence |
| Expected / observed | Expected + observed order line |
| Assertions | AutoExCheckoutAssertions |
| operează | citește și acționează |
| publică | publică rezultatul |

</details>

<details>
<summary><strong>Detalii — gate și lifecycle fără ownership în pagini</strong></summary>

- Eșecul business rămâne cauza primară chiar dacă publicarea eșuează; cauza publicării devine suppressed.

- `AutoExCheckoutAccessComponentTest` și `AutoExCheckoutUiGateComponentTest` probează modelul și etapa publică reală de review, inclusiv refuzurile; vocabularul purchase păstrează cele 14 checkpoint-uri distincte.

- `AccountPage.awaitLoggedInName()` folosește `AutoExCustomerIdentityObservation`: observație read-only, identitate unică, vizibilă și cu text nevid, în bugetul nativ existent. Locatorul așteaptă textul nevid prin Playwright, inclusiv după înlocuirea documentului; nu face polling prin citiri `count()` în tranziție.

- Expected-ul clientului rămâne exclusiv la gate-ul business.

- Absența permanentă, textul gol sau selectorul ambiguu opresc observația; diagnosticul păstrează URL-ul, cardinalitatea, vizibilitatea, ultimul text și cauza nativă. Clientul străin vizibil este refuzat de gate, fără checkout.

- `loggedInNameIfPresent()` rămâne observație imediată pentru callerii săi; review-ul checkout-ului folosește capabilitatea bounded. Proba browser locală `AutoExCustomerIdentityObservationComponentTest` trece prin pagină și adaptor; fixture-urile acoperă identitatea întârziată, străină imediat/întârziat, absentă, goală, ambiguă, textul întârziat și documentul înlocuit.

- Vizibilitatea după deadline nu prelungește bugetul și nu permite checkout-ul după refuz.

</details>

| Probă locală | Ce demonstrează |
|---|---|
| `AutoExCartFlowComponentTest` | ordinea observație/gate/publicare/checkout; câmp greșit, lipsă, timeout și cauză primară păstrată |
| `AutoExCartDomComponentTest` | portul folosește pagina și recorderul real; prețul greșit blochează click-ul și produce un singur failure corelat în Extent |
| `AutoExRuntimeBoundaryComponentTest` | răspunsul 2xx, 503, `requestFailed` și lipsa schimbului; vecini de rută/metodă/resursă, corelarea transport/modal și ownership-ul assertions API |
| `AutoExAccountLifecycleComponentTest` | owner comun paginilor, create incert, identitate diferită și delete început fără confirmare |

Raportul componentei DOM conține intenționat un scenariu PASS și unul FAIL.
Testul trece numai dacă ambele rezultate și blocarea checkout-ului sunt corecte;
aceasta este o probă controlată, distinctă de raportul E2E al magazinului public.

### Etapele purchase și adaptorul UI

`AutoExPurchaseJourney.execute` este composition root-ul: capturează catalogul,
profilul, plata demo și destinația cleanup în `AutoExPurchaseInputs`, păstrează
căutarea și precondiția API, apoi compune coordinatorul cu adaptorul per purchase.
`AutoExPurchaseFlow` cunoaște nouă etape semantice, fără browser, configurație,
JUnit sau Reporting. `AutoExPurchaseUiFlow` deține paginile și observațiile UI;
`AutoExPurchaseAssertions` proiectează regulile existente în rândurile raportului.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Root["Compoziție"] -->|capturează| Inputs["Inputs"]
    Root -->|compune| Flow["Purchase flow"]
    Inputs -->|alimentează| Adapter["Adaptor UI"]
    Flow -->|cere o etapă| Adapter
    Adapter -->|publică verdictul| Gate{"Checkpoint"}
    Gate -->|PASS| Next["Etapa următoare"]
    Gate -->|FAIL sau eroare| Stop["Cleanup"]
```

<details>
<summary><strong>Legendă — gate-uri înaintea mutației următoare</strong></summary>

- Ordinea rămâne product → add → cart → registration → review → payment → order → invoice → cleanup.
- Cart păstrează `AutoExCartFlow` și excepția sa business, inclusiv cauza de publicare.
- UI/API păstrează același checkpoint, observația pasivă după add și confirmarea UI: răspunsul respins/neobservat nu așteaptă modalul de succes; timeout-ul modalului după 2xx produce comparația UI eșuată la checkpoint.
- `AutoExPurchaseFlowComponentTest` verifică oprirea fără retry la fiecare etapă; `AutoExPurchaseUiAdapterComponentTest` probează paginile/adaptorul reale cu port instrumentat, inclusiv valori absente și transport fără confirmare.
- Nicio extracție nu demonstrează singură echivalența tuturor profilelor remote.

| În schemă | Sens complet |
|---|---|
| Compoziție | Journey · composition root |
| Inputs | Purchase inputs · expected independente |
| Purchase flow | Purchase flow · ordinea etapelor |
| Adaptor UI | UI adapter · pagini + observații |
| Etapa următoare | etapa următoare |
| Cleanup | oprire + lifecycle cleanup |

</details>


</details>

## Confirmarea tranziției către produs

`ProductsPage` transmite numele configurat prin `AutoExCatalogPagePort` către
`AutoExProductTransition`. Consumerul validează ruta numerică same-origin fără
query/fragment înaintea singurului click nativ.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Click["Un click nativ"] -->|commit| Document["Document<br/>GET observat"]
    Document -->|520, 525 sau queue-full| Recover["GET exact,<br/>bounded"]
    Recover -->|aceleași încercări| Document
    Document -->|2xx + ruta deținută| Product["Numele<br/>configurat"]
    Product -->|confirmă| Audit["Acțiune<br/>+ verdict"]
```

<details>
<summary><strong>Legendă — deadline, refuz și dovadă</strong></summary>

- **Document** înseamnă metoda, statusul și URL-ul răspunsului principal; un heading aparent corect într-un răspuns 403 nu autorizează continuarea.
- Dacă reclama apare după pointer, handlerul existent poate activa o singură dată controlul vizibil `Close`, în același buget. Activarea DOM explicită rămâne distinctă de pointer; nu se repetă clickul pe produs și nu se ocolește reclama prin navigare directă.
- Lipsa ori ambiguitatea Close păstrează FAIL.
- Faptul child `Google vignette Close` este INFO și include durata observată; aceasta este deja cuprinsă în `Click` și nu se adună din nou la timing.
- **GET exact** refolosește politica AutoEx și bugetul aceleiași acțiuni; scope-ul păstrează numărul încercărilor între observații. Backoff-ul care nu încape este refuzat; POST-ul și originea străină nu se recuperează.
- **Numele configurat** este comparat cu heading-ul vizibil independent. Numele greșit, documentul incomplet ori înlocuit și epuizarea încercărilor păstrează FAIL.
- **Observația bounded** așteaptă nativ heading-ul sau mesajul queue-full și citește identitatea DOM și textul locatorului rezolvat într-un singur snapshot, fără parsarea mesajului ori o citire separată de vizibilitate. URL-ul deja confirmat nu este așteptat din nou; documentul GET este verificat înaintea observației și înaintea acceptării produsului, în același deadline.
- Dublurile adaptorului Purchase implementează intenția typed `openFirstProduct(expectedProduct)`, nu vechiul click de nivel inferior. Refuzul acestei tranziții păstrează aceeași excepție și oprește atât checkpoint-ul business ulterior, cât și adăugarea în coș.

</details>

<details>
<summary><strong>Detalii — deadline, refuz și dovadă</strong></summary>

- **Deadline determinist** este probat prin ownerul real `clickAndAwait`, cu ceas controlat în `ObservationBudgetComponentTest` la UI: pointerul, observațiile și verificarea finală consumă același buget de 1100 ms. Epuizarea nu publică PASS și nu reexecută pointerul.

- **Fixture browser** pregătește documentul și captura de randare în bugetul existent de navigare de 3 secunde, fără activări ori request-uri de produs. Acțiunea funcțională păstrează 1100 ms; testul nu mai deduce respectarea deadline-ului din timpul wall-clock al browserului sau din două GET-uri lente.

- Proba `AutoExReadOnlyBudgetBoundaryComponentTest` măsoară timeout-urile trimise adaptorului browserului pentru două recuperări GET reale: ambele împrumută bugetul rămas, iar a doua primește mai puțin decât prima. Contorul independent confirmă un pointer și trei GET-uri totale; un timeout reînnoit este respins.

- **Audit** include durata unică a activării și confirmării, cauza originală și metoda/statusul/path-ul observat. Recuperarea GET nu dublează durata printr-o a doua acțiune timed și nu repetă clickul, contul, coșul ori plata.

`AutoExProductTransitionComponentTest` verifică nominalul, heading întârziat, 520/525/queue-full recuperabil, inclusiv queue-full întârziat cu whitespace normalizat de locator, 520/525 persistent, POST 525, 403, produs greșit ori ambiguu, document lipsă, țintă nesigură și POST. Probează și reclama post-click: Close întârziat, lipsă, ambiguu, fără ieșire și continuare către 520→200, cu contoare native independente.

</details>

## Journey-ul de cumpărare

<details>
<summary><strong>Detalii — journey-ul de cumpărare</strong></summary>

Scenariul combină [Test Case 14 — Place Order: Register while Checkout](https://automationexercise.com/test_cases#collapse14)
cu [Test Case 24 — Download Invoice after purchase](https://automationexercise.com/test_cases#collapse24):

1. deschide magazinul și caută produsul configurat;
2. verifică produsul, prețul, disponibilitatea și cantitatea în detalii/coș;
3. înregistrează un cont sintetic în checkout și verifică adresele și comanda;
4. finalizează plata demo, verifică confirmarea și descarcă factura;
5. șterge contul sintetic și verifică starea terminală.

`CheckoutPage.downloadInvoice()` transmite numele și calea artifactului către
`AutoExInvoiceReader`, care citește conținutul observat fără browser sau verdict.
`AutoExInvoiceValidator` compară numele, clientul, suma și disponibilitatea;
`AutoExInvoiceAssertions` doar convertește rezultatele pentru Reporting.

| Limită | Probă componentă |
|---|---|
| Citire UTF-8, artifact absent și eroare IO păstrată | `AutoExInvoiceComponentTest` |
| Identitate/sumă/fișier greșit, fără completarea observației din expected | `AutoExInvoiceComponentTest`, `AutoExPurchaseBusinessComponentTest` |
| Comanda și factura remote | journey-ul E2E; componentele nu certifică serviciul public |

| Etapă | Așteptare business | Sursa așteptării |
|---|---|---|
| Căutare și produs | identitate, preț exact și disponibilitate | catalogul YAML |
| Coș | produs, preț unitar, cantitate și total de linie | catalog + calculul cantității |
| Checkout | destinatar, companie, ambele linii de adresă, localitate/stat/cod poștal, țară și telefon, în ambele adrese | profilul de înregistrare YAML |
| Review order | aceeași linie din coș și totalul general | catalog + totalul calculat |
| Plată demo | formular și confirmarea comenzii | contractul UI al site-ului |
| Factură | fișier descărcat, clientul și suma acestei comenzi | identitatea și totalul curente |
| Cleanup | cont șters și revenire la magazin | identitatea creată în această execuție |

`AutoExCheckoutAssertions` compară liniile adreselor după normalizarea
spațiilor de prezentare și folosește aceeași regulă pentru rândul din coș și
checkout. Un nume corect nu poate ascunde un cod poștal, telefon, preț sau
cantitate greșite.

### Validarea completă a sumei facturii

Validatorul extrage clauza de după `total purchase amount is`, cu prefixul
opțional `Rs.` case-insensitive. Clauza se termină la sfârșitul liniei/artifactului
sau la punctul de propoziție urmat de spațiu orizontal ori sfârșit; punctele zecimale
și spațiile interne rămân parte din observație.

| Criteriu | Contract |
|---|---|
| Sintaxă | cifre ASCII, opțional punct și cel puțin o cifră fracționară; fără semn, exponent, sufix ori separatori de mii |
| Valoare | `BigDecimal.compareTo` cu expected-ul independent; `1000`, `1000.0` și `1000.0000` sunt echivalente |
| Diagnostic | valoarea observată completă, fără prefixul valutar și punctuația propoziției; fără reparare din expected sau dintr-un prefix numeric |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Amount["Sumă observată"] -->|extrage| Syntax["Sintaxă"]
    Syntax -->|validă| Value["BigDecimal"]
    Syntax -->|invalidă| Check["Invoice amount"]
    Value -->|compară| Check
```

<details>
<summary><strong>Legendă — observație, sintaxă și verdict</strong></summary>

- Observerul captează faptele browserului; verificarea readiness evaluează starea așteptată a produsului. Un răspuns reușit nu confirmă singur journey-ul.


| În schemă | Sens complet |
|---|---|
| Sumă observată | clauza citită din artifact; nu este completată din expected |
| Sintaxă | validează întregul token, inclusiv spațiile și sufixele neacceptate |
| BigDecimal | compară numai observația sintactic validă cu totalul așteptat |
| Invoice amount | FAIL la sintaxă invalidă sau valoare diferită; PASS numai dacă ambele criterii sunt îndeplinite |

</details>

`1000.00oops`, `1000.00.99`, `1000,99` și `1000 99` rămân FAIL cu actual-ul
fidel; `1000.00. Thank you.` păstrează forma nominală. Numele fișierului,
clientul și disponibilitatea au checks independente. Ambele overload-uri
`AutoExInvoiceAssertions` păstrează verdictul și valorile; adaptorul și preview-ul
nu reevaluează suma și nu schimbă limita configurată de afișare.

[AutoExInvoiceComponentTest](../../src/test/java/atf/autoex/tests/component/journey/AutoExInvoiceComponentTest.java)
probează fișierul real UTF-8, formele invalide, scalele echivalente și ambii
adaptori prin aserțiuni auditate. Acceptanța de publicare rulează același
checkpoint pe artifacte locale, individual și prin suită restrânsă: JUnit și
Extent păstrează FAIL-ul, iar cazul sănătos rămâne PASS în raportul comun.
Această probă nu certifică o factură defectă a serviciului public și nu repetă download-ul.

### Descărcarea cauzală a facturii

`CheckoutPage` cere download-ul prin portul checkout; `AutoExE2eRun` compune
`AutoExInvoiceDownload`, iar `PlaywrightActionSequence.download(...)` înregistrează
activarea și așteptarea evenimentului într-o singură acțiune măsurată.

| Observație | Decizie în bugetul inițial |
|---|---|
| Eveniment Download primit | citește artifactul; validatorul compară independent clientul și suma |
| Document principal queue-full, GET pe exact href-ul invoice same-origin | poate relua numai acel GET, conform `storeAvailability`; clickul nu se repetă |
| POST, document străin sau altă rută | refuză recuperarea; nu substituie metoda ori ținta |
| Eveniment absent, încercări epuizate sau backoff care nu încape | FAIL al acțiunii Download, cu durată și cauză; fără deadline nou |

- Ruta acceptată este `/download_invoice/` urmată de sufixul numeric observat,
  fără query sau fragment. Nu se deduce o factură din expected ori dintr-un fișier vechi.
- Listener-ele sunt scoped operației și se elimină la succes sau eșec. Cleanup-ul
  distinct este suppressed pe cauza inițială, fără self-suppression.
- `AutoExInvoiceDownloadComponentTest` probează descărcarea, queue-full, refuzurile
  și clickul unic; `PlaywrightDownloadComponentTest` protejează recorderul generic.

`AutoExInvoiceValidator` verifică textul facturii; mapperul păstrează rezultatul.
Un fișier existent, dar gol ori al altei comenzi, produce FAIL. Aceste reguli sunt probate
cu date business pozitive și negative în `AutoExPurchaseBusinessComponentTest`.

- Catalogul, identitatea și plata folosesc valori demo din YAML; emailul și
  parola sunt unice pentru fiecare execuție.
- Cleanup-ul contului este armat înainte de submit-ul înregistrării, iar o eroare
  de cleanup nu maschează cauza primară.
- Capturile redactează câmpurile de formular. Valoarea returnată de `Get text`
  este folosită numai în aserțiunea din memorie; recorderul `atf-ui` păstrează
  `[REDACTED]` în raport și trace, fără să împiedice validarea textului real.

- Înainte de citirea fiecărei adrese, `AccountPage` așteaptă numele sintetic
  configurat în containerul de delivery, respectiv invoice.
- Journey-ul validează apoi adresa completă și order review-ul folosind
  condiția semantică `waitForText`, nu un `sleep` fix.
- `AutoExCheckoutAddressComponentTest` verifică ordinea așteptare → citire pentru
  ambii locatori; acțiunea generică rămâne deținută de `atf-ui`.

- Dialogul CMP este tratat prin interfața vizibilă, cu alegerea minimă pentru
  scopurile opționale.
- Dacă apare vignette-ul Google, handler-ul consumerului activează explicit
  controlul vizibil „Close” și verifică dispariția fragmentului din URL.
- Handler-ul nu ascunde/șterge overlay-ul, nu fabrică hash-uri și nu folosește
  click forțat; mecanismul opt-in este delimitat mai jos.
- În cleanup, o pagină rămasă pe `#google_vignette` este înlocuită prin navigare
  explicită la magazin înaintea ștergerii contului. Navigarea este înregistrată
  de ATF și nu reexecută plata; failure evidence este capturat înainte de
  recuperare și verdictul inițial rămâne FAIL.

### Vignette și activare JavaScript

AutoEx folosește `zoomPercent: 70`. Numai controlul Close al unei vignette reale
apelează `clickWithJavaScript(..., postcondition)` din `atf-ui`; restul acțiunilor
business rămân click-uri pointer Playwright. Configurația nu schimbă silențios
zoom-ul și nu activează fallback JavaScript general.

| Responsabilitate | Owner / contract |
|---|---|
| Controlul reclamei | `AutoExVignetteHandler`: fragment vignette prezent și un Close vizibil în frame |
| Încărcare asincronă | numai după observarea fragmentului, așteaptă read-only un Close vizibil/activ în iframe, în timeout-ul browserului; fără `sleep` sau pauză pentru provocarea reclamei |
| Reclama lipsește | `dismissIfPresent` întoarce imediat `false`; dacă fragmentul dispare singur în timpul așteptării, nu inventează un click Close |
| Observație pasivă | înaintea activării, `Observed Google vignette` păstrează URL-ul real și zoom-ul CSS calculat; nu solicită și nu modifică reclama |
| Activare | `atf-ui`: țintă unică/activă, un singur `HTMLElement.click()`, fără retry automat |
| Rezultat | callback read-only așteaptă eliminarea fragmentului; acțiunea trece numai după acesta |
| Raport | rând distinct `JavaScript click`, selector real, durată și observație explicită „not a trusted pointer click” |
| Limită | activarea DOM nu certifică geometria pointerului la 70% sau succesul pasului business următor |

Probele generice ale API-ului aparțin `atf-ui`; AutoEx verifică reclama apărută
natural în flow-urile reale UI/UI_API, fără teste artificiale de reclamă.
Geometria pointerului la 70% are contract și probe neutre la
[ownerul UI](../../../atf-ui/README.md#geometria-nativă-a-contextului).
Contextul folosește viewport CSS și DPR native, fără zoom CSS injectat.
Observația CSS a vignette-ului descrie pagina, separat de scala contextului;
politica explicită Close și verificarea fragmentului rămân neschimbate.

- Vignette-ul este opțional și controlat de site/AdSense. Setarea efectivă de
  eligibilitate/frecvență a acestui magazin nu este cunoscută de ATF.
- O reclamă în catalog nu demonstrează întreruperea ștergerii. Nu resetăm
  frecvența prin cookies/storage și nu lungim artificial flow-ul ca să obținem
  încă o reclamă; acceptanța tranziției rămâne distinctă de regresia nominală.

### Contul creat și cleanup-ul sub vignette

Cleanup-ul tratează și documentul vizibil `queue full` rămas după payment.
Păstrează eșecul inițial și revine printr-un GET la Home înaintea verificării identității.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Failure["Eșec"] -->|păstrează cauza| Evidence["Dovezi"]
    Evidence -->|document întrerupt| Home[GET Home]
    Home -->|verifică| Identity["Identitate"]
    Identity -->|o singură dată| Delete[Delete account]
```

<details>
<summary><strong>Legendă — recuperare fără replay de payment</strong></summary>

- Triggerul este documentul din afara hostului configurat sau mesajul vizibil exact `queue full`; ruta POST nu este reîncărcată.
- Home folosește politica GET bounded existentă. Eșecul recuperării este secundar față de cauza business; nu autorizează o a doua înregistrare sau plată.
- O altă identitate ori o ștergere deja pornită blochează mutația. Confirmarea cere URL-ul, heading-ul și o singură navigare de ștergere, ca în flow-ul nominal.
- `AutoExAccountCleanupRecoveryComponentTest` verifică documente reale în browser cu răspunsuri locale controlate; nu certifică disponibilitatea serviciului public.

| În schemă | Sens complet |
|---|---|
| Eșec | Eșec business |
| Dovezi | Failure evidence |
| Identitate | Identitate deținută |
| o singură dată | permite o singură dată |

</details>

| Situație observată | Comportament | Limită de siguranță |
|---|---|---|
| Crearea este confirmată | `AccountPage` reține confirmarea înaintea checkpoint-ului și a navigării Continue | schimbarea paginii nu transformă contul creat într-un cleanup `NO_OP` |
| Submit-ul creării este întrerupt | păstrează și faptul că încercarea a început; dacă documentul magazinului s-a pierdut, îl redeschide și încearcă login-ul identității curente | nu presupune că lipsa confirmării înseamnă cont inexistent; eșecul rămâne primar |
| Cleanup începe sau este întrerupt pe vignette | navighează la Home și publică triggerul și destinația observate | cel mult o reluare după o întrerupere nouă; fără DOM injectat, hash fabricat sau retry de plată |
| Clientul este delogat | reautentifică numai contul sintetic deja confirmat | numele din header trebuie să coincidă exact cu identitatea rulării înainte de Delete account |
| Ștergerea este confirmată | dezarmează imediat callback-ul, înaintea capturii și a Continue | o eroare ulterioară nu repetă ștergerea unui cont deja eliminat |

Ordinea generică a capturii, conservarea cauzei primare și a erorilor
`suppressed` sunt probate în Test Kit. Recuperarea și ștergerea reușite nu
promovează failure-ul inițial la PASS; eșecul cleanup-ului rămâne secundar.
Activarea reclamei și recuperarea business sunt mecanisme distincte: închiderea
overlay-ului nu este acceptată drept confirmare a creării sau ștergerii contului.

### Delete account — navigare întreruptă

Ștergerea este legată de contul sintetic al rulării, nu de un heading generic.
`AutoExAccountDeletionAttempt` observă pasiv request-urile către endpoint-ul
configurat, dinaintea click-ului până la confirmare; nu schimbă traficul și nu
depinde de activarea inspectorului UI_API.

| Stare observată | Decizie business |
|---|---|
| Request de ștergere deja pornit | așteaptă destinația; fără replay, inclusiv la failure cleanup |
| Vignette închisă, zero request-uri, destinație neatinsă | permite cel mult o continuare a navigării, nu retry de ștergere executată |
| Înaintea continuării | reîncarcă Home; cere aceeași identitate exactă, Delete account vizibil și încă zero request-uri |
| Altă identitate sau stare ambiguă | FAIL; nu șterge alt cont și nu repetă plata, înregistrarea sau login-ul arbitrar |
| Confirmare | URL exact `/delete_account`, heading `account-deleted` vizibil și exact o navigare GET de tip document, într-un snapshot complet; apoi dezarmează cleanup-ul |
| A doua întrerupere fără confirmare | FAIL cu evidence înainte de recuperare; fără buclă de continuări |
| Trafic suplimentar fără navigare | nu devine o a doua navigare; ACTUAL păstrează numărul total și fiecare observație: metodă, resursă, navigare și calea redirectului, fără query sau credențiale |
| Zero/două navigări, metodă/resursă neașteptată ori diagnostic incomplet | FAIL; nu relaxează condiția la „cel puțin una” |

`Traffic.singleDeletionNavigation()` verifică navigarea business, în timp ce

`startedRequests()` protejează separat orice request observat împotriva

replay-ului. Două evenimente browser nu certifică două click-uri sau două

execuții HTTP pe server; raportul nu pretinde măsurarea efectelor server-side.

Listenerul și diagnosticul redirectului elimină query-ul și fragmentul înaintea
parsării adresei, deoarece acestea nu participă la matching. Un URL de font extern
cu `|` în query nu întrerupe cleanup-ul; request-ul owned păstrează contorul și diagnosticul typed, fără query sau fragment.
`AutoExBusinessFaultComponentTest` probează ambele cazuri în browser și calea redirectului.

- Continuarea observată publică un pas Gherkin separat, numărul de request-uri
  de dinaintea continuării și identitatea revalidată; două click-uri UI nu sunt
  prezentate drept două request-uri de ștergere.
- `AutoExAccountDeletionProgress` este regula pură de siguranță; proba de
  componentă verifică inclusiv refuzul după orice request pornit și absența
  permisiunii când nu există întrerupere observată.
- Probele E2E folosesc numai flow-uri business reale la 70%; nu injectează
  overlay-uri, hash-uri, răspunsuri sau navigări de reclamă fabricate.
- Intermitența reclamei se tratează prin `dismissIfPresent`, nu prin retry-ul
  întregului test. Un Close absent după timeout sau o țintă ambiguă rămân erori;
  nu există `catch` general care transformă ștergerea neconfirmată în succes.

`AutoExAccountUiE2eTest` verifică direct self-service-ul contului: deschide
magazinul, înregistrează un client sintetic, verifică identitatea, șterge contul
și confirmă revenirea pe Home. Se selectează manual ca regresie focalizată
sau prin gate-ul UI complet, independent de checkout/plată.

`AutoExExistingCustomerUiApiE2eTest` pregătește un client prin API-ul public
în setup, apoi verifică login-ul și ștergerea prin UI. Setup-ul și traficul
cauzal al browserului rămân distincte; cele două căi reutilizează transportul
`AutoExLiveApi`, fără retry automat al mutațiilor.

</details>

## Coș și continuitatea sesiunii

`AutoExCartUiE2eTest` delegă două povești independente către `AutoExCartJourney`.
Fiecare metodă primește o sesiune de browser izolată prin aceeași extensie ATF.

| Poveste | Interacțiuni business | Rezultat verificat |
|---|---|---|
| Recalculare și eliminare | adaugă o unitate, apoi cantitatea configurată a aceluiași produs, apoi elimină rândul | preț unitar, cantitate cumulată, total calculat și mesajul coșului gol |
| Guest cart după login | creează un cont sintetic, face logout, adaugă produsul ca guest și se autentifică din nou | aceeași identitate și aceeași linie de coș înainte/după login; apoi ștergere explicită |

- Cantitate: site-ul nu permite editarea directă în rând; testul adaugă din nou
  același produs, fără mutații DOM sau endpoint inventat.
- Așteptări: `Catalog.withQuantity(...)` calculează totalul; rezultatul
  căutării este așteptat înainte de deschiderea produsului.
- Coș gol: se citește `#empty_cart` vizibil, nu elementul omonim ascuns.
- Vignette: activarea Close este singurul opt-in JavaScript; contractul și
  limita pointerului sunt descrise [mai sus](#vignette-și-activare-javascript).
- Audit: Overview/System publică engine-ul, headless și zoom-ul configurat.
  Rândul `Viewport` separă ieșirea cerută de viewport-ul CSS și DPR efective;
  închiderea reclamei nu modifică verdictul business.
- Ownership: `support.cart` deține journey-urile, `support.trace` propozițiile
  Gherkin și portul `AutoExTraceStep`; purchase rămâne separat, iar Reporting
  acceptă ambele vocabulare.

## Rute și locatori ai site-ului

<details>
<summary><strong>Contract, owneri și probe — Rute și locatori ai site-ului</strong></summary>

### Vocabular și adrese

| Valoare | Owner | Utilizare |
|---|---|---|
| Identitatea site-ului public | `AutoExSite.PUBLIC_BASE_URI` | referință canonică în Java; endpoint-ul efectiv rămâne `baseUrl` din YAML/override |
| Endpoint fictiv pentru componente | `AutoExApiFixture.BASE_URI`, numai în `src/test` | transport determinist și evidence offline; fără apel la site-ul public |
| Rute API | `AutoExApiRoute` | factory-ul API și aliasul `AutoExRoutes.PRODUCTS_API` folosesc aceeași definiție |
| Câmpuri form/query și JSON | `AutoExApiFormField`, `AutoExApiJsonField` | cont typed, autentificare, căutare și citirea catalogului |
| Rezultate API business | `AutoExApiOutcome` | perechi `responseCode`/`message`; HTTP transport rămâne un contract distinct |
| Texte și verdicturi UI | `AutoExUiText`, `AutoExStoreAssertions` | reguli pure comune paginilor și journey-urilor de cont, coș și comandă |
| Destinația căutării | `AutoExCatalogAssertions.searchLocation` | origin și path configurate, un singur parametru `AutoExRoutes.SEARCH_PARAMETER`, cu valoarea decodată exactă |
| Faze reporting | `ReportUiContract.Phase` din Reporting | nume de fază comune, fără un catalog AutoEx duplicat |
| Metode, headers și MIME | `HttpMethod`, `HttpHeader`, `MediaTypes` din Core | protocol comun, inclusiv `APPLICATION_FORM_URLENCODED` |

Vocabularul site-ului rămâne separat de primitivele reutilizabile:

- constanta site-ului nu este fallback ascuns; proba de configurație verifică
  propagarea altui URL până la browser;
- fixture-urile wire rămân oracol independent de serializer pentru numele
  câmpurilor, encoding și omiterea parametrilor lipsă, inclusiv în cazuri negative;
- componentele verifică mesaje parțiale și lipsă, query-uri duplicate, domenii
  diferite, encoding și prefixe de configurare; testele nu înlocuiesc expected-ul
  cu o valoare citită din același rezultat;
- `AutoExRoutes` deține rutele, `AutoExSelectors` selectorii, iar page objects
  consumă catalogul fără CSS inline; acestea sunt contracte AutoEx;
- `atf-ui` deține [regulile CSS reutilizabile](../../../atf-ui/README.md#convenții-pentru-locatori-ui)
  pentru `HtmlElement`, `HtmlAttribute` și escaping; AutoEx le exercită pe
  markup real, fără a dubla probele generice cu DOM sintetic.

Un selector Surefire de metodă (`Clasă#metodă`) se execută separat de clasele
`@Suite`: filtrul metodei poate ajunge și în discovery-ul suitelor și produce
`NoTestsDiscoveredException`. Pentru probele de mai sus rulează întâi
`AutoExComponentSuite`, apoi, separat, metoda business selectată sau suita live.

### Reutilizare după analiza Practice Shop

| Capabilitate deja comună | Owner reutilizat de AutoEx | Date care rămân locale |
|---|---|---|
| Clasificare, activare E2E, output, consolă și evidence | `atf-test-kit`: adnotări și `AtfE2eActivationPolicy` | YAML-ul site-ului și semnalele runnerului |
| Cleanup și conservarea cauzei inițiale | `FailureAwareCleanup`, `FailureEvidenceCleanup` | identificarea și ștergerea contului AutoEx |
| Browser, acțiuni, captură și redactare | `atf-ui` | rute, selectori, CMP și vignette AutoEx |
| Profil per scenariu, assertions și network inspector | `atf-reporting` | așteptările checkout-ului și asocierea observațiilor la pași |

- Independență: nu există dependență AutoEx → Practice Shop; validatoarele și
  jurnalul Shop includ selectorii, identitatea și contractul acelui site.
- Extracții: se mută doar un API neutru, cu același comportament probat în
  consumatorii relevanți; business-ul nu se transferă în infrastructură.
- Increment curent: se refolosesc primitivele comune existente; regulile de
  adresă rămân în `support.checkout`; coșul și factura au reguli pure în `business`.

</details>
