# Claritatea codului — lacune active

## Pe scurt

Acest registru păstrează îmbunătățiri concrete ale modelelor și responsabilităților, cu regresia următoare.

## VAL-DECISION-PUBLICATION — separarea valorii de starea publicării

**Stare: Deschis. Prioritate: P2. Responsabil:** evaluarea și publicarea validării.

- `ValidationDecision` transportă rânduri/stare imutabile alături de un `ValidationTable` mutabil; clarificați granița internă dintre valoarea evaluată și capacitatea sa de publicare, păstrând contractul public.
- Închideți cu regresii pentru mutația dintre evaluare/publicare, publicarea unică și verdicte neschimbate în raport; păstrați această refactorizare la responsabilul validării.

[Decizie](../../atf-validation/src/main/java/atf/validation/evaluation/ValidationDecision.java) · [Responsabilul publicării](../../atf-validation/src/main/java/atf/validation/evaluation/ValidationTable.java) · [Practici de cod](../practices/README_Atf_CodeBestPractices.md)
