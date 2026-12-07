# Dovezi de testare Shop și AutoEx

## Pe scurt

Fiecare rând leagă o selecție Surefire calificată de raportul Extent HTML original și de proiecția publică JUnit. Edițiile EN și RO publică aceleași artefacte. Confirmarea fixează commitul testat, ID-ul lansării, selectorul și amprentele SHA-256.

## Practice Shop

| Selecție | Canal și mediu | Rezultat nativ | Dovezi |
| --- | --- | --- | --- |
| Dovezi pentru comandă | Componentă · observații API simulate | 15 trecute | [Extent](shop-component/extent-1.html) · [JUnit](shop-component/junit.xml) · [Confirmare](shop-component/receipt.json) |
| Achiziție ca oaspete | UI · magazin demonstrativ public, Chromium cu fereastră | 1 trecut | [Extent](shop-journey/extent-1.html) · [JUnit](shop-journey/junit.xml) · [Confirmare](shop-journey/receipt.json) |

Suita completă `ShopComponentSuite` necesită o rulare proprie trecută, cu limita originală de observare de 1.100 ms. [Constatarea deschisă pentru suită](../../docs/feedback/ATF_Reporting_Feedback.md#j1-shop-component-suite-browser-budget-2026-11-25) conține diagnosticul și criteriile de închidere.

## Automation Exercise

| Selecție | Canal și mediu | Rezultat nativ | Dovezi |
| --- | --- | --- | --- |
| Aserțiunile de business ale achiziției | Componentă · date controlate și un fixture local Chromium | 18 trecute | [Extent](autoex-component/extent-1.html) · [JUnit](autoex-component/junit.xml) · [Confirmare](autoex-component/receipt.json) |
| Recalcularea coșului și eliminarea produsului | UI · magazin demonstrativ public, Chromium headless | 1 trecut | [Extent](autoex-cart/extent-1.html) · [JUnit](autoex-cart/junit.xml) · [Confirmare](autoex-cart/receipt.json) |
| Achiziție și ștergerea contului | UI · magazin demonstrativ public, Chromium headless | 1 trecut | [Extent](autoex-purchase/extent-1.html) · [JUnit](autoex-purchase/junit.xml) · [Confirmare](autoex-purchase/receipt.json) |
| Inspecția raportului de catalog | UI de raport local · date de catalog controlate, Chromium headless | 1 trecut | [Extent](autoex-report-inspection/extent-1.html) · [JUnit](autoex-report-inspection/junit.xml) · [Confirmare](autoex-report-inspection/receipt.json) |

[Incidentul coșului](../../docs/feedback/ATF_Consumer_Business_Test_Focus_Feedback.md#autoex-ui-cart-confirmation-2026-11-19) rămâne în monitorizare.

## Consultare și reproducere

- Folosește **Download raw** pentru fișierul Extent HTML și deschide-l local. Alege scenariul, deschide pașii și compară valorile așteptate cu cele observate.
- Parcursurile în browser păstrează capturile publicate de cazul selectat. Inspecția locală folosește date de catalog controlate.
- Sub TEST BODY, deschide **Order evidence** pentru Shop sau **Purchase evidence** pentru AutoEx. Secțiunea arată intrarea controlată, comparația așteptată, rezultatul observat și verdictul de business.

Pentru fiecare selecție, folosește revizia `source` din recepție într-un staging curat, cu o cale scurtă. Rulează comanda cu o destinație externă `-Dossier` nouă. Folosește JDK 21, Maven și PowerShell 7. Selecțiile cu browser cer și Playwright Chromium. [Execuție Shop](../../atf-test-practice-shop/docs/execution/README.md) · [Execuție AutoEx](../../atf-test-auto-ex/docs/execution/README.md) · [Publicare și verificare](../../docs/testing/ATF_Test_Evidence.md#consumer-publication)

<details>
<summary><strong>Dovezi AutoEx anterioare</strong></summary>

Rapoartele anterioare pentru [coș](autoex-cart.html) și [secțiunile expandabile locale](extent-disclosures.html) rămân disponibile împreună cu [registrul execuției](execution.json), [XML-ul coșului](autoex-cart-junit.xml) și [XML-ul inspecției](extent-disclosures-junit.xml).

</details>
