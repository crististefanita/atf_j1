package atf.shop.tests.support.billing;

import atf.shop.tests.support.ShopComponentTest;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static atf.testkit.assertions.AuditedAssertions.assertEquals;
import static atf.testkit.assertions.AuditedAssertions.assertNotNull;
import static atf.testkit.assertions.AuditedAssertions.assertSame;

@ShopComponentTest
class ShopBillingLookupSiteLifecycleComponentTest {
    @Test
    void closingTheFixtureDetachesTheExactConsoleObserverItRegistered() throws Exception {
        var attached = new AtomicReference<Object>();
        var detached = new AtomicReference<Object>();
        var registrations = new AtomicInteger();
        var removals = new AtomicInteger();
        Page page = (Page) Proxy.newProxyInstance(Page.class.getClassLoader(), new Class<?>[]{Page.class},
                (proxy, method, arguments) -> {
                    if (method.getName().equals("onConsoleMessage")) {
                        registrations.incrementAndGet();
                        attached.set(arguments[0]);
                    } else if (method.getName().equals("offConsoleMessage")) {
                        removals.incrementAndGet();
                        detached.set(arguments[0]);
                    }
                    return null;
                });

        try (var ignored = new ShopBillingLookupSite(page, "ready")) {
            assertNotNull(attached.get(), "The fixture registers one owned console observer");
        }

        assertEquals(1, registrations.get(), "The fixture registers once");
        assertEquals(1, removals.get(), "The fixture detaches once");
        assertSame(attached.get(), detached.get(), "Cleanup removes the exact observer instance registered on the page");
    }
}
