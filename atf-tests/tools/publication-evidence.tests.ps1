$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'publication-evidence-rules.ps1')

function Assert-Refusal([string]$Label, [string]$Reason, [scriptblock]$Operation) {
    try { $null = & $Operation } catch {
        if (!$_.Exception.Message.Contains($Reason)) { throw "$Label failed for unexpected reason: $_" }
        Write-Output "Refused $Label"
        return
    }
    throw "Accepted $Label"
}

$verifier = Join-Path $PSScriptRoot 'publication-evidence.ps1'
$published = Join-Path $PSScriptRoot '../../release/test-evidence'
$shopPublication = Join-Path $published 'shop-component'
$autoexPublication = Join-Path $published 'autoex-purchase'
if ((& $verifier -Verify $shopPublication -PassThru).selection -cne 'shop-component' -or
    (& $verifier -Verify $autoexPublication -Selection 'autoex-purchase' -PassThru).selection -cne 'autoex-purchase') {
    throw 'The original published Shop and AutoEx selections must still verify.'
}
Assert-Refusal 'valid published Shop dossier offered for AutoEx' 'Expected publication selection' {
    & $verifier -Verify $shopPublication -Selection 'autoex-purchase'
}

function Bytes([string]$Text) { ,([Text.Encoding]::UTF8.GetBytes($Text)) }

$shop = @{ module = 'atf-test-practice-shop'; selector = 'atf.shop.CartTest#addsItem'
    reportRoot = 'ShopCartTest'; markers = @('Component assertions', 'Independent comparison')
    cases = 2; views = 1; minimumCaptures = 0 }
$autoex = @{ module = 'atf-test-auto-ex'; selector = 'atf.autoex.CartTest#addsItem'
    reportRoot = 'AutoExCartTest'; markers = @('UI validation', 'Independent comparison')
    cases = 1; views = 1; minimumCaptures = 1 }
$identity = @{ module = $shop.module; selector = $shop.selector
    runId = 'c360efe4-2e8c-4368-a3a1-cad5bd59a392'; source = '0123456789abcdef0123456789abcdef01234567' }
Assert-SelectionIdentity $identity $shop
Assert-Refusal 'other consumer receipt' 'identity differs' { Assert-SelectionIdentity $identity $autoex }

$originReceipt = @{
    module = $identity.module; selector = $identity.selector
    runId = $identity.runId; source = $identity.source; launchLogSha256 = 'a' * 64
    reportingOrigin = @{
        module = $identity.module; selector = $identity.selector
        runId = $identity.runId; source = $identity.source; launchLogSha256 = 'a' * 64
        class = 'atf.reporting.extent.session.ExtentReportSession'
        codeSource = 'atf-reporting-1.0.0-j35.jar'
        coordinate = 'atf.api:atf-reporting:1.0.0-j35'
        jarSha256 = 'b' * 64
    }
}
$requiresOrigin = @{ requireReportingOrigin = $true }
Assert-PublicReportingOrigin $originReceipt $requiresOrigin
Assert-Refusal 'public AutoEx receipt missing Reporting origin' 'requires an observed Reporting origin' {
    $absent = $originReceipt.Clone()
    $absent.Remove('reportingOrigin')
    Assert-PublicReportingOrigin $absent $requiresOrigin
}
Assert-Refusal 'same Reporting JAR from another launch' 'different runId' {
    $foreignOrigin = $originReceipt.Clone()
    $foreignOrigin.reportingOrigin = $originReceipt.reportingOrigin.Clone()
    $foreignOrigin.reportingOrigin.runId = 'c360efe4-2e8c-4368-a3a1-cad5bd59a393'
    Assert-PublicReportingOrigin $foreignOrigin $requiresOrigin
}
Assert-Refusal 'Reporting origin from another native journal' 'different launchLogSha256' {
    $foreignJournal = $originReceipt.Clone()
    $foreignJournal.reportingOrigin = $originReceipt.reportingOrigin.Clone()
    $foreignJournal.reportingOrigin.launchLogSha256 = 'c' * 64
    Assert-PublicReportingOrigin $foreignJournal $requiresOrigin
}
Assert-Refusal 'machine-local CodeSource in a public receipt' 'portable JAR name' {
    $privatePath = $originReceipt.Clone()
    $privatePath.reportingOrigin = $originReceipt.reportingOrigin.Clone()
    $privatePath.reportingOrigin.codeSource = 'file:///local/atf-reporting-1.0.0-j35.jar'
    Assert-PublicReportingOrigin $privatePath $requiresOrigin
}

