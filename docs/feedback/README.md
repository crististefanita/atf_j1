# Feedback ATF J1

## Pe scurt

Registrul arată constatările de mentenanță, cine le urmărește și ce dovezi le închid.

<a id="current-feedback"></a>

## Constatări active

| Constatare | Stare | Prioritate / 100 | Următoarea verificare |
|---|---|---:|---|
| [Paritatea rapoartelor din IntelliJ](ATF_Reporting_Feedback.md#intellij-report-parity) | Amânată | 47 | Validează rapoartele Shop și AutoEx cu verificările existente în browser când IntelliJ este disponibil. |

**Grila de prioritate.** Impact 40 + lacună rămasă 30 + fezabilitate 20 + documentație de completat 10.

[Lista de proiectare AI](README_AI_Evaluation.md) rămâne amânată, în afara clasamentului de mentenanță.

<a id="j1-doc-baseline-navigation"></a>

## Responsabilii contractelor curente

| Contract | Responsabil |
|---|---|
| Identitatea bibliotecilor și acceptanța locală | [Catalogul bibliotecilor](../../lib/README.md) și testele modulelor |
| Raportare și dovezi de execuție | [Ghidul testării](../execution/ATF_Testing_Guide.md) |
| Capturi de ecran complete | [Contractul de captură](../reporting/ATF_Evidence_Capture_Contract.md) |
| Documentație, ediții lingvistice și matricea de testare | [Standardul documentar](../practices/README_Atf_DocumentationBestPractices.md) |
| Decizii despre modificarea testelor și dovezi verificate | [Regulile de modificare a testelor](../governance/ATF_Test_Changes_Baseline.md#baseline-evidence-index) · [Revizie în Actions](../governance/quality/README.md#test-change-actions-review) |

Păstrează regula verificată în ghidul responsabil și dovada originală în [dosarul de dovezi din release](../../release/test-evidence/README.md).

<details>
<summary><strong>Controale active pentru modificarea testelor</strong></summary>

```yaml
testChanges:
  - id: J1-RETIRE-TEST-GUIDE
    status: ACTIVE
    base: 78eac890dda23269542b26e41dd3e43ac380d670
    expires: 2027-01-16
    reason: Retrage pagina de compatibilitate și păstrează strategia ca document guvernat.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,DocumentationAnchorGovernanceTest,DocumentationLinkGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: J1-TEST-STRATEGY-MATRIX
    status: ACTIVE
    base: 5e52d2121c391895d7c1b6ac096cdc21bad44705
    expires: 2027-01-16
    reason: Verifică matricea nivelurilor la noul ei loc în strategia de testare.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=AtfTestLayerArchitectureTest#moduleLayerMatrixIsDerivedFromDeclaredAnnotations,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
  - id: J1-AUTOEX-CART-REQUEST-START
    status: ACTIVE
    base: a8fc9682fdf92c5c3b83fa2c38c512b225551e20
    expires: 2027-01-03
    reason: Refuză răspunsurile pentru același produs care sosesc după adăugare dacă cererea a pornit înainte de click sau nu are identitate de pornire.
    proof: mvn -B -ntp -pl atf-test-auto-ex,atf-tests -am -Dtest=AutoExRuntimeBoundaryComponentTest,AutoExPurchaseUiAdapterComponentTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/lifecycle/AutoExRuntimeBoundaryComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/purchase/AutoExPurchaseUiAdapterComponentTest.java
  - id: J1-REPORTING-EVIDENCE-OWNER-EN
    status: ACTIVE
    base: 61119a62a5219d6f581c731833866dd419008969
    expires: 2027-01-16
    reason: Folosește inventarul producătorului selectat, cu căile canonice ale testelor Reporting, și păstrează granița standalone.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=ReportingGovernanceSurfaceTest,AtfTestLayerArchitectureTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/BinaryReportingFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurfaceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
  - id: J1-REPORTING-EVIDENCE-OWNER-RO
    status: ACTIVE
    base: 0d9dafb6f3cc2ec53f7b3e1caff6a4c48583ce6d
    expires: 2027-01-16
    reason: Folosește inventarul producătorului selectat, cu căile canonice ale testelor Reporting, și păstrează granița standalone.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=ReportingGovernanceSurfaceTest,AtfTestLayerArchitectureTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/BinaryReportingFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurfaceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
  - id: J1-REPORTING-DISTRIBUTION-README-EN
    status: ACTIVE
    base: 47c5454c29b127771ad49db3c051ad0491d0ce07
    expires: 2027-01-16
    reason: Leagă inventarul de distribuție de pachetul Reporting adoptat și păstrează recepția istorică j34.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
  - id: J1-REPORTING-DISTRIBUTION-README-RO
    status: ACTIVE
    base: 44aa9e89c2afcaf7292bb15fc4c1f30715cc30f1
    expires: 2027-01-16
    reason: Leagă inventarul de distribuție de pachetul Reporting adoptat și păstrează recepția istorică j34.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
  - id: J1-J35-STANDALONE-INVENTORY-EN
    status: ACTIVE
    base: 816d18d30d35f67820ec8022676e10acd39babfd
    expires: 2027-01-16
    reason: Aliniază inventarul explicit al testelor autonome cu manifestul Reporting adoptat și păstrează egalitatea exactă.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=AtfTestLayerArchitectureTest,ReportingGovernanceSurfaceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
  - id: J1-J35-STANDALONE-INVENTORY-RO
    status: ACTIVE
    base: 59e26a911fa68370f73bbd5c51f05ed50859f17e
    expires: 2027-01-16
    reason: Aliniază inventarul explicit al testelor autonome cu manifestul Reporting adoptat și păstrează egalitatea exactă.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=AtfTestLayerArchitectureTest,ReportingGovernanceSurfaceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
  - id: J1-REPORTING-J35-EN
    status: ACTIVE
    base: a055a58f1053588216cbd029ca05607af9bd4354
    expires: 2027-01-16
    reason: Selectează perechea Reporting calificată de producător și verifică identitatea pachetului folosit de consumator.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=ReportingGovernanceSurfaceTest,PlatformLibraryIntegrityTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - pom.xml
  - id: J1-REPORTING-J35-RO
    status: ACTIVE
    base: 585ba755e642eecaec7e8505cd7b471ad37b30e9
    expires: 2027-01-16
    reason: Selectează perechea Reporting calificată de producător și verifică identitatea pachetului folosit de consumator.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=ReportingGovernanceSurfaceTest,PlatformLibraryIntegrityTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - pom.xml
```

```yaml
testChanges:
  - id: J1-AUTOEX-CART-LOCAL-CI
    status: ACTIVE
    base: 5845e70c0a9bc27e3d52dff383ca1a4b9f2a6eca
    expires: 2027-01-03
    reason: Permite selectarea separată a cazurilor de răspuns și confirmare lipsă și verifică verdictele din raport fără trafic extern.
    proof: mvn -B -ntp -pl atf-test-auto-ex,atf-tests -am -Dtest=AutoExRuntimeBoundaryComponentTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/lifecycle/AutoExRuntimeBoundaryComponentTest.java
```

```yaml
testChanges:
  - id: J1-AUTOEX-CART-CONFIRMATION
    status: ACTIVE
    base: 458b1d14cdbcbfe1e557c0ac24e7cb2925c26646
    expires: 2027-01-03
    reason: Verifică dacă fiecare adăugare în coș își păstrează răspunsul și lipsa confirmării rămâne un eșec UI.
    proof: mvn -B -ntp -pl atf-test-auto-ex,atf-tests -am -Dtest=AutoExRuntimeBoundaryComponentTest,AutoExPurchaseUiAdapterComponentTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/lifecycle/AutoExRuntimeBoundaryComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/purchase/AutoExPurchaseUiAdapterComponentTest.java
```

```yaml
testChanges:
  - id: J1-TEST-MATRIX
    status: ACTIVE
    base: 5c87579ff6f260fe7edadfdbe2ab3614b199003e
    expires: 2027-01-03
    reason: Refuză diferențele dintre matricea publicată și declarațiile executabile ale reactorului.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=AtfTestLayerArchitectureTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
```

```yaml
testChanges:
  - id: J1-DOC-BASELINE-NAVIGATION-EN
    status: ACTIVE
    base: ae64d2ae0b2ec9833e36b167cfa012b95a6ba253
    expires: 2027-01-03
    reason: Menține traseele J1 de lucru și ale dovezilor originale vizibile înaintea controalelor istorice.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: J1-DOC-BASELINE-NAVIGATION-RO
    status: ACTIVE
    base: 5e2cd50eb4eaeb342c1d3b92047fd47af89c783b
    expires: 2027-01-03
    reason: Menține traseele J1 de lucru și ale dovezilor originale vizibile înaintea controalelor istorice.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: J1-COMPONENT-BUSINESS-EVIDENCE-EN
    status: ACTIVE
    base: 34b7dd1374ea979d8deeddf99d5ba59a7e21421d
    expires: 2027-01-03
    reason: Expune datele de intrare și verdictele de business ale componentelor în rapoartele publice.
    proof: mvn -B -ntp -pl atf-test-auto-ex,atf-test-practice-shop -am -Dtest=ShopOrderEvidenceComponentTest,AutoExPurchaseBusinessComponentTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/journey/AutoExPurchaseBusinessComponentTest.java
  - id: J1-COMPONENT-BUSINESS-EVIDENCE-RO
    status: ACTIVE
    base: 7400038628da2b16bd9b98447c1f0d1798e54335
    expires: 2027-01-03
    reason: Expune datele de intrare și verdictele de business ale componentelor în rapoartele publice.
    proof: mvn -B -ntp -pl atf-test-auto-ex,atf-test-practice-shop -am -Dtest=ShopOrderEvidenceComponentTest,AutoExPurchaseBusinessComponentTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/journey/AutoExPurchaseBusinessComponentTest.java
```

```yaml
testChanges:
  - id: J1-GOVERNANCE-KIT-G19
    status: ACTIVE
    base: 40f64ee01e5ac45eaf56b21993cb40b1290175f9
    expires: 2027-01-03
    reason: Selectează perechea calificată de producător și păstrează guvernanța locală și admiterea binarelor.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=TestChangeGovernanceTest,GovernanceLibraryAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml

```

```yaml
testChanges:
  - id: J1-ATLAS-TESTING-STRATEGY-EN
    status: ACTIVE
    base: 64fdff6e9aaad589ef405cb8ad6cbcd2915ca600
    expires: 2027-01-03
    reason: Verify the canonical testing strategy and preserve existing documentation routes.
    proof: mvn -o -B -ntp -pl atf-tests -am "-Dtest=DocumentationTargetGovernanceTest,DocumentationAnchorGovernanceTest,DocumentationLinkGovernanceTest,TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=64fdff6e9aaad589ef405cb8ad6cbcd2915ca600" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: J1-ATLAS-TESTING-STRATEGY-RO
    status: ACTIVE
    base: 2f6449f0e7727ff8fc3a46604cf3846ee0551182
    expires: 2027-01-03
    reason: Verify the canonical testing strategy and preserve existing documentation routes.
    proof: mvn -o -B -ntp -pl atf-tests -am "-Dtest=DocumentationTargetGovernanceTest,DocumentationAnchorGovernanceTest,DocumentationLinkGovernanceTest,TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=2f6449f0e7727ff8fc3a46604cf3846ee0551182" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
```

```yaml
testChanges:
  - id: J1-RELEASE-CONTROLS-EN
    status: ACTIVE
    base: ee6b22c5b8067ca541aa522c50d2f54636f28541
    expires: 2027-01-03
    reason: Citește controalele istorice din registrul de release și păstrează eligibilitatea și refuzul duplicatelor.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=TestChangePolicyTest,TestChangeGovernanceTest,TestChangeEvidenceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/changes/FeedbackTestChangeRequests.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicy.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicyTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/evidence/EvidenceSnapshot.java
  - id: J1-RELEASE-CONTROLS-RO
    status: ACTIVE
    base: 9448707eac4f919ff284755fb98c06d5ed03eeb5
    expires: 2027-01-03
    reason: Citește controalele istorice din registrul de release și păstrează eligibilitatea și refuzul duplicatelor.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=TestChangePolicyTest,TestChangeGovernanceTest,TestChangeEvidenceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/changes/FeedbackTestChangeRequests.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicy.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicyTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/evidence/EvidenceSnapshot.java
```

</details>
