# Consumer business verification — current gaps

## At a glance

This register keeps only open gaps and their closure criteria. Stable contracts belong to the local guides and tests.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
## AUTOEX-UI-CART-CONFIRMATION-2026-11-19 — public cart confirmation

An earlier public run timed out at cart confirmation after the add-to-cart click. The AutoEx purchase journey owns the follow-up.

| If the failure recurs | Evidence |
| --- | --- |
| Add-to-cart action | Capture the action and modal visibility from a fresh browser. |
| Current cart exchange | Capture the request and its result or the absence of a response. |
| Comparison | Stop at the cart and compare with the [accepted JUnit verdict and Extent report](../../release/test-evidence/README.md#automation-exercise). |
