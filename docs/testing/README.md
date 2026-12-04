# Strategia de testare J1

## Pe scurt

Alege cel mai mic test care poate distinge defectul. Consultă [matricea modul × nivel de testare](ATF_TestingGuide.md) pentru responsabil și [ghidul dovezilor](ATF_Test_Evidence.md) pentru ce poate demonstra rezultatul.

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

## Predarea dovezilor

Pentru o selecție care produce raport, colectează [fișa selecției](ATF_Test_Evidence.md) din aceeași lansare. Limitează rezultatul la invocările înregistrate și verifică randarea când interacțiunea contează.

## Ghiduri de referință

| Nevoie | Sursă |
|---|---|
| Niveluri, module și selectori | [Ghidul detaliat de testare](ATF_TestingGuide.md) |
| Artefacte așteptate și concluzii | [Dovezi de testare și acceptanța raportului](ATF_Test_Evidence.md) |
| Proiectarea testelor și procedurile de acceptanță | [Ghidul de execuție a testelor](../execution/ATF_Testing_Guide.md) |
| Staging izolat, Maven și execuție din IDE | [Build și execuție sigură](../execution/ATF_Build_And_Execution_Safety.md) |
| Lacune active și criterii de închidere | [Feedback](../feedback/README.md) |

[Indexul documentației](../README.md)
