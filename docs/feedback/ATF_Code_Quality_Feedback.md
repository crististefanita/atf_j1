# Calitatea codului — limită rămasă

## Pe scurt

Pachetele de teste respectă limita de opt clase. Rămâne o singură excepție explicită în producția locală.

## UI-PLAYWRIGHT-COHESION — nouă clase în aceeași limită publică

**Stare: Deschis. Proprietar:** adaptorul Playwright din atf-ui.

- Inventarul producției pentru atf.ui.playwright conține nouă clase; AtfPackageCohesionGovernanceTest păstrează motivul excepției în mod explicit.
- Evaluează separarea dovezilor sau a execuției numai dacă reduce cuplarea fără expunerea seam-urilor interne ori schimbarea contractelor publice. Nu muta fișiere doar pentru a obține un număr.
- Închide după o separare coerentă în pachete cu maximum opt clase, cu teste pentru ciclul de viață, bugetul comun și dovezi, apoi elimină excepția devenită inutilă.

[Proprietar și verificări](../../atf-ui/src/main/java/atf/ui/playwright/README.md) · [Practici OOP](../practices/README_Atf_CodeBestPractices.md)
