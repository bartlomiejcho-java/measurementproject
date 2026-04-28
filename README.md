# Monitoring jakości powietrza

Aplikacja odbiera pomiary stanu powietrza z punktów pomiarowych, przechowuje je
i udostępnia. Spring Boot 3.3, Java 21, Postgres 16.

## Uruchomienie

```bash
docker compose up --build
```

Aplikacja na `:8080`, raporty w `./reports`.

## Endpointy

POST pomiaru:

```bash
curl -X POST http://localhost:8080/api/measurement \
  -H 'Content-Type: application/json' \
  -d '{"sensorId":"2a83e44f-55c5-480e-a5ee-2bab5c04a597",
       "cityId":"75d6753b-5f93-4db8-a9cd-506b6115b93d",
       "PM10":"23.1","CO":"12.4","NO2":"0.39",
       "timestamp":1742332375}'
```

Statystyki miasta z ostatniej godziny:

```
GET /api/region/{regionId}/city/{cityId}/stats/1H
```

Trend 5-miesięczny dla regionu (miasta z rosnącym CO i PM10):

```
GET /api/region/{regionId}/stats/5M
```

Pełny kontrakt: `src/main/resources/openapi/api.yaml`.

## Wzbogacanie miast

Ingest dostaje sam UUID miasta. Jeśli go nie znamy, leci do
`city_enrichment_queue`, a Quartz job co minutę odpytuje zewnętrzne dictionary
(europeancitiesdictionary.info). Klient jest opakowany Resilience4j (CB + retry),
ingest nigdy nie czeka na dictionary. Kolejka używa `FOR UPDATE SKIP LOCKED`,
więc kilka instancji aplikacji nie wezmie tego samego rekordu.

## Architektura

Hexagonalna: `domain` (czysta Java), `application` (use case'y), `adapter.in`
(REST), `adapter.out` (persistence, klient HTTP, CSV), `adapter.scheduler`
(Quartz). Reguły warstw pilnuje ArchUnit.

Raporty i trendy liczy Postgres — funkcje PL/pgSQL w `V3__report_functions.sql`.

## Testy

```bash
./mvnw verify
```

Jednostkowe to czysty JUnit. Integracyjne stawiają Postgresa w Testcontainers
i WireMock pod dictionary, więc trzeba mieć Dockera.

## Konfiguracja

Zmienne środowiskowe: `DB_HOST`, `DB_NAME`, `DB_USER`, `DB_PASS`,
`EXTERNAL_CITY_API_URL`, `REPORT_OUTPUT_DIR`.

Reszta w `application.yaml` — w szczególności `app.enrichment`
(batch-size, retry-interval, max-attempts) oraz `resilience4j.cityDictionary`.

Schema bazy: `src/main/resources/db/migration/`.
# measurement
# measurement
