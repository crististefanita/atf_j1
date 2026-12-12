# AutoEx purchase feedback

## At a glance

The purchase journey maintains the cart check and its comparison case.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
<a id="autoex-cart-confirmation"></a>

## Cart confirmation

**Monitoring · Priority 60/100** (impact 32 · gap 12 · feasibility 16 · documentation debt 0).

A public-store run timed out while waiting for confirmation after adding a product. The failure blocks the purchase journey when it occurs. The accepted replay supplies the comparison case.

| If the failure recurs | Evidence |
|---|---|
| Add a product in a fresh browser | Record the action and whether the confirmation appeared. |
| Inspect the cart exchange | Capture the request and its result or the absence of a response. |
| Stop at the cart | Compare with the [accepted JUnit verdict and Extent report](../../release/test-evidence/README.md#automation-exercise). |