$receipt = @{ runId = $identity.runId; source = $identity.source; extent = 'reviewed Shop capture and report' }
$reviewed = $receipt | ConvertTo-Json
$binding = @{ reviewedReceiptSha256 = Get-PublicReceiptDigest $reviewed }
Assert-PublicReceiptBinding $reviewed.Replace("`r`n", "`n") $binding
Assert-PublicReceiptBinding $reviewed.Replace("`r`n", "`n").Replace("`n", "`r`n") $binding
Assert-Refusal 'foreign run and tested revision' 'Git-reviewed publication binding' {
    $differentLaunch = $receipt.Clone()
    $differentLaunch.runId = 'c360efe4-2e8c-4368-a3a1-cad5bd59a393'
    $differentLaunch.source = '1123456789abcdef0123456789abcdef01234567'
    Assert-PublicReceiptBinding ($differentLaunch | ConvertTo-Json) $binding
}
Assert-Refusal 'receipt without a reviewed catalog entry' 'Git-reviewed publication binding' {
    Assert-PublicReceiptBinding $reviewed @{}
}

$xml = '<testsuite name="atf.shop.CartTest" tests="2" errors="0" failures="0" skipped="0"><testcase classname="atf.shop.CartTest" name="addsItem[1]"/><testcase classname="atf.shop.CartTest" name="addsItem[2]"/></testsuite>'
$cases = @(Read-NativeEvidence (Bytes $xml) $shop)
$projection = New-PublicNativeEvidence $cases
Assert-Digest $projection (Get-Sha256 (Bytes ($xml.Replace('/>',' />') + [char]10))) 'native projection'
Assert-Refusal 'missing parameterized case' 'invocation count differs' {
    Read-NativeEvidence (Bytes ($xml.Replace('<testcase classname="atf.shop.CartTest" name="addsItem[2]"/>', ''))) $shop
}
Assert-Refusal 'skipped case relabelled as pass' 'nonpassing native case' {
    Read-NativeEvidence (Bytes ($xml.Replace('name="addsItem[2]"/>','name="addsItem[2]"><skipped/></testcase>'))) $shop
}
Assert-Refusal 'failure relabelled as pass' 'nonpassing native case' {
    Read-NativeEvidence (Bytes ($xml.Replace('name="addsItem[2]"/>','name="addsItem[2]"><failure/></testcase>'))) $shop
}
Assert-Refusal 'duplicate parameterized case' 'duplicated' { Read-NativeEvidence (Bytes ($xml.Replace('[2]', '[1]'))) $shop }
Assert-Refusal 'private Surefire properties in public XML' 'unapproved metadata' {
    Read-NativeEvidence (Bytes ($xml.Replace('name="addsItem[2]"/>','name="addsItem[2]" time="0.5"/>'))) $shop
}

