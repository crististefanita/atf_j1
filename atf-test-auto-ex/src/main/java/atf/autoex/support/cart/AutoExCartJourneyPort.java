package atf.autoex.support.cart;

import atf.autoex.support.journey.AutoExCatalogSearchPort;
import atf.autoex.support.journey.AutoExAccountJourneyPort;
import atf.autoex.support.trace.AutoExTraceStep;
import atf.reporting.contract.AtfAssertion;

import java.util.List;

/** Cart journeys own their add and confirmation without needing checkout or catalog API controls. */
public interface AutoExCartJourneyPort extends AutoExAccountJourneyPort, AutoExCatalogSearchPort {
    boolean observesApiTraffic();

    CartMutationObservation observeCartExchange(String productId, Runnable addProduct);

    void cartAddCheckpoint(AutoExTraceStep step, CartMutationObservation mutation, List<AtfAssertion> uiAssertions);

    /** Bounded, passive read-back of the one browser request caused by the add action. */
    record CartMutationObservation(String productId, boolean responseObserved, int status,
                                   String diagnostic, long sequence) {
        public CartMutationObservation {
            if (productId == null || productId.isBlank()) {
                throw new IllegalArgumentException("productId must not be blank");
            }
            productId = productId.trim();
            diagnostic = diagnostic == null ? "" : diagnostic.trim();
            if (responseObserved && sequence < 1) {
                throw new IllegalArgumentException("an observed exchange must have a positive sequence");
            }
            if (!responseObserved && sequence != -1) {
                throw new IllegalArgumentException("a missing exchange must use sequence -1");
            }
        }

        public boolean successfulResponse() {
            return responseObserved && status >= 200 && status < 300;
        }
    }
}
