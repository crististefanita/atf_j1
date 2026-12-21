[CmdletBinding(DefaultParameterSetName = 'Run')]
param(
    [Parameter(Mandatory, ParameterSetName = 'Run')]
    [Parameter(ParameterSetName = 'Verify')]
    [ValidateSet('atf-test-practice-shop', 'atf-test-auto-ex')][string]$Module,

    [Parameter(Mandatory, ParameterSetName = 'Run')]
    [Parameter(ParameterSetName = 'Verify')]
    [ValidatePattern('^[A-Za-z_$][A-Za-z0-9_$.]*(#[A-Za-z_$][A-Za-z0-9_$]*)?$')][string]$Selector,

    [Parameter(Mandatory, ParameterSetName = 'Verify')][switch]$Verify,
    [Parameter(ParameterSetName = 'Verify')]
    [ValidatePattern('^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$')][string]$RunId,
    [Parameter(Mandatory)][string]$Dossier,
    [switch]$RequireReportingOrigin,
    [Parameter(ParameterSetName = 'Run')][string]$Maven = 'mvn',
    [Parameter(ParameterSetName = 'Run')][string[]]$MavenProperties = @(),
    [Parameter(ParameterSetName = 'Run')][string]$ReportDirectory,
    [string]$Java = 'java'
)

$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '../..')).Path
$distribution = Get-Content -LiteralPath (Join-Path $root 'lib/library-provenance.json') -Raw | ConvertFrom-Json
$kit = Join-Path $root $distribution.governanceLibrary.jar
$dossierPath = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Dossier)
if ([System.IO.Path]::GetRelativePath($root, $dossierPath) -notmatch '^\.\.(?:[\\/]|$)' -and
    -not [System.IO.Path]::IsPathRooted([System.IO.Path]::GetRelativePath($root, $dossierPath))) {
    throw 'Keep the dossier outside the staged checkout.'
}

if ($RequireReportingOrigin) { . (Join-Path $PSScriptRoot 'reporting-origin.ps1') }

