package pl.app.measurement.domain.model;

import java.time.Instant;
import java.util.UUID;

public record Measurement(
        UUID sensorId,
        UUID cityId,
        MeasurementValues values,
        Instant measuredAt
) {}
