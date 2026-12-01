# Calitatea codului și guvernanță — lacune active

## Pe scurt

Pachetele de teste respectă limita de opt clase. Registrul păstrează lacunele de coeziune și verificare a codului.

## UI-PLAYWRIGHT-COHESION — nouă clase în aceeași limită publică

**Stare: Deschis. Proprietar:** adaptorul Playwright din atf-ui.

- Inventarul producției pentru atf.ui.playwright conține nouă clase; AtfPackageCohesionGovernanceTest păstrează motivul excepției în mod explicit.
- Evaluează separarea dovezilor sau a execuției numai dacă reduce cuplarea fără expunerea seam-urilor interne ori schimbarea contractelor publice. Nu muta fișiere doar pentru a obține un număr.
- Închide după o separare coerentă în pachete cu maximum opt clase, cu teste pentru ciclul de viață, bugetul comun și dovezi, apoi elimină excepția devenită inutilă.

[Proprietar și verificări](../../atf-ui/src/main/java/atf/ui/playwright/README.md) · [Practici OOP](../practices/README_Atf_CodeBestPractices.md)


## GOV-VERIFIED-PROOF — legarea închiderii de dovada executată

**Stare: Deschis. Prioritate: P1. Responsabil:** guvernanța schimbărilor de teste.

- Controalele actuale validează căile, baza, expirarea și o comandă Maven de probă; declarația nu atestă execuția.
- Separă autorizarea schimbării de închiderea verificată. Închide după legarea și validarea identității controlului, commitului/diff-ului revizuit, selectorilor pozitivi și negativi reali, rezultatelor native și octeților raportului; dovezile lipsă, străine, schimbate sau goale trebuie refuzate.

[Politică](../../atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicy.java) · [Controale](../governance/ATF_Test_Changes_Baseline.md)

## GOV-STATIC-ANALYSIS — analiză menținută a codului compilat și scris

**Stare: Deschis. Prioritate: P2. Responsabil:** guvernanța calității codului.

- Reactorul are gărzi punctuale de sursă și integritate a bibliotecilor, dar nu are un profil combinat menținut pentru limitele dependențelor compilate, analiza statică a erorilor și duplicarea în sursele main/test.
- Închide după obținerea unor rezultate complete printr-un profil fixat și delimitat, refuzul intrărilor absente și al ocolirii perimetrului, plus o pereche invalid/reparat reală. Triază constatările individual; totalurile avertismentelor nu sunt numere de defecte sau note de calitate.

[Practici de cod](../practices/README_Atf_CodeBestPractices.md) · [Reactor](../../pom.xml)
