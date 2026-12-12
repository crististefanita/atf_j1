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
$png = 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+a0yQAAAAASUVORK5CYII='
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
Assert-PublicEvidenceInventory $index @('autoex-cart', 'shop-component')
Assert-Refusal 'linked dossier deleted' 'Missing dossier: shop-component' {
    Assert-PublicEvidenceInventory $index @('autoex-cart')
}
Assert-Refusal 'dossier missing from public index' 'Unindexed dossier: shop-journey' {
    Assert-PublicEvidenceInventory $index @('autoex-cart', 'shop-component', 'shop-journey')
}
Assert-Refusal 'dossier listed twice' 'Repeated receipt link: shop-component' {
    Assert-PublicEvidenceInventory ($index + [char]10 + '| Shop | XML | [JSON](shop-component/receipt.json) |') @('autoex-cart', 'shop-component')
}

$body = '<a class="node " id="1"><span>TEST BODY</span></a>'
$teardown = '<a class="node " id="2"><span>TEARDOWN</span></a>'
$context = '<details class="step-detail atf-observation-evidence"><summary><span class="se-title">Purchase evidence</span></summary><table><tr><td>Observed input</td></tr></table></details>'
Assert-ComponentCaseContext ($body + $context + $teardown) 'Purchase evidence'
Assert-Refusal 'component context copied to teardown' 'disclosure in this component TEST BODY' {
    Assert-ComponentCaseContext ($body + $teardown + $context) 'Purchase evidence'
}
Assert-Refusal 'component context without observed fields' 'disclosure in this component TEST BODY' {
    Assert-ComponentCaseContext ($body + $context.Replace('<td>Observed input</td>', '')) 'Purchase evidence'
}
Assert-Refusal 'missing component context in one invocation' 'disclosure in this component TEST BODY' {
    Assert-ComponentCaseContext ($body + $teardown) 'Purchase evidence'
}
