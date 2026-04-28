package pl.app.measurement.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import pl.app.measurement.adapter.out.persistence.jpa.CityEnrichmentQueueJpaRepository;
import pl.app.measurement.adapter.out.persistence.jpa.MeasurementJpaRepository;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class IngestMeasurementIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private MeasurementJpaRepository measurementRepo;

    @Autowired
    private CityEnrichmentQueueJpaRepository queueRepo;

    private static String body(UUID sensor, UUID city, long ts) {
        return """
                {
                  "sensorId": "%s",
                  "cityId": "%s",
                  "PM10": "23.1",
                  "CO": "12.4",
                  "NO2": "0.39",
                  "timestamp": %d
                }
                """.formatted(sensor, city, ts);
    }

    @Test
    void acceptsValidMeasurementAndQueuesUnknownCity() {
        UUID sensor = UUID.randomUUID();
        UUID city   = UUID.randomUUID();
        long ts = Instant.now().minusSeconds(60).getEpochSecond();

        var resp = rest.exchange(RequestEntity.post(URI.create("/api/measurement"))
                .contentType(MediaType.APPLICATION_JSON).body(body(sensor, city, ts)), Void.class);

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(measurementRepo.existsBySensorIdAndMeasuredAt(sensor, Instant.ofEpochSecond(ts))).isTrue();
        assertThat(queueRepo.existsById(city)).isTrue();
    }

    @Test
    void rejectsFutureTimestampWith422() {
        long future = Instant.now().plusSeconds(3600).getEpochSecond();
        var resp = rest.exchange(RequestEntity.post(URI.create("/api/measurement"))
                .contentType(MediaType.APPLICATION_JSON).body(body(UUID.randomUUID(), UUID.randomUUID(), future)), String.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    void rejectsNegativeValueWith400() {
        String payload = """
                {
                  "sensorId": "%s",
                  "cityId": "%s",
                  "PM10": "-1.0",
                  "CO": "1",
                  "NO2": "1",
                  "timestamp": %d
                }
                """.formatted(UUID.randomUUID(), UUID.randomUUID(), Instant.now().minusSeconds(60).getEpochSecond());
        var resp = rest.exchange(RequestEntity.post(URI.create("/api/measurement"))
                .contentType(MediaType.APPLICATION_JSON).body(payload), String.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void secondIdenticalMeasurementReturns409() {
        UUID sensor = UUID.randomUUID();
        long ts = Instant.now().minusSeconds(60).getEpochSecond();
        var req = RequestEntity.post(URI.create("/api/measurement"))
                .contentType(MediaType.APPLICATION_JSON).body(body(sensor, UUID.randomUUID(), ts));

        rest.exchange(req, Void.class);
        var dup = rest.exchange(req, String.class);

        assertThat(dup.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }
}
