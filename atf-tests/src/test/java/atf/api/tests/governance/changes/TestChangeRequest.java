package atf.api.tests.governance.changes;

import java.time.LocalDate;
import java.util.Set;

record TestChangeRequest(String id, String status, String base, LocalDate expires,
                         String reason, String proof, Set<String> paths,
                         boolean allowDelete, String source, String evidenceSha256) {
    TestChangeRequest(String id, String status, String base, LocalDate expires, String reason, String proof,
                      Set<String> paths, boolean allowDelete, String source) {
        this(id, status, base, expires, reason, proof, paths, allowDelete, source, null);
    }

    TestChangeRequest {
        paths = Set.copyOf(paths);
    }
}
