package pl.app.measurement.domain.model.exception;

import java.time.Instant;
import java.util.UUID;

public final class DuplicateMeasurementException extends DomainException {
    public DuplicateMeasurementException(UUID sensorId, Instant measuredAt) {
        super("measurement already exists for sensor %s at %s".formatted(sensorId, measuredAt));
    }
}
