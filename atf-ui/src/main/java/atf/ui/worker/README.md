# Execuție UI izolată

## Pe scurt

Gazda supraveghează o selecție JUnit locală completă într-un JVM de lucru.
Procesul de lucru păstrează suita existentă, starea comună, extensiile și raportul
Extent detaliat. Paginile, locatorii și callback-urile SDK rămân în acel JVM.

| Responsabilitate | Responsabil | Contract |
|---|---|---|
| Izolare atomică | [WindowsJob](windows/WindowsJob.java) | Windows 10+; atribuire la grup în momentul creării, identificator al gazdei nemoștenit, oprire la închidere |
| Termene și rezultat | [IsolatedUiWorker](IsolatedUiWorker.java) | limite monotone pentru pornire/SDK și sarcina completă; eliberarea precedă verdictul returnat |
| Achiziție SDK | [SdkAcquisition](SdkAcquisition.java) | fiecare creare publică reală a SDK-ului publică propria identitate de achiziție |
| Transfer de stare | [WorkerWire](WorkerWire.java) | rulare deținută, instantanee atomice limitate, cititori și scriitor coordonați |
| JUnit și Extent | lansatoarele consumerilor | selector original și raport detaliat în procesul de lucru; raport separat al graniței la gazdă |

## Execuție și anulare

```mermaid
flowchart LR
  Host["Gazda consumerului"] -->|creează în grup| Worker["JVM de lucru"]
  Worker -->|deține| Native["Node SDK + browser"]
  Worker -->|stare atomică| Host
  Host -->|termen sau anulare| Job["Oprește grupul deținut"]
  Job -->|eliberează toți membrii| Native
  Host -->|rezultat tipizat| Extent["Raport Extent al graniței"]
```

<details>
<summary>Legendă — deținerea proceselor și granițele rapoartelor</summary>

- JNA 5.19.1 conectează API-urile Windows pentru grupuri și procese. `PROC_THREAD_ATTRIBUTE_JOB_LIST` atribuie izolarea în timpul creării procesului; garanția nu provine din atașarea ulterioară a PID-urilor sau dintr-un instantaneu al descendenților.
- Lista restrânsă de identificatori moșteniți conține numai fluxurile standard, niciodată identificatorul grupului. Gazda verifică apartenența la grupul exact; procesul de lucru verifică izolarea fără a deschide un identificator care ar putea menține grupul după moartea gazdei.
- Gazda pornește ceasul inițializării înaintea pornirii procesului de lucru. Fiecare achiziție ulterioară `INITIALIZING` pornește un nou ceas de inițializare; un ceas separat al sarcinii complete limitează execuția după pregătire.
- Bugetele existente de lansare, acțiune, navigare și observare păstrează valorile.
- Procesul de lucru respinge rezultatul fabricii la sau după propriul termen al achiziției, înainte de publicarea READY. Expirarea rămâne terminală și după agregarea eșecurilor JUnit.
- Depășirea termenului, întreruperea, oprirea neașteptată, starea invalidă sau eșecul eliberării nu pot fi PASS. Gazda oprește grupul și așteaptă cel mult 10 secunde pentru zero membri activi.
- Apelantul întrerupt păstrează semnalul de întrerupere după eliberare. Durata monotonă a procesului de lucru include eliberarea nativă și este transmisă către Reporting ca timp de execuție al fazei.
- Tipul/mesajul excepției originale și faptele limitate ale cauzelor trec ca text redactat, fără identitatea obiectului Throwable. Paginile, locatorii și obiectele implementării SDK nu traversează granița.

</details>

<details>
<summary><strong>Detalii — deținerea proceselor și granițele rapoartelor</strong></summary>

- Execuția nu primește dependențe de JUnit sau Reporting. Un rezultat SDK deja respins rămâne principal dacă eșuează și publicarea; eroarea publicării este păstrată drept cauză secundară (`suppressed`).

