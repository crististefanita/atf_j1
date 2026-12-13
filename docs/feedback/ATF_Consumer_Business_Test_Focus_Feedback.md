# Feedback pentru cumpărarea AutoEx

## Pe scurt

Coșul de vizitator și parcursul de cumpărare folosesc aceeași verificare la adăugare.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
<a id="autoex-cart-confirmation"></a>

## Confirmarea coșului

**În monitorizare · Prioritate 60/100** (impact 32 · lacună 12 · fezabilitate 16 · documentație de completat 0).

Într-o rulare anterioară în magazinul public, așteptarea confirmării a expirat. Verificarea UI+API consemnează împreună cererea GET corespunzătoare și confirmarea vizibilă. Lipsa răspunsului sau a confirmării oprește pasul. Cele două probe locale din CI verifică aceste cazuri separat. [Dovezi locale](../../release/test-evidence/autoex-cart-local.md)

| Dacă problema reapare | Dovadă |
|---|---|
| Reia coșul de vizitator | Deschide un browser nou și alege adăugarea afectată din `TEST BODY`. |
| Verifică răspunsul și confirmarea | Extinde `API validation` și `UI validation` la acea adăugare. |
| Compară același pas | Deschide [raportul Extent verificat în magazinul public](../../release/test-evidence/autoex-cart-confirmation/extent-1.html). |
