package atf.autoex.tests.component.worker;

import atf.reporting.console.AtfConsoleSink;
import atf.console.junit.AtfConsoleTestExtension;
import atf.core.reporting.console.AtfConsoleEvent;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfGherkinKeyword;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.ui.UiExtentReportOptions;
import atf.reporting.model.timing.ReportPhaseTiming;
import java.time.Duration;
import atf.reporting.ui.UiExtentReportSession;
import atf.ui.worker.IsolatedUiWorker;
import atf.ui.worker.UiWorkerLaunchSettings;
import atf.ui.worker.UiWorkerResult;
import java.nio.file.Path;
import java.util.List;

/** Production process boundary; the existing JUnit selection and its detailed report execute in one worker. */
public final class AutoExIsolatedUiLauncher {
    public static final String DEFAULT_SELECTION = "atf.autoex.tests.suites.AutoExE2eSuite";
    private AutoExIsolatedUiLauncher() { }

    public static void main(String[] args) {
        String selection = args.length == 0 ? System.getProperty("atf.ui.selection", DEFAULT_SELECTION) : args[0];
        Path output = Path.of(System.getProperty("atf.ui.isolation.output", "target/isolated-ui"));
        var result = IsolatedUiWorker.execute(UiWorkerLaunchSettings.request(AutoExUiWorkerMain.class, selection, output));
        finish(result, selection);
    }

    static void finish(UiWorkerResult result, String selection) {
        var primary = result.passed() ? null : new IllegalStateException("UI-WORKER-REJECTED: " + result.status() + "; " + result.diagnostic());
        boolean interrupted = Thread.interrupted();
        try {
            Path report = publish(result, selection);
            AtfConsoleTestExtension.reportPathPublisher().publish(AtfConsoleEvent.reportPublished(report));
        }
        catch (RuntimeException | Error publication) {
            if (primary == null) throw publication;
            primary.addSuppressed(publication);
        } finally { if (interrupted) Thread.currentThread().interrupt(); }
        if (primary != null) throw primary;
    }

    static Path publish(UiWorkerResult result, String selection) {
        var status = result.passed() ? AtfReportStatus.PASS : AtfReportStatus.FAIL;
        try (var report = UiExtentReportSession.openConfigured(UiExtentReportOptions.builder(result.artifacts())
                .fileName("worker-boundary.html").console(AtfConsoleSink.noOp()).build())) {
            var scenario = report.startScenario("AutoExIsolatedUiWorker", AutoExIsolatedUiLauncher.class.getPackageName(), selection, List.of("ui", "worker"));
            var phase = scenario.startPhase("Isolated browser task");
            phase.setup(AtfGherkinKeyword.GIVEN, "Contained SDK execution", "Worker run " + result.runId(),
                    List.of(new AtfAssertion("Worker completion", "completed selection and released process group",
                            result.status() + "; run=" + result.runId() + "; elapsedMs=" + result.elapsedMillis() + "; exit=" + result.exitCode() + "; " + result.diagnostic(), result.passed())), status);
            if (!result.passed()) phase.failureEvidence("Isolated browser task failed", selection, List.of(),
                    new IllegalStateException(result.diagnostic()), "");
            if (result.elapsedMillis() > 0) phase.executionTiming(new ReportPhaseTiming(Duration.ofMillis(result.elapsedMillis()), 1));
            phase.complete(status);
            scenario.complete(status);
            return report.reportPath();
        }
    }
}
