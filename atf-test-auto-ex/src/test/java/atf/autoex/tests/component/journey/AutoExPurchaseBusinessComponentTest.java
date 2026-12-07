package atf.autoex.tests.component.journey;

import atf.autoex.config.AutoExConfiguration.Catalog;
import atf.autoex.config.AutoExConfiguration.Registration;
import atf.autoex.page.ProductPage;
import atf.autoex.support.checkout.AutoExCheckoutAssertions;
import atf.autoex.support.checkout.AutoExInvoiceAssertions;
import atf.autoex.support.checkout.AutoExOrderLine;
import atf.autoex.support.journey.AutoExPurchaseSession;
import atf.autoex.tests.extension.AutoExComponentTest;
import atf.reporting.contract.AtfAssertion;
import atf.testkit.assertions.ComponentAuditObservation;
import atf.testkit.assertions.ComponentAuditObservation.Field;
import atf.testkit.assertions.RecordedAssertions;
import atf.ui.config.UiBrowserConfiguration;
import atf.ui.playwright.AtfLocator;
import atf.ui.playwright.PlaywrightUiSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Verifies purchase assertions with controlled values and a local cart confirmation. */
@AutoExComponentTest
class AutoExPurchaseBusinessComponentTest {
    private static final String AUDIT = "Purchase evidence";
    private static final Registration CUSTOMER = new Registration("10", "May", "1990",
            "ATF", "Customer", "Test Ltd", "10 Test Avenue", "Test District",
            "United States", "Test State", "Test City", "10001", "5550100100");
    private static final Catalog PRODUCT = new Catalog("Blue Top", "1", "Blue Top", "Rs. 500", 2);
    private static final String TOTAL = "Rs. 1000";
    private static final String ADDRESS = """
            Your delivery address
            Mr. ATF Customer
            Test Ltd
            10 Test Avenue
            Test District
            Test City Test State 10001
            United States
            5550100100
            """;

