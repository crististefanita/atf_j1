[CmdletBinding(DefaultParameterSetName = 'Stage')]
param(
    [Parameter(Mandatory, ParameterSetName = 'Stage')]
    [Parameter(ParameterSetName = 'Verify')][string]$Selection,
    [Parameter(Mandatory, ParameterSetName = 'Stage')][string]$Dossier,
    [Parameter(Mandatory, ParameterSetName = 'Stage')][string]$Stage,
    [Parameter(ParameterSetName = 'Stage')][switch]$RequireReportingOrigin,
    [Parameter(Mandatory, ParameterSetName = 'Verify')][string]$Verify,
    [Parameter(ParameterSetName = 'Verify')][switch]$PassThru
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'publication-evidence-rules.ps1')
$contracts = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'publication-selections.json') -Raw | ConvertFrom-Json -AsHashtable

if ($PSCmdlet.ParameterSetName -eq 'Verify') {
    $directory = (Resolve-Path -LiteralPath $Verify).Path
    $json = [IO.File]::ReadAllText((Join-Path $directory 'receipt.json'))
    $receipt = ConvertFrom-Json -InputObject $json -AsHashtable
    if ($Selection -and $receipt.selection -cne $Selection) {
        throw "Expected publication selection '$Selection', received '$($receipt.selection)'."
    }
    $contract = $contracts[$receipt.selection]
    Assert-PublicReceiptBinding $json $contract
    $cases = @(Assert-PublicEvidence $directory $receipt $contract)
    if ($PassThru) {
        [pscustomobject]@{
            selection = $receipt.selection
            testedCommit = $receipt.source
            runId = $receipt.runId
            reviewedReceiptSha256 = $contract.reviewedReceiptSha256
            nativeCases = $cases.Count
            caseIdentities = @($cases | ForEach-Object { "$($_.class)#$($_.name)" })
            evidencePhase = 'TEST BODY'
            evidenceStep = if ($contract.journey) { $contract.journey.step } else { 'Component assertions' }
        }
    } else {
        Write-Output "Verified $($receipt.selection) $($receipt.runId)"
    }
    return
}

$contract = $contracts[$Selection]
if (!$contract) { throw "Unknown publication selection: $Selection" }
$directory = (Resolve-Path -LiteralPath $Dossier).Path
$destination = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Stage)
if (Test-Path -LiteralPath $destination) { throw 'Use an absent staging destination.' }
$pwsh = (Get-Process -Id $PID).Path
& $pwsh -NoProfile -File (Join-Path $PSScriptRoot 'selection-evidence.ps1') -Verify -Dossier $directory
if ($LASTEXITCODE -ne 0) { throw 'The original selection is not qualified.' }

$execution = ConvertFrom-StringData -StringData ((Get-Content -LiteralPath (Join-Path $directory 'execution.properties') | Where-Object { $_ -match '^[\w.]+=' }) -join [Environment]::NewLine)
Assert-SelectionIdentity $execution $contract
& git -C (Join-Path $PSScriptRoot '../..') cat-file -e ($execution.source + '^{commit}')
if ($LASTEXITCODE -ne 0) { throw 'The tested revision must exist in the source repository.' }
$native = @(Get-ChildItem -LiteralPath (Join-Path $directory 'junit') -File)
if ($native.Count -ne 1) { throw 'The selected class must have exactly one native report.' }
$xmlBytes = [IO.File]::ReadAllBytes($native[0].FullName)
Assert-Digest $xmlBytes $execution['junit.0.sha256'] 'original Surefire XML'
$observations = @(Read-NativeEvidence $xmlBytes $contract -RawExecution $execution)
$xml = New-PublicNativeEvidence $observations
$artifacts = [ordered]@{'junit.xml' = $xml}
$reportRecords = @()
$files = @(Get-ChildItem -LiteralPath (Join-Path $directory 'extent') -File | Sort-Object Name)
if ($files.Count -ne $contract.views) { throw 'Unexpected number of Extent views for the selection.' }
for ($index = 0; $index -lt $files.Count; $index++) {
    $bytes = [IO.File]::ReadAllBytes($files[$index].FullName)
    $hash = $execution["extent.$index.sha256"]
    Assert-Digest $bytes $hash 'original Extent'
    $view = "extent-$($index + 1).html"
    $observed = Assert-ExtentEvidence $bytes $contract $observations
    $artifacts[$view] = $bytes
    $reportRecords += [ordered]@{ path = $view; sha256 = $hash; screenshots = $observed }
}

$includeOrigin = $RequireReportingOrigin -or $contract.requireReportingOrigin
$receipt = [ordered]@{
    schema = 1
    selection = $Selection
    source = $execution.source
    runId = $execution.runId
    module = $execution.module
    selector = $execution.selector
    scope = $contract.scope
    environment = $contract.environment
    browser = $contract.browser
    reproduction = Get-EvidenceCommand $contract -WithReportingOrigin:$includeOrigin
    native = [ordered]@{
        path = 'junit.xml'; originalSha256 = $execution['junit.0.sha256']
        sha256 = Get-Sha256 $xml; cases = $observations.Count
    }
    extent = $reportRecords
    launchLogSha256 = $execution['log.sha256']
}

if ($includeOrigin) {
    if ($execution['log.path'] -cne 'launch.log') { throw 'The native receipt must bind launch.log for Reporting origin.' }
    . (Join-Path $PSScriptRoot 'reporting-origin.ps1')
    $receipt.reportingOrigin = Assert-ReportingOrigin (Join-Path $PSScriptRoot '../..') (Join-Path $directory 'launch.log') `
        $execution.source $execution.module $execution.selector $execution.runId -PublicProjection
}

# Only a fully verified staging directory becomes available for publication.
$parent = Split-Path -Parent $destination
[IO.Directory]::CreateDirectory($parent) | Out-Null
$temporary = Join-Path $parent ('.evidence-' + [guid]::NewGuid())
[IO.Directory]::CreateDirectory($temporary) | Out-Null
try {
    foreach ($entry in $artifacts.GetEnumerator()) {
        [IO.File]::WriteAllBytes((Join-Path $temporary $entry.Key), $entry.Value)
    }
    $json = (ConvertTo-Json -InputObject $receipt -Depth 6) + "`n"
    [IO.File]::WriteAllText((Join-Path $temporary 'receipt.json'), $json)
    $null = Assert-PublicEvidence $temporary $receipt $contract
    [IO.Directory]::Move($temporary, $destination)
    Write-Output "Staged receipt SHA-256 for review: $(Get-PublicReceiptDigest $json)"
} finally {
    # These are the only paths the temporary directory owns.
    if ([IO.Directory]::Exists($temporary)) {
        foreach ($name in @($artifacts.Keys) + 'receipt.json') {
            [IO.File]::Delete((Join-Path $temporary $name))
        }
        [IO.Directory]::Delete($temporary)
    }
}
