package pl.app.measurement.adapter.out.persistence.jpa;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import pl.app.measurement.adapter.out.persistence.entity.CityEnrichmentQueueEntity;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface CityEnrichmentQueueJpaRepository extends JpaRepository<CityEnrichmentQueueEntity, UUID> {

    @Modifying
    @Query(value = """
           insert into city_enrichment_queue (city_id, first_seen_at, attempts)
           values (:cityId, :firstSeenAt, 0)
           on conflict (city_id) do nothing
           """, nativeQuery = true)
    void enqueueIfAbsent(@Param("cityId") UUID cityId, @Param("firstSeenAt") Instant firstSeenAt);

    @Query(value = """
           select city_id from city_enrichment_queue
           where (last_attempt is null or last_attempt < :threshold)
             and attempts < :maxAttempts
           order by first_seen_at asc
           limit :batchSize
           for update skip locked
           """, nativeQuery = true)
    List<UUID> claimBatch(@Param("threshold") Instant threshold,
                          @Param("maxAttempts") int maxAttempts,
                          @Param("batchSize") int batchSize);

    @Modifying
    @Query(value = """
           update city_enrichment_queue
              set last_attempt = :attemptedAt,
                  last_error   = :error,
                  attempts     = attempts + 1
            where city_id = :cityId
           """, nativeQuery = true)
    void recordFailure(@Param("cityId") UUID cityId,
                       @Param("error") String error,
                       @Param("attemptedAt") Instant attemptedAt);
}
