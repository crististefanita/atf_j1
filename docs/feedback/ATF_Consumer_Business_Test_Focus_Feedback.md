# Consumer business verification — current gaps

## At a glance

This register keeps only open gaps and their closure criteria. Stable contracts belong to the local guides and tests.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
## AUTOEX-UI-CART-CONFIRMATION-2026-11-19 — public cart confirmation

**Status: Open (monitor; latest focused rerun did not reproduce); owner:** AutoEx purchase journey. One earlier public run clicked the cart button and timed out waiting for the hidden cart modal, before registration or checkout. Local immediate/delayed-modal component checks also do not reproduce it.

- The focused cart runs on 25 November and 7 December 2026 passed. The [latest public dossier](../../release/test-evidence/README.md#automation-exercise) links the live recalculation/removal case to its JUnit verdict and Extent report. The local disclosure check has its own scope.
- The earlier public-site timeout remains unexplained. Keep this finding in monitoring.
- Next evidence only if the failure recurs: capture the exact cart-modal visibility and network exchange from a fresh browser at the failed click, then compare that trace with the successful Extent run. Keep account creation and checkout out of this reproduction.
