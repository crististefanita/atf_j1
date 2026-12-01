package atf.ui.playwright.preparation;

import atf.testkit.AtfComponentTest;
import atf.ui.config.UiBrowserConfiguration;
import atf.ui.playwright.PlaywrightUiSession;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.CleanupMode;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** One isolated JVM shares SDK extraction; each scenario acquires and releases its own native resources. */
@AtfComponentTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PlaywrightRuntimePreparationComponentTest {
    private Properties outcomes;

    @BeforeAll
    void nativePreparationCohort(@TempDir(cleanup = CleanupMode.ON_SUCCESS) Path temp) throws Exception {
        String executable = System.getProperty("atf.ui.playwright.executablePath",
                System.getenv("ATF_UI_PLAYWRIGHT_EXECUTABLE_PATH"));
        assertTrue(executable != null && Files.isRegularFile(Path.of(executable)), "Provision the native test browser explicitly");
        Path cache = Files.createDirectory(temp.resolve("empty-browser-cache"));
        Path scratch = Files.createDirectory(temp.resolve("tmp"));
        String classpath = Arrays.stream(System.getProperty("java.class.path").split(Pattern.quote(File.pathSeparator)))
                .map(entry -> Path.of(entry).toAbsolutePath().normalize().toString()).collect(Collectors.joining(File.pathSeparator));
        var arguments = new ArrayList<>(List.of("-Djava.io.tmpdir=" + scratch, "-cp", classpath,
                NativeProbe.class.getName(), temp.resolve("result.properties").toString(), executable));
        Path argfile = temp.resolve("native-jvm.args"), output = temp.resolve("native-process.txt");
        Files.writeString(argfile, arguments.stream().map(PlaywrightRuntimePreparationComponentTest::quoted).collect(Collectors.joining("\n")));
        String binary = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        var builder = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", binary).toString(), "@" + argfile)
                .directory(temp.toFile()).redirectErrorStream(true).redirectOutput(output.toFile());
        builder.environment().put("PLAYWRIGHT_BROWSERS_PATH", cache.toString());
        builder.environment().put("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "0");
        builder.environment().put("TEMP", scratch.toString());
        builder.environment().put("TMP", scratch.toString());
        builder.environment().remove("ATF_UI_PLAYWRIGHT_EXECUTABLE_PATH");
        Process child = builder.start();
        try {
            awaitCohort(child, temp.resolve("native-phase.txt"), output);
            assertEquals(0, child.exitValue(), Files.readString(output));
            outcomes = new Properties();
            try (var input = Files.newInputStream(temp.resolve("result.properties"))) { outcomes.load(input); }
            try (var files = Files.walk(cache)) {
                assertEquals(0L, files.filter(Files::isRegularFile).count(), "No browser download entered the empty cache");
            }
        } finally {
            if (child.isAlive()) {
                var drivers = child.descendants().filter(handle -> ownsSdkProcess(handle, scratch)).toList();
                child.destroyForcibly().waitFor(10, TimeUnit.SECONDS);
                for (var owned : drivers) if (owned.isAlive() && ownsSdkProcess(owned, scratch)) owned.destroyForcibly();
            }
        }
    }

    @Test
    void missingCachedBrowserIsRejectedWithoutDownloading() {
        assertEquals("rejected", outcomes.getProperty("missing"));
    }

    @Test
    void invalidExplicitBrowserIsRejectedBeforeDriverAcquisition() {
        assertEquals("rejected", outcomes.getProperty("invalid-explicit"));
    }

    @Test
    void preparedBrowserRetainsNativeInputAndTheSelectedSdkNode() {
        assertEquals("clicked-and-released", outcomes.getProperty("prepared"));
        assertTrue(!outcomes.getProperty("node", "").isBlank());
    }

    private static String quoted(String value) { return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""; }

    private static boolean ownsSdkProcess(ProcessHandle handle, Path scratch) {
        return handle.info().command().map(command -> Path.of(command).toAbsolutePath().normalize()
                .startsWith(scratch.toAbsolutePath().normalize())).orElse(false);
    }

    private static void awaitCohort(Process child, Path phaseFile, Path output) throws Exception {
        // The two SDK acquisitions retain their independent 180 s guards after sharing extraction in one JVM.
        long overall = System.nanoTime() + Duration.ofSeconds(360).toNanos();
        long phaseDeadline = System.nanoTime() + Duration.ofSeconds(180).toNanos();
        int previous = -1;
        var phases = List.of("invalid-explicit", "missing", "prepared", "released");
        while (!child.waitFor(1, TimeUnit.SECONDS)) {
            String phase = Files.isRegularFile(phaseFile) ? Files.readString(phaseFile).strip() : "";
            int current = phases.indexOf(phase);
            if (current > previous) {
                previous = current;
                phaseDeadline = System.nanoTime() + Duration.ofSeconds(180).toNanos();
            }
            assertTrue(System.nanoTime() < Math.min(overall, phaseDeadline),
                    () -> "Native preparation exceeded its phase or cohort guard; retained diagnostics: " + output);
        }
    }

    public static final class NativeProbe {
        public static void main(String[] args) throws Exception {
            var configuration = new UiBrowserConfiguration(URI.create("about:blank"), "chromium", true,
                    Duration.ofSeconds(5), Duration.ofSeconds(10), 1280, 720, false);
            var result = new Properties();
            Path output = Path.of(args[0]);
            phase(output, "invalid-explicit");
            System.setProperty("atf.ui.playwright.executablePath", output.resolveSibling("missing-browser.exe").toString());
            reject(configuration, "Configured Playwright executable does not exist");
            System.clearProperty("atf.ui.playwright.executablePath");
            Path scratch = Path.of(System.getProperty("java.io.tmpdir"));
            if (ProcessHandle.current().descendants().anyMatch(handle -> ownsSdkProcess(handle, scratch)))
                throw new AssertionError("Invalid explicit path acquired a native process");
            try (var files = Files.list(scratch)) {
                if (files.anyMatch(file -> file.getFileName().toString().startsWith("playwright-")))
                    throw new AssertionError("Invalid explicit path extracted the native SDK");
            }
            result.setProperty("invalid-explicit", "rejected");
            phase(output, "missing");
            reject(configuration, "BROWSER-PREPARATION");
            result.setProperty("missing", "rejected");
            phase(output, "prepared");
            System.setProperty("atf.ui.playwright.executablePath", args[1]);
            try (var session = PlaywrightUiSession.open(configuration)) {
                var page = session.page();
                page.setContent("<button onclick=\"this.textContent='Done'\">Ready</button>");
                page.locator("button").click();
                if (!page.locator("button").innerText().equals("Done")) throw new AssertionError("Native input was not executed");
                String override = System.getenv("PLAYWRIGHT_NODEJS_PATH");
                var started = ProcessHandle.current().info().startInstant().orElseThrow();
                var nodes = ProcessHandle.current().descendants().filter(handle -> ownsSdkProcess(handle, scratch)
                                || (override != null && !override.isBlank()
                                && handle.info().startInstant().map(time -> !time.isBefore(started)).orElse(false)
                                && handle.info().command().map(command -> Path.of(command).toAbsolutePath().normalize()
                                .equals(Path.of(override).toAbsolutePath().normalize())).orElse(false)))
                        .map(handle -> handle.info().command().orElse(""))
                        .filter(command -> command.replace('\\', '/').toLowerCase(Locale.ROOT).matches(".*/node(?:\\.exe)?")).toList();
                boolean selected = override == null || override.isBlank()
                        ? nodes.stream().anyMatch(command -> command.toLowerCase(Locale.ROOT).contains("playwright"))
                        : nodes.stream().anyMatch(command -> Path.of(command).toAbsolutePath().normalize().equals(Path.of(override).toAbsolutePath().normalize()));
                if (!selected) throw new AssertionError("Native Node identity could not be established: " + nodes);
                result.setProperty("node", String.join(";", nodes));
            } finally { System.clearProperty("atf.ui.playwright.executablePath"); }
            result.setProperty("prepared", "clicked-and-released");
            if (!"0".equals(System.getenv("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD")))
                throw new AssertionError("Driver options changed the caller environment");
            phase(output, "released");
            try (var stream = Files.newOutputStream(output)) { result.store(stream, "Native preparation cohort"); }
        }

        private static void reject(UiBrowserConfiguration configuration, String diagnostic) {
            try (var unexpected = PlaywrightUiSession.open(configuration)) {
                throw new AssertionError("An unprepared browser was accepted");
            } catch (IllegalStateException | IllegalArgumentException expected) {
                if (!expected.getMessage().contains(diagnostic)) throw new AssertionError("Unowned preparation failure", expected);
            }
        }

        private static void phase(Path output, String phase) throws Exception {
            Files.writeString(output.resolveSibling("native-phase.txt"), phase + "\n");
        }
    }
}
