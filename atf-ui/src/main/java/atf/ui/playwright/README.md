# Playwright — operații, deadline și sesiune de browser

## Pe scurt

Pachetul este adaptorul browser generic. Primește configurație și sink explicit,
înregistrează operații și expune observații; nu decide rezultatul unui checkout
și nu deține rendererul sau runnerul JUnit.


## Execuție și responsabilitate

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Budget["ObservationBudget"] -->|delimitează| Ready["Pregătire"]
    Ready -->|permite| Native["O acțiune nativă"]
    Native -->|observă rezultatul| Result["Rezultat<br/>operație"]
    Result -->|înregistrează| Recorder["UiActionRecorder"]
```

<details>
<summary>Legendă — domeniu, responsabilitate și dovezi</summary>

- Fluxul descrie interacțiunile cu mutație care permit o singură execuție nativă. Pregătirea doar pentru citire poate observa din nou în același buget rămas; o excepție după execuție nu autorizează repetarea.
- Aplicația verifică separat efectul de business și alege dovezile.

</details>

## Intrări și responsabilități

| Când investighezi | Citește întâi | Limita |
|---|---|---|
| achiziție și release | [PlaywrightUiSession](PlaywrightUiSession.java) | deține Playwright/browser/context/page și inspectorul |
| scală și coordonate iframe | [UiViewportScale](../config/geometry/UiViewportScale.java) → [PlaywrightUiSession](PlaywrightUiSession.java) | ieșire cerută, viewport CSS și DPR native; fără CSS injectat |
| vocabularul acțiunii | [PlaywrightActionSequence](PlaywrightActionSequence.java) | fațadă publică, nu implementarea tuturor operațiilor |
| download și cleanup-ul observației | [PlaywrightBrowserActions](PlaywrightBrowserActions.java) | listener armat înainte de click, deadline comun și eveniment real |
| readiness și buget | [PlaywrightBrowserActions](PlaywrightBrowserActions.java) | așteptări browser și observație în buget |
| pregătirea explicită a fixture-ului | [PlaywrightPagePreparation](PlaywrightPagePreparation.java) | încărcarea, atașarea rădăcinii curente și captura PNG nativă folosesc același buget de navigare existent; acționabilitatea țintei rămâne nativă |
| locator și interacțiune | [PlaywrightLocatorActions](PlaywrightLocatorActions.java) | operații asupra locatorului |
| select înlocuit în timpul așteptării | [PlaywrightSelectAction](selection/PlaywrightSelectAction.java) | observație read-only înaintea unicului apel nativ, fără replay |
| observația BE pasivă și dezabonarea | [UiBackendRecovery](recovery/UiBackendRecovery.java) și [UiRecoveryObserver](recovery/UiRecoveryObserver.java) | metadata scoped; fără dispatch, replay sau body capturat |
| atașare parțială și erori la retragere | [UiListenerScope](lifecycle/UiListenerScope.java) | activ numai după atașarea completă; toate retragerile încercate și cauzele distincte păstrate |
| cauză, timp și diagnostic | [UiActionRecorder](UiActionRecorder.java) | înregistrare și politica de retry a operației |

## Invariante de păstrat

- Readiness-ul primește bugetul rămas. O nouă citire nu primește automat încă
  un timeout complet; expected-ul business nu este predicat de sincronizare.
- Nu echivala clickul reușit cu finalizarea efectului. Download-ul, navigarea
  și răspunsul HTTP sunt observații distincte care cer context și timp propriu.
- Consultă politica de retry înainte de a modifica o operație; nu adăuga retry
  local la o mutație pentru a ascunde o postcondiție lipsă.
- Selectul reobservă locatorul strict și opțiunea fără a activa controlul vechi.
  Evenimentul nativ este permis o singură dată, în restul deadline-ului; un rezultat
  gol sau o excepție după dispatch rămân FAIL și nu autorizează încă o selecție.
- Diagnosticul unei acțiuni sensibile rămâne sigur. Proiecția HTML și preview-ul
  aparțin bibliotecii Reporting, nu acestui adaptor.

Pregătirea [gate-ului de geometrie](../../../../../../README.md#gate-ul-fixture-ului-de-geometrie)
aparține fixture-ului din test: documente inițializate, layout stabil și captură în bugetul
navigării, apoi pointer la 850 ms. Runtime-ul nu primește un warm-up implicit.

## Probe și vecini

| Contract | Probă de pornire |
|---|---|
| vocabular și înregistrarea acțiunilor | [PlaywrightActionSequenceTest](../../../../../test/java/atf/ui/playwright/PlaywrightActionSequenceTest.java) |
| first-frame preparation and its independent deadline | [clock contracts](../../../../../test/java/atf/ui/playwright/PlaywrightPagePreparationTest.java) / [native pixels and refusals](../../../../../test/java/atf/ui/playwright/preparation/PlaywrightPagePreparationComponentTest.java) |
| pointer trusted, focus, captură și refuz la 70% | [PlaywrightPointerGeometryComponentTest](../../../../../test/java/atf/ui/playwright/geometry/PlaywrightPointerGeometryComponentTest.java) |
| download, eveniment și cleanup | [PlaywrightDownloadComponentTest](../../../../../test/java/atf/ui/playwright/download/PlaywrightDownloadComponentTest.java) |
| continuitatea selectului și refuzul replay-ului | [PlaywrightSelectContinuityComponentTest](../../../../../test/java/atf/ui/playwright/selection/PlaywrightSelectContinuityComponentTest.java) |
| cauză, rollback și close-once | [UiListenerScopeComponentTest](../../../../../test/java/atf/ui/playwright/lifecycle/UiListenerScopeComponentTest.java) și [UiRecoveryObserverLifecycleComponentTest](../../../../../test/java/atf/ui/playwright/recovery/UiRecoveryObserverLifecycleComponentTest.java) |

Pentru ownership și capturi continuă în [README-ul UI](../../../../../../README.md);
pentru operația business continuă la pagina/flow-ul consumerului. Un fixture
local nu certifică readiness-ul întregii aplicații externe.

Callback-ul verifică `active()` înaintea oricărui acces la request/response/frame.
Contractul scope-ului este la [UI](../../../../../../README.md#scope-ul-listener-elor-de-observație);
inspectorul de rețea își păstrează separat ownership-ul și ordinea de release.

Continuă orientarea în [ghidul modulului UI](../../../../../../README.md).

## Coeziune și pregătirea mediului

Cele nouă clase de producție formează o responsabilitate de pachet revizuită și înghețată: tipurile publice de operații și colaboratorii cu acces de pachet rămân împreună. Guvernanța inventarului exact respinge a zecea clasă sau înlocuirea unui nume. Reevaluați excepția când o responsabilitate nouă are un contract independent cu apelanții; mutarea unui director care expune detalii interne nu repară coeziunea.

- Pregătiți browserul selectat înainte de execuție.
- Driverul dezactivează descărcarea browserelor, moștenește Node selectat de SDK și validează executabilul ales.
- Bugetele existente de lansare, acțiune și navigare rămân neschimbate.
- Revenirea după achiziție păstrează cauza principală și încearcă fiecare eliberare de resurse deținută.

[Verificările native de pregătire](../../../../../test/java/atf/ui/playwright/preparation/PlaywrightRuntimePreparationComponentTest.java) acoperă memoria cache lipsă, calea explicită invalidă și un browser pregătit cu intrare reală.

## Granița anulării inițializării

Apelurile directe din același proces încă nu pot anula crearea publică a SDK-ului
înaintea existenței unei instanțe. [Procesul de lucru de producție](../worker/README.md)
izolează acum selecții complete ale consumerilor într-un grup Windows, supraveghează
fiecare achiziție și returnează rezultate tipizate pentru dovezile Extent deținute
de gazdă. Păstrează API-ul Page în procesul de lucru și bugetele originale de
acțiune/navigare.
