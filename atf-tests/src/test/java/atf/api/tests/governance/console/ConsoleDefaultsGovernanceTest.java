package atf.api.tests.governance.console;

import atf.api.tests.governance.distribution.ReportingHarnessOwnership;

import atf.console.AtfConsoleConfigurationContext;
import atf.console.AtfConsoleConfigurationLoader;
import atf.console.ConsoleSettings;
import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import atf.api.tests.governance.distribution.GovernanceDeployment;
import atf.testkit.config.AtfTestKitConfigurationContext;
import atf.testkit.config.AtfTestKitConfigurationLoader;
import atf.reporting.configuration.AtfReportConfigurationContext;
import atf.reporting.configuration.AtfReportConfigurationLoader;
import atf.core.config.source.ApiBootstrapConfigurationLoader;
import atf.core.config.module.AtfModuleConfigurationLoader;
import java.util.ArrayList;
import java.util.List;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;
import static atf.api.tests.governance.AtfGovernanceTestSupport.consumerDeclared;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Whole-ATF ratchet for defaults and the canonical UI/API composition roots. */
@AtfComponentTest
public class ConsoleDefaultsGovernanceTest {
    @Test
    void detailsAreEnabledWithoutYamlAndFromEachCanonicalLaunchDirectory(@TempDir Path isolated) {
        assertTrue(ConsoleSettings.defaults().enabled(), "CONSOLE-DEFAULT: console must be enabled");
        assertTrue(ConsoleSettings.defaults().detailsEnabled(), "CONSOLE-DEFAULT: details must be enabled");
        var fallback = AtfConsoleConfigurationLoader.load(new AtfConsoleConfigurationContext(isolated, null, null));
        assertTrue(fallback.settings().detailsEnabled());
        Path root = locateProjectRoot();
        for (Path start : new Path[]{root, root.resolve("atf-reporting-tests"), root.resolve("atf-test-practice-shop")}) {
            var actual = AtfConsoleConfigurationLoader.load(new AtfConsoleConfigurationContext(start, null, null));
            assertTrue(actual.settings().enabled() && actual.settings().detailsEnabled(),
                    () -> "CONSOLE-CONFIG " + start + ": enable reporting.console.enabled and detailsEnabled in the default config");
        }
    }

    @Test
    void explicitYamlOptOutRemainsEffective(@TempDir Path isolated) throws Exception {
        Path config = isolated.resolve("silent.yaml");
        Files.writeString(config, "reporting:\n  console:\n    enabled: false\n    detailsEnabled: false\n");
        var actual = AtfConsoleConfigurationLoader.load(config);
        assertFalse(actual.settings().enabled());
        assertFalse(actual.settings().detailsEnabled());
    }

    @Test
    void canonicalEntryPointsDoNotDiscardConfiguredConsoleTelemetry() throws Exception {
        Path root = locateProjectRoot();
        ReportingHarnessOwnership.read(root).inspect(() -> {
        require(root, "atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/ReportAuditContext.java",
                "ReportingTestConsole.configured()", "console.reporting()", "console.core()");
        require(root, "atf-reporting-tests/src/test/java/atf/reporting/api/tests/support/junit/ApiTestFixture.java",
                "AtfConsoleReporter.configuredStdout()", "lifecycle.console()");
        require(root, "atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/api/ApiReportAuditSetup.java",
                "AtfConsoleReporter.configuredStdout()");
        });
        if (!consumerDeclared(root, "atf-test-practice-shop")) return;
        require(root, "atf-test-practice-shop/src/test/atf/shop/tests/support/lifecycle/ShopE2eContext.java",
                "AtfConsoleReporter.configuredStdout()");
        require(root, "atf-test-practice-shop/src/main/atf/shop/api/ShopApiClient.java",
                "AtfConsoleReporter.configuredStdout()", "settings.snapshot(), safeConsole(console)");
    }

