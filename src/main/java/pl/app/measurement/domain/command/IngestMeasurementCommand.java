package pl.app.measurement.domain.command;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record IngestMeasurementCommand(
        UUID sensorId, UUID cityId,
        BigDecimal pm10, BigDecimal co, BigDecimal no2,
        Instant measuredAt
) {}