function Invoke-Receipt([string]$Mode) {
    $entryPoint = Join-Path $PSScriptRoot 'SelectionEvidenceMain.java'
    & $Java -cp $kit $entryPoint $Mode $dossierPath
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

if ($Verify) {
    if ($RequireReportingOrigin -and (!$Module -or !$Selector -or !$RunId)) {
        throw 'GOV-EVIDENCE-REPORTING-ORIGIN: Provide the expected module, selector and runId.'
    }
    $expected = @{ module = $Module; selector = $Selector; runId = $RunId }
    if ($Module -or $Selector -or $RunId) {
        $claimed = Get-Content -LiteralPath (Join-Path $dossierPath 'selection.properties')
        foreach ($field in 'module', 'selector', 'runId') {
            if ($expected[$field] -and $claimed -cnotcontains "$field=$($expected[$field])") {
                throw "GOV-EVIDENCE-EXPECTED: The dossier belongs to a different $field."
            }
        }
    }
    if ($RequireReportingOrigin) {
        $verdict = @(Invoke-Receipt 'verify')
        $launchSource = @($claimed | Where-Object { $_ -clike 'source=*' })
        $execution = Get-Content -LiteralPath (Join-Path $dossierPath 'execution.properties')
        if ($launchSource.Count -ne 1 -or $execution -cnotcontains 'log.path=launch.log') {
            throw 'GOV-EVIDENCE-REPORTING-ORIGIN: The native receipt must bind launch.log and the source.'
        }
        Assert-ReportingOrigin $root (Join-Path $dossierPath 'launch.log') ($launchSource[0].Substring(7)) $Module $Selector $RunId
        $verdict
    } else {
        Invoke-Receipt 'verify'
    }
    exit 0
}

function Get-OwnedPath([string]$Candidate) {
    $relative = [System.IO.Path]::GetRelativePath($root, $Candidate)
    if ($relative -eq '.' -or $relative -match '^\.\.(?:[\\/]|$)' -or [System.IO.Path]::IsPathRooted($relative)) {
        throw "Evidence output is outside the staged checkout: $Candidate"
    }
    $current = $root
    foreach ($part in ($relative -split '[\\/]')) {
        $current = Join-Path $current $part
        if ((Test-Path -LiteralPath $current) -and
            ((Get-Item -LiteralPath $current).Attributes -band [System.IO.FileAttributes]::ReparsePoint)) {
            throw "Evidence output uses a redirected path: $current"
        }
    }
    return $current
}

$explicitReports = $null
if ($ReportDirectory) {
    if ([System.IO.Path]::IsPathRooted($ReportDirectory)) { throw 'ReportDirectory must be project-relative.' }
    $explicitReports = Get-OwnedPath ([System.IO.Path]::GetFullPath($ReportDirectory, $root))
    if (Test-Path -LiteralPath $explicitReports) { throw 'The explicit report directory must be absent before execution.' }
}
if (Test-Path -LiteralPath $dossierPath) { throw 'Use a new dossier directory for every launch.' }
$native = Join-Path $root "$Module/target/surefire-reports"
if (Test-Path -LiteralPath $native) { throw 'Start in a fresh staging checkout with no Surefire output for this module.' }
foreach ($property in $MavenProperties) {
    if ($property -notmatch '^-D[A-Za-z0-9_.-]+=.*$' -or
        $property -match '^-D(test|atf\.evidence\..*|maven\.test\.skip|skipTests|surefire\..*|style\.color)=') {
        throw 'Pass configuration properties only. Selection, Surefire and evidence settings are reserved.'
    }
}
$source = (& git -C $root rev-parse HEAD).Trim()
if ($LASTEXITCODE -ne 0 -or $source -notmatch '^[a-f0-9]{40,64}$') { throw 'A pinned Git checkout is required.' }
$changes = & git -C $root status --porcelain --untracked-files=no
if ($LASTEXITCODE -ne 0 -or $changes) { throw 'Use a staging checkout with committed source inputs.' }

$null = New-Item -ItemType Directory -Path $dossierPath
$null = New-Item -ItemType Directory -Path (Join-Path $dossierPath 'junit'), (Join-Path $dossierPath 'extent')
$id = [Guid]::NewGuid().ToString()
@("runId=$id", "source=$source", "module=$Module", "selector=$Selector") |
    Set-Content -LiteralPath (Join-Path $dossierPath 'selection.properties') -Encoding utf8NoBOM
$log = Join-Path $dossierPath 'launch.log'
"ATF evidence launch $id" | Set-Content -LiteralPath $log -Encoding utf8NoBOM
$originProperties = @()
$previousJavaOptions = $env:JDK_JAVA_OPTIONS
if ($RequireReportingOrigin) {
    $originDirectory = Join-Path $dossierPath 'reporting-origin'
    $observer = New-ReportingOriginObserver $originDirectory $Java
    $originProperties = @("-Datf.evidence.reportingOrigin=$originDirectory",
        "-Datf.evidence.module=$Module", "-Datf.evidence.selector=$Selector")
}
$started = [DateTime]::UtcNow

Push-Location $root
try {
    if ($RequireReportingOrigin) {
        $agentOption = '"-javaagent:' + $observer + '"'
        $env:JDK_JAVA_OPTIONS = "$previousJavaOptions $agentOption".Trim()
    }
    & $Maven -B -ntp -pl $Module -am '-Dstyle.color=never' "-Dtest=$Selector" '-Dsurefire.failIfNoSpecifiedTests=false' `
        "-Datf.evidence.runId=$id" "-Datf.evidence.source=$source" @MavenProperties @originProperties test *>> $log
    $result = $LASTEXITCODE
} finally {
    if ($RequireReportingOrigin) { $env:JDK_JAVA_OPTIONS = $previousJavaOptions }
    Pop-Location
}

$result | Set-Content -LiteralPath (Join-Path $dossierPath 'exit-code.txt') -Encoding utf8NoBOM
$after = (& git -C $root rev-parse HEAD).Trim()
$changes = & git -C $root status --porcelain --untracked-files=no
if ($LASTEXITCODE -ne 0 -or $after -ne $source -or $changes) { throw 'Staged source changed during the launch.' }

foreach ($xml in Get-ChildItem -LiteralPath $native -File -Filter 'TEST-*.xml') {
    Copy-Item -LiteralPath $xml.FullName -Destination (Join-Path $dossierPath 'junit')
}

$published = [System.Collections.Generic.HashSet[string]]::new([StringComparer]::OrdinalIgnoreCase)
function Copy-Extent([string]$Reported) {
    if (-not [System.IO.Path]::IsPathFullyQualified($Reported)) { throw "Nonabsolute publication path: $Reported" }
    $file = Get-Item -LiteralPath (Get-OwnedPath $Reported)
    if ($file.PSIsContainer -or $file.LastWriteTimeUtc -lt $started.AddSeconds(-1)) {
        throw "Publication is absent or stale: $Reported"
    }
    if (-not $published.Add($file.Name)) { throw "Duplicate Extent publication name: $($file.Name)" }
    Copy-Item -LiteralPath $file.FullName -Destination (Join-Path $dossierPath 'extent')
}

if ($explicitReports) {
    $selectedDirectory = Get-OwnedPath $explicitReports
    Add-Content -LiteralPath $log -Value 'ATF evidence collector: fresh report directory'
    foreach ($file in Get-ChildItem -LiteralPath $selectedDirectory -Filter '*.html' -File -Recurse) {
        Copy-Extent $file.FullName
        Add-Content -LiteralPath $log -Value "Extent report: $($file.FullName)"
    }
} else {
    foreach ($line in Get-Content -LiteralPath $log) {
        if ($line -match '^\s*(?<console>\[ATF\]\s+)?Extent report: (?<report>[^\r\n]+\.html)\s*$') {
            $report = $Matches.report.Trim()
            $normalize = $Matches.ContainsKey('console')
            Copy-Extent $report
            if ($normalize) { Add-Content -LiteralPath $log -Value "Extent report: $report" }
        }
    }
}
if ($RequireReportingOrigin) {
    foreach ($observation in Get-ChildItem -LiteralPath $originDirectory -File -Filter '*.tsv') {
        Get-Content -LiteralPath $observation.FullName | Add-Content -LiteralPath $log
    }
    Assert-ReportingOrigin $root $log $source $Module $Selector $id
}
Invoke-Receipt 'record'
exit 0
