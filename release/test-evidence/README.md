# Dovezi de testare J1

## Pe scurt

Două verificări E2E executate cu JUnit 5 și Playwright Chromium headless. Ambele au trecut, cu zero erori și zero teste omise. Edițiile EN și RO publică aceleași dovezi, produse din [revizia testată](https://github.com/crististefanita/atf_j1/commit/97bcb69ebe0c889ea86256a6af95ff1cd3c345a3).

| Probă | Perimetru | Extent | Recepție JUnit |
|---|---|---|---|
| Coș AutoEx | Magazinul public, recalculare și eliminare produs | [HTML](autoex-cart.html) | [XML](autoex-cart-junit.xml) |
| Aserțiuni Extent | Browser local, date de catalog controlate | [HTML](extent-disclosures.html) | [XML](extent-disclosures-junit.xml) |

Descarcă fișierul HTML prin **Download raw**, apoi deschide-l în browser. Raportul include imaginile și resursele de afișare.

[Recepția de execuție](execution.json) leagă selecția nativă, rapoartele și hash-urile. XML-ul public păstrează identitățile și verdictele JUnit. Proprietățile mașinii și fluxurile consolei sunt omise.

## Reproducere

Din rădăcina proiectului, cu JDK 21, Maven și Chromium Playwright disponibil. Coșul folosește un vizitator anonim și cere acces la magazinul Automation Exercise. [Strategia de testare](../../docs/testing/ATF_TestingStrategy.md) descrie celelalte selecții.

~~~powershell
mvn -B -ntp -pl atf-test-auto-ex -am "-Dtest=AutoExCartUiE2eTest#recalculatesAndRemovesCartProduct,AutoExCatalogReportPresentationE2eTest" "-Datf.autoex.e2e.enabled=true" "-Dsurefire.failIfNoSpecifiedTests=false" test
~~~