    @Test
    void fullAddressPreservesEveryConfiguredFieldDespitePresentationWhitespace(RecordedAssertions audit) {
        String rendered = ADDRESS.replace("Test City Test State", "Test City   Test State");
        var checks = Stream.of("Delivery", "Billing")
                .flatMap(role -> AutoExCheckoutAssertions.address(role, CUSTOMER, rendered).stream()).toList();
        publish(audit, "Both address blocks preserve configured fields across whitespace changes",
                List.of(new Field("Observed address", rendered)), checks, 14, Set.of());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("addressChanges")
    void unchangedRecipientCannotHideAnIncorrectAddressField(String field, String original, String replacement,
                                                               RecordedAssertions audit) {
        String incorrect = ADDRESS.replace(original, replacement);
        publish(audit, "Changing one delivery field must reject that field",
                List.of(new Field("Changed field", field), new Field("Observed address", incorrect)),
                AutoExCheckoutAssertions.address("Delivery", CUSTOMER, incorrect), 7, Set.of("Delivery — " + field));
    }

    static Stream<Arguments> addressChanges() {
        return Stream.of(
                Arguments.of("recipient", "ATF Customer", "ATF Customer2"),
                Arguments.of("company", "Test Ltd", "Other Ltd"),
                Arguments.of("address line 1", "10 Test Avenue", "110 Test Avenue"),
                Arguments.of("address line 2", "Test District", "Other District"),
                Arguments.of("city/state/postcode", "10001", "100010"),
                Arguments.of("country", "United States", "United Kingdom"),
                Arguments.of("phone", "5550100100", "55501001001"));
    }

    @Test
    void checkoutMustPreserveTheCartProductPriceQuantityAndTotal(RecordedAssertions audit) {
        publish(audit, "Checkout reproduces the configured cart line", List.of(),
                AutoExCheckoutAssertions.orderLine(PRODUCT, TOTAL,
                        new AutoExOrderLine("Blue Top", "Rs. 500", "2", TOTAL)), 4, Set.of());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("orderChanges")
    void aCorrectProductNameCannotHideOtherOrderDrift(String field, AutoExOrderLine incorrect,
                                                       RecordedAssertions audit) {
        publish(audit, "Changing one order value must reject that comparison",
                List.of(new Field("Changed field", field)),
                AutoExCheckoutAssertions.orderLine(PRODUCT, TOTAL, incorrect), 4, Set.of(field));
    }

    static Stream<Arguments> orderChanges() {
        return Stream.of(
                Arguments.of("Product", new AutoExOrderLine("Blue Top 2", "Rs. 500", "2", TOTAL)),
                Arguments.of("Unit price", new AutoExOrderLine("Blue Top", "Rs. 5000", "2", TOTAL)),
                Arguments.of("Quantity", new AutoExOrderLine("Blue Top", "Rs. 500", "20", TOTAL)),
                Arguments.of("Line total", new AutoExOrderLine("Blue Top", "Rs. 500", "2", "Rs. 10000")));
    }

    @Test
    void downloadedInvoiceBelongsToThisCustomerAndThisPurchaseAmount(RecordedAssertions audit) {
        invoice(audit, "Invoice identifies the configured customer and amount", "invoice.txt",
                "Hi ATF Customer,\nYour total purchase amount is 1000.00. Thank you for purchasing.", Set.of());
    }

    @Test
    void invoiceGreetingAndAmountMayShareTheSameLine(RecordedAssertions audit) {
        invoice(audit, "Accept the greeting and amount on one line", "invoice.txt",
                "Hi ATF Customer, Your total purchase amount is 1000. Thank you", Set.of());
    }

    @Test
    void invoiceForAnotherCustomerOrAmountIsRejectedEvenWhenTheFileExists(RecordedAssertions audit) {
        invoice(audit, "Reject the customer and amount even when the file name is valid", "invoice.txt",
                "Hi ATF Customer2,\nYour total purchase amount is 10000. Thank you for purchasing.",
                Set.of("Invoice customer", "Invoice amount"));
    }

    @Test
    void emptyDownloadOrAnHtmlErrorPageCannotPassAsAnInvoice(RecordedAssertions audit) {
        invoice(audit, "Reject the empty error download", "error.html", "",
                Set.of("Invoice file", "Invoice customer", "Invoice amount"));
    }

    @Test
    void hiddenAddToCartTextCannotCompleteTheCartCheckpoint(RecordedAssertions audit) {
        try (var browser = PlaywrightUiSession.open(UiBrowserConfiguration.defaults())) {
            var page = browser.page();
            page.setContent("<div id='cartModal' style='display:none'>Added! Product added to cart</div>");
            var modal = page.locator("div[id='cartModal']");
            var sequence = browser.newActionSequence();
            var session = (AutoExPurchaseSession)
                    Proxy.newProxyInstance(getClass().getClassLoader(),
                            new Class<?>[]{AutoExPurchaseSession.class},
                            (object, method, args) -> {
                                String selector = (String) args[0];
                                var target = new AtfLocator(page.locator(selector), selector);
                                if (method.getName().equals("waitForText")) {
                                    sequence.waitForText(page, target, (String) args[1], (String) args[2]);
                                    return null;
                                }
                                if (method.getName().equals("text")) {
                                    return sequence.getText(target, (String) args[1]);
                                }
                                throw new UnsupportedOperationException(method.getName());
                            });
            audit.isFalse("Cart confirmation starts hidden in the local fixture", modal.isVisible());
            page.evaluate("() => setTimeout(() => document.getElementById('cartModal').style.display='block', 100)");
            String confirmation = new ProductPage(session).addConfirmation();
            audit.observe(new ComponentAuditObservation(AUDIT, List.of(
                    new Field("Input", "Local browser fixture with the confirmation initially hidden"),
                    new Field("Observed text", confirmation))));
            audit.isTrue("Confirmation is visible when the checkpoint returns", modal.isVisible());
            audit.isTrue("Visible confirmation contains Added!", confirmation.contains("Added!"));
            audit.equals("First action waits for confirmation text", "Wait for text",
                    sequence.snapshot().getFirst().operation());
        }
    }

    private static void invoice(RecordedAssertions audit, String purpose, String file, String text, Set<String> rejected) {
        publish(audit, purpose, List.of(new Field("Invoice file name", file),
                        new Field("Invoice text", text.isEmpty() ? "(empty)" : text)),
                AutoExInvoiceAssertions.validate(CUSTOMER.displayName(), TOTAL, file, text), 3, rejected);
    }

    private static void publish(RecordedAssertions audit, String purpose, List<Field> inputs,
                                List<AtfAssertion> checks, int expectedCount, Set<String> rejected) {
        var fields = new ArrayList<Field>();
        fields.add(new Field("Purpose", purpose));
        fields.addAll(inputs);
        boolean addressFixture = inputs.stream().anyMatch(field -> field.name().equals("Observed address"));
        for (var check : checks) {
            String actual = addressFixture ? "see Observed address" : check.actual();
            fields.add(new Field(check.name(), "Expected: %s | Observed: %s | Business verdict: %s"
                    .formatted(check.expected(), actual, check.passed() ? "ACCEPT" : "REJECT")));
        }
        audit.observe(new ComponentAuditObservation(AUDIT, fields));

        Set<String> observedRejections = checks.stream().filter(check -> !check.passed())
                .map(AtfAssertion::name).collect(Collectors.toCollection(TreeSet::new));
        audit.equals("Number of named business comparisons", expectedCount, checks.size());
        audit.equals("Comparisons that must reject the input", new TreeSet<>(rejected), observedRejections);
    }
}
