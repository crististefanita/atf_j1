# Strategia de testare J1

## Pe scurt

Alege cel mai mic test care poate distinge defectul și găsește modulul responsabil în [matricea nivelurilor](#detailed-module--test-level-matrix). Pentru Shop și AutoEx, consultă [selecțiile consumatorilor](#consumer-test-selections). [Ghidul dovezilor](ATF_Test_Evidence.md) precizează ce poate demonstra rezultatul.

## De la schimbare la dovadă

~~~mermaid
flowchart LR
    Change["Contract modificat"] -->|identifică| Owner["Modul responsabil"]
    Owner -->|alege| Level["Nivel minim util"]
    Level -->|selectează| Run["Clasă sau suită existentă"]
    Run -->|înregistrează| Evidence["Rezultat și dovezi"]
    Evidence -->|verifică la nevoie| Browser["Raport randat"]
~~~

<details>
<summary><strong>Legendă — selecție și acceptanță</strong></summary>

- Identifică modulul responsabil pentru comportamentul observabil.
- Alege o clasă sau o suită existentă care verifică granița cu datele relevante.
- Confruntă rezultatul publicat cu comparația executată.
- Deschide raportul în browser când schimbarea afectează randarea sau interacțiunea.

</details>

## Alegerea după risc

| Schimbare | Prima verificare | Când extinzi |
|---|---|---|
| Regulă de validare, DTO sau configurație | Test unitar pentru regulă, model sau parser, cu intrări explicite și rezultat așteptat stabilit independent. | Folosește o componentă când API-ul public combină reguli, normalizare sau dovezi returnate. |
| Adaptor UI, adaptor API sau fixture | Componentă cu intrări controlate și aserțiuni explicite la granița publică. | Folosește integrarea pentru colaborare reală sau pentru un artefact a cărui identitate contează. |
| Parcurs de cumpărare sau API live direct | Selectează consumatorul responsabil și confirmă precondițiile și activarea explicită. | Folosește E2E UI pentru tranzițiile din browser și o selecție API live separată pentru contractul endpointului direct. |
| Raportare și dovezi | Folosește proba consumatorului care deține raportul și confruntă dovezile cu rezultatul testului. | Verifică în browser expandarea, navigarea, dispunerea sau capturile. |
| Surse, biblioteci sau documentație | Folosește verificările de guvernanță existente în `atf-tests`. | Verifică în consumator comportamentul afectat sau contractul binar selectat. |

O clasă declară un singur nivel executabil. UI, API și UI_API descriu canalul, iar locul execuției descrie mediul. [Contractul adnotărilor](../execution/ATF_Test_Infrastructure_Annotations.md) definește aceste opțiuni și ciclul lor de viață.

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

<a id="consumer-test-selections"></a>
## Selecții existente în consumatori

| Scop | Practice Shop | Automation Exercise |
|---|---|---|
| Contracte locale și adaptoare | `ShopComponentSuite` selectează pachetele locale configurate, inclusiv testele unitare și de suport eligibile. | `AutoExComponentSuite` selectează pachetul de componente. |
| Parcurs în browser sau acceptanță randată | `ShopE2eSuite` selectează cazurile declarate pentru browser. | `AutoExE2eSuite` selectează cazurile declarate pentru browser și profilurile de dovezi. |
| API live direct | `ShopApiLiveSuite` selectează contractul autonom de raportare API. | `AutoExApiLiveSuite` selectează contractele de citire și ciclul de viață al contului sintetic, cu activări separate. |

[Verificarea acoperirii suitelor](../../atf-tests/src/test/java/atf/api/tests/governance/layers/ConsumerSuiteCoverageGovernanceTest.java) controlează apartenența la selectori și suprapunerile. Urmează [ghidul de execuție Shop](../../atf-test-practice-shop/docs/execution/README.md) și [ghidul de execuție AutoEx](../../atf-test-auto-ex/docs/execution/README.md) pentru lansări individuale, comenzi de suită și precondiții externe.

## Predarea dovezilor

Pentru o selecție care produce raport, colectează [fișa selecției](ATF_Test_Evidence.md#selection-receipt) din aceeași lansare. Limitează rezultatul la invocările înregistrate și verifică randarea când interacțiunea contează.

## Ghiduri de referință

| Nevoie | Sursă |
|---|---|
| Artefacte așteptate și concluzii | [Dovezi de testare și acceptanța raportului](ATF_Test_Evidence.md) |
| Proiectarea testelor și procedurile de acceptanță | [Ghidul de execuție a testelor](../execution/ATF_Testing_Guide.md) |
| Staging izolat, Maven și execuție din IDE | [Build și execuție sigură](../execution/ATF_Build_And_Execution_Safety.md) |
| Lacune active și criterii de închidere | [Feedback](../feedback/README.md) |

[Indexul documentației](../README.md)
