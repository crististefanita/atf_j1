# Ghidul de testare J1

## Pe scurt

Folosește matricea pentru a localiza acoperirea executabilă, apoi consultă ghidul modulului pentru comenzi și precondiții. [Strategia de testare](README.md) stabilește cum alegi dovada necesară.

<a id="detailed-module--test-level-matrix"></a>
## Matrice detaliată modul × nivel de testare

Bifa arată că sursele de test executabile din modulul Maven declară nivelul. Linia indică absența unei declarații la acel nivel. [POM-ul reactorului](../../pom.xml) stabilește lista modulelor.

| Modul Maven | Unitar | Componentă | Integrare | E2E | Granița principală de verificare |
|---|:---:|:---:|:---:|:---:|---|
| [`atf-validation`](../../atf-validation/README.md) | ✅ | ✅ | — | — | Reguli de validare, rezultate tipizate și contracte locale de evaluare. |
| [`atf-ui`](../../atf-ui/README.md) | ✅ | ✅ | — | — | Configurare Playwright, disponibilitate, recuperare și responsabilitatea workerului. |
| [`atf-test-practice-shop`](../../atf-test-practice-shop/README.md) | ✅ | ✅ | ✅ | ✅ | Verificări de configurare și model, adaptoare, API direct și parcursuri în browser. |
| [`atf-test-auto-ex`](../../atf-test-auto-ex/README.md) | — | ✅ | ✅ | ✅ | Componente de consumator, API direct și parcursuri în browser pentru achiziție sau raport. |
| [`atf-tests`](../../atf-tests/README.md) | ✅ | ✅ | ✅ | — | Guvernanța surselor și documentației, contracte de bibliotecă și granițele reactorului. |

- CI compară nivelurile afișate cu declarațiile executabile prin [verificarea nivelurilor](../../atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java).
- Suitele selectează cazuri. Cazurile executabile, invocările parametrizate și utilitarele de fixture au roluri distincte.
- [Indexul bibliotecilor binare](../../lib/README.md) enumeră artefactele consumate. J1 furnizează propriile dovezi de integrare pentru ele.

## Selecții existente în consumatori

| Scop | Practice Shop | Automation Exercise |
|---|---|---|
| Contracte locale și adaptoare | `ShopComponentSuite` selectează pachetele locale configurate, inclusiv testele unitare și de suport eligibile. | `AutoExComponentSuite` selectează pachetul de componente. |
| Parcurs în browser sau acceptanță randată | `ShopE2eSuite` selectează cazurile declarate pentru browser. | `AutoExE2eSuite` selectează cazurile declarate pentru browser și profilurile de dovezi. |
| API live direct | `ShopApiLiveSuite` selectează contractul autonom de raportare API. | `AutoExApiLiveSuite` selectează contractele de citire și ciclul de viață al contului sintetic, cu activări separate. |

[Verificarea acoperirii suitelor](../../atf-tests/src/test/java/atf/api/tests/governance/layers/ConsumerSuiteCoverageGovernanceTest.java) controlează apartenența la selectori și suprapunerile. Urmează [ghidul de execuție Shop](../../atf-test-practice-shop/docs/execution/README.md) și [ghidul de execuție AutoEx](../../atf-test-auto-ex/docs/execution/README.md) pentru lansări individuale, comenzi de suită și precondiții externe.

Pentru o schimbare de guvernanță, selectează verificarea existentă din [`atf-tests`](../../atf-tests/README.md). Pentru o schimbare de raportare, consultă [ghidul dovezilor](ATF_Test_Evidence.md) și asociază execuția cu inspecția statică sau randată potrivită.

[Strategia de testare](README.md)
