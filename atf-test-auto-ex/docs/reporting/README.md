# AutoEx — Dovezi și publicare

## Pe scurt

Responsabilitatea Extent, dovezi expandabile, capturi și căile de ieșire.

[Prezentarea modulului](../../README.md) · [Indexul documentației](../README.md)

<a id="autoex-same-run-evidence"></a>

## Dovezi din aceeași rulare AutoEx

Alege cazul din [ghidul de execuție](../execution/README.md#autoex-browser-selection).

- AutoEx deține aserțiunile de business.
- [Colectorul selecției](../../../atf-tests/tools/selection-evidence.ps1) leagă cazul nativ de artefacte.
- [Verificatorul publicării](../../../atf-tests/tools/publication-evidence.ps1) controlează recipisa revizuită și dovezile ei.

| Selecție de cumpărare | Proprietarul JUnit | Dovezi din lansarea înregistrată |
| --- | --- | --- |
| `autoex-purchase-standard` | [`AutoExPurchaseUiE2eTest`](../../src/test/java/atf/autoex/tests/e2e/AutoExPurchaseUiE2eTest.java) | [Recipisă](../../../release/test-evidence/autoex-purchase-standard/receipt.json) · [JUnit](../../../release/test-evidence/autoex-purchase-standard/junit.xml) · [Extent](../../../release/test-evidence/autoex-purchase-standard/extent-1.html) |
| `autoex-purchase` | [`AutoExPurchaseUiFinalScreenshotE2eTest`](../../src/test/java/atf/autoex/tests/e2e/AutoExPurchaseUiFinalScreenshotE2eTest.java) | [Recipisă](../../../release/test-evidence/autoex-purchase/receipt.json) · [JUnit](../../../release/test-evidence/autoex-purchase/junit.xml) · [Extent](../../../release/test-evidence/autoex-purchase/extent-1.html) |

Metoda standard este `completesPurchaseUsingUiEvidence`. În raportul Extent, urmează
**TEST BODY → THEN the demo checkout confirms the order → UI validation**.

Cazul dovedește rezultatul cumpărării. Pentru numărul de activări este necesară o observație care îl măsoară.

### Revizuirea dovezii ca model decizional LangGraph

Graful modelează decizia de revizuire. Instrumentele native din legendă execută verificările.

~~~mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":18,"padding":8}}}%%
flowchart LR
    accTitle: Admiterea dovezii AutoEx
    accDescr: Verificarea nativă sau publică admite dovada pentru inspecție ori consemnează motivul refuzului.
    Request["Afirmația verificată"] -->|ghidează| Form{"Forma dovezii?"}
    Form -->|dosar original| Native["Verificare nativă"]
    Form -->|publicație revizuită| Public["Verificarea publicației"]
    Native -->|verificată| Inspect["Inspectează cazul"]
    Public -->|verificată| Inspect
    Native -->|neconcordanță| Refuse["Consemnează refuzul"]
    Public -->|neconcordanță| Refuse
~~~

<details>
<summary><strong>Legendă — intrări, verificări și rezultate</strong></summary>

- **Afirmația verificată.** Preia selectorul și UUID-ul cerute din revizuire sau din lansarea originală. Raportul primit este dovada propusă.
- **Verificare nativă.** Colectorul verifică modulul, selectorul și UUID-ul așteptate, apoi validează recipisa nativă și octeții originali JUnit și Extent.
- **Verificarea publicației.** Verificatorul controlează selecția așteptată, recipisa revizuită în Git și cazul, pasul și fișierele legate de recipisă.
- **Inspectează cazul.** Citează invocarea exactă și observația relevantă. [Ghidul de inspecție](../../../docs/testing/ATF_Test_Evidence.md#inspect-drill-down) deține procedura de lectură.
- **Consemnează refuzul.** Păstrează diagnosticul verificatorului. [Controalele publicării](../../../atf-tests/tools/publication-evidence.tests.ps1) verifică substituțiile de selecție și de artefact.

</details>

<a id="autoex-collect-standard"></a>

<details>
<summary><strong>Colectează și verifică dosarul cumpărării standard</strong></summary>

Rulează dintr-un checkout de staging curat. Păstrează UUID-ul din `selection.properties` original pentru verificarea ulterioară.

~~~powershell
$selector = 'atf.autoex.tests.e2e.AutoExPurchaseUiE2eTest#completesPurchaseUsingUiEvidence'
$dossier = '../autoex-purchase-evidence'
pwsh -File atf-tests/tools/selection-evidence.ps1 -Module atf-test-auto-ex -Selector $selector -Dossier $dossier -ReportDirectory artifacts/reports/ui/auto-ex -MavenProperties '-Datf.autoex.e2e.enabled=true'
$runId = '<UUID recorded for the original launch>'
pwsh -File atf-tests/tools/selection-evidence.ps1 -Verify -Module atf-test-auto-ex -Selector $selector -RunId $runId -Dossier $dossier
~~~

[Formatul recipisei native](../../../docs/testing/ATF_Test_Evidence.md#selection-receipt) descrie originalele păstrate.

</details>

<details>
<summary><strong>Verifică publicația standard revizuită</strong></summary>

~~~powershell
pwsh -File atf-tests/tools/publication-evidence.ps1 -Verify release/test-evidence/autoex-purchase-standard -Selection autoex-purchase-standard -PassThru
~~~

Comanda afișează UUID-ul și cazul nativ din recipisa revizuită. Pentru UUID-ul așteptat al unei lansări concrete, verifică dosarul original cu colectorul de mai sus.
[Contractul comun de publicare](../../../docs/testing/ATF_Test_Evidence.md#consumer-publication) deține procedura de revizuire și fixare a recipisei.

</details>

<a id="autoex-public-reporting-origin"></a>

### CodeSource public pentru captura finală

În [recipisa capturii finale](../../../release/test-evidence/autoex-purchase/receipt.json),
`reportingOrigin` consemnează clasa Reporting, numele JAR-ului și amprenta SHA-256 observate de JVM-ul care a produs cumpărarea.
Câmpurile leagă originea de modul, selector, sursă, UUID și amprenta jurnalului nativ.

Proiecția publică păstrează numele JAR-ului. Jurnalul original păstrează calea locală și procesul.

~~~powershell
pwsh -File atf-tests/tools/publication-evidence.ps1 -Verify release/test-evidence/autoex-purchase -Selection autoex-purchase -PassThru
~~~

<a id="autoex-reporting-origin"></a>

### JAR-ul Reporting din același JVM AutoEx

La o lansare nouă, [observatorul CodeSource](../../../atf-tests/tools/ReportingOriginObserver.java) citește clasa sesiunii Reporting încărcată în JVM-ul Surefire. Colectorul leagă jurnalul de recipisă și verifică [JAR-ul adoptat la revizia testată](../../../lib/README.Reporting.md#adopted-reporting-package).

Adaugă `-RequireReportingOrigin` la ambele comenzi din [Colectează și verifică dosarul cumpărării standard](#autoex-collect-standard).
Păstrează directorul de rapoarte și activarea E2E la colectare. Folosește UUID-ul noii lansări la verificare.

Un JAR Reporting identic dintr-un dosar Shop lasă neîndeplinită verificarea modulului AutoEx.

## Overview și narațiune E2E

AutoEx și Shop publică același vocabular operațional în Overview/System.
`AutoExReportSystemMetadata` proiectează configurația efectivă în main, iar
`ReportUiEnvironment` din Reporting păstrează formatarea comună.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Settings["YAML + adnotări"] -->|rezolvă| Scenario["Snapshot<br/>scenariu"]
    Scenario -->|agregă| Common["Valori comune<br/>/ Mixed"]
    Common -->|afișează| System["Overview<br/>/ System"]
```

<details>
<summary><strong>Legendă — configurație efectivă, fără primul scenariu ca implicit</strong></summary>

- Kit rezolvă canalul și declarația de evidence; adaptorul AutoEx o compune cu YAML-ul înaintea resurselor. Snapshot-ul primește environment-ul explicit.
- `Client` este `Playwright browser`; `Browser` include engine, headless/headed, viewport și zoom în același format ca Shop.
- `Viewport` arată separat ieșirea cerută, viewport-ul CSS și DPR, prin calculul comun UI. [AutoExPointerGeometryComponentTest](../../src/test/java/atf/autoex/tests/component/geometry/AutoExPointerGeometryComponentTest.java) verifică această proiecție și pointerul trusted în browser headless local, fără a declara profilul headed sau un journey extern executat.
- Sunt publicate host-ul, profilul, timpii UI/navigare, retry-ul și politicile efective pentru captură, layout și detalii de acțiune.
- UI_API adaugă endpoint-ul, transportul, precondiția, inspectorul, captura body și limita de observare. Browserul gestionează request-ul HTTP; timpul de așteptare al observației nu este prezentat drept timeout al request-ului.
- UI-only omite câmpurile API. Un raport comun primește snapshot-ul fiecărui scenariu prin `includeScenarioEnvironment`; diferențele și câmpurile absente la un frate devin `Mixed — varies by scenario`.
- Originile omit user info, path, query și fragment. System păstrează configurație operațională; datele de cont, card, flow și body rămân în afara lui.

</details>

Propozițiile folosesc ancore business și continuări `AND`, ca în Shop.
`ReportGherkinSequence` este deținut de un singur `AutoExE2eRun`; aceeași formă
efectivă ajunge la checkpoint și la rândul său din Scenario correlation.

| Grupul purchase | Formă efectivă | Sens |
|---|---|---|
| Deschiderea magazinului și precondiția API opțională | `GIVEN`, apoi `AND` | starea inițială |
| Căutare, detalii, coș, cont, checkout și payment | `WHEN`, apoi `AND` | aceeași acțiune business cu verificări intermediare |
| Confirmarea comenzii | `THEN` | rezultatul achiziției |
| Factură, ștergerea contului și ecran terminal | `AND` | continuarea rezultatului și cleanup-ul declarat |

Cart și account își declară propriile ancore; o secvență nouă începe pentru
fiecare scenariu. `AND`/`BUT` explicite rămân continuări, iar un eșec timpuriu
nu primește un `THEN` de succes inventat.

- Secvențierea schimbă doar cuvântul de legătură, păstrând titlul, ordinea,
  gate-ul, aserțiunile, capturile și timpii execuției.
- Precondițiile API-only își păstrează exchange-ul propriu; baseline-ul cauzal
  le exclude din traficul UI ulterior, fără dublarea numărului de cereri.
- `AutoExSystemMetadataComponentTest` verifică politicile rezolvate;
  `AutoExE2eOverviewNarrativeComponentTest` verifică wiring-ul real JUnit,
  raportul comun UI/UI_API și propozițiile efective pe HTTP loopback.

## Dovezile capturilor de ecran

Dovezile prin capturi de ecran folosesc întregul viewport al browserului la zoom-ul
configurat de 70%, păstrând pagina în jurul acțiunii curente. Detaliile mărite ale
regiunilor completează cadrul integral; raportul încadrează imaginea completă,
păstrând proporțiile și toate marginile.

Contractul comun de [captură](../../../atf-ui/README.md#capturi-de-ecran-cu-context-complet) și
[regresia nativă de pixeli](../../../atf-ui/src/test/java/atf/ui/playwright/geometry/PlaywrightPointerGeometryComponentTest.java)
protejează cadrul integral independent de politica publicării capturilor.
