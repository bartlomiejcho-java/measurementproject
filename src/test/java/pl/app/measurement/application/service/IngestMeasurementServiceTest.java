package pl.app.measurement.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.app.measurement.domain.command.IngestMeasurementCommand;
import pl.app.measurement.domain.model.exception.DuplicateMeasurementException;
import pl.app.measurement.domain.model.exception.MeasurementInFutureException;
import pl.app.measurement.domain.port.out.CityEnrichmentQueueRepository;
import pl.app.measurement.domain.port.out.CityRepository;
import pl.app.measurement.domain.port.out.ClockProvider;
import pl.app.measurement.domain.port.out.MeasurementRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IngestMeasurementServiceTest {

    private static final Instant NOW = Instant.parse("2026-04-27T10:00:00Z");

    @Mock
    private MeasurementRepository measurements;

    @Mock
    private CityRepository cities;

    @Mock
    private CityEnrichmentQueueRepository queue;

    @Mock
    private ClockProvider clock;

    @InjectMocks
    private IngestMeasurementServiceImpl service;

    @BeforeEach
    void stubClock() {
        when(clock.now()).thenReturn(NOW);
    }

    @Test
    void persistsMeasurementAndEnqueuesUnknownCity() {
        UUID sensor = UUID.randomUUID();
        UUID city = UUID.randomUUID();
        IngestMeasurementCommand cmd = new IngestMeasurementCommand(
                sensor,
                city,
                new BigDecimal("23.1"),
                new BigDecimal("12.4"),
                new BigDecimal("0.39"),
                NOW.minusSeconds(60));
        when(cities.existsById(city)).thenReturn(false);

        service.ingest(cmd);

        verify(measurements).save(any());
        verify(queue).enqueueIfAbsent(eq(city), eq(NOW));
    }

    @Test
    void doesNotEnqueueWhenCityKnown() {
        UUID city = UUID.randomUUID();
        IngestMeasurementCommand cmd = new IngestMeasurementCommand(
                UUID.randomUUID(),
                city,
                BigDecimal.ONE,
                BigDecimal.ONE,
                BigDecimal.ONE,
                NOW.minusSeconds(60));
        when(cities.existsById(city)).thenReturn(true);

        service.ingest(cmd);

        verify(queue, never()).enqueueIfAbsent(any(), any());
    }

    @Test
    void rejectsFutureTimestamp() {
        IngestMeasurementCommand cmd = new IngestMeasurementCommand(
                UUID.randomUUID(),
                UUID.randomUUID(),
                BigDecimal.ONE,
                BigDecimal.ONE,
                BigDecimal.ONE,
                NOW.plusSeconds(1));

        assertThatThrownBy(() -> service.ingest(cmd))
                .isInstanceOf(MeasurementInFutureException.class);
        verifyNoInteractions(measurements);
    }

    @Test
    void translatesExistingMeasurementToDuplicateException() {
        IngestMeasurementCommand cmd = new IngestMeasurementCommand(
                UUID.randomUUID(),
                UUID.randomUUID(),
                BigDecimal.ONE,
                BigDecimal.ONE,
                BigDecimal.ONE,
                NOW.minusSeconds(60));
        when(measurements.existsBySensorAndMeasuredAt(any(), any())).thenReturn(true);

        assertThatThrownBy(() -> service.ingest(cmd))
                .isInstanceOf(DuplicateMeasurementException.class);
    }
}
