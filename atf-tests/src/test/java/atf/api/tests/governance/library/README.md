# Guvernanță comună — politica locală

## Pe scurt

Librăria deține algoritmii comuni; modulul local deține inventarul obligatoriu,
profilul documentației și selecția JUnit. Niciun wrapper nu înlocuiește probele
native sau regulile specifice proiectului.

```mermaid
flowchart LR
    Library["Algoritmi comuni"] -->|livrează| Wrapper["Wrapper local"]
    Policy["Politică locală"] -->|configurează| Wrapper
    Wrapper -->|produce| Finding["Diagnostic util"]
```

<details>
<summary>Legendă — aceeași regulă, responsabilități distincte</summary>

- Librăria implementează parsarea și regulile portabile.
- Politica locală declară fișierele obligatorii, limba și excepțiile aprobate.
- Wrapperul păstrează selecția JUnit și mesajele cu fișier, linie, regulă și remediu.

</details>

## Granița de responsabilitate

| Contract | Owner | Dovadă locală |
|---|---|---|
| stil, densitate, structură, diagrame și linkuri | `atf-governance-kit` | wrapper-ele documentației și fixture-urile păstrate |
| fișiere incluse, limba și orientarea README | consumerul | `DocumentationGovernanceSupport`, politica de limbă |
| module declarate și publicarea sursă/binar | consumerul | `GovernanceDeployment`, testul de adopție |
| afirmații despre aplicație, biblioteci și UI | ownerul local | testele factuale și arhitecturale existente |
| rădăcină validă și surse obligatorii populate | consumerul | `ProjectSourceScopeGovernanceTest` |

## Mecanisme pentru surse și dependențe

| Mecanism comun | Decizie locală | Refuz sau remediere |
|---|---|---|
| Rădăcini Maven literale și fișiere canonice | Excluderi la descoperire și rădăcini configurate opționale | Repară rădăcina declarată; domeniul obligatoriu al proiectului nu poate fi gol |
| Un lot Java imuabil pentru fiecare verificare | Module și namespace-uri revizuite | Inspectează fișierul și linia indicate; nu le elimina din domeniul admis |
| Spațierea declarațiilor și importuri duplicate | Politica de separare `ANY_REAL_BLANK` | Inserează un separator real sau elimină importul repetat |
| Dependențe directe și domenii efective | Relații obligatorii și limite pentru teste | Repară dependența reală; comentariile și exemplele gestionate nu declară o relație |
| Perechea fizică publicată | Coordonata acceptată, metadatele istorice și suprafața API | Restaurează JAR/POM selectate; păstrează identificatorul local al erorii |

Instantaneul surselor aparține unei singure invocări. Nu păstrează conținutul
fixture-urilor între rulări, nu rezolvă expresii de build și nu execută aplicația.
Pachetele cu nume de directoare de ieșire rămân cod autorat în rădăcinile admise.

### Contractul extensiilor locale

- Păstrează local numele modulelor, adaptoarele revizuite, limitele pachetelor și autoritatea dovezilor.
- Adaugă algoritmii portabili în biblioteca comună, cu verificări invalide și reparate.
- Păstrează identitățile claselor și metodelor native când modifici un wrapper.
- Un fixture existent de cale legată este doar citit și opțional; calificarea notează dacă a rulat ramura.
- Controalele pentru încadrarea surselor, responsabilul greșit și intrările reparate rulează întotdeauna.

## Extensii și refuzuri

- O regulă reutilizabilă intră în librărie împreună cu fixture invalid și reparat.
- O regulă locală rămâne lângă owner: descrie motivul, inventarul, diagnosticul și selecția din suită.
- Un profil explicit poate configura limba sau legenda; nu ascunde un document lipsă ori un gate dezactivat.
- Producătorul sursă păstrează navigarea spre indexul workspace-urilor; consumerii păstrează povestea proprie, inventarul modulelor și afirmațiile despre bibliotecile consumate.
- Rădăcinile necunoscute și inventarele obligatorii goale sunt erori; inventarele opționale se cer separat.

Profilul curent al producătorului sursă este `ADJACENT`: păstrează corpul legendelor aprobate și
impune legenda colapsată imediat lângă diagramă. Consumerul folosește `COMPOSITE`, cu
bullets și proză limitată; alți apelanți folosesc `BULLET_ONLY`. Înăsprirea unui profil
aprobat cere probe proprii invalide și reparate, fără schimbări implicite la migrare.

Acest consumer impune o etichetă semantică pe fiecare relație flowchart, inclusiv
pentru o diagramă cu o singură muchie: profilul selectează explicit `EdgeLabelPolicy.ALL`.

## Diagnostic și remediu

| Simptom | Interpretare | Acțiune |
|---|---|---|
| `DOC-STYLE-*`, `DOC-PROSE-*` | documentul încalcă regula comună | corectează conținutul; păstrează fixture-ul negativ |
| `DOC-DIAG-*`, `DOC-LEGEND-*` | diagrama sau legenda nu respectă profilul declarat | simplifică relațiile și explică legenda lângă diagramă |
| `GOV-ROOT`, `SOURCE-INVENTORY-EMPTY` | gate-ul nu are un proiect valid și surse de verificat | repară rădăcina și intrările, fără excluderi implicite |
| `GOV-CODESOURCE`, `GOV-PUBLICATION` | codul încărcat nu este publicația selectată | restabilește perechea JAR/POM și proveniența ei |

Testul de adopție execută un exemplu invalid și reparat în motorul importat,
verifică originea fizică a clasei și refuză implementări paralele în namespace-ul
comun. Aceste dovezi completează regresiile native; nu certifică randarea HTML
sau un flux al aplicației.

## Ghiduri

- [Contractul librăriei comune](../../../../../../../../../docs/governance/ATF_Governance_Library.md)
- [Publicația selectată](../../../../../../../../../lib/README.Governance.md)
- [Modulul de guvernanță](../../../../../../../../README.md)
