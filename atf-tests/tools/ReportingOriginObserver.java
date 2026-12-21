import java.io.OutputStream;
import java.lang.instrument.Instrumentation;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;

/** Records the origin of Reporting only in a JVM that loaded the requested consumer test. */
public final class ReportingOriginObserver {
    private static final String REPORTING = "atf.reporting.extent.session.ExtentReportSession";

    private ReportingOriginObserver() {}

    public static void premain(String unused, Instrumentation instrumentation) {
        Runtime.getRuntime().addShutdownHook(new Thread(
                () -> observe(instrumentation), "atf-reporting-origin"));
    }

    private static void observe(Instrumentation instrumentation) {
        String directory = System.getProperty("atf.evidence.reportingOrigin");
        String selector = System.getProperty("atf.evidence.selector");
        if (directory == null || selector == null) return;

        String consumer = selector.split("#", 2)[0];
        Class<?>[] loaded = instrumentation.getAllLoadedClasses();
        var tests = Arrays.stream(loaded).filter(type -> consumer.equals(type.getName())).toList();
        if (tests.isEmpty()) return;
        try {
            var reporting = Arrays.stream(loaded).filter(type -> REPORTING.equals(type.getName())).toList();
            if (tests.size() != 1 || reporting.size() != 1) {
                throw new IllegalStateException("Expected one loaded test class and one Reporting session class");
            }
            Path jar = origin(reporting.getFirst());
            if (!Files.isRegularFile(jar) || !jar.getFileName().toString().endsWith(".jar")) {
                throw new IllegalStateException("Reporting was not loaded from a JAR");
            }
            var digest = MessageDigest.getInstance("SHA-256");
            try (var bytes = new DigestInputStream(Files.newInputStream(jar), digest)) {
                bytes.transferTo(OutputStream.nullOutputStream());
            }
            String pid = Long.toString(ProcessHandle.current().pid());
            String row = String.join("\t", "ATF-REPORTING-ORIGIN", required("atf.evidence.runId"),
                    required("atf.evidence.source"), required("atf.evidence.module"), selector, pid,
                    REPORTING, jar.toUri().toASCIIString(), HexFormat.of().formatHex(digest.digest()),
                    origin(tests.getFirst()).toUri().toASCIIString());
            Files.writeString(Path.of(directory).resolve(pid + ".tsv"), row + "\n",
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (Exception failure) {
            System.err.println("GOV-EVIDENCE-REPORTING-ORIGIN: " + failure.getMessage());
        }
    }

    private static Path origin(Class<?> type) throws Exception {
        return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toRealPath();
    }

    private static String required(String key) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) throw new IllegalStateException(key);
        return value;
    }
}
