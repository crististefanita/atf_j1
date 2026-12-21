function Get-Sha256([byte[]]$Bytes) {
    [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($Bytes)).ToLowerInvariant()
}

function Assert-Digest([byte[]]$Bytes, [string]$Expected, [string]$Label) {
    if ($Expected -cnotmatch '^[a-f0-9]{64}$' -or (Get-Sha256 $Bytes) -cne $Expected) {
        throw "SHA-256 differs for $Label."
    }
}

function Get-PublicReceiptDigest([string]$Json) {
    Get-Sha256 ([Text.Encoding]::UTF8.GetBytes($Json.Replace("`r`n", "`n")))
}

function Assert-PublicReceiptBinding([string]$Json, $Contract) {
    if (!$Contract -or (Get-PublicReceiptDigest $Json) -cne $Contract.reviewedReceiptSha256) {
        throw 'Public receipt differs from the Git-reviewed publication binding.'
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
            ($Contract.journey -and $name -cne $Contract.journey.nativeCase) -or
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

function Get-ExtentTestBody([string]$CaseHtml) {
    $phases = [regex]::Matches($CaseHtml, '(?is)<a class="node "[^>]*><span>(SETUP|TEST BODY|TEARDOWN)</span></a>')
    $bodies = @($phases | Where-Object { $_.Groups[1].Value -ceq 'TEST BODY' })
    if ($bodies.Count -ne 1) { throw 'The case must identify one TEST BODY.' }
    $start = $bodies[0].Index + $bodies[0].Length
    $next = $phases | Where-Object { $_.Index -ge $start } | Select-Object -First 1
    $end = if ($next) { $next.Index } else { $CaseHtml.Length }
    $CaseHtml.Substring($start, $end - $start)
}

function Get-ExtentText([string]$Html) {
    [Net.WebUtility]::HtmlDecode([regex]::Replace($Html, '<[^>]+>', '')).Trim()
}

function Get-ExtentNodes([string]$Html) {
    [regex]::Matches($Html, '(?is)<div class="card-header">\s*<div class="card-toolbar node-info">(?:(?!<div class="card-header">).)*?<span class="badge ([a-z]+)-bg log [^"]*">[^<]+</span>(?:(?!<div class="card-header">).)*?<a class="node " id="\d+"><span>(.*?)</span>') |
        ForEach-Object {
            [pscustomobject]@{
                title = Get-ExtentText $_.Groups[2].Value
                status = $_.Groups[1].Value
                index = $_.Index
            }
        }
}

function Read-ExtentValidationRows([string]$Html) {
    $tables = [regex]::Matches($Html, '(?is)<table class="helm-evidence-table helm-validation-table">\s*<thead>\s*<tr>\s*<th>ASSERTION</th>\s*<th>EXPECTED</th>\s*<th>ACTUAL</th>\s*<th>RESULT</th>\s*</tr>\s*</thead>\s*<tbody>(.*?)</tbody>\s*</table>')
    if (!$tables.Count) { throw 'Missing evaluated EXPECTED/ACTUAL rows in this evidence node.' }
    foreach ($table in $tables) {
        $rows = [regex]::Matches($table.Groups[1].Value, '(?is)<tr\b[^>]*>(.*?)</tr>')
        if (!$rows.Count) { throw 'Missing evaluated EXPECTED/ACTUAL rows in this evidence node.' }
        foreach ($row in $rows) {
            $cells = @([regex]::Matches($row.Groups[1].Value, '(?is)<td\b[^>]*>(.*?)</td>') |
                ForEach-Object { Get-ExtentText $_.Groups[1].Value })
            if ($cells.Count -ne 4 -or !$cells[0] -or $cells[3] -cne '✅') {
                throw 'Expected a named, passing EXPECTED/ACTUAL row in this evidence node.'
            }
            [pscustomobject]@{ name = $cells[0]; expected = $cells[1]; actual = $cells[2] }
        }
    }
}

function Assert-ComponentCaseContext([string]$TestBody, [string]$Title) {
    $observations = [regex]::Matches($TestBody, '(?is)<details\b[^>]*\bclass="[^"]*\batf-observation-evidence\b[^"]*"[^>]*>\s*<summary\b[^>]*>(.*?)</summary>(.*?)</details>')
    $qualified = @($observations | Where-Object {
        (Get-ExtentText $_.Groups[1].Value) -ceq $Title -and
        $_.Groups[2].Value -match '(?is)<td\b[^>]*>\s*(?!<)[^<>]+'
    })
    if ($qualified.Count -ne 1) { throw "Expected one populated $Title disclosure in this component TEST BODY." }
}

function Assert-JourneyCase([string]$Html, $Journey, $Cases) {
    $nodes = @(Get-ExtentNodes $Html)
    if ($Cases.Count -ne 1 -or $Cases[0].name -cne $Journey.nativeCase -or !$nodes.Count -or
        $nodes[0].title -cne $Journey.scenario -or $nodes[0].status -cne 'pass') {
        throw 'Extent journey case identity or verdict differs from the native case.'
    }
    if ($Journey.launchMethod) {
        $identity = @($nodes | Where-Object title -CEQ 'JUnit launch identity')
        $qualified = @($nodes | Where-Object title -CEQ 'TEST BODY')
        if ($identity.Count -ne 1 -or $qualified.Count -ne 1 -or $identity[0].index -ge $qualified[0].index) {
            throw 'Missing Extent JUnit launch identity before TEST BODY.'
        }
        $start = $identity[0].index
        $end = ($nodes | Where-Object index -GT $start | Select-Object -First 1).index
        $stamp = $Html.Substring($start, $end - $start)
        $selected = $Cases[0].class + '#' + $Journey.launchMethod
        $values = [regex]::Matches($stamp, '(?is)<tr>\s*<td\b[^>]*>\s*SELECTED TEST #1\s*</td>\s*<td\b[^>]*>(.*?)</td>\s*</tr>')
        if ($values.Count -ne 1 -or (Get-ExtentText $values[0].Groups[1].Value) -cne $selected) {
            throw 'Extent JUnit launch identity differs from the native case.'
        }
    }
    $phase = Get-ExtentTestBody $Html
    $steps = @(Get-ExtentNodes $phase)
    $evidence = @(for ($index = 1; $index -lt $steps.Count; $index++) {
        $node = $steps[$index]
        if ($node.title -ceq $Journey.assertionNode -and $node.status -ceq 'pass' -and
            $steps[$index - 1].title -ceq $Journey.step -and $steps[$index - 1].status -ceq 'pass') {
            $end = if ($index + 1 -lt $steps.Count) { $steps[$index + 1].index } else { $phase.Length }
            $phase.Substring($node.index, $end - $node.index)
        }
    })
    if ($evidence.Count -ne 1) { throw 'Expected the qualified Extent step and assertion node in this TEST BODY.' }
    $rows = @(Read-ExtentValidationRows $evidence[0])
    foreach ($check in $Journey.checks) {
        $matching = @($rows | Where-Object { $_.name -ceq $check.name -and $_.expected -ceq $check.expected })
        if (!$matching.Count -or @($matching | Where-Object actual -CNotMatch $check.actualPattern).Count) {
            throw "Required evaluated assertion differs in TEST BODY: $($check.name)."
        }
    }
    $capture = '(?i)<a\s[^>]*\bdata-atf-screenshot="base64"[^>]*>'
    if ([regex]::Matches($evidence[0], $capture).Count -ne $Journey.captures -or
        [regex]::Matches($Html, $capture).Count -ne [regex]::Matches($phase, $capture).Count) {
        throw 'Qualified Extent capture must remain in its original TEST BODY assertion node.'
    }
}

function Assert-ExtentEvidence([byte[]]$Bytes, $Contract, $Cases) {
    $html = [Text.UTF8Encoding]::new($false, $true).GetString($Bytes)
    if (!$html.Contains('data-atf-inline="spark-style.css"')) { throw 'Expected an original Extent Spark report.' }
    $markup = [regex]::Replace($html, '(?is)<(?:script|style)\b[^>]*>.*?</(?:script|style)>', '')
    $body = [Net.WebUtility]::HtmlDecode($markup)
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
    if ($Contract.journey) { Assert-JourneyCase $markup $Contract.journey $Cases }
    if ($Contract.component) {
        $nodes = @(Get-ExtentNodes $markup)
        $scenarios = @($nodes | Where-Object { $_.title -notin 'TEST BODY','SETUP','TEARDOWN','Component assertions',$Contract.auditContext })
        $assertions = @($nodes | Where-Object title -CEQ 'Component assertions')
        if ($scenarios.Count -ne $Cases.Count -or $assertions.Count -ne $Cases.Count) {
            throw 'Extent component invocation or assertion inventory differs.'
        }
        for ($caseIndex = 0; $caseIndex -lt $Cases.Count; $caseIndex++) {
            $name = $Cases[$caseIndex].name
            $title = $scenarios[$caseIndex].title
            if ($name -match '\[(\d+)\]$') {
                $variant = $Matches[1] -as [int]
                $expected = if ($Contract.variantTitles) { $Contract.variantTitles[$variant - 1] } else { "[$variant] " }
                $matchesTitle = $expected -and $title.StartsWith($expected, [StringComparison]::Ordinal)
            } else {
                $expectedTitle = if ($Contract.auditContext) { $name } else { ($name -creplace '\(.*$', '') + '()' }
                $matchesTitle = $expectedTitle -ceq $title
            }
            if (!$matchesTitle -or $scenarios[$caseIndex].status -cne 'pass') {
                throw "Extent invocation identity or verdict differs at position $($caseIndex + 1)."
            }
            if ($Contract.auditContext) {
                $start = $scenarios[$caseIndex].Index
                $end = if ($caseIndex + 1 -lt $scenarios.Count) { $scenarios[$caseIndex + 1].Index } else { $markup.Length }
                $testBody = Get-ExtentTestBody ($markup.Substring($start, $end - $start))
                $phaseNodes = @(Get-ExtentNodes $testBody)
                $comparison = @($phaseNodes | Where-Object title -CEQ 'Component assertions')
                if ($comparison.Count -ne 1 -or $comparison[0].status -cne 'pass') {
                    throw 'Expected one passing Component assertions node in this TEST BODY.'
                }
                $start = $comparison[0].index
                $next = $phaseNodes | Where-Object index -GT $start | Select-Object -First 1
                $end = if ($next) { $next.index } else { $testBody.Length }
                $null = Read-ExtentValidationRows ($testBody.Substring($start, $end - $start))
                Assert-ComponentCaseContext $testBody $Contract.auditContext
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

function Get-EvidenceCommand($Contract, [switch]$WithReportingOrigin) {
    $origin = if ($WithReportingOrigin -or $Contract.requireReportingOrigin) { ' -RequireReportingOrigin' } else { '' }
    "./atf-tests/tools/selection-evidence.ps1$origin -Module $($Contract.module) -Selector '$($Contract.selector)' -Dossier ../evidence-run -ReportDirectory '$($Contract.reportDirectory)' -MavenProperties '$($Contract.property)'"
}

function Assert-PublicEvidenceInventory([string]$Index, [string[]]$Directories, [string[]]$Reviewed) {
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
    if (@(Compare-Object @($Directories) @($Reviewed) -CaseSensitive).Count) {
        throw 'The reviewed selection catalog and public dossiers differ.'
    }
}

function Assert-PublicReportingOrigin($Receipt, $Contract) {
    if (!$Receipt.Contains('reportingOrigin')) {
        if ($Contract.requireReportingOrigin) { throw 'The public receipt requires an observed Reporting origin.' }
        return
    }
    $origin = $Receipt.reportingOrigin
    $keys = @('class', 'codeSource', 'coordinate', 'jarSha256', 'module', 'selector', 'source', 'runId', 'launchLogSha256')
    $coordinate = [regex]::Match([string]$origin.coordinate, '^atf\.api:atf-reporting:(?<version>[A-Za-z0-9][A-Za-z0-9._-]*)$')
    $jarName = 'atf-reporting-' + $coordinate.Groups['version'].Value + '.jar'
    if ($origin -isnot [System.Collections.IDictionary] -or
        @(Compare-Object @($origin.Keys) $keys -CaseSensitive).Count -or
        $origin.class -cne 'atf.reporting.extent.session.ExtentReportSession' -or
        !$coordinate.Success -or
        $origin.codeSource -cne $jarName -or
        $origin.jarSha256 -cnotmatch '^[a-f0-9]{64}$') {
        throw 'Public Reporting origin must identify the observed class and a portable JAR name and digest.'
    }
    foreach ($field in 'module', 'selector', 'source', 'runId', 'launchLogSha256') {
        if ($origin[$field] -cne $Receipt[$field]) {
            throw "Public Reporting origin belongs to a different $field."
        }
    }
}

function Assert-PublicEvidence([string]$Directory, $Receipt, $Contract) {
    Assert-SelectionIdentity $Receipt $Contract
    Assert-PublicReportingOrigin $Receipt $Contract
    if ($Receipt.schema -ne 1 -or $Receipt.scope -cne $Contract.scope -or
        $Receipt.environment -cne $Contract.environment -or $Receipt.browser -cne $Contract.browser -or
        $Receipt.reproduction -cne (Get-EvidenceCommand $Contract -WithReportingOrigin:($Receipt.Contains('reportingOrigin'))) -or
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
    $caseInventory
}
