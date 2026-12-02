package atf.ui.worker;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

/** Known local main entry points execute only after kernel membership has been verified. */
public final class UiWorkerBootstrap {
    private UiWorkerBootstrap() { }

    public static void main(String[] args) {
        WorkerWire wire = null;
        try {
            wire = SdkAcquisition.wire();
            if (wire == null || args.length == 0) throw new IllegalStateException("UI-WORKER-BOOTSTRAP: contained task is required");
            wire.write(WorkerWire.State.BOOTSTRAPPED, null);
            Class<?> task = Class.forName(args[0]);
            task.getMethod("main", String[].class).invoke(null, (Object) Arrays.copyOfRange(args, 1, args.length));
            wire.write(WorkerWire.State.FINISHED, null);
            System.exit(0);
        } catch (Throwable failure) {
            Throwable primary = failure instanceof InvocationTargetException invocation ? invocation.getCause() : failure;
            if (wire != null) {
                try { wire.write(WorkerWire.State.FAILED, primary); }
                catch (RuntimeException | Error publication) { if (publication != primary) primary.addSuppressed(publication); }
            }
            System.exit(1);
        }
    }
}
