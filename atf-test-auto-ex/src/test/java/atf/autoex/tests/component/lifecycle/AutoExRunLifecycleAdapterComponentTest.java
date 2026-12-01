package atf.autoex.tests.component.lifecycle;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.Optional;
import atf.reporting.ui.UiExtentReportSession;
import atf.reporting.ui.UiExtentReportOptions;
import atf.reporting.console.AtfConsoleSink;
import atf.reporting.evidence.profile.ReportEvidenceProfile;
import atf.autoex.tests.extension.AutoExRunFactory;
import atf.autoex.tests.support.reporting.AutoExLaunchMetadata;
import static atf.testkit.assertions.AuditedAssertions.assertTrue;
import static atf.testkit.assertions.AuditedAssertions.assertThrows;

import atf.autoex.tests.extension.AutoExComponentTest;
import atf.autoex.runtime.AutoExRunLifecycle.Completion;
import atf.autoex.tests.extension.AutoExRunLifecycleAdapter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static atf.testkit.assertions.AuditedAssertions.assertEquals;
import static atf.testkit.assertions.AuditedAssertions.assertSame;

@AutoExComponentTest
class AutoExRunLifecycleAdapterComponentTest {
    @Test
    void originalFailureAndEverySecondaryFailureSurviveAllStages() {
        var events = new ArrayList<String>();
        var primary = new IllegalStateException("test");
        Throwable result = AutoExRunLifecycleAdapter.INSTANCE.finish(primary, new Completion(
                () -> fail(events, "cleanup"), () -> fail(events, "diagnostics"),
                failure -> { events.add("evidence"); throw new IllegalArgumentException("evidence"); },
                () -> fail(events, "close"),
                failed -> { events.add("phase:" + failed); throw new IllegalStateException("phase"); },
                failed -> { events.add("scenario:" + failed); throw new IllegalStateException("scenario"); }));
        assertSame(primary, result);
        assertEquals(List.of("evidence", "cleanup", "diagnostics", "close", "phase:true", "scenario:true"), events);
        assertEquals(List.of("evidence", "cleanup", "diagnostics", "close", "phase", "scenario"),
                java.util.Arrays.stream(result.getSuppressed()).map(Throwable::getMessage).toList());
    }

    @Test
    void firstCleanupFailureIsCapturedBeforeTheBrowserCloses() {
        var events = new ArrayList<String>();
        Throwable result = AutoExRunLifecycleAdapter.INSTANCE.finish(null, new Completion(
                () -> fail(events, "cleanup"), () -> events.add("diagnostics"),
                failure -> events.add("evidence:" + failure.getMessage()), () -> events.add("close"),
                failed -> events.add("phase:" + failed), failed -> events.add("scenario:" + failed)));
        assertEquals("cleanup", result.getMessage());
        assertEquals(List.of("cleanup", "diagnostics", "evidence:cleanup", "close", "phase:true", "scenario:true"), events);
    }

    @Test
    void phasePublicationFailureStillCompletesTheScenarioAsFailed() {
        var events = new ArrayList<String>();
        Throwable result = AutoExRunLifecycleAdapter.INSTANCE.finish(null, new Completion(
                () -> events.add("cleanup"), () -> events.add("diagnostics"),
                failure -> events.add("unexpected evidence"), () -> events.add("close"),
                failed -> { events.add("phase:" + failed); throw new IllegalStateException("phase"); },
                failed -> events.add("scenario:" + failed)));
        assertEquals("phase", result.getMessage());
        assertEquals(List.of("cleanup", "diagnostics", "close", "phase:false", "scenario:true"), events);
    }

    @Test
    void browserAcquisitionFailureStillPublishesAnExpandableAssertionAndOriginalCause() throws Exception {
        var output = Files.createTempDirectory("autoex-browser-preparation-");
        Path artifact;
        var primary = new IllegalStateException("Prepared browser missing", new IOException("fixture executable unavailable"));
        try (var report = UiExtentReportSession.openConfigured(
                UiExtentReportOptions.builder(output)
                        .fileName("autoex-browser-preparation-failure-component.html")
                        .console(AtfConsoleSink.noOp()).build())) {
            artifact = report.reportPath();
            var launch = new AutoExLaunchMetadata(Optional.empty(),
                    getClass().getName(), "browserPreparation", Optional.empty());
            var actual = assertThrows(IllegalStateException.class,
                    () -> AutoExRunFactory.acquireBrowser(() -> { throw primary; },
                            report, ReportEvidenceProfile.defaults(), launch));
            assertSame(primary, actual);
        }
        String html = Files.readString(artifact);
        assertTrue(html.contains("Browser preparation"));
        assertTrue(html.contains("Browser acquisition"));
        assertTrue(html.contains("fixture executable unavailable"));
        assertTrue(html.contains("FAIL"));
    }

    private static void fail(List<String> events, String name) throws Exception {
        events.add(name);
        throw new Exception(name);
    }
}
