# Shop — Dovezi și publicare

## Pe scurt

Responsabilitatea Extent, dovezi expandabile, capturi și căile de ieșire.

[Prezentarea modulului](../../README.md) · [Indexul documentației](../README.md)

## Dovezi și comportament vizibil

- `UI` păstrează validările și acțiunile browserului, dar nu publică API
  validation sau network aggregate; traficul browserului continuă normal.
- `UI_API` leagă exchange-urile capturate de checkpoint-urile declarate în
  `validation.apiEvidence`; aggregate-ul de rețea este un sumar, nu o a doua
  copie a exchange-urilor canonice.
- Journal-ul păstrează observațiile HTTP ordonate, însă numai exchange-urile
  asociate unui checkpoint configurat ajung la validarea API. Un răspuns fără
  owner de checkpoint nu este promovat automat la dovadă business; un request
  eșuat fără response rămâne explicit `Unavailable`, fără JSON inventat.
- Body preview-urile sunt limitate și sensibile la redactarea datelor; datele
  din fixture-urile locale și checkout nu sunt copiate în Overview/System.
- Înainte de journal/publicare, `ShopJsonEvidence` redactează câmpurile sensibile
  și datele personale; body-urile malformed/non-JSON sunt omise fail-closed,
  nu publicate ca text brut. Colapsarea consecutivă schimbă numai prezentarea,
  nu auditul complet ținut de journal.
- Metadatele System provin dintr-o allowlist Shop și descriu mediul/configurația
  relevantă, nu suite, clase de test sau pași de business.
- Captura terminală `UI validation` include observația `Audit screen contract`
  înregistrată înainte de drenarea evidence-ului; aceasta rămâne `OBSERVE`, nu
  acțiune Playwright sau verdict. Fallback-ul fără screenshot nu pretinde
  evidence vizuală.
- `ShopBrowserCaptureProvider` maschează în screenshot controalele `input`,
  `textarea`, `select` și `[contenteditable]`; nu dezactiva această mască pentru
  a obține o captură mai lizibilă a datelor introduse.
- `checkout.billingStrategy` alege completarea adreselor. `configured-fields`
  introduce și verifică valorile fixture-ului; `postal-lookup` introduce țara,
  codul poștal și numărul casei și validează câmpurile completate de aplicație.
  Aceeași strategie este păstrată în UI și UI_API; evidence-ul nu alege traseul.
  La `postal-lookup`, observația este armată înaintea input-urilor și corelează
  originea/ruta din `api.endpoint`, țara wire, codul poștal și numărul casei.
  Numai răspunsul complet al unei cereri noi poate confirma câmpurile DOM;
  valorile vechi non-empty, query-ul ambiguu și transportul fără răspuns nu dau PASS.
  Un rezultat curent egal cu adresa veche este acceptat după finalizare; nu
  cerem schimbarea artificială a valorilor. `configured-fields` păstrează
  comparațiile cu fixture-ul independent: așteaptă finalizarea autofill-ului posibil,
  fără să ceară ori să inventeze un lookup dacă aplicația nu îl emite.
- Meta-adnotarea `@WithE2eHarness` include `@AtfConsoleMessages(DETAILS)` și
  `@AtfReportPath`; după publicare, calea absolută Extent este trimisă la consolă
  când output-ul este activ. `reporting.console.enabled: false` rămâne
  autoritar. Detaliile generice aparțin `atf-console` și `atf-test-kit`.

<details>
<summary><strong>Operații API deținute de consumer</strong></summary>

Rutele și intențiile stabile sunt centralizate în `ShopApiRoutes` și
`ShopApiOperation`; ID-urile rămân dinamice. Operațiile relevante pentru
journey-uri sunt:

| Seam | Operații și rute |
|---|---|
| Cont | `POST /users/register` pentru cont nou; `POST /users/login` pentru sesiune |
| Catalog | `GET /products/search`; `GET /products/{productId}` |
| Coș | `POST /carts`; `POST /carts/{cartId}`; `GET /carts/{cartId}` |
| Billing API | `GET /postcode-lookup` în flow-urile API care verifică lookup-ul |
| Payment | `POST /payment/check` verifică metoda selectată, nu creează comanda |
| Order | `POST /invoices/guest` sau `POST /invoices` după confirmarea explicită |

