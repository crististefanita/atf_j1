# AutoEx — Dovezi și publicare

## Pe scurt

Responsabilitatea Extent, dovezi expandabile, capturi și căile de ieșire.

[Prezentarea modulului](../../README.md) · [Indexul documentației](../README.md)

<a id="autoex-same-run-evidence"></a>

## Dovezi din aceeași rulare AutoEx

Pentru cumpărarea publicată cu o singură captură finală, deschide [recipisa rulării](../../../release/test-evidence/autoex-purchase/receipt.json), [proiecția JUnit](../../../release/test-evidence/autoex-purchase/junit.xml) și [raportul Extent](../../../release/test-evidence/autoex-purchase/extent-1.html). Recipisa identifică sursa testată, modulul, selectorul și UUID-ul lansării.

Din rădăcina repository-ului, verifică selecția așteptată cu [verificatorul publicării](../../../atf-tests/tools/publication-evidence.ps1).

~~~powershell
pwsh -File atf-tests/tools/publication-evidence.ps1 -Verify release/test-evidence/autoex-purchase -Selection autoex-purchase -PassThru
~~~

Folosește selecția cerută pentru revizie. Verificatorul refuză o recipisă Shop oferită pentru această selecție AutoEx. Recipisa revizuită în Git leagă lansarea de octeții JUnit și Extent și include [CodeSource public](#autoex-public-reporting-origin).

Pentru un dosar AutoEx original, preia selectorul și UUID-ul așteptate din lansarea examinată. Trimite-le [colectorului selecției](../../../atf-tests/tools/selection-evidence.ps1) împreună cu modulul AutoEx.

~~~powershell
pwsh -File atf-tests/tools/selection-evidence.ps1 -Verify -Dossier $dossier -Module atf-test-auto-ex -Selector $selector -RunId $runId
~~~

[Fișa selecției](../../../docs/testing/ATF_Test_Evidence.md#selection-receipt) descrie fișierele native, iar [fluxul publicării](../../../docs/testing/ATF_Test_Evidence.md#consumer-publication) arată cum recipisa revizuită califică exemplarele publicate.

<a id="autoex-public-reporting-origin"></a>

### CodeSource public pentru aceeași cumpărare

Câmpul **reportingOrigin** din recipisa publică păstrează clasa Reporting observată, numele JAR-ului și SHA-256 din JVM-ul care a produs această cumpărare. Repetă modulul, selectorul, sursa testată, UUID-ul și amprenta jurnalului nativ, pe care [verificatorul publicării](../../../atf-tests/tools/publication-evidence.ps1) le compară cu recipisa.

Publicarea citește jurnalul nativ sigilat și verifică JAR-ul față de proveniența de la commitul testat. Proiecția publică păstrează numele JAR-ului. Jurnalul original păstrează calea locală și procesul.

Pentru această cumpărare, verifică selecția așteptată cu comanda de mai sus și citește **reportingOrigin** în [aceeași recipisă](../../../release/test-evidence/autoex-purchase/receipt.json).

<a id="autoex-reporting-origin"></a>

### JAR-ul Reporting din același JVM AutoEx

Pentru o selecție AutoEx nouă, colectează cu **-RequireReportingOrigin**. [Observatorul](../../../atf-tests/tools/ReportingOriginObserver.java) citește CodeSource al clasei Reporting în JVM-ul Surefire care a încărcat clasa testului selectat. Colectorul păstrează originea, SHA-256, procesul și identitatea lansării în jurnalul a cărui amprentă este fixată de recipisa nativă.

~~~powershell
pwsh -File atf-tests/tools/selection-evidence.ps1 -RequireReportingOrigin -Module atf-test-auto-ex -Selector $selector -Dossier $dossier
pwsh -File atf-tests/tools/selection-evidence.ps1 -Verify -RequireReportingOrigin -Module atf-test-auto-ex -Selector $selector -RunId $runId -Dossier $dossier
~~~

- Folosește selectorul și UUID-ul lansării AutoEx examinate.
- [Colectorul](../../../atf-tests/tools/selection-evidence.ps1) verifică identitatea așteptată, recipisa nativă și [amprenta JAR-ului adoptat la revizia testată](../../../lib/README.Reporting.md#adopted-reporting-package).
- Un dosar Shop cu același JAR Reporting este refuzat pe modul.
- Verdictul privește JVM-ul consemnat și recipisa lui nativă.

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
