# ATF Test Practice Shop — consumer UI/API


`atf-test-practice-shop` verifică Practice Shop prin contracte API deținute de aplicație, scenarii de browser și verificări controlate de componentă. Shop deține configurația, fixture-urile, modelele paginilor, rezultatele așteptate și selecția dovezilor; infrastructura comună oferă transportul, mecanismele de browser și publicarea raportului.

## Pe scurt

**Ghid local:** [support](src/main/atf/shop/support/README.md).

<details>
<summary>Responsabilitatea diagnosticelor și publicării</summary>

`ShopApiRunReport` păstrează lifecycle-ul și verdictul business. Sumarul sigur
al excepției este delegat către
[Reporting](../docs/reporting/ATF_Reporting_Library_Atlas.md#diagnostice-și-navigare),
cu [contractul bibliotecii Reporting](../docs/reporting/ATF_Reporting_Library_Atlas.md) și verificări locale Shop pentru configurație, selecția exchange-ului și adaptorul real.

</details>

**Trasee rapide:** [Journey](docs/journeys/README.md#traseul-de-achiziție) · [Fixture și billing](docs/execution/README.md#configurația-modulului) · [Dovada order](docs/api/README.md#dovada-comenzii-curente) · [Raport per suită](docs/journeys/README.md#raport-partajat--starea-consumerului) · [Componentă sau E2E](docs/api/README.md#cum-se-verifică-modulul) · [Dovezi publicate](../release/test-evidence/README.md#practice-shop)

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Inputs["Configurație<br/>Shop"] -->|configurează| Flow["Scenariu Shop"]
    Flow -->|controlează| UI["atf-ui"]
    Flow -->|apelează| API["API Shop"]
    UI -->|observații| Checks["Verificări Shop"]
    API -->|răspunsuri| Checks
    Checks -->|aserțiuni| Adapter["Adaptor<br/>raport Shop"]
    Adapter -->|publică| Extent["Extent HTML"]
```

<details>
<summary>Legendă — verificările aplicației și publicare</summary>

- Harta descrie execuția și dovezile. Execuția API directă și scenariile de browser au intrări separate și folosesc așteptări deținute de Shop.
- UI_API adaugă dovezi de trafic selectate unui scenariu de browser. Jurnalul păstrează observațiile; Shop selectează schimburile checkpointului și verifică identitatea cererii și payload-ul.
- Adaptorul Shop oferă comparații explicite și rezultatul de business. Reporting randează rezultatele primite și încheie artefactul la limita responsabilității rulării.
- [Suportul Shop](src/main/atf/shop/support/README.md) deține dovezile cauzale; [configurația](src/test/resources/atf-practice-shop.yaml) și [ghidul de testare](../docs/execution/ATF_Testing_Guide.md) definesc selecția și prerechizitele.

</details>

<details>
<summary><strong>Harta de lectură</strong></summary>

- [ownership și source roots](docs/execution/README.md#ce-deține-modulul) — ce rămâne în Shop;
- [journey și vocabular](docs/journeys/README.md#traseul-de-achiziție) — checkpoint-uri, Gherkin și locatori;
- [variante E2E](docs/journeys/README.md#variantele-e2e) și [configurație](docs/execution/README.md#configurația-modulului);
- [evidence](docs/reporting/README.md#dovezi-și-comportament-vizibil),
  [verificare](docs/api/README.md#cum-se-verifică-modulul) și întreținere.

</details>

## Alege proba și ownerul

| Întrebare | Intrare | Limită |
|---|---|---|
| de ce s-a oprit catalogul ori coșul? | [gate-uri](docs/journeys/README.md#gate-uri-de-checkout) și [suport local](src/main/atf/shop/support/README.md) | expected și selecția dovezii rămân Shop |
| ce rulez offline? | [componentă sau E2E](docs/api/README.md#cum-se-verifică-modulul) | fixture local; nu certifică disponibilitatea site-ului |
| ce rulez pe site? | [variante E2E](docs/journeys/README.md#variantele-e2e) | cont, profil și browser conform adnotărilor |
| cum verific failure → succes? | [acceptanță business](docs/execution/README.md#acceptanța-failure-urilor-business) | negative explicite și vecin în profil opus |

Comenzile pornesc dintr-un [staging extern](../docs/execution/ATF_Build_And_Execution_Safety.md),
cu JDK 21 și Maven. [Ghidul comun](../docs/execution/ATF_Testing_Guide.md#acceptanța-business-individual-și-prin-suită)
definește acceptanța; README-ul de aici păstrează numai politica aplicației.

## Ghidurile contractelor

<a id="ce-deține-modulul"></a>
<a id="traseul-de-achiziție"></a>
<a id="gate-uri-de-checkout"></a>
<a id="încărcarea-inițială-a-catalogului"></a>
<a id="gate-urile-catalogului"></a>
<a id="contracte-de-ecran-și-locatori"></a>
<a id="vocabularul-gherkin-și-cardinalitatea-journey-ului"></a>
<a id="variantele-e2e"></a>
<a id="baseline-pentru-separarea-flow-ului"></a>
<a id="conturile-autentificate"></a>
<a id="raport-partajat--starea-consumerului"></a>
<a id="politica-be-a-catalogului"></a>
<a id="identitatea-lansării-junit"></a>
<a id="configurația-modulului"></a>
<a id="disponibilitatea-produsului-și-cantitatea"></a>
<a id="override-uri-suportate"></a>
<a id="confirmarea-cauzală-a-adăugării-în-coș"></a>
<a id="dovezi-și-comportament-vizibil"></a>
<a id="confirmarea-lookup-ului-de-adresă"></a>
<a id="sincronizarea-input-urilor"></a>
<a id="cum-se-verifică-modulul"></a>
<a id="boundary-ul-probelor-api"></a>
<a id="corelarea-payment-și-coș-cu-observația-curentă"></a>
<a id="validarea-independentă-a-totalului-și-facturii"></a>
<a id="dovada-comenzii-curente"></a>
<a id="eroare-api-cu-istoric-parțial"></a>
<a id="de-ce-raportul-api-nu-arată-ca-raportul-ui"></a>
<a id="limita-dintre-testele-shop-și-biblioteca-reporting"></a>
<a id="modificări-și-întreținere"></a>
<a id="documentație-owner"></a>
<a id="acceptanța-failure-urilor-business"></a>
<a id="limita-suportului-partajat"></a>
<a id="ținta-refactorizării-suportului-shop"></a>
<a id="rădăcina-directoarelor-de-raportare"></a>
<a id="configurare-și-proiecție-independente-de-locale"></a>
<a id="dovezile-capturilor-de-ecran"></a>

| Ghid | Contract |
|---|---|
| [Execuție și responsabilități](docs/execution/README.md) | Responsabilitățile surselor, configurare, identitatea lansării și selecția testelor. |
| [Parcursuri și sincronizare](docs/journeys/README.md) | Tranziții de pagină, ciclul contului, observații cauzale și condiții de business. |
| [Contracte API](docs/api/README.md) | Cereri, valori așteptate independente, corelare și acceptanță API. |
| [Dovezi și publicare](docs/reporting/README.md) | Responsabilitatea Extent, dovezi expandabile, capturi și căile de ieșire. |

## Verificare rapidă

Rulează în [staging propriu](../docs/execution/ATF_Build_And_Execution_Safety.md), cu JDK 21 și Maven.

```powershell
mvn -B -pl atf-test-practice-shop -am "-Dtest=ShopApiRoutesTest,ShopApiRequestFactoryTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Această selecție fără pagină verifică rutele și construirea cererilor. [Ghidul de execuție](docs/execution/README.md) deține selecția suitelor; [verificarea API](docs/api/README.md#cum-se-verifică-modulul) păstrează comenzile mai ample și limitele. Cazurile cu browser și parcursurile pe site-ul public cer calificare proprie.

## Geometria YAML livrată

Tabelul descrie configurația livrată, fără override-uri de proces sau ale probei.
Sursa este [YAML-ul consumerului](src/test/resources/atf-practice-shop.yaml); calculul pur
aparține [UI](../atf-ui/README.md#geometria-nativă-a-contextului).

| Sursă | Ieșire cerută | Zoom | Viewport CSS | DPR |
|---|---|---|---|---|
| YAML livrat | `1440 × 1000` | `70` | `2057 × 1429` | `0.70` |

`DocumentedUiGeometryContractTest` compară declarația cu YAML-ul live și modelul
UI executabil; mutanții schimbă numai documentul. Acesta nu măsoară pixeli de
captură: geometria browserului are proba nativă la ownerul UI, iar System
publică configurația efectivă a rulării, inclusiv când ea diferă de acest tabel.
