package pl.app.measurement.adapter.out.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.app.measurement.adapter.out.persistence.entity.MeasurementEntity;

import java.time.Instant;
import java.util.UUID;

public interface MeasurementJpaRepository extends JpaRepository<MeasurementEntity, Long> {

    boolean existsBySensorIdAndMeasuredAt(UUID sensorId, Instant measuredAt);

    boolean existsByCityId(UUID cityId);
}
