package atf.ui.worker;

import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

@AtfComponentTest
class UiWorkerProtocolTest {
    @Test
    void anAlreadyCancelledCallerNeverStartsAWorkerAndKeepsItsSignal(@TempDir Path temp) {
        var request = UiWorkerLaunchSettings.request(WorkerFixture.class, "healthy", temp);
        boolean original = Thread.currentThread().isInterrupted();
        Thread.currentThread().interrupt();
        try {
            var result = IsolatedUiWorker.execute(request);
            assertEquals(UiWorkerResult.Status.INTERRUPTED, result.status());
            assertTrue(Thread.currentThread().isInterrupted());
            assertFalse(Files.exists(result.artifacts()), "Cancellation must precede process and directory creation");
        } finally {
            Thread.interrupted();
            if (original) Thread.currentThread().interrupt();
        }
    }

    @Test
    void launchInputsRejectNonApplicationOverridesAndInvalidDeadlines(@TempDir Path temp) {
        var defaults = UiWorkerLaunchSettings.request(WorkerFixture.class, "healthy", temp);
        for (String key : new String[]{"java.home", "atf.ui.worker.run"}) {
            assertThrows(IllegalArgumentException.class, () -> new UiWorkerRequest(temp, temp, defaults.classPath(),
                    defaults.mainClass(), defaults.arguments(), java.util.Map.of(key, "foreign"),
                    java.time.Duration.ofSeconds(1), java.time.Duration.ofSeconds(2)));
        }
        assertThrows(IllegalArgumentException.class, () -> new UiWorkerRequest(temp, temp, defaults.classPath(),
                defaults.mainClass(), defaults.arguments(), defaults.properties(), java.time.Duration.ZERO, java.time.Duration.ofSeconds(2)));
    }

    @Test
    void acquisitionsAreMonotonicAndCompletionRequiresTheLastReadySdk(@TempDir Path temp) throws Exception {
        var wire = new WorkerWire(temp, "owned");
        assertThrows(IllegalStateException.class, () -> wire.write(WorkerWire.State.FINISHED, null));
        wire.write(WorkerWire.State.BOOTSTRAPPED, null);
        wire.write(WorkerWire.State.INITIALIZING, null);
        assertThrows(IllegalStateException.class, () -> wire.write(WorkerWire.State.INITIALIZING, null));
        wire.write(WorkerWire.State.READY, null);
        wire.write(WorkerWire.State.INITIALIZING, null);
        assertEquals(2, wire.read().acquisition());
        assertThrows(IllegalStateException.class, () -> wire.write(WorkerWire.State.FINISHED, null));
        wire.write(WorkerWire.State.READY, null);
        wire.write(WorkerWire.State.FINISHED, null);
        assertEquals(WorkerWire.State.FINISHED, wire.read().state());
    }

    @Test
    void foreignOversizedAndMalformedSnapshotsFailThenAdmitAnIndependentRepair(@TempDir Path temp) throws Exception {
        var wire = new WorkerWire(temp, "owned");
        Path state = temp.resolve("state.properties");
        for (String invalid : new String[]{"schema=1\nrun=foreign\n", "x".repeat(16385),
                "schema=1\nrun=owned\nsequence=bad\nacquisition=0\nstate=BOOTSTRAPPED\ndiagnostic=\n"}) {
            Files.writeString(state, invalid);
            assertThrows(IOException.class, wire::read);
            Files.delete(state);
            wire.write(WorkerWire.State.BOOTSTRAPPED, null);
            assertEquals(WorkerWire.State.BOOTSTRAPPED, wire.read().state());
        }
    }

    @Test
    void theFirstSdkCauseSurvivesTheAggregateJUnitFailureAndSecretsAreRedacted(@TempDir Path temp) throws Exception {
        var wire = new WorkerWire(temp, "owned");
        wire.write(WorkerWire.State.BOOTSTRAPPED, null);
        wire.write(WorkerWire.State.INITIALIZING, null);
        wire.write(WorkerWire.State.FAILED, new IllegalStateException("SDK rejected password=fixture-secret", new IOException("native missing")));
        String original = wire.read().diagnostic();
        assertTrue(original.contains("native missing"));
        assertFalse(original.contains("fixture-secret"));
        wire.write(WorkerWire.State.FAILED, new IllegalStateException("aggregate JUnit failure"));
        assertEquals(original, wire.read().diagnostic());
    }
}
