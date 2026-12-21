function New-ReportingOriginObserver([string]$Directory, [string]$Java) {
    $launcher = (Get-Command $Java -CommandType Application).Source
    $bin = Split-Path -Parent $launcher
    $suffix = if ($IsWindows) { '.exe' } else { '' }
    $javac = Join-Path $bin "javac$suffix"
    $jar = Join-Path $bin "jar$suffix"
    if (!(Test-Path -LiteralPath $javac) -or !(Test-Path -LiteralPath $jar)) {
        throw 'GOV-EVIDENCE-REPORTING-ORIGIN: Use a JDK with javac and jar.'
    }
    $classes = Join-Path $Directory 'classes'
    $manifest = Join-Path $Directory 'manifest.mf'
    $observer = Join-Path $Directory 'observer.jar'
    $null = New-Item -ItemType Directory -Path $Directory,$classes
    @('Manifest-Version: 1.0', 'Premain-Class: ReportingOriginObserver', '') |
        Set-Content -LiteralPath $manifest -Encoding ascii
    & $javac -encoding UTF-8 -d $classes (Join-Path $PSScriptRoot 'ReportingOriginObserver.java') | Out-Host
    if ($LASTEXITCODE -ne 0) { throw 'GOV-EVIDENCE-REPORTING-ORIGIN: Cannot compile the observer.' }
    & $jar --create --file $observer --manifest $manifest -C $classes . | Out-Host
    if ($LASTEXITCODE -ne 0) { throw 'GOV-EVIDENCE-REPORTING-ORIGIN: Cannot package the observer.' }
    $observer
}

function Assert-ReportingOrigin([string]$Root, [string]$Log, [string]$Source,
                                [string]$Module, [string]$Selector, [string]$RunId, [switch]$PublicProjection) {
    $bytes = [IO.File]::ReadAllBytes($Log)
    $observations = @(([Text.Encoding]::UTF8.GetString($bytes) -split '\r?\n') |
        Where-Object { $_ -clike "ATF-REPORTING-ORIGIN`t*" })
    if ($observations.Count -ne 1 -or $Source -cnotmatch '^[0-9a-f]{40,64}$') {
        throw 'GOV-EVIDENCE-REPORTING-ORIGIN: The receipt needs one observed JVM origin and a pinned source.'
    }
    $fields = $observations[0] -split "`t"
    if ($fields.Count -ne 10 -or $fields[1] -cne $RunId -or $fields[2] -cne $Source -or
        $fields[3] -cne $Module -or $fields[4] -cne $Selector -or $fields[5] -notmatch '^[1-9][0-9]*$' -or
        $fields[6] -cne 'atf.reporting.extent.session.ExtentReportSession' -or
        $fields[7] -cnotmatch '^file:.*\.jar$' -or $fields[8] -cnotmatch '^[0-9a-f]{64}$' -or
        $fields[9] -cnotmatch '^file:') {
        throw 'GOV-EVIDENCE-REPORTING-ORIGIN: The loaded classes do not identify the expected launch.'
    }
    $manifest = & git -C $Root show "${Source}:lib/library-provenance.json"
    if ($LASTEXITCODE -ne 0) { throw 'GOV-EVIDENCE-REPORTING-ORIGIN: Cannot read the tested provenance.' }
    $adopted = ($manifest -join "`n") | ConvertFrom-Json
    if ($adopted.coordinate -cnotmatch '^atf\.api:atf-reporting:.+$' -or $fields[8] -cne $adopted.binarySha256) {
        throw 'GOV-EVIDENCE-REPORTING-ORIGIN: Loaded JAR differs from the Reporting package adopted at the tested source.'
    }
    if ($PublicProjection) {
        return [ordered]@{
            class = $fields[6]
            codeSource = [IO.Path]::GetFileName(([Uri]$fields[7]).LocalPath)
            coordinate = $adopted.coordinate
            jarSha256 = $fields[8]
            module = $fields[3]
            selector = $fields[4]
            source = $fields[2]
            runId = $fields[1]
            launchLogSha256 = [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)).ToLowerInvariant()
        }
    }
    "Verified Reporting origin $($adopted.coordinate) $($fields[8]) in JVM $($fields[5]) for $RunId"
}
