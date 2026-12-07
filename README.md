# verrokki

## verrokki-index

OpenSearch-hakuindeksi ja sen lokaali kehitysympäristö: [verrokki-index/README.md](verrokki-index/README.md)

## verrokki-backend

Spring Boot + Scala -backend, joka tarjoaa REST-rajapinnan indeksin hakuun: [verrokki-backend/README.md](verrokki-backend/README.md)

Backend käyttää Java Corretton versiota 21.

Backendiä ajetaan IDEA:ssa. Kehitysympäristön konfiguraatio määritellään `application-dev.properties`-nimisessä tiedostossa

```
server.port=8445
```

## Lokaali kehitys

Komennot ajetaan [just](https://github.com/casey/just)-työkalulla repon juuresta:

```bash
just start-all   # OpenSearch + kehitysindeksin testidata + backend
```
