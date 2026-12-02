package atf.ui.worker.windows;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.BaseTSD.SIZE_T;
import com.sun.jna.platform.win32.BaseTSD.ULONG_PTR;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.Win32Exception;
import com.sun.jna.platform.win32.WinBase;
import com.sun.jna.platform.win32.WinDef.DWORD;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.ptr.IntByReference;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/** Windows 10+ creation-time job assignment; no PID enumeration or post-start attachment. */
public final class WindowsJob implements AutoCloseable {
    private static final int KILL_ON_JOB_CLOSE = 0x2000;
    private static final int EXTENDED_LIMIT_INFORMATION = 9;
    private static final int BASIC_ACCOUNTING_INFORMATION = 1;
    private static final long ATTRIBUTE_JOB_LIST = 0x2000D;
    private static final long ATTRIBUTE_HANDLE_LIST = 0x20002;
    private static final int EXTENDED_STARTUP_INFO_PRESENT = 0x00080000;
    private static final int CREATE_NO_WINDOW = 0x08000000;
    private final String name = "ATF-J1-UI-" + UUID.randomUUID();
    private final HANDLE job;
    private HANDLE process;
    private boolean closed;

    public WindowsJob() {
        if (!System.getProperty("os.name").startsWith("Windows")) throw new UnsupportedOperationException("UI-WORKER-PLATFORM: Windows atomic containment is required");
        job = JobApi.API.CreateJobObjectW(null, new WString(name));
        if (job == null) throw failure();
        try {
            var limits = new JobApi.Limits();
            limits.basic.flags = KILL_ON_JOB_CLOSE;
            limits.write();
            check(JobApi.API.SetInformationJobObject(job, EXTENDED_LIMIT_INFORMATION, limits.getPointer(), limits.size()));
        } catch (RuntimeException | Error primary) {
            Kernel32.INSTANCE.CloseHandle(job);
            throw primary;
        }
    }

    public String name() { return name; }

    public long start(Path java, Path arguments, Path workingDirectory, Path directory) {
        if (closed || process != null) throw new IllegalStateException("UI-WORKER-JOB: one worker per job");
        var files = new ArrayList<HANDLE>();
        Memory attributes = null;
        boolean initialized = false;
        try (var size = new Memory(Native.SIZE_T_SIZE); var jobs = new Memory(Native.POINTER_SIZE);
             var inherited = new Memory(3L * Native.POINTER_SIZE)) {
            try {
                size.clear();
                JobApi.API.InitializeProcThreadAttributeList(null, 2, 0, size);
                long bytes = Native.SIZE_T_SIZE == 8 ? size.getLong(0) : Integer.toUnsignedLong(size.getInt(0));
                if (bytes < 1 || bytes > 65536) throw new IllegalStateException("UI-WORKER-JOB: invalid attribute allocation");
                attributes = new Memory(bytes);
                check(JobApi.API.InitializeProcThreadAttributeList(attributes, 2, 0, size));
                initialized = true;
                jobs.setPointer(0, job.getPointer());
                check(JobApi.API.UpdateProcThreadAttribute(attributes, 0, new ULONG_PTR(ATTRIBUTE_JOB_LIST), jobs, new SIZE_T(Native.POINTER_SIZE), null, null));
                var security = new WinBase.SECURITY_ATTRIBUTES();
                security.bInheritHandle = true;
                HANDLE input = file("NUL", 0x80000000, security);
                files.add(input);
                HANDLE output = file(directory.resolve("stdout.log").toString(), 0x40000000, security);
                files.add(output);
                HANDLE error = file(directory.resolve("stderr.log").toString(), 0x40000000, security);
                files.add(error);
                for (int i = 0; i < files.size(); i++) inherited.setPointer((long) i * Native.POINTER_SIZE, files.get(i).getPointer());
                check(JobApi.API.UpdateProcThreadAttribute(attributes, 0, new ULONG_PTR(ATTRIBUTE_HANDLE_LIST), inherited, new SIZE_T(3L * Native.POINTER_SIZE), null, null));
                var startup = new JobApi.Startup();
                startup.startup.cb = new DWORD(startup.size());
                startup.startup.dwFlags = 0x100;
                startup.startup.hStdInput = input;
                startup.startup.hStdOutput = output;
                startup.startup.hStdError = error;
                startup.attributes = attributes;
                startup.write();
                var result = new WinBase.PROCESS_INFORMATION();
                String command = "\"" + java + "\" \"@" + arguments + "\"";
                check(JobApi.API.CreateProcessW(new WString(java.toString()), Native.toCharArray(command), null, null,
                        true, EXTENDED_STARTUP_INFO_PRESENT | CREATE_NO_WINDOW, null, new WString(workingDirectory.toString()), startup.getPointer(), result));
                result.read();
                process = result.hProcess;
                Kernel32.INSTANCE.CloseHandle(result.hThread);
                var membership = new IntByReference();
                check(JobApi.API.IsProcessInJob(process, job, membership));
                if (membership.getValue() == 0) throw new IllegalStateException("UI-WORKER-MEMBERSHIP: atomic assignment failed");
                return Integer.toUnsignedLong(result.dwProcessId.intValue());
            } finally {
                // Win32 retains these value buffers until the attribute list is deleted.
                if (initialized) JobApi.API.DeleteProcThreadAttributeList(attributes);
                if (attributes != null) attributes.close();
            }
        } finally {
            for (HANDLE handle : files) Kernel32.INSTANCE.CloseHandle(handle);
        }
    }