- Procesul de lucru reușit publică raportul existent al călătoriei/componentei. Gazda publică întotdeauna `worker-boundary_<timestamp>.html`, cu aserțiune expandabilă a finalizării și dovezi ale eșecului.

- Nu combină HTML și nu inventează pași finalizați.

- Oprirea brutală a gazdei închide identificatorul grupului și eliberează membrii. Gazda oprită nu poate publica raportul final; această garanție de durată de viață a sistemului de operare este separată de raportarea anulării obișnuite.

- Oprirea forțată încheie procesul de lucru fără callback-urile Java de eliberare. Datele externe ale aplicației rămân deținute de fixture-ul consumerului; izolarea proceselor nu anulează acțiunile deja trimise unei aplicații.

</details>

## Contractul lansării

Folosiți profilul Maven `isolated-ui` al consumerului cu `-DskipTests verify` sau
rulați clasa Java main cu classpath-ul de test și directorul de lucru al modulului.
Maven transmite selectorul, limitele/directorul izolării, calea YAML a consumerului,
activarea E2E și calea explicită a browserului.

Java main transmite suplimentar
proprietățile ATF ale aplicației din gazdă. Nu folosiți `maven.test.skip`, care
omite compilarea.

| Setare | Valoare implicită | Semnificație |
|---|---|---|
| `atf.ui.selection` | suita E2E a consumerului | o clasă/suită locală complet calificată cu browser sau `Class#method`; numai metode fără argumente |
| `atf.ui.isolation.initializationSeconds` | `90` | pornirea procesului de lucru și fiecare achiziție SDK |
| `atf.ui.isolation.executionSeconds` | `1200` | execuția completă a procesului de lucru, inclusiv inițializarea |
| `atf.ui.isolation.output` | `target/isolated-ui` | director deținut nou, raport la gazdă, stare și jurnale native |

Implementarea de producție necesită Windows 10+ și un browser pregătit.
Platformele nesuportate eșuează explicit; nu există alternativă fără izolare
atomică.
Cel puțin o achiziție SDK trebuie să ajungă în READY; selecțiile fără achiziție
SDK sunt respinse de acest punct de intrare specific UI.

Apelurile directe existente `PlaywrightUiSession.open` în afara acestui
lansator rămân în același proces și nu primesc garanția anulării SDK-ului înaintea
returnării instanței. Node selectat de SDK și interdicția descărcării browserelor
rămân neschimbate.

## Verificare

| Verificare | Dovadă |
|---|---|
| browser real și achiziție repetată | [componente native ale procesului de lucru](../../../../../test/java/atf/ui/worker/UiWorkerContainmentComponentTest.java) |
| SDK blocat, copii creați în timpul anulării, oprire neașteptată, rezultat întârziat și întrerupere | aceleași componente native; Node SDK real cu preîncărcare numai în fixture; anularea descendenților așteaptă disponibilitatea nativă observată, sub un plafon strict de pornire |
| oprirea brutală a gazdei și supraviețuirea unui grup independent | [componente ale duratei de viață](../../../../../test/java/atf/ui/worker/WindowsJobLifetimeComponentTest.java) |
| stare străină, ordine, păstrarea cauzei și redactare | [teste ale protocolului](../../../../../test/java/atf/ui/worker/UiWorkerProtocolTest.java) |
| selector neschimbat și direcția dependențelor | [guvernanța arhitecturii consumerilor](../../../../../../../atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java) |

Preîncărcarea controlată injectează numai eșecuri. Producția nu înlocuiește
selecția Node și nu adaugă preîncărcare. Componentele consumerilor execută
suplimentar câte un caz existent cu browser prin adaptorul lor JUnit real și
verifică verdictele raportului de graniță pentru fiecare stare de eșec.

Ceasul achiziției repetate folosește o fabrică blocată explicit după un browser
real; celelalte cazuri native verifică blocări reale ale SDK-ului.

[Modulul UI](../../../../../../README.md) · [Contractul grupurilor Windows](https://learn.microsoft.com/en-us/windows/win32/procthread/job-objects)
