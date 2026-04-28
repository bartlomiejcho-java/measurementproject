package pl.app.measurement.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.app.measurement.adapter.out.persistence.jpa.CityEnrichmentQueueJpaRepository;
import pl.app.measurement.domain.port.out.CityEnrichmentQueueRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class CityEnrichmentQueueRepositoryAdapter implements CityEnrichmentQueueRepository {

    private final CityEnrichmentQueueJpaRepository jpa;

    @Override
    @Transactional
    public void enqueueIfAbsent(UUID cityId, Instant firstSeenAt) {
        jpa.enqueueIfAbsent(cityId, firstSeenAt);
    }

    @Override
    @Transactional
    public List<UUID> claimBatch(int limit, Instant retryThreshold, int maxAttempts) {
        return jpa.claimBatch(retryThreshold, maxAttempts, limit);
    }

    @Override
    @Transactional
    public void markSuccess(UUID cityId) {
        jpa.deleteById(cityId);
    }

    @Override
    @Transactional
    public void markFailure(UUID cityId, String error, Instant attemptedAt) {
        jpa.recordFailure(cityId, error, attemptedAt);
    }
}
