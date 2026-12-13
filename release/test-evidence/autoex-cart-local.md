# Probele locale pentru coșul AutoEx

<a id="local-cart-probes"></a>
## Pe scurt

Chromium folosește o pagină locală și observații de rețea controlate. Scenariul blochează cererile browserului și verifică dacă acesta a făcut vreo cerere.

| Scenariu | Pasul coșului | UI validation | API validation |
|---|---|---|---|
| Răspunsul curent lipsește, iar o cerere anterioară se termină | FAIL | PASS | FAIL |
| HTTP 200 fără confirmare vizibilă | FAIL | FAIL | PASS |

Când răspunsul lipsește, verdictul UI PASS arată că pagina a ținut ascuns mesajul de succes.

În Extent, urmează **Tests → CartMutationCorrelation → TEST BODY**. Extinde `UI validation` și `API validation` la pasul coșului. JUnit trece când scenariul produce verdictele așteptate.

Arhiva conține ambele rapoarte Extent și cele două proiecții JUnit. Copia portabilă elimină căile locale Playwright. Recipisa păstrează amprentele rapoartelor originale și ale copiilor portabile.

[Recipisa de calificare](autoex-cart-local.json) · [Arhiva Extent și JUnit](autoex-cart-local-reports.zip) · [AutoEx Cart Quick în Actions](https://github.com/crististefanita/atf_j1/actions/workflows/j1-autoex-cart-quick.yml)