    @Test
    void canonicalConfigurationIsDiscoveredFromEveryLocalLaunchDirectory() throws Exception {
        Path root = locateProjectRoot(), expected = root.resolve("config/atf.yaml");
        assertTrue(configurationLayoutFindings(root).isEmpty(), () -> configurationLayoutFindings(root).toString());
        var starts = new ArrayList<Path>(); starts.add(root);
        for (String module : GovernanceDeployment.read(root).sourceModules())
            starts.add(root.resolve(module));
        for (Path start : starts) {
            assertEquals(expected,
                    AtfModuleConfigurationLoader.discover(start), "Module configuration: " + start);
            assertEquals(expected,
                    ApiBootstrapConfigurationLoader.discover(start), "API configuration: " + start);
            assertEquals(expected,
                    AtfReportConfigurationLoader.discover(start), "Reporting configuration: " + start);
            assertEquals(expected, AtfConsoleConfigurationLoader.discover(start), "Console configuration: " + start);
            assertEquals(expected,
                    AtfTestKitConfigurationLoader.discover(start), "Test Kit configuration: " + start);
            var reporting = AtfReportConfigurationLoader.load(
                    new AtfReportConfigurationContext(start, null, null));
            assertEquals(root.resolve("artifacts/reports"), reporting.outputDirectory());
            assertEquals(240, reporting.reportingSettings().assertionMaxDisplayCharacters());
            assertEquals(12000, reporting.reportingSettings().bodyMaxDisplayCharacters());
            assertTrue(reporting.enabled(), "Direct launch must preserve the configured Extent contract");
            var kit = AtfTestKitConfigurationLoader.load(
                    new AtfTestKitConfigurationContext(start, null, null));
            assertEquals(expected, kit.configFile());
            assertEquals(root, kit.baseDirectory());
        }
        assertNotNull(AtfModuleConfigurationLoader.load(expected));
        assertNotNull(ApiBootstrapConfigurationLoader.load(expected));
    }

    @Test
    void layoutControlsRejectRootCopiesMissingConfigAndEscapesAndPreserveExplicitOverrides(@TempDir Path isolated)
            throws Exception {
        Path config = Files.createDirectories(isolated.resolve("config")).resolve("atf.yaml");
        String yaml = Files.readString(locateProjectRoot().resolve("config/atf.yaml"));
        Files.writeString(config, yaml);
        Path nested = Files.createDirectories(isolated.resolve("module/src/test"));
        assertEquals(List.of(), configurationLayoutFindings(isolated));
        for (String name : List.of("atf.yaml", "atf.yml")) {
            Path duplicate = isolated.resolve(name); Files.writeString(duplicate, "reporting: {}\n");
            assertTrue(configurationLayoutFindings(isolated).stream().anyMatch(finding -> finding.startsWith("CONFIG-ROOT-COPY")));
            assertEquals(duplicate,
                    AtfReportConfigurationLoader.discover(nested), "Legacy library precedence remains explicit");
            Files.delete(duplicate);
            assertEquals(List.of(), configurationLayoutFindings(isolated));
            assertEquals(config, AtfReportConfigurationLoader.discover(nested));
        }
        Files.delete(config);
        assertTrue(configurationLayoutFindings(isolated).getFirst().startsWith("CONFIG-CANONICAL-MISSING"));
        Files.writeString(config, yaml);
        String escape = yaml.replace("outputDirectory: artifacts/reports", "outputDirectory: ../outside");
        assertNotEquals(yaml, escape, "The negative control must alter the actual configuration");
        Files.writeString(config, escape);
        assertThrows(IllegalStateException.class,
                () -> AtfReportConfigurationLoader.load(config));
        Files.writeString(config, yaml);
        var reporting = AtfReportConfigurationLoader.load(config);
        assertEquals(isolated.resolve("artifacts/reports"), reporting.outputDirectory());
        var kit = AtfTestKitConfigurationLoader.load(config);
        assertEquals(isolated, kit.baseDirectory());
        assertThrows(IllegalArgumentException.class, () -> kit.resolve(Path.of("../outside")));
        Path explicit = isolated.resolve("override.yaml");
        Files.writeString(explicit, "reporting:\n  extent:\n    outputDirectory: override-reports\n");
        var selected = AtfReportConfigurationLoader.load(
                new AtfReportConfigurationContext(nested, explicit.toString(), isolated.resolve("missing.yaml").toString()));
        assertEquals(isolated.resolve("override-reports"), selected.outputDirectory());
        assertEquals(List.of(), configurationLayoutFindings(isolated));
    }

    private static List<String> configurationLayoutFindings(Path root) {
        var findings = new ArrayList<String>();
        if (!Files.isRegularFile(root.resolve("config/atf.yaml")))
            findings.add("CONFIG-CANONICAL-MISSING config/atf.yaml: maintain one canonical YAML under config; restore the selected project configuration");
        for (String name : List.of("atf.yaml", "atf.yml")) if (Files.exists(root.resolve(name)))
            findings.add("CONFIG-ROOT-COPY " + name + ": a root copy overrides config discovery; reconcile its values into config/atf.yaml and remove the duplicate");
        return List.copyOf(findings);
    }

    private static void require(Path root, String path, String... required) throws Exception {
        String source = Files.readString(root.resolve(path));
        for (String call : required) {
            assertTrue(source.contains(call), () -> "CONSOLE-WIRING " + path
                    + ": restore configured telemetry at " + call + "; silent fixtures must be explicit");
        }
    }
}
