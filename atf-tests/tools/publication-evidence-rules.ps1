function Get-Sha256([byte[]]$Bytes) {
    [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($Bytes)).ToLowerInvariant()
}

function Assert-Digest([byte[]]$Bytes, [string]$Expected, [string]$Label) {
    if ($Expected -cnotmatch '^[a-f0-9]{64}$' -or (Get-Sha256 $Bytes) -cne $Expected) {
        throw "SHA-256 differs for $Label."
    }
}

function Assert-SelectionIdentity($Evidence, $Contract) {
    if (!$Contract -or $Evidence.module -cne $Contract.module -or $Evidence.selector -cne $Contract.selector -or
        $Evidence.runId -cnotmatch '^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$' -or
        $Evidence.source -cnotmatch '^[0-9a-f]{40}$') {
        throw 'The selection, consumer or launch identity differs from the publication contract.'
    }
}

function Read-NativeEvidence([byte[]]$Bytes, $Contract, $RawExecution) {
    $document = [xml]::new()
    $settings = [Xml.XmlReaderSettings]::new()
    $settings.DtdProcessing = [Xml.DtdProcessing]::Prohibit
    $stream = [IO.MemoryStream]::new($Bytes)
    $reader = [Xml.XmlReader]::Create($stream, $settings)
    try { $document.Load($reader) } finally { $reader.Dispose(); $stream.Dispose() }
    $suite = $document.DocumentElement
    $class, $method = $Contract.selector.Split('#', 2)
    $cases = @($suite.SelectNodes('testcase'))
    if ($suite.LocalName -cne 'testsuite' -or $suite.GetAttribute('name') -cne $class -or
        $cases.Count -ne $Contract.cases -or $suite.GetAttribute('tests') -cne [string]$cases.Count) {
        throw 'Native selection identity or invocation count differs.'
    }
    foreach ($counter in 'errors', 'failures', 'skipped') {
        if ($suite.GetAttribute($counter) -cne '0') { throw "Nonzero native $counter." }
    }

    if ($RawExecution) {
        foreach ($stamp in @(
            @{ name = 'atf.evidence.runId'; value = $RawExecution.runId },
            @{ name = 'atf.evidence.source'; value = $RawExecution.source },
            @{ name = 'test'; value = $RawExecution.selector }
        )) {
            $found = @($suite.SelectNodes("properties/property[@name='$($stamp.name)']"))
            if ($found.Count -ne 1 -or $found[0].GetAttribute('value') -cne $stamp.value) {
                throw "Native stamp differs: $($stamp.name)."
            }
        }
    } elseif ($suite.Attributes.Count -ne 5 -or $suite.SelectNodes('*').Count -ne $cases.Count) {
        throw 'Public native evidence must contain only the selected case identities and verdicts.'
    }

    $names = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
    foreach ($case in $cases) {
        $name = $case.GetAttribute('name')
        if ($case.GetAttribute('classname') -cne $class -or !$names.Add($name) -or
            $name -cnotmatch '^[A-Za-z_$][\w$]*(?:\([A-Za-z0-9$._, \[\]]*\))?(?:\[\d+\])?$' -or
            ($method -and $name -cnotmatch ('^' + [regex]::Escape($method) + '(?:[\[(]|$)')) -or
            $case.SelectSingleNode('failure|error|skipped')) {
            throw 'Unexpected, duplicated or nonpassing native case.'
        }
        if (!$RawExecution -and ($case.Attributes.Count -ne 2 -or $case.HasChildNodes)) {
            throw 'Public native evidence contains unapproved metadata.'
        }
        [pscustomobject]@{ class = $class; name = $name }
    }
}

function New-PublicNativeEvidence($Cases) {
    $document = [xml]::new()
    $suite = $document.CreateElement('testsuite')
    $null = $document.AppendChild($suite)
    $suite.SetAttribute('name', $Cases[0].class)
    $suite.SetAttribute('tests', [string]$Cases.Count)
    foreach ($counter in 'errors', 'failures', 'skipped') { $suite.SetAttribute($counter, '0') }
    foreach ($case in $Cases) {
        $item = $document.CreateElement('testcase')
        $item.SetAttribute('classname', $case.class)
        $item.SetAttribute('name', $case.name)
        $null = $suite.AppendChild($item)
    }
    ,([Text.Encoding]::UTF8.GetBytes($document.OuterXml + [char]10))
}

function Assert-ComponentCaseContext([string]$CaseHtml, [string]$Title) {
    $phases = [regex]::Matches($CaseHtml, '(?is)<a class="node "[^>]*><span>(TEST BODY|TEARDOWN)</span></a>')
    $bodies = @($phases | Where-Object { $_.Groups[1].Value -ceq 'TEST BODY' })
    if ($bodies.Count -ne 1) { throw 'Component evidence must identify one TEST BODY.' }
    $start = $bodies[0].Index
    $teardown = $phases | Where-Object { $_.Index -gt $start -and $_.Groups[1].Value -ceq 'TEARDOWN' } | Select-Object -First 1
    $end = if ($teardown) { $teardown.Index } else { $CaseHtml.Length }
    $body = $CaseHtml.Substring($start, $end - $start)
    $observations = [regex]::Matches($body, '(?is)<details\b[^>]*\bclass="[^"]*\batf-observation-evidence\b[^"]*"[^>]*>\s*<summary\b[^>]*>(.*?)</summary>(.*?)</details>')
    $qualified = @($observations | Where-Object {
        ([regex]::Replace($_.Groups[1].Value, '<[^>]+>', '').Trim()) -ceq $Title -and
        $_.Groups[2].Value -match '(?is)<td\b[^>]*>\s*(?!<)[^<>]+'
    })
    if ($qualified.Count -ne 1) { throw "Expected one populated $Title disclosure in this component TEST BODY." }
}

