package atf.ui.worker;

import atf.ui.worker.windows.WindowsJob;
import com.microsoft.playwright.Playwright;
import java.nio.file.Path;
import java.util.function.Supplier;
import java.util.function.LongSupplier;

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
        long budget = Long.parseLong(System.getProperty("atf.ui.worker.initializationNanos"));
        return acquire(factory, wire, budget, System::nanoTime);
    }

    static Playwright acquire(Supplier<Playwright> factory, WorkerWire wire, long budget, LongSupplier clock) {
        if (budget <= 0) throw new IllegalArgumentException("UI-WORKER-TIMING: acquisition budget must be positive");
        long started = clock.getAsLong();
        wire.write(WorkerWire.State.INITIALIZING, null);
        Playwright acquired = null;
        try {
            acquired = java.util.Objects.requireNonNull(factory.get(), "UI-WORKER-SDK: factory returned no SDK");
            if (clock.getAsLong() - started >= budget) throw new InitializationTimeout();
            wire.write(WorkerWire.State.READY, null);
            return acquired;
        } catch (RuntimeException | Error primary) {
            try { wire.write(primary instanceof InitializationTimeout ? WorkerWire.State.INITIALIZATION_TIMEOUT : WorkerWire.State.FAILED, primary); }
            catch (RuntimeException | Error publication) { if (publication != primary) primary.addSuppressed(publication); }
            if (acquired != null) {
                try { acquired.close(); }
                catch (RuntimeException | Error cleanup) { if (cleanup != primary) primary.addSuppressed(cleanup); }
            }
            throw primary;
        }
    }

    private static final class InitializationTimeout extends IllegalStateException {
        private InitializationTimeout() { super("UI-WORKER-INITIALIZATION-TIMEOUT: SDK returned after its acquisition deadline"); }
    }
}
