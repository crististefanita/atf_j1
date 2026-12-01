# Consumer business verification — current gaps

## At a glance

This register keeps only open gaps and their closure criteria. Stable contracts belong to the local guides and tests.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
## AUTOEX-UI-CART-CONFIRMATION-2026-11-19 — public cart confirmation

**Status: Open (monitor; latest focused rerun did not reproduce); owner:** AutoEx purchase journey. One earlier public run clicked the cart button and timed out waiting for the hidden cart modal, before registration or checkout. Local immediate/delayed-modal component checks also do not reproduce it.

- On 2026-11-25, a fresh-browser run of only `recalculatesAndRemovesCartProduct` passed (1/1; test body 64.1 s). Extent recorded the add confirmation, HTTP 200 catalog search with no replay, quantity 3 at Rs. 500 each / Rs. 1,500 total, and the final `Cart is empty!` state after removal. The expanded report is retained only in the TMP experiment dossier at `atf-j1-docgov-20261125-194000/artifacts/reports/ui/auto-ex/`; this diagnostic run is not a suite qualification.
- The single passing rerun does not establish whether the earlier timeout was transient public-site behavior or a readiness/locator race. No timeout, assertion, or application behavior was changed.
- Next evidence only if the failure recurs: capture the exact cart-modal visibility and network exchange from a fresh browser at the failed click, then compare that trace with the successful Extent run. Keep account creation and checkout out of this reproduction.
