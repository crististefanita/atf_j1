# Verificarea de business consumer — probleme curente

## Pe scurt

Registrul păstrează doar problemele deschise și criteriile lor de închidere. Contractele stabile aparțin ghidurilor și testelor locale.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
## AUTOEX-UI-CART-CONFIRMATION-2026-11-19 — confirmarea coșului public

Într-o rulare anterioară în magazinul public, așteptarea confirmării de coș a expirat după click-ul de adăugare. Constatarea aparține traseului de cumpărare AutoEx.

| Dacă problema reapare | Dovada |
| --- | --- |
| Acțiunea de adăugare | Capturează acțiunea și vizibilitatea ferestrei de confirmare dintr-un browser nou. |
| Schimbul curent pentru coș | Capturează cererea și rezultatul ei sau absența răspunsului. |
| Comparația | Oprește traseul la coș și compară cu [verdictul JUnit și raportul Extent acceptate](../../release/test-evidence/README.md#automation-exercise). |
