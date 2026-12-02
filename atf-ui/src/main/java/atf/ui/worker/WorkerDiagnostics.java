package atf.ui.worker;

import atf.core.security.SensitiveDataRedactor;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.IdentityHashMap;

/** Bounded cause facts cross the wire; Throwable identity and SDK objects remain local. */
final class WorkerDiagnostics {
    private WorkerDiagnostics() { }

    static String describe(Throwable failure) {
        var seen = Collections.newSetFromMap(new IdentityHashMap<Throwable, Boolean>());
        var pending = new ArrayDeque<Throwable>();
        pending.add(failure);
        var text = new StringBuilder();
        while (!pending.isEmpty() && seen.size() < 16 && text.length() < 2048) {
            Throwable item = pending.removeFirst();
            if (!seen.add(item)) continue;
            if (!text.isEmpty()) text.append(" | ");
            text.append(item.getClass().getName()).append(": ");
            String message = String.valueOf(item.getMessage());
            text.append(message, 0, Math.min(message.length(), 2048 - Math.min(2048, text.length())));
            if (item.getCause() != null) pending.addLast(item.getCause());
            var suppressed = item.getSuppressed();
            for (int i = 0; i < Math.min(16, suppressed.length); i++) pending.addLast(suppressed[i]);
        }
        String safe = new SensitiveDataRedactor().redactText(text.toString());
        return safe.substring(0, Math.min(2048, safe.length()));
    }
}
