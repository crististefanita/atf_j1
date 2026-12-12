# Feedback despre raportare

## Pe scurt

Configurațiile de lansare Shop și AutoEx răspund de paritatea rapoartelor pentru testele de recuperare.

<a id="j1-recovery-ide-report-parity-2026-11-22"></a>
<a id="intellij-report-parity"></a>

## Paritatea rapoartelor din IntelliJ

**Amânată · Prioritate 47/100** (impact 20 · lacună 18 · fezabilitate 9 · documentație de completat 0).

Rulează fiecare componentă de recuperare din IntelliJ și validează raportul Extent emis cu verificarea existentă în browser.

| Aplicație | Verificare în browser |
|---|---|
| Shop | [Raportul de recuperare Shop](../../atf-test-practice-shop/src/test/atf/shop/tests/component/recovery/ShopRecoveryActualReportAcceptanceTest.java) |
| AutoEx | [Raportul de recuperare AutoEx](../../atf-test-auto-ex/src/test/java/atf/autoex/tests/component/recovery/AutoExRecoveryActualReportAcceptanceTest.java) |

Ambele rapoarte trebuie să treacă verificările pentru secțiuni extinse la cerere, separarea aserțiunilor de urmă, ordinea câmpurilor tipizate, mascarea datelor, verdict și calea de ieșire.

<a id="j1-public-evidence-binding"></a>

Vezi [contractul de publicare a dovezilor](../testing/ATF_Test_Evidence.md#consumer-publication).
