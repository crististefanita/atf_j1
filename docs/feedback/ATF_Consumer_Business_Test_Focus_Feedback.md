# AutoEx purchase feedback

## At a glance

The guest cart and purchase journeys share the add-to-cart check.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
<a id="autoex-cart-confirmation"></a>

## Cart confirmation

**Resolved in J1 · Original priority 60/100.**

A GET started before the cart click could settle late and be selected for that click. J1 now checks request-start identity at the click. A delayed or unidentified response cannot confirm the add.

| Case | Verified behavior |
|---|---|
| Earlier request settles after the click | The cart step fails when the current response is missing. |
| Current GET succeeds with no modal | The UI check fails in the same cart step. |
| Live guest cart | The [reviewed replay](../../release/test-evidence/autoex-cart-confirmation/extent-1.html) shows both additions and the empty cart. |

[Local regression](../../release/test-evidence/autoex-cart-local.md#local-cart-probes)