$prefix = '<style data-atf-inline="spark-style.css">.atf {}</style><li class="test-item" status="pass" test-id="1"><div class="test-detail"><p class="name">'
$shopHtml = $prefix + 'ShopCartTest</p><details><summary>Component assertions</summary>Independent comparison</details></div></li>'
$png = 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAIAAACQd1PeAAAADElEQVR4nGP4z8AAAAMBAQDJ/pLvAAAAAElFTkSuQmCC'
$capture = "<a data-atf-screenshot=""base64"" href=""data:image/png;base64,$png"">Capture</a>"
$autoHtml = $prefix + 'AutoExCartTest</p><details><summary>UI validation</summary>Independent comparison</details>' + $capture + '</div></li>'
if ((Assert-ExtentEvidence (Bytes $shopHtml) $shop) -ne 0 -or (Assert-ExtentEvidence (Bytes $autoHtml) $autoex) -ne 1) {
    throw 'Valid consumer fixtures must qualify.'
}
Write-Output 'Accepted both consumer fixtures'
Assert-Refusal 'cross-consumer Extent swap' 'root verdict differs' { Assert-ExtentEvidence (Bytes $shopHtml) $autoex }
Assert-Refusal 'report from another launch or altered download' 'SHA-256 differs' {
    Assert-Digest (Bytes ($autoHtml + ' ')) (Get-Sha256 (Bytes $autoHtml)) 'public Extent'
}
Assert-Refusal 'missing assertion' 'Missing Extent evidence' {
    Assert-ExtentEvidence (Bytes ($shopHtml.Replace('Independent comparison',''))) $shop
}
Assert-Refusal 'failed Extent passed at native layer' 'root verdict differs' {
    Assert-ExtentEvidence (Bytes ($shopHtml.Replace('status="pass"','status="fail"'))) $shop
}
Assert-Refusal 'missing screenshot' 'screenshots are missing' {
    Assert-ExtentEvidence (Bytes ($autoHtml.Replace($capture, ''))) $autoex
}
Assert-Refusal 'missing reader asset' 'companion resource' {
    Assert-ExtentEvidence (Bytes ($autoHtml + '<img src="missing.png">')) $autoex
}
Assert-Refusal 'foreign screenshot reference' 'outside its inline evidence' {
    Assert-ExtentEvidence (Bytes ($autoHtml + '<a data-atf-screenshot-ref="foreign.png">Capture</a>')) $autoex
}
Assert-Refusal 'private metadata' 'private metadata' {
    Assert-ExtentEvidence (Bytes ($shopHtml + '<p>C:\Users\private\fixture.txt</p>')) $shop
}


$index = @'
| Selection | JUnit | Run receipt |
| --- | --- | --- |
| Shop | [XML](shop-component/junit.xml) | [JSON](shop-component/receipt.json) |
| AutoEx | [XML](autoex-cart/junit.xml) | [Receipt](autoex-cart/receipt.json) |
'@
$selections = @('autoex-cart', 'shop-component')
Assert-PublicEvidenceInventory $index $selections $selections
Assert-Refusal 'linked dossier deleted' 'Missing dossier: shop-component' {
    Assert-PublicEvidenceInventory $index @('autoex-cart') $selections
}
Assert-Refusal 'dossier missing from public index' 'Unindexed dossier: shop-journey' {
    Assert-PublicEvidenceInventory $index ($selections + 'shop-journey') $selections
}
Assert-Refusal 'dossier listed twice' 'Repeated receipt link: shop-component' {
    Assert-PublicEvidenceInventory ($index + [char]10 + '| Shop | XML | [JSON](shop-component/receipt.json) |') $selections $selections
}
Assert-Refusal 'reviewed selection removed from both index and directory' 'reviewed selection catalog' {
    Assert-PublicEvidenceInventory '| AutoEx | XML | [Receipt](autoex-cart/receipt.json) |' @('autoex-cart') $selections
}

$body = '<a class="node " id="1"><span>TEST BODY</span></a>'
$teardown = '<a class="node " id="2"><span>TEARDOWN</span></a>'
$context = '<details class="step-detail atf-observation-evidence"><summary><span class="se-title">Purchase evidence</span></summary><table><tr><td>Observed input</td></tr></table></details>'
Assert-ComponentCaseContext (Get-ExtentTestBody ($body + $context + $teardown)) 'Purchase evidence'
Assert-Refusal 'component context copied to teardown' 'disclosure in this component TEST BODY' {
    Assert-ComponentCaseContext (Get-ExtentTestBody ($body + $teardown + $context)) 'Purchase evidence'
}
Assert-Refusal 'component context without observed fields' 'disclosure in this component TEST BODY' {
    Assert-ComponentCaseContext (Get-ExtentTestBody ($body + $context.Replace('<td>Observed input</td>', ''))) 'Purchase evidence'
}
Assert-Refusal 'missing component context in one invocation' 'disclosure in this component TEST BODY' {
    Assert-ComponentCaseContext (Get-ExtentTestBody ($body + $teardown)) 'Purchase evidence'
}

function New-FixtureNode([int]$Id, [string]$Title, [string]$Status = 'pass') {
    '<div class="card-header"><div class="card-toolbar node-info">' +
        "<span class=""badge $Status-bg log pass"">$Status</span><a class=""node "" id=""$Id""><span>$Title</span></a></div></div>"
}

