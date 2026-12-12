# Raportare — feedback consumer

## Pe scurt

Registrul urmărește problemele deschise și criteriile de închidere. Linkurile pentru constatările rezolvate trimit la ghidurile și controalele curente.

<a id="j1-recovery-ide-report-parity-2026-11-22"></a>
## J1-RECOVERY-IDE-REPORT-PARITY-2026-11-22 — paritatea raportului IntelliJ

Verificarea IntelliJ este amânată. Responsabilul configurației de lansare validează cele două rapoarte.

| Consumator | Dovada necesară pentru închidere |
| --- | --- |
| Shop | Rulează componenta de recuperare din IntelliJ și transmite raportul Extent emis către [verificarea Shop în browser](../../atf-test-practice-shop/src/test/atf/shop/tests/component/recovery/ShopRecoveryActualReportAcceptanceTest.java). |
| AutoEx | Rulează componenta de recuperare din IntelliJ și transmite raportul Extent emis către [verificarea AutoEx în browser](../../atf-test-auto-ex/src/test/java/atf/autoex/tests/component/recovery/AutoExRecoveryActualReportAcceptanceTest.java). |

Ambele rapoarte trebuie să treacă verificările existente pentru expandare, separarea aserțiunilor de urmă, ordinea câmpurilor tipizate, redactare, verdict și calea de ieșire.

<a id="j1-public-evidence-binding"></a>

## J1-PUBLIC-EVIDENCE-BINDING — rezolvat

Poarta de publicare leagă rularea și revizia testată de cazurile native și verifică dovezile în pasul din TEST BODY. Controalele de refuz acoperă cele șase cazuri raportate. Rapoartele Shop noi preiau confirmarea și numărul facturii din elementul dedicat comenzii. [Contractul de publicare](../testing/ATF_Test_Evidence.md#consumer-publication) · [Controalele de refuz](../../atf-tests/tools/publication-evidence.tests.ps1)
