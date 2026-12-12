# Consumer business verification — current gaps

## At a glance

This register keeps only open gaps and their closure criteria. Stable contracts belong to the local guides and tests.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
## AUTOEX-UI-CART-CONFIRMATION-2026-11-19 — public cart confirmation

**Status: Open (monitor; latest focused rerun did not reproduce); owner:** AutoEx purchase journey. One earlier public run clicked the cart button and timed out waiting for the hidden cart modal, before registration or checkout. Local immediate/delayed-modal component checks also do not reproduce it.

- Use the accepted cart recalculation and removal case as the comparison for a future incident. [Published JUnit verdict and Extent report](../../release/test-evidence/README.md#automation-exercise)
- The earlier public-site timeout remains unexplained. Keep this finding in monitoring.
- Next evidence only if the failure recurs: capture the exact cart-modal visibility and network exchange from a fresh browser at the failed click, then compare that trace with the successful Extent run. Keep account creation and checkout out of this reproduction.
