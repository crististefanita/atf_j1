# Calificarea suitei de componente Shop

## Pe scurt

Suita a trecut pe Windows cu versiunea fixată de Chromium pentru Playwright. Deschide **TEST BODY** și **Component assertions** în rezultatul de facturare ca să vezi comparațiile evaluate.

| Verificare | Rezultat calificat |
| --- | --- |
| `ShopComponentSuite` | 510 trecute, cu zero eșecuri, erori sau omisiuni |
| `ShopBillingSynchronizationComponentTest` | Toate cele 13 cazuri de browser au trecut cu termenul de observare de 1.100 ms |
| Raportul real de recuperare | Verificările `RECOVERED` și `EXHAUSTED` au trecut pe raportul generat din aceeași revizie |
| Adaptorul comun de selecție | Toate cele 23 de cazuri de continuitate a selecției native au trecut |

[Fișa de calificare](shop-component-suite.json) identifică revizia testată, rularea și amprentele raportului de recuperare și ale confirmării de execuție. [Proiecția JUnit pentru facturare](shop-component-suite-billing.xml) păstrează cele 13 identități și verdicte native. SHA-256 pentru XML-ul original este `99a707aec6780ee39bb7c3db646081460c56fa3d39c6435cbbe70fbeeab7809c`.

Arhiva păstrează confirmările originale ale ambelor lansări, XML-ul Surefire și rapoartele Extent. Deschide `component-atf-practice-shop_2026-12-12T21-34-35.040242300Z_b0130ace.html` din directorul `extent` al suitei și selectează **ShopBillingSynchronizationComponentTest**. [Rularea de calificare](https://github.com/crististefanita/atf_j1/actions/runs/49028978951) · [Arhiva dovezilor originale](https://github.com/crististefanita/atf_j1/actions/runs/49028978951/artifacts/16640122373)
