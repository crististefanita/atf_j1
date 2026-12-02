package atf.ui.worker;

import atf.testkit.AtfComponentTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Native containment and SDK probes; repeated-acquisition timing uses an explicit blocked factory. */
@AtfComponentTest
@org.junit.jupiter.api.condition.EnabledOnOs(org.junit.jupiter.api.condition.OS.WINDOWS)
class UiWorkerContainmentComponentTest {
    @Test
    void aRealPreparedBrowserCompletesAndItsGroupIsReleased(@TempDir Path temp) throws Exception {
        var result = execute(temp, "healthy", 90, 150);
        assertEquals(UiWorkerResult.Status.PASSED, result.status(), result::diagnostic);
        assertEquals("clicked", Files.readString(result.artifacts().resolve("healthy")));
        released(result);
    }

    @Test
    void aStalledSdkAndChildrenCreatedDuringCancellationCannotEscape(@TempDir Path temp) throws Exception {
        var interrupted = interruptAfterNativeReceipt(temp, "storm", 3);
        var result = interrupted.result();
        assertEquals(UiWorkerResult.Status.INTERRUPTED, result.status(), result::diagnostic);
        assertTrue(interrupted.signal());
        Path receipt = result.artifacts().resolve("node.pids");
        assertTrue(Files.isRegularFile(receipt), "The actual SDK Node must have reached its controlled stall");
        var pids = Files.readAllLines(receipt);
        assertTrue(pids.size() > 2, "Children must really be created while SDK initialization is blocked");
        for (String pid : pids) assertFalse(ProcessHandle.of(Long.parseLong(pid)).map(ProcessHandle::isAlive).orElse(false), pid);
        released(result);
    }

    @Test
    void everyAcquisitionHasItsOwnDeadlineAfterAHealthyBrowser(@TempDir Path temp) throws Exception {
        var result = execute(temp, "second", 90, 360);
        assertEquals(UiWorkerResult.Status.INITIALIZATION_TIMEOUT, result.status(), result::diagnostic);
        assertTrue(Files.exists(result.artifacts().resolve("healthy")));
        assertTrue(Files.exists(result.artifacts().resolve("second.acquisition")));
        assertTrue(Files.readString(result.artifacts().resolve("state.properties")).contains("acquisition=2"));
        released(result);
    }

    @Test
    void crashesFaultsForeignMessagesAndEmptyTasksNeverPass(@TempDir Path temp) throws Exception {
        for (String mode : List.of("crash", "fault", "foreign", "empty")) {
            var result = execute(temp, mode, 90, 150);
            assertFalse(result.passed(), mode);
            assertEquals(mode.equals("foreign") ? UiWorkerResult.Status.PROTOCOL_ERROR : UiWorkerResult.Status.FAILED,
                    result.status(), result::diagnostic);
            if (mode.equals("fault")) assertTrue(result.diagnostic().contains("fixture cause"));
            if (mode.equals("crash")) assertEquals(77, result.exitCode());
            released(result);
        }
    }

    @Test
    void executionTimeoutRejectsLateCompletion(@TempDir Path temp) throws Exception {
        var result = execute(temp, "late", 60, 90);
        assertEquals(UiWorkerResult.Status.EXECUTION_TIMEOUT, result.status(), result::diagnostic);
        assertTrue(result.elapsedMillis() >= 90_000, "The terminal result retains execution and release time");
        assertTrue(Files.exists(result.artifacts().resolve("healthy")));
        assertFalse(Files.exists(result.artifacts().resolve("late")));
        released(result);
    }

    @Test
    void hostInterruptionReleasesTheGroupAndPreservesTheSignal(@TempDir Path temp) throws Exception {
        var interrupted = interruptAfterNativeReceipt(temp, "stall", 1);
        assertEquals(UiWorkerResult.Status.INTERRUPTED, interrupted.result().status());
        assertTrue(interrupted.signal());
        released(interrupted.result());
    }

    private static InterruptedWorker interruptAfterNativeReceipt(Path temp, String mode, int minimumPids) throws Exception {
        var result = new AtomicReference<UiWorkerResult>();
        var signal = new AtomicReference<Boolean>();
        Thread host = new Thread(() -> { result.set(execute(temp, mode, 90, 150)); signal.set(Thread.currentThread().isInterrupted()); });
        host.start();
        try {
            long started = System.nanoTime();
            boolean ready = false;
            while (!ready) {
                try (var files = Files.list(temp)) {
                    for (Path worker : files.toList()) {
                        Path receipt = worker.resolve("node.pids");
                        if (Files.isRegularFile(receipt) && Files.readAllLines(receipt).size() >= minimumPids) ready = true;
                    }
                }
                assertTrue(host.isAlive() && System.nanoTime() - started < Duration.ofSeconds(90).toNanos(), "Native SDK readiness not reached");
                if (!ready) TimeUnit.MILLISECONDS.sleep(20);
            }
            host.interrupt();
            host.join(15000);
            assertFalse(host.isAlive());
            return new InterruptedWorker(result.get(), Boolean.TRUE.equals(signal.get()));
        } finally {
            host.interrupt();
            host.join(15000);
        }
    }

    private record InterruptedWorker(UiWorkerResult result, boolean signal) { }

    private static UiWorkerResult execute(Path temp, String mode, int initialization, int execution) {
        var defaults = UiWorkerLaunchSettings.request(WorkerFixture.class, mode, temp);
        return IsolatedUiWorker.execute(new UiWorkerRequest(defaults.workingDirectory(), defaults.artifacts(), defaults.classPath(),
                defaults.mainClass(), defaults.arguments(), defaults.properties(), Duration.ofSeconds(initialization), Duration.ofSeconds(execution)));
    }

    private static void released(UiWorkerResult result) throws Exception {
        Path receipt = result.artifacts().resolve("worker.pid");
        assertTrue(Files.exists(receipt), result::diagnostic);
        long pid = Long.parseLong(Files.readString(receipt));
        assertFalse(ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false), "Owned Java worker survived release");
        assertNotEquals(UiWorkerResult.Status.CLEANUP_FAILED, result.status());
    }
}