    private static HANDLE file(String path, int access, WinBase.SECURITY_ATTRIBUTES security) {
        HANDLE file = Kernel32.INSTANCE.CreateFile(path, access, 7, security, 2, 0x80, null);
        if (WinBase.INVALID_HANDLE_VALUE.equals(file)) throw failure();
        return file;
    }

    public boolean exited() {
        if (process == null || closed) throw new IllegalStateException("UI-WORKER-JOB: worker is not active");
        int state = Kernel32.INSTANCE.WaitForSingleObject(process, 0);
        if (state == -1) throw failure();
        return state == 0;
    }

    public int exitCode() {
        var code = new IntByReference();
        check(Kernel32.INSTANCE.GetExitCodeProcess(process, code));
        return code.getValue();
    }

    public int activeProcesses() {
        var accounting = new JobApi.Accounting();
        check(JobApi.API.QueryInformationJobObject(job, BASIC_ACCOUNTING_INFORMATION, accounting.getPointer(), accounting.size(), null));
        accounting.read();
        return accounting.active;
    }

    public static boolean currentProcessIsContained() {
        // The host verifies the exact job. The child never opens a job handle that could outlive the host.
        var member = new IntByReference();
        check(JobApi.API.IsProcessInJob(Kernel32.INSTANCE.GetCurrentProcess(), null, member));
        return member.getValue() != 0;
    }

    @Override
    public void close() {
        if (closed) return;
        boolean interrupted = Thread.interrupted();
        try {
            check(JobApi.API.TerminateJobObject(job, 125));
            long started = System.nanoTime();
            while (activeProcesses() != 0) {
                if (System.nanoTime() - started >= Duration.ofSeconds(10).toNanos()) throw new IllegalStateException("UI-WORKER-CLEANUP: job still has live processes");
                try { TimeUnit.MILLISECONDS.sleep(10); }
                catch (InterruptedException signal) { interrupted = true; }
            }
        } finally {
            closed = true;
            if (process != null) Kernel32.INSTANCE.CloseHandle(process);
            Kernel32.INSTANCE.CloseHandle(job);
            if (interrupted) Thread.currentThread().interrupt();
        }
    }

    private static void check(boolean success) { if (!success) throw failure(); }

    private static Win32Exception failure() { return new Win32Exception(Native.getLastError()); }
}
