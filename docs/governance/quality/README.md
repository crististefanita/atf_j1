# Revizie de calitate menținută

## Pe scurt

Profilul opțional `quality-review` analizează sursele main/test redactate în proiect și clasele lor compilate din toate cele cinci module locale. Testele obișnuite își păstrează selectorii și bugetele existente. Constatările sunt candidate pentru revizuirea codului, fără note automate.

~~~mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8}}}%%
flowchart LR
  Sources["Main + test"] -->|compilează| Classes["Bytecode"]
  Classes -->|analizează| Native["Rapoarte native"]
  Native -->|validează| Complete["Acoperire completă"]
  Complete -->|triază| Owner["Proprietarul codului"]
~~~

<details>
<summary><strong>Legendă — intrările complete preced trierea defectelor</strong></summary>

- PMD verifică regulile selectate pentru surse; CPD identifică duplicarea de tokenuri; SpotBugs verifică comportamentul compilat; JDK jdeps verifică responsabilitățile compilate. Admiterea cere XML original recent, amprente neschimbate pentru surse/clase și inventarul complet al claselor în SpotBugs.
- Intrările lipsă, vechi, goale sau nerezolvate produc eșec chiar dacă instrumentul se încheie cu succes.

</details>

## Rulare și inspecție

Folosiți un depozit Maven privat și un mediu Java 21 pregătit. Prima rulare poate necesita acces la dependențe pentru pluginurile fixate.

`-DskipTests` compilează testele pentru analiză; nu le execută. Rulați separat selectorii obișnuiți de guvernanță și componente.

<details>
<summary><strong>Rulează analiza de calitate Maven</strong></summary>

```powershell
mvn -B -ntp -Pquality-review -DskipTests "-Dmaven.repo.local=<private-maven-repository>" verify
```

</details>

| Instrument | Versiune fixată | Acoperire / rezultat |
|---|---|---|
| PMD | Plugin Maven 3.28.0 | Java main/test; `target/pmd.xml` |
| CPD | Plugin Maven 3.28.0 | Java main/test, 100 de tokenuri; `target/cpd.xml` |
| SpotBugs | Plugin Maven 4.10.5.0 | clase main/test, Max/Low; `target/spotbugsXml.xml` |
| JDK jdeps | Java 21 selectat | grafuri de dependențe main/test; `target/quality-jdeps-*.txt` |

Fiecare modul care nu este agregator emite `target/quality-input.properties` înainte de analiză și `target/quality-complete.properties` doar după admitere. Înregistrarea finală păstrează amprentele intrărilor și rapoartelor originale, versiunile instrumentelor și numerele de avertismente. Păstrați împreună XML-ul nativ și grafurile de dependențe în afara codului versionat când revizuiți o schimbare; fișierul final singur nu este suficient.

## Mecanisme comune și autoritate locală

Biblioteca de guvernanță selectată decodează XML și reconciliază identitățile și totalurile testelor native. Octeții rapoartelor originale își păstrează codificarea declarată. J1 stabilește politica de admitere.

| Responsabilitate | Proprietar |
|---|---|
| XML securizat, fapte din rapoartele native și hash-uri de fișiere individuale | Biblioteca de guvernanță |
| Actualitate, limita de 64 MiB, domeniul surselor/claselor și granițele compilate | Revizia de calitate J1 |
| Identitatea sursei/controlului, ștampilele invocării și probele pozitive/de respingere | Protocolul dovezilor J1 |

Ambele faze de lansare din fișier sursă transmit JAR-urile Governance Kit și Core selectate printr-un classpath explicit, derivat din POM-ul proiectului. Lipsa unui JAR oprește publicarea completitudinii; nu este necesar un checkout vecin.

## Interpretarea constatărilor

- Revizuiți fiecare candidat la proprietarul său.
- Confirmați declanșatorul și consecința în codul live, preferați o corecție mică și coerentă și adăugați o regresie comportamentală pentru un defect real.
- Notați concis o problemă nerezolvată în feedback-ul proprietarului existent.
- Nu copiați inventare brute de avertismente în documentație și nu suprimați categorii întregi pentru un total curat.

