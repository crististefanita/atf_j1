package atf.ui.worker;

import atf.ui.config.UiBrowserConfiguration;
import atf.ui.playwright.PlaywrightUiSession;
import com.microsoft.playwright.Playwright;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Local fault injection only; production never changes Node selection or preloads scripts. */
public final class WorkerFixture {
    private WorkerFixture() { }

    public static void main(String[] args) throws Exception {
        Path directory = Path.of(System.getProperty("atf.ui.worker.directory"));
        Files.writeString(directory.resolve("worker.pid"), Long.toString(ProcessHandle.current().pid()));
        switch (args[0]) {
            case "healthy" -> healthy(directory);
            case "stall", "storm" -> stall(directory, args[0].equals("storm"));
            case "second" -> second(directory);
            case "crash" -> { healthy(directory); Runtime.getRuntime().halt(77); }
            case "late" -> late(directory);
            case "fault" -> SdkAcquisition.acquire(() -> { throw new IllegalStateException("SDK native fault", new java.io.IOException("fixture cause")); });
            case "foreign" -> { Files.writeString(directory.resolve("state.properties"), "run=foreign"); TimeUnit.MINUTES.sleep(2); }
            case "empty" -> { }
            default -> throw new IllegalArgumentException("Unknown fixture mode");
        }
    }

    private static void healthy(Path directory) throws Exception {
        try (var browser = PlaywrightUiSession.open(UiBrowserConfiguration.defaults())) {
            browser.page().setContent("<button onclick=\"this.textContent='clicked'\">ready</button>");
            browser.page().locator("button").click();
            if (!browser.page().locator("button").innerText().equals("clicked")) throw new AssertionError("Native input failed");
            Files.writeString(directory.resolve("healthy"), "clicked");
        }
    }

    private static void second(Path directory) throws Exception {
        healthy(directory);
        SdkAcquisition.acquire(() -> {
            try {
                Files.writeString(directory.resolve("second.acquisition"), "blocked factory after a real healthy browser");
                new java.util.concurrent.CountDownLatch(1).await();
                throw new AssertionError("Controlled repeated acquisition unexpectedly completed");
            } catch (InterruptedException cancelled) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Controlled repeated acquisition interrupted", cancelled);
            } catch (java.io.IOException failure) {
                throw new IllegalStateException("Repeated acquisition marker unavailable", failure);
            }
        });
    }

    private static void late(Path directory) throws Exception {
        try (var sdk = SdkAcquisition.acquire(() -> Playwright.create(new Playwright.CreateOptions()
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1"))))) {
            Files.writeString(directory.resolve("healthy"), "SDK READY before the execution deadline");
            TimeUnit.MINUTES.sleep(5);
            Files.writeString(directory.resolve("late"), "not admitted");
        }
    }

    private static void stall(Path directory, boolean storm) throws Exception {
        Path preload = directory.resolve("stall.cjs"), receipt = directory.resolve("node.pids");
        String spawn = storm ? "for(let n=0;n<128;n++){let p=require('child_process').spawn(process.execPath,['-e','setTimeout(()=>{},1000)'],{windowsHide:true,stdio:'ignore',env:{...process.env,NODE_OPTIONS:''}});fs.appendFileSync(f,p.pid+'\\n');Atomics.wait(new Int32Array(new SharedArrayBuffer(4)),0,0,200)}Atomics.wait(new Int32Array(new SharedArrayBuffer(4)),0,0);" : "Atomics.wait(new Int32Array(new SharedArrayBuffer(4)),0,0);";
        Files.writeString(preload, "const fs=require('fs'),f=process.env.ATF_SDK_RECEIPT;fs.appendFileSync(f,process.pid+'\\n');" + spawn);
        try (var sdk = SdkAcquisition.acquire(() -> Playwright.create(new Playwright.CreateOptions().setEnv(Map.of(
                "PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1", "ATF_SDK_RECEIPT", receipt.toString(),
                "NODE_OPTIONS", "--require \"" + preload.toString().replace('\\', '/') + "\""))))) {
            throw new AssertionError("Controlled initialization unexpectedly completed");
        }
    }
}
