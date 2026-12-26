# Dovezi de testare Shop și AutoEx

## Pe scurt

Folosește **Download raw** pentru fișierul HTML și deschide-l local. În **Tests**, alege scenariul, deschide **TEST BODY** și urmărește reperul din tabel.

Arhiva de guvernanță păstrează controalele revizuite pentru schimbarea testelor și confirmările lor de calificare. [Dovezile guvernanței](governance-controls.md#governance-qualification)

## Practice Shop

| Raport HTML | De unde începi | Rezultat |
| --- | --- | --- |
| [Dovezi pentru comandă](shop-component/extent-1.html) | Observații API simulate. Deschide `Order evidence` în cazul `/invoices/guest · OLD_THEN_500` ca să vezi de ce a fost ales eșecul curent. | 15 trecute |
| [Achiziție ca oaspete](shop-journey/extent-1.html) | Magazin public. În `UI validation`, caută comparația `Order confirmation` care arată numărul facturii și deschide captura. | 1 trecut |

Suita completă `ShopComponentSuite` are propria confirmare de execuție și dovezi pentru facturare. [Calificarea suitei Shop](shop-component-suite.md)

## Automation Exercise

Consultă dosarul pentru controalele originale ale căutării și dovezile lor. [Controalele istorice ale căutării](autoex-search.md)

| Raport HTML | De unde începi | Rezultat |
| --- | --- | --- |
| [Regulile achiziției](autoex-component/extent-1.html) | Date controlate și un caz local de coș. În `[3] Quantity`, deschide `Purchase evidence` pentru cantitatea așteptată, cantitatea observată și verdict. | 18 trecute |
| [Confirmarea coșului în UI+API](autoex-cart-confirmation/extent-1.html) | Coș de vizitator în magazinul public. La fiecare adăugare, extinde `UI validation` și `API validation` pentru confirmare și răspunsul GET. | 1 trecut |
| [Recalcularea coșului și eliminarea produsului](autoex-cart/extent-1.html) | Magazin public. Urmărește `Quantity` și `Line total` înainte și după a doua adăugare, apoi deschide verificarea `Empty cart` și captura ei. | 1 trecut |
| [Achiziție standard și ștergerea contului](autoex-purchase-standard/extent-1.html) | Magazin public. În `TEST BODY`, urmărește confirmarea comenzii și validarea UI. | 1 trecut |
| [Achiziție cu o singură captură finală](autoex-purchase/extent-1.html) | Magazin public. În `UI validation`, citește `Order confirmation`, `Invoice amount` și `Account cleanup`. Captura arată revenirea în magazin după ștergere. | 1 trecut |
| [Inspecția raportului de catalog](autoex-report-inspection/extent-1.html) | Raport local cu date controlate. Deschide `GET /api/productsList — Exchange 2` și extinde `API assertions` pentru comparația selectată. | 1 trecut |

[Constatarea despre coș](../../docs/feedback/ATF_Consumer_Business_Test_Focus_Feedback.md#autoex-ui-cart-confirmation-2026-11-19) leagă verificarea pornirii cererii de regresie și de comparația în magazin.

[Probele locale pentru coș](autoex-cart-local.md#local-cart-probes) verifică separat în CI lipsa răspunsului și lipsa confirmării.

<details>
<summary><strong>Fișierele rulărilor și reproducere</strong></summary>

| Selecție | JUnit | Confirmare |
| --- | --- | --- |
| Dovezi pentru comandă | [XML](shop-component/junit.xml) | [JSON](shop-component/receipt.json) |
| Achiziție ca oaspete | [XML](shop-journey/junit.xml) | [JSON](shop-journey/receipt.json) |
| Regulile achiziției | [XML](autoex-component/junit.xml) | [JSON](autoex-component/receipt.json) |
| Confirmarea coșului în UI+API | [XML](autoex-cart-confirmation/junit.xml) | [JSON](autoex-cart-confirmation/receipt.json) |
| Recalcularea coșului și eliminarea produsului | [XML](autoex-cart/junit.xml) | [JSON](autoex-cart/receipt.json) |
| Achiziție standard și ștergerea contului | [XML](autoex-purchase-standard/junit.xml) | [JSON](autoex-purchase-standard/receipt.json) |
| Achiziție cu o singură captură finală | [XML](autoex-purchase/junit.xml) | [JSON](autoex-purchase/receipt.json) |
| Inspecția raportului de catalog | [XML](autoex-report-inspection/junit.xml) | [JSON](autoex-report-inspection/receipt.json) |

- Folosește revizia `source` din confirmare și rulează comanda de reproducere într-o copie de lucru curată, cu o cale scurtă și un director extern `-Dossier` nou.
- Folosește JDK 21, Maven și PowerShell 7. Selecțiile cu browser cer și Playwright Chromium. [Execuție Shop](../../atf-test-practice-shop/docs/execution/README.md) · [Execuție AutoEx](../../atf-test-auto-ex/docs/execution/README.md) · [Publicare și verificare](../../docs/testing/ATF_Test_Evidence.md#consumer-publication)

</details>

<details>
<summary><strong>Dovezi AutoEx anterioare</strong></summary>

Rapoartele anterioare pentru [coș](autoex-cart.html) și [secțiunile expandabile locale](extent-disclosures.html) rămân disponibile împreună cu [registrul execuției](execution.json), [XML-ul coșului](autoex-cart-junit.xml) și [XML-ul inspecției](extent-disclosures-junit.xml).

</details>
