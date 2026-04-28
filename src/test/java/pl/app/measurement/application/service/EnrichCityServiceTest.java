package pl.app.measurement.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.app.measurement.config.EnrichmentProperties;
import pl.app.measurement.domain.model.City;
import pl.app.measurement.domain.model.exception.CityDictionaryUnavailableException;
import pl.app.measurement.domain.port.out.CityDictionaryClient;
import pl.app.measurement.domain.port.out.CityEnrichmentQueueRepository;
import pl.app.measurement.domain.port.out.ClockProvider;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrichCityServiceTest {

    private static final Instant NOW = Instant.parse("2026-04-27T10:00:00Z");
    private static final EnrichmentProperties PROPS =
            new EnrichmentProperties(50, Duration.ofMinutes(1), 10);

    @Mock
    private CityEnrichmentQueueRepository queue;

    @Mock
    private CityDictionaryClient client;

    @Mock
    private ClockProvider clock;

    @Mock
    private EnrichCityCommitter committer;

    private EnrichCityServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new EnrichCityServiceImpl(queue, client, clock, committer, PROPS);
    }

    @Test
    void enrichesEachClaimedIdAndCommitsSuccess() {
        UUID id = UUID.randomUUID();
        City city = new City(id, UUID.randomUUID(), "C", "R", "PL", NOW);
        when(clock.now()).thenReturn(NOW);
        when(queue.claimBatch(eq(50), any(), eq(10))).thenReturn(List.of(id));
        when(client.fetch(id)).thenReturn(city);

        int processed = service.processBatch(50);

        assertThat(processed).isEqualTo(1);
        verify(committer).commitSuccess(city);
        verify(committer, never()).commitFailure(any(), any(), any());
    }

    @Test
    void commitsFailureWhenClientUnavailable() {
        UUID id = UUID.randomUUID();
        when(clock.now()).thenReturn(NOW);
        when(queue.claimBatch(eq(50), any(), eq(10))).thenReturn(List.of(id));
        when(client.fetch(id)).thenThrow(new CityDictionaryUnavailableException(id, new RuntimeException("boom")));

        int processed = service.processBatch(50);

        assertThat(processed).isZero();
        verify(committer).commitFailure(eq(id), any(), eq(NOW));
        verify(committer, never()).commitSuccess(any());
    }

    @Test
    void returnsZeroWhenQueueEmpty() {
        when(clock.now()).thenReturn(NOW);
        when(queue.claimBatch(anyInt(), any(), anyInt())).thenReturn(List.of());

        assertThat(service.processBatch(50)).isZero();
        verifyNoInteractions(client, committer);
    }
}
