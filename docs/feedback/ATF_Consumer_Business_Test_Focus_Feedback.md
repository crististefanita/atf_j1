# Verificarea de business consumer — probleme curente

## Pe scurt

Registrul păstrează doar problemele deschise și criteriile lor de închidere. Contractele stabile aparțin ghidurilor și testelor locale.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
## AUTOEX-UI-CART-CONFIRMATION-2026-11-19 — confirmarea coșului public

**Stare: Deschis (monitorizare; ultima rerulare focalizată nu a reprodus problema); owner:** traseul de cumpărare AutoEx. O rulare publică anterioară a apăsat butonul coșului și a depășit termenul așteptând modalul ascuns, înaintea înregistrării sau checkout-ului. Componentele locale cu modal imediat/întârziat nici ele nu reproduc problema.

- La 25.11.2026, o rulare într-un browser nou, limitată la `recalculatesAndRemovesCartProduct`, a trecut (1/1; corpul testului 64,1 s). Extent înregistrează confirmarea adăugării, căutarea catalogului cu HTTP 200 fără replay, cantitatea 3 la Rs. 500/bucată și totalul Rs. 1.500, apoi starea finală `Cart is empty!` după eliminare. Raportul Extent expandat este păstrat doar în dosarul TMP `atf-j1-docgov-20261125-194000/artifacts/reports/ui/auto-ex/`; această probă diagnostică nu califică suita.
- Singura rerulare reușită nu stabilește dacă timeout-ul anterior a fost comportament tranzitoriu al site-ului public sau o cursă de readiness/locator. Nu s-au schimbat timeout-uri, aserțiuni sau comportamentul aplicației.
- Următoarea dovadă se colectează doar dacă problema reapare: capturați vizibilitatea exactă a modalului coșului și schimbul de rețea la click-ul care eșuează într-un browser nou, apoi comparați urma cu raportul Extent reușit. Nu includeți crearea contului sau checkout-ul în această reproducere.
