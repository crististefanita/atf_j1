package atf.api.tests.governance.documentation.factual;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfComponentTest
public class DocumentedLibraryCatalogTest {
    @Test
    void documentedCoordinatesAndPairsMatchTheLocalPomAndLibraryFiles() throws Exception {
        Path root = locateProjectRoot();
        assertEquals(List.of(), inspect(root, catalog(root), libraryIndex(root)));
    }

    @Test
    void staleVersionInTheCatalogIsRejected() throws Exception {
        Path root = locateProjectRoot();
        String current = catalog(root);
        String coordinate = "atf.api:atf-reporting:" + atf.libraries.PlatformLibrarySurface.version(root, "reporting");
        String stale = current.replace(coordinate, "atf.api:atf-reporting:unselected");
        assertTrue(!current.equals(stale), "the Reporting coordinate must be present in the catalog");
        var failures = inspect(root, stale, libraryIndex(root));
        assertTrue(failures.stream().anyMatch(failure ->
                failure.contains(coordinate + " rows=0; expected=1")));
    }

    @Test
    void catalogMustNameTheSelectedPhysicalPair() throws Exception {
        Path root = locateProjectRoot();
        String current = catalog(root);
        String version = atf.libraries.PlatformLibrarySurface.version(root, "core");
        String jar = "lib/atf-core-" + version + ".jar";
        String changed = current.replace(jar, "lib/atf-core-unselected.jar");
        assertTrue(!current.equals(changed), "the selected Core JAR must be documented");
        var failures = inspect(root, changed, libraryIndex(root));
        assertTrue(failures.stream().anyMatch(failure ->
                failure.contains("atf.api:atf-core:" + version + " must name " + jar)));
    }

    @Test
    void libraryIndexMustKeepOneGuideForEachConsumedArtifact() throws Exception {
        Path root = locateProjectRoot();
        String current = libraryIndex(root);
        String changed = current.replace("README.Mock.md) | " + (char) 96 + "atf-mock" + (char) 96,
                "README.Mock.md) | " + (char) 96 + "atf-stub" + (char) 96);
        assertTrue(!current.equals(changed), "the Mock guide row must be present");
        var failures = inspect(root, catalog(root), changed);
        assertTrue(failures.stream().anyMatch(failure ->
                failure.contains("lib/README.md: Mock guide rows=0; expected=1")));
    }

    @Test
    void governancePublicationAndGuideCannotBeOmittedOrSubstituted() throws Exception {
        Path root = locateProjectRoot();
        String current = catalog(root); String index = libraryIndex(root);
        String version = atf.libraries.PlatformLibrarySurface.version(root, "governance-kit");
        String coordinate = "atf.api:atf-governance-kit:" + version;
        String jar = "lib/atf-governance-kit-" + version + ".jar";
        assertEquals(List.of(), inspect(root, current, index), "The selected seven-library catalog must be valid first");
        assertTrue(current.contains(coordinate) && current.contains(jar), "The selected governance publication must be documented");
        for (String changed : List.of(current.replace(coordinate, "atf.api:atf-governance-kit:unselected"),
                current.lines().filter(line -> !line.contains(coordinate)).collect(java.util.stream.Collectors.joining("\n")),
                current.replace(jar, "lib/atf-governance-kit-unselected.jar"))) {
            var failures = inspect(root, changed, index);
            assertEquals(1, failures.size(), "Each independent mutation must fail only its governing contract");
            assertTrue(failures.getFirst().contains("atf-governance-kit"), failures::toString);
        }
        var missingGuide = inspect(root, current, index.replace("README.Governance.md", "README.Omitted.md"));
        assertEquals(1, missingGuide.size());
        assertTrue(missingGuide.getFirst().contains("Governance Kit guide rows=0; expected=1"));
        assertEquals(List.of(), inspect(root, current, index), "The repaired catalog and guide must pass the same rules");
    }

    private static List<String> inspect(Path root, String catalog, String libraryIndex) throws Exception {
        return DocumentedLibraryCatalog.inspect(root, catalog, libraryIndex);
    }

    private static String catalog(Path root) throws Exception {
        return Files.readString(root.resolve("docs/execution/ATF_Workspace_Synchronization.md"));
    }

    private static String libraryIndex(Path root) throws Exception {
        return Files.readString(root.resolve("lib/README.md"));
    }
}
