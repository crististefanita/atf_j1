package atf.autoex.tests.component.worker;

import atf.autoex.tests.extension.AutoExComponentTest;
import atf.ui.worker.IsolatedUiWorker;
import atf.ui.worker.UiWorkerLaunchSettings;
import atf.ui.worker.UiWorkerResult;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static atf.testkit.assertions.AuditedAssertions.*;

@AutoExComponentTest
class AutoExWorkerReportComponentTest {
    @Test
    void everyFailureHasAnExpandableAssertionAndItsOwnVerdict(@TempDir Path temp) throws Exception {
        for (var status : UiWorkerResult.Status.values()) {
            if (status == UiWorkerResult.Status.PASSED) continue;
            var result = new UiWorkerResult("owned-run", status, 77, "Native fixture cause", temp.resolve(status.name()));
            String html = Files.readString(AutoExIsolatedUiLauncher.publish(result, "SelectedTest#case"));
            assertTrue(html.contains("Worker completion"), status.name());
            assertTrue(html.contains("run=owned-run"), "The report correlates the run without inventing a native job identity");
            assertTrue(html.contains(status.name()), status.name());
            assertTrue(html.contains("Native fixture cause"), status.name());
            assertTrue(html.contains("FAIL"), status.name());
        }
    }

    @Test
    void theHostKeepsHealthyWorkerCompletionDistinctFromDetailedJourneyEvidence(@TempDir Path temp) throws Exception {
        String html = Files.readString(AutoExIsolatedUiLauncher.publish(
                new UiWorkerResult("owned-run", UiWorkerResult.Status.PASSED, 0, "UI task completed", temp, 90_123), "SelectedSuite"));
        assertTrue(html.contains("elapsedMs=90123"), "Recorded worker duration is published instead of projection latency");
        assertTrue(html.contains("PASS"));
        assertTrue(html.contains("Worker completion"));
    }

    @Test
    @org.junit.jupiter.api.condition.EnabledOnOs(org.junit.jupiter.api.condition.OS.WINDOWS)
    void realLocalSelectionUsesTheExistingConsumerWithoutChangingItsTestBody(@TempDir Path temp) throws Exception {
        String selection = "atf.autoex.tests.component.purchase.AutoExCheckoutReadinessComponentTest#delayedCheckoutBecomesVisibleBeforeExactlyOneClick";
        var result = IsolatedUiWorker.execute(UiWorkerLaunchSettings.request(
                AutoExUiWorkerMain.class, selection, temp));
        assertEquals(UiWorkerResult.Status.PASSED, result.status(), result::diagnostic);
        assertTrue(Files.readString(AutoExIsolatedUiLauncher.publish(result, selection)).contains("Worker completion"));
    }

    @Test
    void publicationFailureCannotReplaceAnAlreadyRejectedSdkOutcome(@TempDir Path temp) throws Exception {
        Path occupied = Files.writeString(temp.resolve("occupied"), "not a directory");
        var rejected = new UiWorkerResult("owned-run", UiWorkerResult.Status.FAILED, 1, "original SDK cause", occupied);
        var actual = assertThrows(IllegalStateException.class, () -> AutoExIsolatedUiLauncher.finish(rejected, "SelectedTest"));
        assertTrue(actual.getMessage().contains("original SDK cause"));
        assertTrue(actual.getSuppressed().length > 0, "Publication remains a secondary cause");
        var healthy = new UiWorkerResult("owned-run", UiWorkerResult.Status.PASSED, 0, "completed", occupied);
        assertThrows(RuntimeException.class, () -> AutoExIsolatedUiLauncher.finish(healthy, "SelectedTest"));
    }

    @Test
    void foreignEmptyAndSkippedSelectionsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> AutoExUiWorkerMain.main(new String[]{"foreign.Test"}));
        assertThrows(IllegalArgumentException.class, () -> AutoExUiWorkerMain.main(new String[]{}));
        assertThrows(IllegalStateException.class, () -> AutoExUiWorkerMain.main(new String[]{EmptyFixture.class.getName()}));
        var skipped = assertThrows(IllegalStateException.class,
                () -> AutoExUiWorkerMain.main(new String[]{SkippedFixture.class.getName()}));
        assertTrue(skipped.getMessage().contains("skipped=1"));
    }

    public static final class EmptyFixture { }

    @org.junit.jupiter.api.Disabled("Controlled skipped-only selection; never a production gate")
    public static final class SkippedFixture {
        @Test void neverRuns() { throw new AssertionError("Disabled fixture executed"); }
    }
}
