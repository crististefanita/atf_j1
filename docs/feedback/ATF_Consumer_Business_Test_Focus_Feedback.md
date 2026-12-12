# Feedback pentru cumpărarea AutoEx

## Pe scurt

Scenariul de cumpărare stabilește verificarea coșului și cazul de referință.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
<a id="autoex-cart-confirmation"></a>

## Confirmarea coșului

**În monitorizare · Prioritate 60/100** (impact 32 · lacună 12 · fezabilitate 16 · documentație de completat 0).

Într-o rulare în magazinul public, așteptarea confirmării a expirat după adăugarea unui produs. Când apare, problema blochează traseul de cumpărare. Reluarea validată oferă cazul de comparație.

| Dacă problema reapare | Dovadă |
|---|---|
| Adaugă un produs într-un browser proaspăt deschis | Înregistrează acțiunea și dacă a apărut confirmarea. |
| Verifică schimbul de mesaje pentru coș | Capturează cererea și rezultatul ei sau absența unui răspuns. |
| Oprește traseul la coș | Compară cu [verdictul JUnit și raportul Extent acceptate](../../release/test-evidence/README.md#automation-exercise). |
