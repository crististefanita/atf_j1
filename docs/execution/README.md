# Proiectarea testelor și execuție sigură

<a id="overview"></a>
<a id="at-a-glance"></a>

## Pe scurt

Alege traseul după ce vrei să verifici. Folosește o copie izolată când compilezi, generezi rapoarte sau te conectezi la o aplicație de test.

| Vreau să | Deschid | Ce verific |
|---|---|---|
| Găsesc modulul și nivelul de testare | [Matricea modulelor](../testing/ATF_TestingStrategy.md#detailed-module--test-level-matrix) | Testul poate observa comportamentul care mă interesează. |
| Rulez componente cu date locale de test | [Shop](../../atf-test-practice-shop/docs/api/README.md#shop-offline-selection) · [AutoEx](../../atf-test-auto-ex/docs/execution/README.md#autoex-offline-selection) | Încep aici cu regulile locale, adaptoarele și contractele de raportare. |
| Verific API-ul live | [Shop](../../atf-test-practice-shop/docs/api/README.md#shop-live-api-selection) · [AutoEx](../../atf-test-auto-ex/docs/execution/README.md#autoex-live-api-selection) | Confirm serviciul, activarea explicită și efectele permise. |
| Rulez un scenariu în browser | [Shop](../../atf-test-practice-shop/docs/api/README.md#shop-browser-selection) · [AutoEx](../../atf-test-auto-ex/docs/execution/README.md#autoex-browser-selection) | Pregătesc browserul și datele de cont când scenariul le cere. |
| Consult verificarea Shop în Actions | [API](#shop-quick-ci) · [Catalog](#shop-catalog-quick) | Compar commitul și selectorul cu rezultatele originale. |
| Pregătesc un spațiu de lucru curat | [Procedura de build izolat](ATF_Build_And_Execution_Safety.md) | Copia de lucru, memoria cache Maven și rezultatele rămân în locurile stabilite. |
| Verific edițiile documentației | [Verificarea edițiilor](../README.md#verificare) | Verdictul perechii indică ambele revizii. Verific rezultatele originale ale fiecărei ediții. |
| Accept un rezultat sau un raport | [Dovezi pe selecție](../testing/ATF_Test_Evidence.md) | Rezultatele originale susțin concluzia. Pentru aspect sau comenzi, inspectez raportul HTML în browser. |

<a id="shop-quick-ci"></a>

## Shop Quick în Actions

[Shop Quick](https://github.com/crististefanita/atf_j1/actions/workflows/j1-shop-quick.yml) rulează `ShopApiContractReportComponentTest` la schimbările urmărite în Shop sau în dependențele lui, pe `main` și în cererile de integrare către ramură. O rulare manuală verifică revizia aleasă.

~~~mermaid
flowchart LR
    Commit["Commit ales"] -->|rulează| Suite["Componenta API Shop"]
    Suite -->|înregistrează| Dossier["Dosar descărcabil"]
    Dossier -->|alimentează| Verify["Verificarea fișei"]
~~~

<details>
<summary><strong>Legendă — selecție și dovadă</strong></summary>

- Componenta rulează cu răspunsuri HTTP controlate și publică raportul Extent original. Suita completă de componente Shop include și teste cu browser local.
- Descarcă `j1-shop-quick-*` și compară `source` și `selector` din `selection.properties`.
- Consultă rezultatele JUnit originale și jurnalul lansării împreună cu [fișa selecției](../testing/ATF_Test_Evidence.md#fișa-selecției).

</details>

<a id="shop-catalog-quick"></a>

### Shop Catalog Quick

[Catalog Quick](https://github.com/crististefanita/atf_j1/actions/workflows/j1-shop-catalog-quick.yml) rulează `ShopProductSelectorTest` când se schimbă selectorul de produse, testele lui sau intrările comune de build. Cazurile locale acoperă numele exacte, escaparea caracterelor și numele goale.

Descarcă `j1-shop-catalog-quick-*` pentru XML-ul Surefire original, raportul Extent și jurnalul lansării. Compară commitul și selectorul din `selection.properties`, apoi verifică [fișa selecției](../testing/ATF_Test_Evidence.md#fișa-selecției).

## Proiectare și întreținere

- [Proiectarea testelor API](ATF_Api_Test_Guide.md) · [Niveluri de testare și acceptare](ATF_Testing_Guide.md)
- [Clasificarea testelor și ciclul de viață](ATF_Test_Infrastructure_Annotations.md) · [Regulile spațiului de lucru](ATF_Workspace_Rules.md) · [Biblioteci și configurație de rulare](ATF_Workspace_Synchronization.md)

[Indexul documentației](../README.md) · [Guvernanță](../governance/README.md)