function Assert-ExtentEvidence([byte[]]$Bytes, $Contract, $Cases) {
    $html = [Text.UTF8Encoding]::new($false, $true).GetString($Bytes)
    if (!$html.Contains('data-atf-inline="spark-style.css"')) { throw 'Expected an original Extent Spark report.' }
    $body = [regex]::Replace($html, '(?is)<(?:script|style)\b[^>]*>.*?</(?:script|style)>', '')
    $body = [Net.WebUtility]::HtmlDecode($body)
    $roots = [regex]::Matches($body, '(?is)<li class="test-item"\s+status="([^"]+)"\s+test-id="[^"]+"[^>]*>\s*<div class="test-detail">\s*<p class="name">([^<]+)</p>')
    if ($roots.Count -ne 1 -or $roots[0].Groups[1].Value -cne 'pass' -or $roots[0].Groups[2].Value -cne $Contract.reportRoot) {
        throw 'Extent consumer, scope or root verdict differs.'
    }
    foreach ($marker in $Contract.markers) {
        if (!$body.Contains($marker)) { throw "Missing Extent evidence: $marker" }
    }
    # Inspect resource tags without interpreting markup inside inline JavaScript or CSS.
    $resourceTags = [regex]::Replace($html, '(?is)(<(?:script|style)\b[^>]*>).*?</(?:script|style)>', '$1')
    $sources = [regex]::Matches($resourceTags, '(?is)<(?:img|script|link|source|iframe|video|audio|object|embed)\b[^>]*?\s(?:src|href|data)\s*=\s*(["''])(.*?)\1')
    foreach ($source in $sources) {
        if ($source.Groups[2].Value -notmatch '^data:(?:image|font)/') { throw 'Extent contains an external or missing companion resource.' }
    }
    if ($body -match '(?i)\b(?:[a-z]:[\\/]+(?:Users|work)[\\/]|file:/|Bearer\s+[a-z0-9._+/=-]{12,}|Basic\s+[a-z0-9+/=]{12,}|[\w.%+-]+@(?:gmail|outlook|yahoo|hotmail)\.)') {
        throw 'Extent contains unredacted private metadata.'
    }
    if ($Contract.component) {
        $nodes = [regex]::Matches($body, '(?is)<div class="card-header">\s*<div class="card-toolbar node-info">.*?<span class="badge ([a-z]+)-bg log [^"]*">[^<]+</span>.*?<a class="node " id="\d+"><span>(.*?)</span>')
        $scenarios = @($nodes | Where-Object { $_.Groups[2].Value -notin 'TEST BODY','SETUP','TEARDOWN','Component assertions',$Contract.auditContext })
        $assertions = @($nodes | Where-Object { $_.Groups[2].Value -ceq 'Component assertions' })
        if ($scenarios.Count -ne $Cases.Count -or $assertions.Count -ne $Cases.Count) {
            throw 'Extent component invocation or assertion inventory differs.'
        }
        for ($caseIndex = 0; $caseIndex -lt $Cases.Count; $caseIndex++) {
            $name = $Cases[$caseIndex].name
            $title = $scenarios[$caseIndex].Groups[2].Value
            if ($name -match '\[(\d+)\]$') {
                $variant = $Matches[1] -as [int]
                $expected = if ($Contract.variantTitles) { $Contract.variantTitles[$variant - 1] } else { "[$variant] " }
                $matchesTitle = $expected -and $title.StartsWith($expected, [StringComparison]::Ordinal)
            } else {
                $expectedTitle = if ($Contract.auditContext) { $name } else { ($name -creplace '\(.*$', '') + '()' }
                $matchesTitle = $expectedTitle -ceq $title
            }
            if (!$matchesTitle -or $scenarios[$caseIndex].Groups[1].Value -cne 'pass') {
                throw "Extent invocation identity or verdict differs at position $($caseIndex + 1)."
            }
            if ($Contract.auditContext) {
                $start = $scenarios[$caseIndex].Index
                $end = if ($caseIndex + 1 -lt $scenarios.Count) { $scenarios[$caseIndex + 1].Index } else {$body.Length}
                Assert-ComponentCaseContext ($body.Substring($start, $end - $start)) $Contract.auditContext
            }
        }
    }

    $anchors = [regex]::Matches($body, '(?i)<a\s[^>]*\bdata-atf-screenshot(?:="base64"|-ref="[^"]+")[^>]*>')
    $linkedImages = @{}
    $captureLinks = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
    foreach ($anchor in $anchors) {
        $payload = [regex]::Match($anchor.Value, '\bhref="data:image/(png|jpeg);base64,([A-Za-z0-9+/=]+)"')
        if (!$payload.Success) { continue }
        $bytes = [Convert]::FromBase64String($payload.Groups[2].Value)
        $signature = [Convert]::ToHexString($bytes, 0, [Math]::Min(8, $bytes.Length))
        if ($bytes.Length -lt 24 -or
            ($payload.Groups[1].Value -eq 'png' -and $signature -ne '89504E470D0A1A0A') -or
            ($payload.Groups[1].Value -eq 'jpeg' -and !$signature.StartsWith('FFD8FF'))) {
            throw 'Extent screenshot bytes are invalid.'
        }
        $null = $captureLinks.Add((Get-Sha256 $bytes))
        if ($anchor.Value -match '\bid="atf-screenshot-([^"]+)"') { $linkedImages[$Matches[1]] = $true }
    }
    foreach ($anchor in $anchors) {
        if ($anchor.Value -match '\bhref="data:image/(png|jpeg);base64,[A-Za-z0-9+/=]+"') { continue }
        if ($anchor.Value -notmatch '\bdata-atf-screenshot-ref="([^"]+)"' -or !$linkedImages[$Matches[1]]) {
            throw 'Extent references a missing or foreign screenshot outside its inline evidence.'
        }
    }
    if ($captureLinks.Count -lt $Contract.minimumCaptures) { throw 'Required Extent screenshots are missing or detached.' }
    $captureLinks.Count
}

