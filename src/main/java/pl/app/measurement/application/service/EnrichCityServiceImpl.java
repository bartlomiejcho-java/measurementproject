package pl.app.measurement.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.app.measurement.config.EnrichmentProperties;
import pl.app.measurement.domain.model.City;
import pl.app.measurement.domain.model.exception.CityDictionaryUnavailableException;
import pl.app.measurement.domain.port.in.EnrichCityUseCase;
import pl.app.measurement.domain.port.out.CityDictionaryClient;
import pl.app.measurement.domain.port.out.CityEnrichmentQueueRepository;
import pl.app.measurement.domain.port.out.ClockProvider;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EnrichCityServiceImpl implements EnrichCityUseCase {

    private final CityEnrichmentQueueRepository queue;
    private final CityDictionaryClient client;
    private final ClockProvider clock;
    private final EnrichCityCommitter committer;
    private final EnrichmentProperties properties;

    @Override
    public int processBatch(int maxItems) {
        Instant now = clock.now();
        Instant threshold = now.minus(properties.retryInterval());
        List<UUID> ids = queue.claimBatch(maxItems, threshold, properties.maxAttempts());
        int succeeded = 0;
        for (UUID id : ids) {
            if (enrichOne(id)) {
                succeeded++;
            }
        }
        return succeeded;
    }

    private boolean enrichOne(UUID id) {
        try {
            City city = client.fetch(id);
            committer.commitSuccess(city);
            return true;
        } catch (CityDictionaryUnavailableException ex) {
            log.warn("city dictionary unavailable for {}: {}", id, ex.getMessage());
            safelyCommitFailure(id, ex.getMessage());
            return false;
        } catch (RuntimeException ex) {
            log.error("unexpected error enriching city {}", id, ex);
            safelyCommitFailure(id, ex.getClass().getSimpleName() + ": " + ex.getMessage());
            return false;
        }
    }

    private void safelyCommitFailure(UUID id, String error) {
        try {
            committer.commitFailure(id, error, clock.now());
        } catch (RuntimeException ex) {
            log.error("could not record failure for city {}", id, ex);
        }
    }
}