$journey = @{
    nativeCase = 'completesGuestOrder'
    scenario = 'Guest completes checkout'
    step = 'THEN checkout confirms the order'
    assertionNode = 'UI validation'
    checks = @(@{ name = 'Order confirmation'; expected = 'confirmed with invoice'; actualPattern = '^Confirmed INV-[0-9]+$' })
    captures = 1
}
$journeyContract = @{
    selector = 'atf.shop.PurchaseTest'; cases = 1; journey = $journey
    reportRoot = 'GuestPurchase'; minimumCaptures = 1
}
$native = '<testsuite name="atf.shop.PurchaseTest" tests="1" errors="0" failures="0" skipped="0"><testcase classname="atf.shop.PurchaseTest" name="completesGuestOrder"/></testsuite>'
$journeyCases = @(Read-NativeEvidence (Bytes $native) $journeyContract)
$orderRow = '<tr><td>Order confirmation</td><td>confirmed with invoice</td><td>Confirmed INV-101</td><td>✅</td></tr>'
$table = '<table class="helm-evidence-table helm-validation-table"><thead><tr><th>ASSERTION</th><th>EXPECTED</th><th>ACTUAL</th><th>RESULT</th></tr></thead><tbody>' +
    $orderRow + '</tbody></table>'
$report = $prefix + 'GuestPurchase</p>' + (New-FixtureNode 1 $journey.scenario) + (New-FixtureNode 2 'TEST BODY') +
    (New-FixtureNode 3 $journey.step) + (New-FixtureNode 4 $journey.assertionNode) +
    $table + $capture + (New-FixtureNode 5 'TEARDOWN') + '</div></li>'
if ((Assert-ExtentEvidence (Bytes $report) $journeyContract $journeyCases) -ne 1) {
    throw 'The guest order fixture must qualify with its original capture.'
}
Assert-Refusal 'renamed native E2E method' 'nonpassing native case' {
    Read-NativeEvidence (Bytes ($native.Replace('completesGuestOrder', 'anotherOrderCase'))) $journeyContract
}
Assert-Refusal 'failing case in a passing report' 'case identity or verdict' {
    Assert-JourneyCase ($report.Replace((New-FixtureNode 1 $journey.scenario), (New-FixtureNode 1 $journey.scenario 'fail'))) $journey $journeyCases
}
Assert-Refusal 'order decline under a passing badge' 'Required evaluated assertion differs' {
    Assert-JourneyCase ($report.Replace('Confirmed INV-101', 'Order declined')) $journey $journeyCases
}
Assert-Refusal 'headers without an evaluated row' 'Missing evaluated EXPECTED/ACTUAL rows' {
    Assert-JourneyCase ($report.Replace($orderRow, '')) $journey $journeyCases
}
Assert-Refusal 'capture moved to teardown' 'original TEST BODY assertion node' {
    Assert-JourneyCase ($report.Replace($capture, '') + $capture) $journey $journeyCases
}
Assert-Refusal 'capture moved to another node in TEST BODY' 'original TEST BODY assertion node' {
    Assert-JourneyCase ($report.Replace($table + $capture, $table + (New-FixtureNode 6 'Unrelated step') + $capture)) $journey $journeyCases
}

$fixtureReceipt = @{ extent = @{ sha256 = Get-Sha256 (Bytes $report) } }
$reviewed = $fixtureReceipt | ConvertTo-Json
$binding = @{ reviewedReceiptSha256 = Get-PublicReceiptDigest $reviewed }
$foreignPng = 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAIAAACQd1PeAAAADElEQVR4nGNgYPgPAAEDAQAIicLsAAAAAElFTkSuQmCC'
$foreignCaptureReport = $report.Replace($png, $foreignPng)
if ((Assert-ExtentEvidence (Bytes $foreignCaptureReport) $journeyContract $journeyCases) -ne 1) {
    throw 'The replacement fixture must qualify structurally before checking the reviewed binding.'
}
Assert-Refusal 'different PNG with a matching report hash' 'Git-reviewed publication binding' {
    $fixtureReceipt.extent.sha256 = Get-Sha256 (Bytes $foreignCaptureReport)
    Assert-PublicReceiptBinding ($fixtureReceipt | ConvertTo-Json) $binding
}
