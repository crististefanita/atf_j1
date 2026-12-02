package atf.ui.worker;

import java.nio.file.Path;

/** Host-death fixture: the OS must close its non-inherited job handle without Java cleanup. */
public final class WorkerHostFixture {
    private WorkerHostFixture() { }

    public static void main(String[] args) {
        IsolatedUiWorker.execute(UiWorkerLaunchSettings.request(WorkerFixture.class, "stall", Path.of(args[0])));
    }
}
