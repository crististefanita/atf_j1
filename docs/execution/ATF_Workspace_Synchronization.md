# ATF J1 — library artifact synchronization

This guide records how this J1 reactor selects, installs, and verifies its seven
consumed libraries. The reactor and its acceptance criteria remain local to this
checkout; dependencies are identified by Maven coordinates and artifact bytes.

## At a glance

The root POM pins each library version, and `lib` stores its matching JAR/POM
pair. `mvn validate` installs those exact files into the selected Maven
repository for consumer modules to compile and run against. `lib/library-provenance.json`
records artifact hashes and package origin.

<a id="consumed-library-catalog"></a>

## Consumed library catalog

| Library | Maven coordinate | JAR | POM |
|---|---|---|---|
| Core | `atf.api:atf-core:1.0.0-c6` | `lib/atf-core-1.0.0-c6.jar` | `lib/atf-core-1.0.0-c6.pom` |
| Governance Kit | `atf.api:atf-governance-kit:1.0.0-g20` | `lib/atf-governance-kit-1.0.0-g20.jar` | `lib/atf-governance-kit-1.0.0-g20.pom` |
| Reporting | `atf.api:atf-reporting:1.0.0-j35` | `lib/atf-reporting-1.0.0-j35.jar` | `lib/atf-reporting-1.0.0-j35.pom` |
| Console | `atf.api:atf-console:1.0.0-c3` | `lib/atf-console-1.0.0-c3.jar` | `lib/atf-console-1.0.0-c3.pom` |
| Mock | `atf.api:atf-mock:1.0.0-m3` | `lib/atf-mock-1.0.0-m3.jar` | `lib/atf-mock-1.0.0-m3.pom` |
| Test Kit | `atf.api:atf-test-kit:1.0.0-k6` | `lib/atf-test-kit-1.0.0-k6.jar` | `lib/atf-test-kit-1.0.0-k6.pom` |
| Debug UI | `atf.api:atf-debug-ui:1.0.0-d2` | `lib/atf-debug-ui-1.0.0-d2.jar` | `lib/atf-debug-ui-1.0.0-d2.pom` |

The versions above must match the root POM properties and the filenames in
`lib`. Library usage and dependency boundaries are described in the
[local library index](../../lib/README.md).

## Artifact flow

~~~mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":20,"rankSpacing":20,"padding":6}}}%%
flowchart LR
    POM["Root POM"] -->|pins| Pair["lib JAR/POM"]
    Pair -->|validate installs into| Repo["Maven cache"]
    Repo -->|resolves| Modules["J1 modules"]
    Modules -->|verify| Evidence["Acceptance"]
    Pair -. identifies .-> Provenance["Provenance"]
    Governance["Integrity"] -. verifies .-> Pair
~~~

<details>
<summary><strong>Legend — coordinates, bytes, and consumer proof</strong></summary>

- The root POM selects the library versions used by this reactor.
- The adjacent JAR/POM files are the resolved artifacts; consumer tests use those published bytes, not copied library source.
- Provenance identifies each artifact with coordinates and hashes and retains package-origin evidence.
- Consumer acceptance proves only the local integrations and scenarios that were executed. It does not claim a separate library test run.

</details>

## Install and verify

Run from a disposable TMP copy, using the same Maven settings and local
repository as IntelliJ:

~~~powershell
mvn -B -ntp -N validate
mvn -B -ntp -DskipTests test-compile
~~~

The root `validate` phase installs the JAR/POM pairs in the [catalog](#consumed-library-catalog). Reload the
root POM in IntelliJ after selecting the same JDK, settings file, and local
repository. Do not add library source modules to this reactor to satisfy
imports.

Debug UI is selected only in `atf-tests` test scope. The producer owns its source and
shared feedback; J1 owns the selected dependency and its physical-artifact
acceptance. Shop and AutoEx do not depend on the inspector.

<a id="runtime-configuration"></a>
<a id="configuratia-de-executie"></a>

## Runtime configuration

[config/atf.yaml](../../config/atf.yaml) is the shared project configuration. Core, Reporting, Console and Test Kit discover it from the root or a module, including direct IntelliJ launches.

~~~mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":20,"rankSpacing":20,"padding":6}}}%%
flowchart LR
  Start["Launch dir"] -->|discovers| Yaml["config/atf.yaml"]
  Yaml -->|selects| Project["Project root"]
  Project -->|bounds| Report["Reports"]
  Project -. bounds .-> Kit["Test Kit paths"]
~~~

<details>
<summary><strong>Legend — discovery and paths bounded by the project</strong></summary>

- The libraries check each directory and then its `config` child before moving to the parent; explicit paths retain priority. J1 keeps one shared YAML under `config`, with no root `atf.yaml` or `atf.yml` copies.
- `ConsoleDefaultsGovernanceTest` checks the actual discovered file from every module, Reporting and Test Kit bases, misplaced copies and repairs. These checks consume the POM-selected binary pairs without parallel library source.

| Setting | J1 contract |
|---|---|
| `reporting.extent.outputDirectoryBase: project` | Resolves `artifacts/reports` against the project root, independent of the launch directory. |
| `testKit.baseDirectory: project` | Keeps source and resource paths relative to the project. |
| Path boundaries | Parent escapes remain rejected; do not move reports under `config` to bypass validation. |
| Explicit configuration | Loader properties and environment variables retain precedence; paths remain YAML-relative by default. |

</details>

## Change and evidence handling

1. Identify the dependency by group, artifact, and version from the root POM.
2. Reproduce the behavior in the smallest affected J1 consumer test.
3. Record expected and observed behavior, the exact scenario, and relevant
   artifact/POM SHA-256 values.
4. Keep consumer-adapter findings with the local module and describe artifact
   behavior through the library's published contract.
5. Preserve existing provenance history; record new package evidence only when
   the artifact bytes or the verification run actually change.

Builds, caches, generated reports, and temporary verification notes stay in
owned TMP staging. Keep the 240-character default report preview and the
collapsible, auditable component/E2E assertion groups.
