# ATF — registrul de control al schimbărilor de teste

J1 păstrează controalele locale și dovezile istorice distincte. Duplicatele expirate care coincid integral sunt în registrul producătorului, accesibil prin [sursa Governance Kit](../../lib/README.md#shared-library-source).

## Pe scurt

Rezolvă baza Git a reviziei curente. Feedback-ul responsabililor urmărește lucrul activ, iar registrul de release păstrează controalele și confirmările verificate.

| Ce decizie trebuie să iau? | Unde încep |
| --- | --- |
| Admiterea unei modificări de teste | [Feedbackul curent al responsabilului](../feedback/README.md#current-feedback) și [regulile de perimetru](#baseline-scope-rules) |
| Verificarea și promovarea schimbării demonstrate | [Ciclul de viață](#baseline-lifecycle) și [guvernanța nativă](../../atf-tests/README.md#guvernanța-schimbării-testelor) |
| Recuperarea dovezilor păstrate | [Dovezi pe responsabilități](#baseline-evidence-index) |

## Scop business

Schimbarea unui test trebuie să păstreze încrederea în comportamentul verificat.
Controlul tehnic leagă schimbarea de cerința sa și de o probă reproductibilă.

| Obiectiv | Rezultat urmărit | Criteriu de acceptare |
|---|---|---|
| Încredere în regresii | modificările păstrează contractul sau explică schimbarea lui | cerință explicită și probe relevante, inclusiv negative |
| Revizuire clară | motivul, perimetrul și dovada pot fi urmărite împreună | un singur control eligibil per path și baseline |
| Documentație actuală | cititorul distinge comportamentul livrat de lucrul rămas | contract la owner, lacune în feedback, control Git temporar |

Aceste obiective sunt contextul registrului. Cerințele funcționale concrete și
prioritatea lor rămân la ownerul domeniului, indexate în
[registrul feedback-urilor](../feedback/README.md).

## Context și responsabilități

| Nivel | Întrebarea | Responsabil și rezultat |
|---|---|---|
| Nevoie business | De ce este necesar comportamentul? | ownerul produsului/consumerului: rezultat dorit și prioritate |
| Cerință / contract | Ce trebuie să facă sistemul? | ownerul domeniului: criterii în feedback, apoi contract stabil în documentația proprie |
| Regulă | Ce invariantă trebuie păstrată? | ownerul modulului/guvernanței: regulă documentată și guard executabil |
| Probă de acceptare | Cum demonstrăm comportamentul? | ownerul testului: unit, component, integration sau E2E potrivit criteriului |
| Control al schimbării | Ce diferență Git acoperim? | autorul schimbării: baseline, path-uri exacte, motiv, expirare și comandă Maven |
| Integrare | Când eliminăm înregistrarea? | integratorul: verifică diferența față de noua bază și păstrează contractul la owner |

Un rol poate fi îndeplinit de aceeași persoană; deciziile și dovezile rămân
distincte. `VERIFIED` descrie verificarea incrementului tehnic, iar acceptanța
business se decide separat pe criteriile cerinței.

<a id="baseline-scope-rules"></a>

## Reguli de folosire

| Regulă | Aplicare |
|---|---|
| Perimetru exact | un control acoperă numai path-urile declarate și baza Git rezolvată; ștergerile cer `allowDelete: true` |
| Transfer unic | la trecerea în `VERIFIED`, mută intrarea din feedback-ul ownerului în registrul de release; păstrează ID-ul și evită dublarea ownerilor eligibili |
| Dovadă separată | `proof` declară o comandă; gate-ul verifică schema și eligibilitatea, fără să execute comanda sau să certifice rezultatul ei |
| Stare locală | verificarea unui increment permite promovarea lui; cerința funcțională rămâne deschisă cât timp mai are criterii neîndeplinite |
| Ieșire din registru | elimină controlul când diff-ul față de baza folosită de gate nu mai conține schimbările acoperite; un commit nou singur nu este suficient |
| Reconciliere | expirarea sau un baseline diferit cer revizuirea controlului și a dovezii; nu se prelungește ori rebazează automat |

Mutarea sau redenumirea unui test schimbă path-ul protejat: nu se înlocuiește
automat vechea cale cu cea nouă și nu se adaugă wildcard-uri. Înregistrarea
`VERIFIED` păstrează setul exact de path-uri aprobat pentru baza ei; noul path
ori o ștergere necesită un control exact, activ și autorizat în feedback. Câmpul
`proof` este o comandă de reproducere propusă, nu rezultatul unei execuții și nu
o permisiune suplimentară.

Schema câmpurilor și protecția exactă a fișierelor sunt definite o singură dată
în [guvernanța schimbării testelor](../../atf-tests/README.md#guvernanța-schimbării-testelor).
Poarta citește controalele active din feedback-ul responsabilului și pe cele verificate din release. [Registrul de release](../../release/test-evidence/governance-controls.md)

<a id="baseline-lifecycle"></a>

## Ciclul de viață

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":6,"diagramPadding":20}}}%%
flowchart LR
    Need["Cerință"] -->|delimitează| Active["ACTIVE"]
    Active -->|verifică| Proof["Probe"]
    Proof -->|promovează| Docs["Documentație"]
    Proof -->|transferă| Verified["VERIFIED"]
    Verified -->|diff integrat în bază| Remove["Eliminare"]
```

<details>
<summary><strong>Legendă — acceptanță, transfer și eliminare</strong></summary>

- `ACTIVE` urmărește schimbarea în lucru în feedback-ul documentului ownerului.
- Probele relevante verifică perimetrul schimbării; contractul demonstrat se promovează înaintea eliminării lacunei corespunzătoare din feedback.
- `VERIFIED` păstrează numai controlul incrementului verificat care încă apare în diff; transferul nu închide automat întreaga cerință funcțională.
- Dacă diff-ul nu mai cere controlul, intrarea se elimină direct; etapa `VERIFIED` nu este o arhivă obligatorie.
- Documentația stabilă rămâne la owner după eliminarea înregistrării tehnice.

| În schemă | Sens complet |
|---|---|
| Cerință | Cerință și criteriu |
| ACTIVE | Control ACTIVE în feedback-ul ownerului |
| Probe | Probe relevante |
| Documentație | Documentația ownerului |
| VERIFIED | Control VERIFIED |
| Eliminare | Eliminare din registru |
| verifică | verifică incrementul |
| promovează | promovează contractul |
| transferă | transferă controlul |

</details>

<a id="baseline-evidence-index"></a>

## Dovezi pe responsabilități

Deschide secțiunea relevantă pentru a recupera controlul original. Înregistrarea păstrează baza, căile și proba declarată. Dacă verificarea a produs o dovadă de execuție, aceeași secțiune o identifică.

| Responsabil | Controale păstrate |
| --- | --- |
| AutoEx | [Răspunsul căutării](#baseline-autoex-search) · [Coș și factură](#baseline-cart-invoice) |
| Raportare | [Consolidarea raportării](#baseline-reporting) |
| Guvernanță | [Perimetre verificate](#baseline-verified-scopes) · [Dovada nativă a adoptării bibliotecii](#baseline-governance-adoption) |

<a id="baseline-archive"></a>

<a id="baseline-autoex-search"></a>

## Răspunsul deținut al căutării AutoEx

Contractul de căutare [AutoEx](../../atf-test-auto-ex/README.md) și testele sale
permanente definesc răspunsurile deținute, DOM-ul nou, comportamentul terminal
queue-full și bugetele păstrate. Controalele existente își păstrează bazele istorice.

[Controalele istorice ale căutării](../../release/test-evidence/autoex-search.md)

<a id="recovery-extent-report-rendering"></a>

[Dovada originală a raportului de recuperare](../../release/test-evidence/autoex-search.md#recovery-extent-report-rendering)

## Dovezi de release <a id="verified-technical-controls"></a><a id="controale-tehnice-verificate"></a>

Consultă controalele păstrate în dovezile de release. [Arhiva de guvernanță din release](../../release/test-evidence/governance-controls.md)

<a id="baseline-verified-scopes"></a>

- [Controale tehnice verificate](../../release/test-evidence/governance-controls.md#baseline-verified-scopes)

<a id="baseline-cart-invoice"></a>

- [Coș și factură](../../release/test-evidence/governance-controls.md#baseline-cart-invoice)

<a id="baseline-reporting"></a>

- [Consolidarea raportării](../../release/test-evidence/governance-controls.md#baseline-reporting)

<a id="baseline-governance-adoption"></a>

- [Adopția nativă a bibliotecii](../../release/test-evidence/governance-controls.md#baseline-governance-adoption)

<a id="j1-shared-governance-hardening-20261202"></a>

- [Mentenanța guvernanței comune](../../release/test-evidence/governance-controls.md#j1-shared-governance-hardening-20261202)

<a id="j1-quality-governance-adoption-20261203"></a>

- [Mecanisme comune de calitate](../../release/test-evidence/governance-controls.md#j1-quality-governance-adoption-20261203)

<a id="j1-package-cohesion-20261209"></a>

- [Coeziunea pachetelor](../../release/test-evidence/governance-controls.md#j1-package-cohesion-20261209)