Testele API de componentă verifică separat rutele și metodele typed, variantele
guest/authenticated, payload-ul și semantica exchange-ului prin transporturi
controlate. Ele nu certifică serviciul live; `ShopStandaloneApiReportTest` este
proba opt-in separată, iar [contractul bibliotecii Reporting selectate](../../../docs/reporting/ATF_Reporting_Library_Atlas.md)
descrie comportamentul comun al rendererului și markup-ului.

`PUT` pentru actualizarea cantității și `DELETE` pentru eliminarea unui produs
sunt contracte API ale modulului, nu pași din purchase-ul E2E curent.
Completarea billing-ului este aleasă de `checkout.billingStrategy`, independent
de canalul UI/UI_API; schimbarea canalului nu schimbă fixture-ul checkout.

</details>

Contractele de randare, tabele, disclosure, capturi și modelul Extent sunt
deținute de [`atf-reporting`](../../../docs/reporting/ATF_Reporting_Library_Atlas.md) și de
[contractul de raportare](../../../docs/reporting/ATF_Reporting_Contract.md). Inspectorul,
locatori CSS și lifecycle-ul browserului generic sunt deținute de
[`atf-ui`](../../../atf-ui/README.md). Acest README păstrează doar modul în care
consumerul le configurează și le leagă de checkpoint-urile Practice Shop.

## Rădăcina directoarelor de raportare

`reports.ui`, `reports.api` și override-urile lor relative se rezolvă față de
părintele modulului Shop identificat prin POM-ul propriu. Reporting poate fi
modul sursă sau JAR; prezența unui checkout Reporting nu decide destinația.

| Lansare | Rezolvare |
|---|---|
| reactor, modul Shop ori subdirector al modulului | aceeași bază pentru UI/API și componente; fără output implicit sub modul |
| cale configurată absolută | se păstrează normalizată, fără schimbarea bazei |
| standalone fără modul Shop în strămoși | fallback la working directory, fără folosirea unui marker Reporting străin |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":6,"diagramPadding":20}}}%%
flowchart LR
    Start["Working<br/>directory"] -->|caută în strămoși| Own["POM Shop"]
    Own -->|identifică| Root["Reactor"]
    Root -->|rezolvă| Output["UI / API output"]
```

<details>
<summary><strong>Legendă — rădăcina output-ului relativ</strong></summary>

- O cale absolută se păstrează; lipsa modulului în strămoși folosește fallback-ul standalone din tabel. Rezolvarea configurației nu creează directoarele.

| În schemă | Sens complet |
|---|---|
| Working directory | reactor, modul sau subdirector capturat la încărcarea configurației |
| POM Shop | markerul modulului consumer, găsit prin Core |
| Reactor | părintele modulului Shop; forma sursă/JAR a Reporting nu participă la alegere |
| UI / API output | calea relativă configurată, rezolvată față de aceeași bază |

</details>

`ShopConfigurationLoader` reutilizează căutarea de fișier din Core, fără
dependență runtime către Kit. [ShopConfigurationTest](../../src/test/atf/shop/tests/component/configuration/ShopConfigurationTest.java)
verifică API-ul public în ambele layout-uri și păstrează izolarea `user.dir`.
Raportul componentă publică verificările fiecărei invocări în pasul colapsabil
`Component assertions`.

## Configurare și proiecție independente de locale

Profilele UI/UI_API, aliasurile checkpoint-urilor, identitatea metodei HTTP și
vocabularul precondiției din Overview/System folosesc `Locale.ROOT`. Locale-ul
JVM nu schimbă selecția evidence-ului sau profilul obținut prin încărcarea YAML.

[ShopLocaleConfigurationComponentTest](../../src/test/atf/shop/tests/component/configuration/ShopLocaleConfigurationComponentTest.java)
verifică aliasurile, YAML-ul fără override și proiecția precondiției în `tr-TR`,
`en-US` și `lt-LT`. Testul restaurează toate categoriile locale și păstrează
asserțiunile în pasul standard colapsabil `Component assertions`.

## Dovezile capturilor de ecran

Capturile de ecran folosite drept dovezi includ întregul viewport al browserului
la zoom-ul configurat de 70%, păstrând pagina din jurul acțiunii curente.
Prim-planurile unei regiuni completează cadrul întreg; raportul încadrează
imaginea completă, cu proporțiile și toate marginile originale.

Contractul comun de [captură](../../../atf-ui/README.md#capturi-de-ecran-cu-context-complet)
și [regresia pixelilor nativi](../../../atf-ui/src/test/java/atf/ui/playwright/geometry/PlaywrightPointerGeometryComponentTest.java)
protejează contextul independent de politica de publicare a capturilor.
