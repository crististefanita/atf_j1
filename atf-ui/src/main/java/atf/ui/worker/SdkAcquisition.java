package atf.ui.worker;

import atf.ui.worker.windows.WindowsJob;
import com.microsoft.playwright.Playwright;
import java.nio.file.Path;
import java.util.function.Supplier;

/** Keeps SDK acquisition on its calling thread while the containing host owns cancellation. */
public final class SdkAcquisition {
    private SdkAcquisition() { }

    static WorkerWire wire() {
        String directory = System.getProperty("atf.ui.worker.directory");
        if (directory == null) return null;
        String run = System.getProperty("atf.ui.worker.run"), job = System.getProperty("atf.ui.worker.job");
        if (run == null || job == null || !WindowsJob.currentProcessIsContained())
            throw new IllegalStateException("UI-WORKER-MEMBERSHIP: SDK worker is outside its expected job");
        return new WorkerWire(Path.of(directory), run);
    }

    public static Playwright acquire(Supplier<Playwright> factory) {
        WorkerWire wire = wire();
        if (wire == null) return factory.get();
        wire.write(WorkerWire.State.INITIALIZING, null);
        Playwright acquired = null;
        try {
            acquired = java.util.Objects.requireNonNull(factory.get(), "UI-WORKER-SDK: factory returned no SDK");
            wire.write(WorkerWire.State.READY, null);
            return acquired;
        } catch (RuntimeException | Error primary) {
            try { wire.write(WorkerWire.State.FAILED, primary); }
            catch (RuntimeException | Error publication) { if (publication != primary) primary.addSuppressed(publication); }
            if (acquired != null) {
                try { acquired.close(); }
                catch (RuntimeException | Error cleanup) { if (cleanup != primary) primary.addSuppressed(cleanup); }
            }
            throw primary;
        }
    }
}
