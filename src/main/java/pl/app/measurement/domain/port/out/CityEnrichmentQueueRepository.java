package pl.app.measurement.domain.port.out;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface CityEnrichmentQueueRepository {
    void enqueueIfAbsent(UUID cityId, Instant firstSeenAt);
    List<UUID> claimBatch(int limit, Instant retryThreshold, int maxAttempts);
    void markSuccess(UUID cityId);
    void markFailure(UUID cityId, String error, Instant attemptedAt);
}
