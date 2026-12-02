package atf.ui.worker;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Properties;
import java.util.Set;

/** Bounded atomic status snapshots; every initialization has its own acquisition identity. */
final class WorkerWire {
    enum State { BOOTSTRAPPED, INITIALIZING, READY, FAILED, INITIALIZATION_TIMEOUT, FINISHED }
    record Event(long sequence, long acquisition, State state, String diagnostic) { }
    private final Path directory;
    private final String run;

    WorkerWire(Path directory, String run) { this.directory = directory; this.run = run; }

    Event read() throws IOException {
        try (var channel = FileChannel.open(directory.resolve("state.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var lease = channel.tryLock()) {
            return lease == null ? null : readUnlocked();
        }
    }

    private Event readUnlocked() throws IOException {
        Path file = directory.resolve("state.properties");
        if (!Files.exists(file)) return null;
        if (Files.size(file) > 16384) throw new IOException("UI-WORKER-PROTOCOL: oversized state");
        byte[] bytes = Files.readAllBytes(file);
        if (bytes.length > 16384) throw new IOException("UI-WORKER-PROTOCOL: oversized state");
        var data = new Properties();
        data.load(new ByteArrayInputStream(bytes));
        if (!data.stringPropertyNames().equals(Set.of("schema", "run", "sequence", "acquisition", "state", "diagnostic"))
                || !"1".equals(data.getProperty("schema")) || !run.equals(data.getProperty("run")))
            throw new IOException("UI-WORKER-PROTOCOL: foreign or malformed state");
        try {
            long sequence = Long.parseLong(data.getProperty("sequence")), acquisition = Long.parseLong(data.getProperty("acquisition"));
            if (sequence < 1 || acquisition < 0) throw new IllegalArgumentException("invalid identity");
            return new Event(sequence, acquisition, State.valueOf(data.getProperty("state")), data.getProperty("diagnostic"));
        } catch (IllegalArgumentException invalid) { throw new IOException("UI-WORKER-PROTOCOL: invalid state", invalid); }
    }

    void write(State state, Throwable failure) {
        try (var channel = FileChannel.open(directory.resolve("state.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var lease = channel.lock()) {
            Event previous = readUnlocked();
            if (previous != null && previous.state() == State.INITIALIZATION_TIMEOUT && state == State.FAILED)
                state = State.INITIALIZATION_TIMEOUT;
            long acquisition = previous == null ? 0 : previous.acquisition();
            if (state == State.BOOTSTRAPPED && previous != null)
                throw new IOException("UI-WORKER-PROTOCOL: duplicate bootstrap");
            if (state == State.INITIALIZING) {
                if (previous == null || (previous.state() != State.BOOTSTRAPPED && previous.state() != State.READY))
                    throw new IOException("UI-WORKER-PROTOCOL: initialization requires a bootstrapped or ready worker");
                acquisition++;
            }
            if (state == State.READY && (previous == null || previous.state() != State.INITIALIZING))
                throw new IOException("UI-WORKER-PROTOCOL: READY without initialization");
            if (state == State.INITIALIZATION_TIMEOUT && (previous == null
                    || (previous.state() != State.INITIALIZING && previous.state() != State.INITIALIZATION_TIMEOUT)))
                throw new IOException("UI-WORKER-PROTOCOL: initialization timeout without acquisition");
            if (state == State.FINISHED && (previous == null || previous.state() != State.READY || acquisition == 0))
                throw new IOException("UI-WORKER-PROTOCOL: task did not finish with a ready SDK");
            var data = new Properties();
            data.setProperty("schema", "1");
            data.setProperty("run", run);
            data.setProperty("sequence", Long.toString(previous == null ? 1 : previous.sequence() + 1));
            data.setProperty("acquisition", Long.toString(acquisition));
            data.setProperty("state", state.name());
            String diagnostic = previous != null && (previous.state() == State.FAILED || previous.state() == State.INITIALIZATION_TIMEOUT) && !previous.diagnostic().isBlank()
                    ? previous.diagnostic() : failure == null ? "" : WorkerDiagnostics.describe(failure);
            data.setProperty("diagnostic", diagnostic.length() > 2048 ? diagnostic.substring(0, 2048) : diagnostic);
            var output = new ByteArrayOutputStream();
            data.store(output, "Owned UI worker state");
            Path pending = Files.createTempFile(directory, "state-", ".pending");
            try {
                Files.write(pending, output.toByteArray());
                Files.move(pending, directory.resolve("state.properties"), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally { Files.deleteIfExists(pending); }
        } catch (IOException failureToPublish) { throw new IllegalStateException("UI-WORKER-PROTOCOL: status publication failed", failureToPublish); }
    }
}
