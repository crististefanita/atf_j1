# Feedback pentru cumpărarea AutoEx

## Pe scurt

Coșul de vizitator și parcursul de cumpărare folosesc aceeași verificare la adăugare.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
<a id="autoex-cart-confirmation"></a>

## Confirmarea coșului

**Rezolvat în J1 · Prioritate inițială 60/100.**

Un GET pornit înainte de click putea sosi târziu și fi asociat adăugării curente. J1 verifică acum identitatea de pornire a cererii la click. Un răspuns întârziat al cererii anterioare sau fără identitate nu poate confirma adăugarea.

| Caz | Comportament verificat |
|---|---|
| Cererea anterioară se termină după click | Pasul coșului eșuează dacă răspunsul curent lipsește. |
| GET curent reușit fără confirmare | Verificarea UI eșuează în același pas al coșului. |
| Coș de vizitator în magazin | [Reluarea verificată](../../release/test-evidence/autoex-cart-confirmation/extent-1.html) arată ambele adăugări și coșul gol. |

[Regresia locală](../../release/test-evidence/autoex-cart-local.md#local-cart-probes)
