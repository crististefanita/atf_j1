package atf.ui.worker;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Explicit, local task inputs; SDK objects never cross this process boundary. */
public record UiWorkerRequest(Path workingDirectory, Path artifacts, String classPath, String mainClass,
        List<String> arguments, Map<String, String> properties, Duration initializationTimeout, Duration executionTimeout) {
    public UiWorkerRequest {
        workingDirectory = workingDirectory.toAbsolutePath().normalize();
        artifacts = artifacts.toAbsolutePath().normalize();
        if (!Files.isDirectory(workingDirectory)) throw new IllegalArgumentException("UI-WORKER-INPUT: working directory is absent");
        if (classPath == null || classPath.isBlank() || mainClass == null || !mainClass.matches("[A-Za-z_$][\\w.$]*"))
            throw new IllegalArgumentException("UI-WORKER-INPUT: classpath and task entry point are required");
        arguments = List.copyOf(arguments);
        properties = Map.copyOf(properties);
        for (String key : properties.keySet()) if (!key.startsWith("atf.") || key.startsWith("atf.ui.worker."))
            throw new IllegalArgumentException("UI-WORKER-INPUT: only application ATF properties may be forwarded");
        for (Duration timeout : List.of(initializationTimeout, executionTimeout)) {
            Objects.requireNonNull(timeout);
            if (timeout.isNegative() || timeout.isZero()) throw new IllegalArgumentException("UI-WORKER-INPUT: timeouts must be positive");
            timeout.toNanos();
        }
    }
}
