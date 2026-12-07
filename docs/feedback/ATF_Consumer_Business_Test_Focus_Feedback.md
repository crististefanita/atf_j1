# Verificarea de business consumer — probleme curente

## Pe scurt

Registrul păstrează doar problemele deschise și criteriile lor de închidere. Contractele stabile aparțin ghidurilor și testelor locale.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
## AUTOEX-UI-CART-CONFIRMATION-2026-11-19 — confirmarea coșului public

**Stare: Deschis (monitorizare; ultima rerulare focalizată nu a reprodus problema); owner:** traseul de cumpărare AutoEx. O rulare publică anterioară a apăsat butonul coșului și a depășit termenul așteptând modalul ascuns, înaintea înregistrării sau checkout-ului. Componentele locale cu modal imediat/întârziat nici ele nu reproduc problema.

- Rulările focalizate ale coșului din 25 noiembrie și 7 decembrie 2026 au trecut. [Dosarul public cel mai recent](../../release/test-evidence/README.md#automation-exercise) leagă cazul live de recalculare și eliminare de verdictul JUnit și raportul Extent. Verificarea locală a secțiunilor expandabile are perimetru propriu.
- Timeout-ul anterior pe site-ul public rămâne neexplicat. Păstrează constatarea în monitorizare.
- Următoarea dovadă se colectează doar dacă problema reapare: capturați vizibilitatea exactă a modalului coșului și schimbul de rețea la click-ul care eșuează într-un browser nou, apoi comparați urma cu raportul Extent reușit. Nu includeți crearea contului sau checkout-ul în această reproducere.
