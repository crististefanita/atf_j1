# Reguli pentru workspace-ul ATF J1

Aceste reguli se aplică întreținerii întregului reactor J1. Citește-le explicit înainte de modificări; fișierul este documentație de proiect și nu un fișier de instrucțiuni încărcat automat din rădăcină.

## Pe scurt

Checkout-ul live deține sursele și criteriile de acceptanță; build-urile rulează în staging separat. Păstrează proprietatea locală, identitatea bibliotecilor și documentația EN/RO aliniată.

## Reguli de lucru

- Tratează acest checkout drept sursa de adevăr pentru reactor, configurație,
  scenariile Shop/AutoEx, adaptoarele consumerului și criteriile de acceptanță.
- Citește [ATF_Workspace_Synchronization.md](ATF_Workspace_Synchronization.md) și
  [ATF_Build_And_Execution_Safety.md](ATF_Build_And_Execution_Safety.md) înainte de modificarea sau livrarea codului.
- Consumă Core, Reporting, Console, Mock, Test Kit și Debug UI prin perechile JAR/POM
  versionate din `lib`. Folosește POM-ul rădăcină pentru versiunile selectate și
  [lib/library-provenance.json](../../lib/library-provenance.json) pentru coordonate, hash-uri și proveniența înregistrată
  a pachetelor. Nu copia sursa bibliotecilor în acest reactor.
- Păstrează local fiecare adaptor J1, așteptare de domeniu, configurație și test
  de integrare. Descrie dependențele comune după numele bibliotecii, coordonata
  Maven, versiune și contract observabil.
- Păstrează locale POM-urile reactorului, configurațiile și baza Git. Construiește
  și testează numai în staging TMP deținut; păstrează acolo rapoartele, cache-ul
  și output-ul generate.
- Păstrează preview-ul Reporting implicit de 240 de caractere și aserțiunile
  component/E2E auditabile și colapsabile.
- Validarea Playwright trebuie să moștenească implicit runtime-ul Node selectat
  de SDK. Nu suprascrie în tăcere `PLAYWRIGHT_NODEJS_PATH` cu alt runtime.
  Înregistrează separat experimentul explicit de runtime față de acceptanța cu
  runtime-ul implicit al SDK-ului.
- Menține README-urile și documentele proiectului aliniate cu codul și testele
  curente. Înregistrează feedback-ul pe baza unui scenariu local reproductibil și,
  când este relevant, a coordonatei/hash-ului exact al bibliotecii. Păstrează
  proveniența istorică a build-urilor și testelor; nu deduce o versiune nouă sau
  o execuție nouă din redenumirea unui director.
- Dovezile screenshot păstrează contextul paginii: capturează întregul viewport
  al browserului la zoom-ul configurat (70% pentru journey-urile Shop/AutoEx) sau
  întregul ecran Android. Decupajele regionale pot completa cadrul original, dar
  nu îl înlocuiesc. Vizualizatorul raportului adaptează imaginea completă la
  ecran, păstrând proporțiile și toate marginile. Testele explicite de geometrie
  își păstrează scările independente.
- Păstrează README-ul root local-first și concis: explică modulele J1 și fluxul
  dovezilor înaintea oricărei note despre dependențe. Dacă este necesar catalogul
  bibliotecilor, adaugă un singur link către lib/README.md în secțiunea finală;
  nu adăuga identități ale workspace-urilor surori, note de rulare sau rezultate
  datate.
- Păstrează concisă documentația contractelor curente: pune orice notă de
  verificare a pachetului lângă artifactul său în TMP-ul deținut și noteaz-o
  în proveniență când este necesar. Nu adăuga hărți generale ale proiectului
  sau rapoarte de verificare/acceptanță datate ori legate de versiuni în docs
  sau `lib`; păstrează contractele durabile la ownerii lor.

- Ghidurile bibliotecilor din `lib` pot încheia cu o singură notă marcată către sursa canonică.
  Păstrează versiunea consumată și acceptanța locale; această excepție de navigare
  nu permite cataloage de workspace-uri sau referințe la alte proiecte în alte documente.
- Scrie în engleză identificatorii, comentariile, Javadocs/docstrings, numele testelor și mesajele tehnice create de dezvoltatori. Folosește scannerul din JAR-ul Test Kit selectat; nu-i copia și nu-i bifurca implementarea. Textele localizate ale produsului și valorile intenționat localizate din fixture-uri rămân date.

## Verificare

[Guvernanța](../../atf-tests/README.md) verifică amplasarea unică a acestui ghid, navigarea din index și manifestul de proveniență din `lib`. Pentru stil, linkuri și edițiile EN/RO urmează [practicile documentației](../practices/README_Atf_DocumentationBestPractices.md); pentru execuție și promovare urmează procedurile de mai sus.
