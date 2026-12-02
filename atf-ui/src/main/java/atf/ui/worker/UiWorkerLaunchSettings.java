package atf.ui.worker;

import java.io.File;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Host-only launch settings. Each child receives an absolute classpath and ATF application properties. */
public final class UiWorkerLaunchSettings {
    private UiWorkerLaunchSettings() { }

    public static UiWorkerRequest request(Class<?> task, String selection, Path artifacts) {
        String classpath = Arrays.stream(System.getProperty("java.class.path").split(Pattern.quote(File.pathSeparator)))
                .map(entry -> Path.of(entry).toAbsolutePath().normalize().toString()).collect(Collectors.joining(File.pathSeparator));
        Map<String, String> properties = System.getProperties().stringPropertyNames().stream()
                .filter(key -> key.startsWith("atf.") && !key.startsWith("atf.ui.worker."))
                .collect(Collectors.toMap(key -> key, System::getProperty));
        return new UiWorkerRequest(Path.of("."), artifacts, classpath, task.getName(), List.of(selection), properties,
                seconds("atf.ui.isolation.initializationSeconds", 90), seconds("atf.ui.isolation.executionSeconds", 1200));
    }

    private static Duration seconds(String key, long fallback) {
        return Duration.ofSeconds(Long.parseLong(System.getProperty(key, Long.toString(fallback))));
    }
}