## Închiderea executată a schimbărilor protejate

Un control ACTIVE autorizează modificarea declarată a testelor. O închidere VERIFIED nouă necesită și o arhivă de execuție adresată prin conținut, furnizată cu `-Datf.governance.testChanges.evidenceDirectory=<archive-root>`.

Arhiva leagă controlul, baza, arborele sursă propus, diferența canonică, identitatea originii, UUID-ul rulării, selecția pozitivă efectivă, membrii suitei derivați din sursă, rezultatele native reușite, o rulare reală de respingere și octeții originali ai rapoartelor. Ciclul de viață al feedback-ului/controalelor și referințele reviziei edițiilor sunt excluse din instantaneul sursă pentru a permite închiderea fără schimbarea codului calificat.

1. Pregătiți instantaneul sursă cu `EvidenceSnapshot`, transmiteți marcajele sale `atf.governance.evidence` rulărilor Maven native și cereți `-Datf.governance.evidence.recordScope=<external-properties-file>` în rularea de guvernanță reușită.
2. Păstrați XML-ul brut pozitiv/de respingere înainte de rerularea Surefire.
3. `TestChangeEvidence record` validează și arhivează aceste fișiere; doar SHA-256 returnat se introduce în `evidenceSha256`.

O comandă de dovadă în YAML nu dovedește execuția. Controalele VERIFIED istorice rămân istorice; nu califică automat o modificare nouă.

Arhivele sunt artefacte externe de execuție, fără dosare consumer livrate. Verificările detectează omisiuni accidentale, derivă, acoperire străină și octeți modificați; nu pretind atestare criptografică împotriva unei părți care poate fabrica toate intrările. Selectorii de metode necesită suport explicit înainte de utilizare; controalele curente selectează clase complete.

<a id="test-change-actions-review"></a>
### Revizie în Actions

Pornește [revizia testelor protejate J1](../../../.github/workflows/j1-test-change-review.yml) pe ramura candidatului. Fluxul fixează acel commit și verifică baza înainte de Maven.

| Intrare sau rezultat | Ce folosești |
|---|---|
| Bază de revizie | SHA-ul complet al commitului revizuit, strict anterior candidatului în istoricul Git. |
| Rularea cu recipisa | ID-ul unei rulări J1 anterioare cu `j1-test-change-receipts` pentru un control VERIFIED aplicabil. |
| Artefactul verdictului | Domeniul, codurile de ieșire, amprentele și XML-ul Surefire original când a rulat testul nativ. |

Arhiva conține `<digest>/receipt.xml` și XML-urile originale de acceptare și de refuz. Actions o descarcă în afara checkout-ului pentru verificarea nativă J1.

## Responsabilitatea pentru inventarul ClassStats

Modelul comun expune intrările SpotBugs `ClassStats.class` în ordinea originală, cu duplicatele păstrate. J1 reconciliază această populație cu clasele compilate obligatorii.

- Rădăcinile Jar și numele claselor sunt fapte diferite; una nu o înlocuiește pe cealaltă.
- O clasă selectată lipsă este respinsă chiar dacă o altă intrare este repetată sau înlocuită cu una străină.
- Oracolul existent păstrează respingerea graniței compilate și inventarul reparat; fixture-urile XML declară scheme și versiuni native reale fără a pretinde execuția analizatorului.

## Verificări și proprietari

- [Regresia admiterii și a responsabilităților compilate](../../../atf-tests/src/test/java/atf/api/tests/governance/quality/QualityReportsGovernanceTest.java)
- [Controale de dovezi executate](../../../atf-tests/src/test/java/atf/api/tests/governance/changes/evidence/TestChangeEvidenceTest.java)
- [Reguli PMD focalizate](../../../config/quality/pmd.xml)
- [Practici de cod](../../practices/README_Atf_CodeBestPractices.md) · [Guvernanță](../README.md)
