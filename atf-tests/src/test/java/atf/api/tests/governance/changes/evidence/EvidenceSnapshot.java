package atf.api.tests.governance.changes.evidence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/** Captures the proposed source tree through a private Git index, including untracked sources. */
public record EvidenceSnapshot(String base, String head, String tree, String diffSha256,
                               String originSha256, String runId) {
    public EvidenceSnapshot {
        for (String value : List.of(base, head, tree)) {
            if (!value.matches("[a-f0-9]{40}|[a-f0-9]{64}")) throw new IllegalArgumentException("TEST-PROOF-SCOPE: invalid Git identity");
        }
        for (String value : List.of(diffSha256, originSha256)) {
            if (!value.matches("[a-f0-9]{64}")) throw new IllegalArgumentException("TEST-PROOF-SCOPE: invalid SHA-256");
        }
        UUID.fromString(runId);
    }

    private static final List<String> METADATA = List.of(
            ":(exclude)docs/feedback/**",
            ":(exclude)docs/governance/ATF_Test_Changes_Baseline.md",
            ":(exclude)release/test-evidence/governance-controls.md",
            ":(exclude)config/documentation-editions.json");

    public static EvidenceSnapshot capture(Path project, String base, String runId) throws Exception {
        if (base == null || !base.matches("[a-f0-9]{40}|[a-f0-9]{64}"))
            throw new IOException("TEST-PROOF-BASE: require an immutable review base");
        UUID.fromString(runId);
        Path scratch = Files.createTempDirectory("atf-proof-index-");
        Path index = scratch.resolve("index");
        Throwable primary = null;
        try {
            Path actualRoot = Path.of(git(project, index, List.of("rev-parse", "--show-toplevel")).strip()).toRealPath();
            if (!actualRoot.equals(project.toRealPath())) throw new IOException("TEST-PROOF-ROOT: selected repository differs from the requested checkout");
            String head = git(project, index, List.of("rev-parse", "HEAD")).strip();
            String origin = git(project, index, List.of("remote", "get-url", "origin")).strip()
                    .replaceFirst("(https?://)[^/@]+@", "$1");
            git(project, index, List.of("read-tree", base));
            var add = new ArrayList<>(List.of("add", "-A", "--", "."));
            add.addAll(METADATA);
            git(project, index, add);
            String tree = git(project, index, List.of("write-tree")).strip();
            String diff = git(project, index, List.of("diff", "--cached", "--binary", base));
            return new EvidenceSnapshot(base, head, tree, sha256(diff.getBytes(StandardCharsets.UTF_8)),
                    sha256(origin.getBytes(StandardCharsets.UTF_8)), runId);
        } catch (Exception | Error failure) {
            primary = failure;
            throw failure;
        } finally {
            releaseScratch(scratch, primary);
        }
    }

    private static void releaseScratch(Path scratch, Throwable primary) throws IOException {
        IOException cleanup = null;
        for (String file : List.of("index.lock", "index", "out", "err", "")) {
            try { Files.deleteIfExists(scratch.resolve(file)); }
            catch (IOException failure) {
                if (primary != null) primary.addSuppressed(failure);
                else if (cleanup == null) cleanup = failure;
                else cleanup.addSuppressed(failure);
            }
        }
        if (cleanup != null) throw cleanup;
    }

    public boolean sameSources(EvidenceSnapshot other) {
        return base.equals(other.base) && tree.equals(other.tree) && diffSha256.equals(other.diffSha256)
                && originSha256.equals(other.originSha256);
    }

    public Properties properties() {
        var result = new Properties();
        Map.of("base", base, "head", head, "tree", tree, "diffSha256", diffSha256,
                "originSha256", originSha256, "runId", runId).forEach(result::setProperty);
        return result;
    }

    public static EvidenceSnapshot read(Properties values) throws IOException {
        for (String key : List.of("base", "head", "tree", "diffSha256", "originSha256", "runId")) {
            if (values.getProperty(key, "").isBlank()) throw new IOException("TEST-PROOF-SCOPE: missing " + key);
        }
        return new EvidenceSnapshot(values.getProperty("base"), values.getProperty("head"), values.getProperty("tree"),
                values.getProperty("diffSha256"), values.getProperty("originSha256"), values.getProperty("runId"));
    }

    public static Properties load(Path path) throws IOException {
        var values = new Properties();
        try (var input = Files.newInputStream(path)) { values.load(input); }
        return values;
    }

    public static void store(Path path, Properties values) throws IOException {
        try (var output = Files.newOutputStream(path)) { values.store(output, "Native governance execution scope"); }
    }

    public static String sha256(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    private static String git(Path project, Path index, List<String> arguments) throws Exception {
        var command = new ArrayList<>(List.of("git"));
        command.addAll(arguments);
        Path output = index.resolveSibling("out"), errors = index.resolveSibling("err");
        var builder = new ProcessBuilder(command).directory(project.toFile())
                .redirectOutput(output.toFile()).redirectError(errors.toFile());
        builder.environment().put("GIT_INDEX_FILE", index.toString());
        Process child = builder.start();
        try {
            if (!child.waitFor(30, TimeUnit.SECONDS)) throw new IOException("TEST-PROOF-GIT: command exceeded 30 s");
            if (child.exitValue() != 0) throw new IOException("TEST-PROOF-GIT: " + arguments.getFirst()
                    + " failed: " + Files.readString(errors));
            if (Files.size(output) > 64L * 1024 * 1024) throw new IOException("TEST-PROOF-GIT: output exceeded 64 MiB");
            return Files.readString(output);
        } finally {
            if (child.isAlive()) child.destroyForcibly().waitFor(10, TimeUnit.SECONDS);
        }
    }

    /** Source-file mode prepares a snapshot before Maven starts; no analysis output enters the checkout. */
    public static void main(String[] args) throws Exception {
        if (args.length != 4) throw new IllegalArgumentException("Use <project> <base> <run UUID> <output properties>");
        Path project = Path.of(args[0]).toAbsolutePath().normalize(), output = Path.of(args[3]).toAbsolutePath().normalize();
        if (output.startsWith(project)) throw new IOException("TEST-PROOF-OUTPUT: keep evidence outside the checkout");
        store(output, capture(project, args[1], args[2]).properties());
    }
}
