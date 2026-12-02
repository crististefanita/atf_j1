package atf.ui.worker.windows;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.BaseTSD.SIZE_T;
import com.sun.jna.platform.win32.BaseTSD.ULONG_PTR;
import com.sun.jna.platform.win32.WinBase;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

/** Win32 structures and signatures used only by the contained UI worker. */
interface JobApi extends StdCallLibrary {
    JobApi API = Native.load("kernel32", JobApi.class, W32APIOptions.UNICODE_OPTIONS);

    HANDLE CreateJobObjectW(Pointer security, WString name);

    boolean SetInformationJobObject(HANDLE job, int kind, Pointer value, int size);

    boolean QueryInformationJobObject(HANDLE job, int kind, Pointer value, int size, Pointer returned);

    boolean TerminateJobObject(HANDLE job, int code);

    boolean InitializeProcThreadAttributeList(Pointer list, int count, int flags, Pointer size);

    boolean UpdateProcThreadAttribute(Pointer list, int flags, ULONG_PTR attribute, Pointer value, SIZE_T size, Pointer previous, Pointer returned);

    void DeleteProcThreadAttributeList(Pointer list);

    boolean CreateProcessW(WString application, char[] command, Pointer processSecurity, Pointer threadSecurity,
            boolean inherit, int flags, Pointer environment, WString directory, Pointer startup, WinBase.PROCESS_INFORMATION result);

    boolean IsProcessInJob(HANDLE process, HANDLE job, IntByReference member);

    @Structure.FieldOrder({"startup", "attributes"})
    class Startup extends Structure {
        public WinBase.STARTUPINFO startup = new WinBase.STARTUPINFO();
        public Pointer attributes;
    }

    @Structure.FieldOrder({"processTime", "jobTime", "flags", "minimum", "maximum", "active", "affinity", "priority", "scheduling"})
    class BasicLimits extends Structure {
        public long processTime, jobTime;
        public int flags;
        public SIZE_T minimum = new SIZE_T(), maximum = new SIZE_T();
        public int active;
        public ULONG_PTR affinity = new ULONG_PTR();
        public int priority, scheduling;
    }

    @Structure.FieldOrder({"readOperations", "writeOperations", "otherOperations", "readBytes", "writeBytes", "otherBytes"})
    class IoCounters extends Structure {
        public long readOperations, writeOperations, otherOperations, readBytes, writeBytes, otherBytes;
    }

    @Structure.FieldOrder({"basic", "io", "processMemory", "jobMemory", "peakProcessMemory", "peakJobMemory"})
    class Limits extends Structure {
        public BasicLimits basic = new BasicLimits();
        public IoCounters io = new IoCounters();
        public SIZE_T processMemory = new SIZE_T(), jobMemory = new SIZE_T(), peakProcessMemory = new SIZE_T(), peakJobMemory = new SIZE_T();
    }

    @Structure.FieldOrder({"user", "kernel", "periodUser", "periodKernel", "faults", "total", "active", "terminated"})
    class Accounting extends Structure {
        public long user, kernel, periodUser, periodKernel;
        public int faults, total, active, terminated;
    }
}
