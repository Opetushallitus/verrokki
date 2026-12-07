# verrokki-backend

Hakee tutkintoja verrokki-indeksistä, ja tarjoaa siihen liittyviä rajapintoja.

## Lokaalisti

Vaatii käynnissä olevan OpenSearchin (ks. [verrokki-index](../verrokki-index/README.md)). Repon juuresta:

```bash
just start-opensearch    # käynnistää OpenSearchin ja luo 'tutkinto'-indeksin (opensearch-init)
just seed-dev-index      # lataa testidatan 'tutkinto'-indeksiin
just start-dev-backend
```

## Testit

```bash
./mvnw test
```
