package atf.ui.playwright.preparation;

import atf.testkit.AtfComponentTest;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

/** Characterizes the pinned SDK limitation and qualifies only an isolated fixture process boundary. */
@AtfComponentTest
public class PlaywrightInitializationIsolationComponentTest {
    @Test
    void interruptionIsNotCleanupButTheOwnedWorkerBoundaryCanBeReleased(@TempDir Path temp) throws Exception {
        Path scratch = Files.createDirectory(temp.resolve("tmp"));
        String classpath = Arrays.stream(System.getProperty("java.class.path").split(Pattern.quote(File.pathSeparator)))
                .map(entry -> Path.of(entry).toAbsolutePath().normalize().toString()).collect(Collectors.joining(File.pathSeparator));
        Path args = temp.resolve("worker.args");
        Files.writeString(args, List.of("-Djava.io.tmpdir=" + scratch, "-cp", classpath,
                Worker.class.getName(), temp.toString()).stream().map(PlaywrightInitializationIsolationComponentTest::quoted)
                .collect(Collectors.joining("\n")));
        String binary = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        var builder = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", binary).toString(), "@" + args)
                .directory(temp.toFile()).redirectErrorStream(true).redirectOutput(temp.resolve("native.log").toFile());
        builder.environment().put("TEMP", scratch.toString());
        builder.environment().put("TMP", scratch.toString());
        Process worker = builder.start();
        ProcessHandle node = null;
        try {
            Properties result = awaitResult(worker, temp.resolve("outcome.properties"));
            var receipt = load(temp.resolve("node.properties"));
            node = ProcessHandle.of(Long.parseLong(receipt.getProperty("pid"))).orElseThrow();
            assertEquals(worker.pid(), Long.parseLong(receipt.getProperty("parent")));
            assertEquals(worker.pid(), node.parent().orElseThrow().pid());
            assertTrue(owned(node, scratch), "The selected SDK Node must belong to this isolated fixture");
            assertEquals("true", result.getProperty("javaReturned"));
            assertEquals("true", result.getProperty("nodeAliveAfterInterrupt"), "Interruption alone must not qualify SDK cleanup");
            assertEquals("java.lang.InterruptedException", result.getProperty("cause"));
            assertTrue(Integer.parseInt(result.getProperty("transportThreads")) > 0);
        } finally {
            // This fixture is stalled before it can launch further children; production needs an atomic OS process group.
            var children = ownedChildren(worker, scratch, temp.resolve("node.properties"));
            for (var child : children) if (child.isAlive()) child.destroyForcibly();
            if (worker.isAlive()) worker.destroyForcibly();
            assertTrue(worker.waitFor(10, TimeUnit.SECONDS), "Owned worker did not terminate");
            for (var child : children) {
                child.onExit().get(10, TimeUnit.SECONDS);
                assertFalse(child.isAlive(), "Owned SDK process survived fixture cancellation");
            }
            if (node != null) assertFalse(node.isAlive());
        }
    }

    private static String quoted(String value) { return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""; }

    private static boolean owned(ProcessHandle process, Path scratch) {
        return process.info().command().map(command -> Path.of(command).toAbsolutePath().normalize()
                .startsWith(scratch.toAbsolutePath().normalize())).orElse(false);
    }

    private static List<ProcessHandle> ownedChildren(Process worker, Path scratch, Path receipt) throws Exception {
        var children = new ArrayList<>(worker.descendants().filter(handle -> owned(handle, scratch)).toList());
        if (Files.isRegularFile(receipt)) {
            var identity = load(receipt);
            if (Long.parseLong(identity.getProperty("parent")) == worker.pid()) {
                ProcessHandle.of(Long.parseLong(identity.getProperty("pid"))).filter(handle -> owned(handle, scratch))
                        .ifPresent(children::add);
            }
        }
        return children.stream().distinct().toList();
    }

    private static Properties awaitResult(Process worker, Path result) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(180).toNanos();
        while (!Files.isRegularFile(result)) {
            assertTrue(worker.isAlive(), () -> "SDK fixture exited: " + result.resolveSibling("native.log"));
            assertTrue(System.nanoTime() < deadline, () -> "SDK fixture exceeded its guard: " + result.getParent());
            worker.waitFor(100, TimeUnit.MILLISECONDS);
        }
        return load(result);
    }

    private static Properties load(Path file) throws Exception {
        var result = new Properties();
        try (var stream = Files.newInputStream(file)) { result.load(stream); }
        return result;
    }

    public static final class Worker {
        public static void main(String[] args) throws Exception {
            Path root = Path.of(args[0]), receipt = root.resolve("node.properties"), preload = root.resolve("stall.cjs");
            Files.writeString(preload, "const fs=require('fs'), receipt=process.env.ATF_SDK_RECEIPT; "
                    + "fs.writeFileSync(receipt+'.pending', 'pid='+process.pid+'\\nparent='+process.ppid+'\\n'); "
                    + "fs.renameSync(receipt+'.pending',receipt); "
                    + "Atomics.wait(new Int32Array(new SharedArrayBuffer(4)),0,0);\n");
            var failure = new AtomicReference<Throwable>();
            var returned = new CountDownLatch(1);
            Thread owner = new Thread(() -> {
                try (var sdk = Playwright.create(new Playwright.CreateOptions().setEnv(Map.of(
                        "PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1", "ATF_SDK_RECEIPT", receipt.toString(),
                        "NODE_OPTIONS", "--require \"" + preload.toString().replace('\\', '/') + "\"")))) {
                    failure.set(new AssertionError("Controlled initialization unexpectedly completed"));
                } catch (Throwable primary) { failure.set(primary); }
                finally { returned.countDown(); }
            }, "controlled-sdk-owner");
            owner.setDaemon(true);
            owner.start();
            long deadline = System.nanoTime() + Duration.ofSeconds(150).toNanos();
            while (!Files.isRegularFile(receipt)) {
                if (returned.await(100, TimeUnit.MILLISECONDS)) throw new AssertionError("SDK failed before the controlled stall", failure.get());
                if (System.nanoTime() >= deadline) throw new AssertionError("Native receipt was not emitted");
            }
            owner.interrupt();
            var result = new Properties();
            result.setProperty("javaReturned", Boolean.toString(returned.await(10, TimeUnit.SECONDS)));
            Throwable primary = failure.get();
            result.setProperty("cause", primary == null || primary.getCause() == null ? "none" : primary.getCause().getClass().getName());
            result.setProperty("nodeAliveAfterInterrupt", Boolean.toString(ProcessHandle.of(Long.parseLong(load(receipt).getProperty("pid")))
                    .map(ProcessHandle::isAlive).orElse(false)));
            result.setProperty("transportThreads", Long.toString(Thread.getAllStackTraces().keySet().stream()
                    .filter(thread -> thread.isAlive() && thread.getClass().getName().startsWith("com.microsoft.playwright.impl.")).count()));
            Path pending = root.resolve("outcome.pending");
            try (var stream = Files.newOutputStream(pending)) { result.store(stream, "Controlled SDK interruption; isolated fixture only"); }
            Files.move(pending, root.resolve("outcome.properties"));
            new CountDownLatch(1).await();
        }
    }
}
