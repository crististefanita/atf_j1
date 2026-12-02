package atf.ui.worker;

import java.nio.file.Path;

/** Terminal result admitted only after the whole native job has been released. */
public record UiWorkerResult(String runId, Status status, int exitCode, String diagnostic, Path artifacts, long elapsedMillis) {
    public UiWorkerResult {
        if (elapsedMillis < 0) throw new IllegalArgumentException("UI-WORKER-TIMING: elapsed time cannot be negative");
    }

    public UiWorkerResult(String runId, Status status, int exitCode, String diagnostic, Path artifacts) {
        this(runId, status, exitCode, diagnostic, artifacts, 0);
    }

    public enum Status {
        PASSED, FAILED, INITIALIZATION_TIMEOUT, EXECUTION_TIMEOUT, INTERRUPTED, START_FAILED, PROTOCOL_ERROR, CLEANUP_FAILED
    }

    public boolean passed() { return status == Status.PASSED; }
}
