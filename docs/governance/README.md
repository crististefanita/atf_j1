# Guvernanță și îmbunătățire controlată

## Pe scurt

Guvernanța detectează abateri reproductibile; mentenanța decide corecția minimă. O suită verde dovedește criteriile executate, fără să certifice automat scenarii UI sau acceptarea în IntelliJ.

~~~mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8}}}%%
flowchart LR
  Scan["Surse"] -->|alimentează| Gate["Reguli"]
  Gate -->|localizează| Finding["Abatere"]
  Finding -->|ghidează| Repair["Corecție"]
  Repair -->|trece prin| Proof["Probe"]
  Proof -->|informează| Owner["Autori"]
~~~

<details>
<summary><strong>Legendă — de la abatere la contract verificat</strong></summary>

- Inventarul folosește sursele declarate în POM și documentele deținute de proiect. Un diagnostic indică fișierul, regula și remediul; testele păstrează un caz invalid și repararea lui reală.
- Revizia umană confirmă sensul, randarea unde este relevantă și promovarea selectivă.

</details>

## Reguli și verificări

| Limită | Verificare permanentă |
|---|---|
| Rădăcină de proiect cunoscută și surse obligatorii prezente | ProjectSourceScopeGovernanceTest; `GOV-ROOT` și `SOURCE-INVENTORY-EMPTY` resping evaluările fără intrări |
| Maximum opt clase în fiecare pachet de teste | AtfPackageCohesionGovernanceTest; fără derogări de dimensiune în teste |
| Maximum opt intrări directe în fiecare grup de documentație | DocumentationOrganizationGovernanceTest; documente, index și subgrupuri, inclusiv documentația deținută de module |
| Linie goală între metode sau constructori adiacenți | AtfSourceReadabilityGovernanceTest și JavaMethodSpacingTest; analiză sintactică JDK |
| Feedback activ fără secțiuni închise | DocumentationContextArtifactGovernanceTest; regulile stabile rămân la proprietar |
| Reguli păstrate în suita standard | CodeGovernanceSuiteCoverageTest; eliminările deliberate sunt detectate |

## Verificare și întreținere

- Consultă [contractul bibliotecii de guvernanță](ATF_Governance_Library.md) pentru distribuție, responsabilitate locală și acceptanță.
- Rulează [suita de guvernanță](../../atf-tests/README.md) în [staging izolat](../execution/ATF_Build_And_Execution_Safety.md).
- Înregistrează schimbările de teste în [controalele explicite](ATF_Test_Changes_Baseline.md); păstrează oracolele existente.
- Mută regulile stabile la proprietarul lor și păstrează în [feedback](../feedback/README.md) numai diferențele deschise și criteriile de închidere.
- Limitele numerice nu înlocuiesc coeziunea OOP sau revizia semantică; nu genera automat refactorizări ori note de acceptare.

[Indexul documentației](../README.md)

[Revizie de calitate menținută și închidere executată](quality/README.md) — analizoare native, responsabilități compilate, rezultate complete și arhive originale de execuție.

Producătorul bibliotecii deține implementarea comună și testele producătorului. J1 păstrează baseline-ul Git pentru căile proprii, adopția bibliotecilor și acceptanță. Vezi [ghidul Governance Kit](../../lib/README.Governance.md).

J1 deține testele aplicațiilor Shop și AutoEx și modulele comune locale UI și Validation. Păstrează în registrul J1 controalele schimbărilor și acceptanța consumatorului.
