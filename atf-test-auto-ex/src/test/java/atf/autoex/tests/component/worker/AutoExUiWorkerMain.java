package atf.autoex.tests.component.worker;

import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

/** Executes the unchanged local suite or method through JUnit, including its plan listener and extensions. */
public final class AutoExUiWorkerMain {
    private AutoExUiWorkerMain() { }

    public static void main(String[] args) {
        if (args.length != 1 || !args[0].matches("atf\\.autoex\\.tests\\.[A-Za-z0-9_$.]+(?:#[A-Za-z0-9_$]+)?"))
            throw new IllegalArgumentException("UI-WORKER-SELECTION: select one local test class, suite or no-argument method");
        String selection = args[0];
        var selector = selection.contains("#") ? DiscoverySelectors.selectMethod(selection) : DiscoverySelectors.selectClass(selection);
        var request = LauncherDiscoveryRequestBuilder.request().selectors(selector)
                .configurationParameter("junit.jupiter.execution.parallel.enabled", "false").build();
        var listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, listener);
        var summary = listener.getSummary();
        if (summary.getTestsSucceededCount() == 0 || summary.getTestsFailedCount() != 0 || summary.getContainersFailedCount() != 0
                || summary.getTestsAbortedCount() != 0 || summary.getTestsSkippedCount() != 0) {
            var failure = new IllegalStateException("UI-WORKER-JUNIT: found=" + summary.getTestsFoundCount()
                    + "; passed=" + summary.getTestsSucceededCount() + "; skipped=" + summary.getTestsSkippedCount()
                    + "; aborted=" + summary.getTestsAbortedCount() + "; failed=" + summary.getTestsFailedCount());
            summary.getFailures().forEach(item -> failure.addSuppressed(item.getException()));
            if (!summary.getFailures().isEmpty()) failure.initCause(summary.getFailures().getFirst().getException());
            throw failure;
        }
    }
}