function Get-EvidenceCommand($Contract) {
    "./atf-tests/tools/selection-evidence.ps1 -Module $($Contract.module) -Selector '$($Contract.selector)' -Dossier ../evidence-run -ReportDirectory '$($Contract.reportDirectory)' -MavenProperties '$($Contract.property)'"
}

function Assert-PublicEvidenceInventory([string]$Index, [string[]]$Directories) {
    $pattern = '(?m)^\|[^\r\n]*\]\((?<selection>[a-z0-9]+(?:-[a-z0-9]+)*)/receipt\.json\)[ \t]*\|[ \t]*\r?$'
    $indexed = @([regex]::Matches($Index, $pattern) | ForEach-Object { $_.Groups['selection'].Value })
    if (!$indexed.Count) { throw 'The public index has no dossier receipt links.' }
    $differences = @(Compare-Object -ReferenceObject $indexed -DifferenceObject $Directories -CaseSensitive)
    if ($differences.Count) {
        $findings = foreach ($difference in $differences) {
            $name = $difference.InputObject
            if ($difference.SideIndicator -ceq '=>') { "Unindexed dossier: $name." }
            elseif ($name -cin $Directories) { "Repeated receipt link: $name." }
            else { "Missing dossier: $name." }
        }
        throw ($findings -join ' ')
    }
}

function Assert-PublicEvidence([string]$Directory, $Receipt, $Contract) {
    Assert-SelectionIdentity $Receipt $Contract
    if ($Receipt.schema -ne 1 -or $Receipt.scope -cne $Contract.scope -or
        $Receipt.environment -cne $Contract.environment -or $Receipt.browser -cne $Contract.browser -or
        $Receipt.reproduction -cne (Get-EvidenceCommand $Contract) -or
        $Receipt.native.path -cne 'junit.xml' -or $Receipt.native.cases -ne $Contract.cases -or
        $Receipt.native.originalSha256 -cnotmatch '^[a-f0-9]{64}$' -or $Receipt.launchLogSha256 -cnotmatch '^[a-f0-9]{64}$' -or
        @($Receipt.extent).Count -ne $Contract.views) {
        throw 'Public receipt differs from the selection contract.'
    }
    $expectedFiles = @('receipt.json', 'junit.xml') + @(1..$Contract.views | ForEach-Object { "extent-$_.html" })
    $files = @(Get-ChildItem -LiteralPath $Directory -Force)
    if (@(Compare-Object $expectedFiles @($files.Name) -CaseSensitive).Count -or
        @($files | Where-Object { $_.PSIsContainer -or ($_.Attributes -band [IO.FileAttributes]::ReparsePoint) }).Count) {
        throw 'Public evidence is missing files, or has unexpected or redirected paths.'
    }
    $xml = [IO.File]::ReadAllBytes((Join-Path $Directory 'junit.xml'))
    Assert-Digest $xml $Receipt.native.sha256 'public native result'
    $caseInventory = @(Read-NativeEvidence $xml $Contract)
    for ($index = 0; $index -lt $Receipt.extent.Count; $index++) {
        $record = $Receipt.extent[$index]
        if ($record.path -cne "extent-$($index + 1).html") { throw 'Unexpected Extent path in public receipt.' }
        $bytes = [IO.File]::ReadAllBytes((Join-Path $Directory $record.path))
        Assert-Digest $bytes $record.sha256 'public Extent'
        if ((Assert-ExtentEvidence $bytes $Contract $caseInventory) -ne $record.screenshots) {
            throw 'Screenshot inventory differs from the publication receipt.'
        }
    }
}
