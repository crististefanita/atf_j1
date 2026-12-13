package atf.autoex.support.journey;

import atf.autoex.support.catalog.AutoExCatalogSnapshot;
import atf.autoex.support.cart.AutoExCartJourneyPort;
import atf.autoex.ui.AutoExCheckoutPagePort;
import atf.autoex.support.trace.AutoExTraceStep;
import atf.reporting.contract.AtfAssertion;
import java.util.List;

/** Journey facade composing page ports; the JUnit lifecycle is supplied by the test harness. */
public interface AutoExPurchaseSession extends AutoExCartJourneyPort, AutoExCheckoutPagePort {
    void checkpoint(AutoExTraceStep step, List<AtfAssertion> assertions);

    void apiCheckpoint(AutoExTraceStep step, List<AtfAssertion> assertions);

    void finalScreenshot(AutoExTraceStep step, List<AtfAssertion> assertions);

    AutoExCatalogSnapshot inspectCatalogApi(String productName);

    void markCausalApiTrafficBaseline();
}
