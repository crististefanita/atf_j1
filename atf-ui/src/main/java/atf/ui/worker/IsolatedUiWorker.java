package atf.ui.worker;

import atf.ui.worker.windows.WindowsJob;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import static atf.ui.worker.UiWorkerResult.Status;

/** Supervises the whole UI task and each SDK initialization; Windows owns atomic descendant containment. */
public final class IsolatedUiWorker {
    private IsolatedUiWorker() { }

    public static UiWorkerResult execute(UiWorkerRequest request) {
        String run = UUID.randomUUID().toString();
        Path directory = request.artifacts().resolve("worker-" + run);
        if (Thread.currentThread().isInterrupted())
            return result(run, Status.INTERRUPTED, -1, "UI-WORKER-INTERRUPTED: host cancellation before launch", directory);
        WindowsJob job = null;
        UiWorkerResult result = null;
        long started = System.nanoTime();
        try {
            Files.createDirectories(request.artifacts());
            Files.createDirectory(directory);
            Files.createDirectory(directory.resolve("tmp"));
            job = new WindowsJob();
            Path args = arguments(request, directory, run, job.name());
            job.start(Path.of(System.getProperty("java.home"), "bin", "java.exe"), args, request.workingDirectory(), directory);
            result = observe(request, directory, run, job, started);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            result = result(run, Status.INTERRUPTED, -1, "UI-WORKER-INTERRUPTED: host cancellation", directory);
        } catch (Exception | Error failure) {
            result = result(run, Thread.currentThread().isInterrupted() ? Status.INTERRUPTED : Status.START_FAILED,
                    -1, safe(failure), directory);
        } finally {
            if (job != null) {
                try { job.close(); }
                catch (RuntimeException | Error failure) {
                    result = result(run, Status.CLEANUP_FAILED, result == null ? -1 : result.exitCode(),
                            (result == null ? "UI-WORKER-CLEANUP" : result.diagnostic()) + "\n" + safe(failure), directory);
                }
            }
        }
        return new UiWorkerResult(result.runId(), result.status(), result.exitCode(), result.diagnostic(), result.artifacts(),
                TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started));
    }

    private static UiWorkerResult observe(UiWorkerRequest request, Path directory, String run, WindowsJob job, long started) throws Exception {
        var wire = new WorkerWire(directory, run);
        long phaseStarted = started, sequence = 0, acquisition = 0;
        boolean initializing = true;
        WorkerWire.Event latest = null;
        while (true) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedException("Host cancellation");
            UiWorkerResult expired = deadline(request, phaseStarted, started, initializing, run, directory);
            if (expired != null) return expired;
            WorkerWire.Event event;
            try { event = wire.read(); }
            catch (Exception invalid) {
                return result(run, Thread.currentThread().isInterrupted() ? Status.INTERRUPTED : Status.PROTOCOL_ERROR,
                        -1, safe(invalid), directory);
            }
            if (event != null) {
                if (event.sequence() < sequence || event.acquisition() < acquisition)
                    return result(run, Status.PROTOCOL_ERROR, -1, "UI-WORKER-PROTOCOL: state moved backwards", directory);
                if (event.sequence() > sequence) {
                    if (event.state() == WorkerWire.State.INITIALIZING && event.acquisition() > acquisition) {
                        phaseStarted = System.nanoTime();
                        initializing = true;
                    } else if (event.state() == WorkerWire.State.READY || event.state() == WorkerWire.State.FINISHED
                            || event.state() == WorkerWire.State.FAILED || event.state() == WorkerWire.State.INITIALIZATION_TIMEOUT) initializing = false;
                    latest = event;
                    sequence = event.sequence();
                    acquisition = event.acquisition();
                }
            }
            if (latest != null && (latest.state() == WorkerWire.State.FAILED || latest.state() == WorkerWire.State.INITIALIZATION_TIMEOUT))
                return result(run, latest.state() == WorkerWire.State.INITIALIZATION_TIMEOUT ? Status.INITIALIZATION_TIMEOUT : Status.FAILED,
                        job.exited() ? job.exitCode() : -1, latest.diagnostic(), directory);
            expired = deadline(request, phaseStarted, started, initializing, run, directory);
            if (expired != null) return expired;
            if (job.exited()) {
                // Exit can race the last atomic publication; read after observing termination.
                latest = wire.read();
                int exit = job.exitCode();
                if (latest != null && latest.state() == WorkerWire.State.INITIALIZATION_TIMEOUT)
                    return result(run, Status.INITIALIZATION_TIMEOUT, exit, latest.diagnostic(), directory);
                if (latest != null && latest.state() == WorkerWire.State.FINISHED && latest.acquisition() > 0 && exit == 0)
                    return result(run, Status.PASSED, exit, "UI task completed", directory);
                String diagnostic = latest == null || latest.diagnostic().isBlank()
                        ? "UI-WORKER-EXIT: task terminated without an admitted completion; exit=" + exit : latest.diagnostic();
                return result(run, Status.FAILED, exit, diagnostic, directory);
            }
            TimeUnit.MILLISECONDS.sleep(20);
        }
    }

    private static UiWorkerResult deadline(UiWorkerRequest request, long phaseStarted, long started, boolean initializing, String run, Path directory) {
        long now = System.nanoTime();
        if (initializing && now - phaseStarted >= request.initializationTimeout().toNanos())
            return result(run, Status.INITIALIZATION_TIMEOUT, -1, "UI-WORKER-INITIALIZATION-TIMEOUT: SDK acquisition exceeded " + request.initializationTimeout(), directory);
        if (now - started >= request.executionTimeout().toNanos())
            return result(run, Status.EXECUTION_TIMEOUT, -1, "UI-WORKER-EXECUTION-TIMEOUT: task exceeded " + request.executionTimeout(), directory);
        return null;
    }

    private static Path arguments(UiWorkerRequest request, Path directory, String run, String job) throws Exception {
        var args = new ArrayList<String>();
        request.properties().entrySet().stream().sorted(java.util.Map.Entry.comparingByKey())
                .forEach(entry -> args.add("-D" + entry.getKey() + "=" + entry.getValue()));
        args.add("-Datf.ui.worker.initializationNanos=" + request.initializationTimeout().toNanos());
        args.addAll(List.of("-Djava.io.tmpdir=" + directory.resolve("tmp"), "-Djna.tmpdir=" + directory.resolve("tmp"),
                "-Datf.ui.worker.directory=" + directory, "-Datf.ui.worker.run=" + run, "-Datf.ui.worker.job=" + job,
                "-cp", request.classPath(), UiWorkerBootstrap.class.getName(), request.mainClass()));
        args.addAll(request.arguments());
        Path file = directory.resolve("worker.args");
        Files.writeString(file, args.stream().map(IsolatedUiWorker::quoted).collect(java.util.stream.Collectors.joining("\n")));
        return file;
    }

    private static String quoted(String value) {
        if (value.indexOf('\0') >= 0) throw new IllegalArgumentException("UI-WORKER-INPUT: NUL argument");
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "\\r").replace("\n", "\\n") + "\"";
    }

    private static String safe(Throwable failure) { return WorkerDiagnostics.describe(failure); }

    private static UiWorkerResult result(String run, Status status, int exit, String diagnostic, Path directory) {
        return new UiWorkerResult(run, status, exit, diagnostic, directory);
    }
}
