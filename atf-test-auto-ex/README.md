# ATF Automation Exercise — consumer UI/API și E2E

`atf-test-auto-ex` verifică Account, Cart și Purchase pe
[Automation Exercise](https://automationexercise.com/), plus contractele API ale
aceluiași site. Datele, rutele și regulile business aparțin consumerului;
browserul și publicarea raportului sunt furnizate de infrastructura ATF.

## Pe scurt

**Trasee rapide:** [Alege rularea](docs/execution/README.md#rulare) · [Journey](docs/journeys/README.md#journey-ul-de-cumpărare) ·
[API și UI_API](docs/api/README.md#api-direct-și-limita-evidence-ului-uiapi) ·
[Acceptanță negativă](docs/api/README.md#acceptanța-failure-urilor-business) · [Probă locală](#verificare-rapidă) · [Dovezi din aceeași rulare AutoEx](docs/reporting/README.md#autoex-same-run-evidence) · [Dovezi publicate](../release/test-evidence/README.md#automation-exercise).

| Vreau să verific | Intrare | Limită |
|---|---|---|
| reguli și adaptoare offline | [componente](docs/execution/README.md#suite-și-variante-de-evidence) | fixture controlat; fără serviciul public |
| un răspuns întârziat la adăugarea în coș | [Corelarea cererii și a confirmării](docs/execution/README.md#cart-request-evidence) | probă de componentă pentru o cerere veche, pornită înainte de clic |
| rezultat business pe site | [journey E2E](docs/journeys/README.md#journey-ul-de-cumpărare) | UI/UI_API și cont deținut per execuție |
| contract API direct | [suita API](docs/execution/README.md#cele-trei-suite-principale) | activare explicită separată, numai pentru citire și cu un cont sintetic |
| failure, cleanup și vecin sănătos | [acceptanță explicită](docs/api/README.md#acceptanța-failure-urilor-business) | fixture-uri E2E negative, în afara selecției canonice |

**Ghid local:** [runtime](src/main/java/atf/autoex/runtime/README.md). Comenzile de mai jos pornesc dintr-un
[staging extern](../docs/execution/ATF_Build_And_Execution_Safety.md), cu JDK 21 și Maven.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Inputs["YAML + selecție"] -->|configurează| Consumer["Consumer AutoEx"]
    Consumer -->|rulează| Journey["Journey UI<br/>/ UI_API"]
    Consumer -->|apelează| Api["Contract<br/>API live"]
    Consumer -->|verifică| Local["Componente<br/>offline"]
    Journey -->|dovezi| Report["Raport Extent"]
    Api -->|dovezi| Report
    Local -->|audit| Report
```

<details>
<summary><strong>Legendă — scope-ul consumerului</strong></summary>

- `YAML + selecție` fixează configurația și activarea explicită; API doar pentru citire și API cu cont sintetic au selecții distincte.
- `Consumer AutoEx` deține datele și regulile site-ului; browserul este oferit de UI, iar publicarea este oferită de Reporting.
- `Journey UI / UI_API` păstrează același business; UI_API adaugă observațiile browserului și precondițiile API declarate explicit de journey.
- `Contract API live` folosește request factory-ul aplicației și transportul live explicit; `Componente offline` folosește fixture-uri locale.
- `Raport Extent` este individual ori comun suitei; partajarea raportului nu partajează implicit browserul sau identitatea unui cont.

</details>

<details>
<summary><strong>Compoziție și diagnostic — limite comune ale rulărilor</strong></summary>

Diagnosticul generic al excepției folosește
[formatterul Reporting](../docs/reporting/ATF_Reporting_Library_Atlas.md#diagnostice-și-navigare).
AutoEx păstrează asocierea cu API-ul și faza, plus probele adaptorului real.
Gestionarea grafurilor ciclice, redactarea și randarea neutră sunt descrise de
[contractul bibliotecii Reporting selectate](../docs/reporting/ATF_Reporting_Library_Atlas.md);
testele locale verifică doar comportamentul folosit de scenariile lor.

- Acest modul deține journey-ul E2E și suportul specific site-ului AutoEx.
- Gate-ul uzual selectează direct `AutoExPurchaseUiE2eTest` și execută cumpărarea o singură dată.
  Profilele de evidence sunt opțiuni de execuție ale aceluiași business, nu
  obiective suplimentare de acoperire.
- `atf-ui` deține execuția browserului; `atf-reporting` deține modelarea și
  publicarea evidence-ului.
- [Profilul de evidence](docs/journeys/README.md#configurarea-evidence-ului) separă flow-ul, capturile și
  detaliile acțiunilor; `Audit screen contract` observă dovada, fără verdict propriu.

</details>

## Ghidurile contractelor

<a id="boundary-ul-autoex"></a>
<a id="contractul-testelor-autoex"></a>
<a id="configurarea-evidence-ului"></a>
<a id="gate-ul-coșului-și-ownerul-contului"></a>
<a id="etapele-purchase-și-adaptorul-ui"></a>
<a id="suite-și-variante-de-evidence"></a>
<a id="coeziunea-suportului-autoex"></a>
<a id="limita-disponibilității-serviciului-public"></a>
<a id="confirmarea-tranziției-către-produs"></a>
<a id="journey-ul-de-cumpărare"></a>
<a id="validarea-completă-a-sumei-facturii"></a>
<a id="descărcarea-cauzală-a-facturii"></a>
<a id="vignette-și-activare-javascript"></a>
<a id="contul-creat-și-cleanup-ul-sub-vignette"></a>
<a id="delete-account--navigare-întreruptă"></a>
<a id="coș-și-continuitatea-sesiunii"></a>
<a id="overview-și-narațiune-e2e"></a>
<a id="rute-și-locatori-ai-site-ului"></a>
<a id="vocabular-și-adrese"></a>
<a id="reutilizare-după-analiza-practice-shop"></a>
<a id="api-direct-și-limita-evidence-ului-uiapi"></a>
<a id="eroare-api-cu-istoric-parțial"></a>
<a id="de-ce-raportul-api-nu-arată-ca-raportul-ui"></a>
<a id="confirmarea-căutării-în-catalog"></a>
<a id="boundary-ul-cauzal-pentru-ui_api"></a>
<a id="profile-uiapi-și-acoperirea-network-inspector"></a>
<a id="acceptanța-failure-urilor-business"></a>
<a id="pregătirea-clientului-existent"></a>
<a id="acoperirea-celor-14-cazuri-publicate-în-api-list"></a>
<a id="credentiale-în-aserțiunile-componente-api"></a>
<a id="politica-be-a-catalogului"></a>
<a id="identitatea-lansării-junit"></a>
<a id="rulare"></a>
<a id="cele-trei-suite-principale"></a>
<a id="suport-partajat-și-source-set-uri"></a>
<a id="runtime-în-main-și-granița-junit"></a>
<a id="readiness-înainte-de-checkout"></a>
<a id="dovezile-capturilor-de-ecran"></a>

| Ghid | Contract |
|---|---|
| [Execuție și responsabilități](docs/execution/README.md) | Responsabilitățile surselor, configurare, identitatea lansării și selecția testelor. |
| [Parcursuri și sincronizare](docs/journeys/README.md) | Tranziții de pagină, ciclul contului, observații cauzale și condiții de business. |
| [Contracte API](docs/api/README.md) | Cereri, valori așteptate independente, corelare și acceptanță API. |
| [Dovezi din aceeași rulare](docs/reporting/README.md#autoex-same-run-evidence) | Corelează selecția de cumpărare, JUnit, Extent și recipisa revizuită. |

## Verificare rapidă

| Decizie | Sursă și limită |
|---|---|
| Regulile purchase cu expected independent | [sursa ownerului](src/main/java/atf/autoex/flow/purchase/AutoExPurchaseUiFlow.java); probă: [AutoExPurchaseBusinessComponentTest](src/test/java/atf/autoex/tests/component/journey/AutoExPurchaseBusinessComponentTest.java) |
| Dependențe și source-set-uri | [POM](pom.xml); scope-ul declarat este autoritatea pentru integrare |
| Ce nu demonstrează această probă | Contractul de componentă nu confirmă site-ul public ori identitatea/coșul după înregistrare. |

<details>
<summary><strong>Comandă pentru proba locală</strong></summary>

Rulați din rădăcina unui [staging extern](../docs/execution/ATF_Build_And_Execution_Safety.md), cu JDK 21 și Maven.

```powershell
mvn -B -pl atf-test-auto-ex -am "-Dtest=AutoExPurchaseBusinessComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Comanda selectează proba numită și construiește dependențele; nu declară
trecerea întregului modul. Contractul de componentă nu confirmă site-ul public ori identitatea/coșul după înregistrare.

</details>

## Geometria YAML livrată

Tabelul descrie configurația livrată, fără override-uri de proces sau ale probei.
Sursa este [YAML-ul consumerului](src/test/resources/atf-auto-ex.yaml); calculul pur
aparține [UI](../atf-ui/README.md#geometria-nativă-a-contextului).

| Sursă | Ieșire cerută | Zoom | Viewport CSS | DPR |
|---|---|---|---|---|
| YAML livrat | `1440 × 1000` | `70` | `2057 × 1429` | `0.70` |

`DocumentedUiGeometryContractTest` compară declarația cu YAML-ul live și modelul
UI executabil; mutanții schimbă numai documentul. Acesta nu măsoară pixeli de
captură: geometria browserului are proba nativă la ownerul UI, iar System
publică configurația efectivă a rulării, inclusiv când ea diferă de acest tabel.
