# AutoEx purchase feedback

## At a glance

The guest cart and purchase journeys share the add-to-cart check.

<a id="autoex-ui-cart-confirmation-2026-11-19"></a>
<a id="autoex-cart-confirmation"></a>

## Cart confirmation

**Monitoring · Priority 60/100** (impact 32 · gap 12 · feasibility 16 · documentation debt 0).

An earlier public-store run timed out while waiting for the confirmation. The UI+API check now records the matching GET and the visible confirmation together. A missing response or modal fails the step. The two local CI probes cover those cases independently. [Local evidence](../../release/test-evidence/autoex-cart-local.md)

| If the failure recurs | Evidence |
|---|---|
| Replay the guest cart | Use a fresh browser and select the affected add in `TEST BODY`. |
| Check the response and modal | Expand `API validation` and `UI validation` in that add. |
| Compare the same step | Open the [reviewed live Extent report](../../release/test-evidence/autoex-cart-confirmation/extent-1.html). |
