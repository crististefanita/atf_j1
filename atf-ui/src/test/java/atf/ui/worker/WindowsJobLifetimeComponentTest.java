package atf.ui.worker;

import atf.testkit.AtfComponentTest;
import atf.ui.worker.windows.WindowsJob;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

@AtfComponentTest
@org.junit.jupiter.api.condition.EnabledOnOs(org.junit.jupiter.api.condition.OS.WINDOWS)
class WindowsJobLifetimeComponentTest {
    @Test
    void abruptHostDeathReleasesTheWorkerAndSdkWithoutAJvmShutdownHook(@TempDir Path temp) throws Exception {
        var request = UiWorkerLaunchSettings.request(WorkerHostFixture.class, temp.toString(), temp);
        Process host = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java.exe").toString(),
                "-cp", request.classPath(), WorkerHostFixture.class.getName(), temp.toString())
                .redirectErrorStream(true).redirectOutput(temp.resolve("host.log").toFile()).start();
        Path receipt = null;
        try {
            long deadline = System.nanoTime() + Duration.ofSeconds(60).toNanos();
            while (receipt == null) {
                try (var files = Files.list(temp)) {
                    receipt = files.map(p -> p.resolve("node.pids")).filter(Files::isRegularFile).findFirst().orElse(null);
                }
                if (receipt != null && Files.size(receipt) == 0) receipt = null;
                assertTrue(host.isAlive() && System.nanoTime() < deadline, "Host fixture never reached native SDK initialization");
                if (receipt == null) TimeUnit.MILLISECONDS.sleep(50);
            }
            long node = Long.parseLong(Files.readAllLines(receipt).getFirst());
            long worker = Long.parseLong(Files.readString(receipt.resolveSibling("worker.pid")));
            host.destroyForcibly();
            assertTrue(host.waitFor(10, TimeUnit.SECONDS));
            awaitDead(worker);
            awaitDead(node);
        } finally {
            if (host.isAlive()) { host.destroyForcibly(); host.waitFor(10, TimeUnit.SECONDS); }
        }
    }

    @Test
    void closingOneAtomicGroupLeavesAnUnrelatedPeerGroupAlive(@TempDir Path temp) throws Exception {
        Path args = temp.resolve("peer.args");
        String classpath = UiWorkerLaunchSettings.request(WorkerHostFixture.class, "unused", temp).classPath();
        Files.writeString(args, "-cp\n\"" + classpath.replace("\\", "\\\\").replace("\"", "\\\"") + "\"\n"
                + Peer.class.getName());
        Path peer = Files.createDirectory(temp.resolve("peer")), owned = Files.createDirectory(temp.resolve("owned"));
        try (var first = new WindowsJob(); var second = new WindowsJob()) {
            Path java = Path.of(System.getProperty("java.home"), "bin", "java.exe");
            long other = first.start(java, args, temp, peer);
            long cancelled = second.start(java, args, temp, owned);
            second.close();
            assertFalse(ProcessHandle.of(cancelled).map(ProcessHandle::isAlive).orElse(false));
            assertTrue(ProcessHandle.of(other).map(ProcessHandle::isAlive).orElse(false));
            assertTrue(first.activeProcesses() >= 1);
        }
    }

    private static void awaitDead(long pid) throws Exception {
        var handle = ProcessHandle.of(pid);
        if (handle.isPresent()) handle.get().onExit().get(10, TimeUnit.SECONDS);
        assertFalse(ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false), "Contained process survived host death: " + pid);
    }

    public static final class Peer {
        public static void main(String[] args) throws Exception { TimeUnit.MINUTES.sleep(2); }
    }
}
