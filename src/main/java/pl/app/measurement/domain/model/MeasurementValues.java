package pl.app.measurement.domain.model;

import java.math.BigDecimal;

public record MeasurementValues(BigDecimal pm10, BigDecimal co, BigDecimal no2) {
    public MeasurementValues {
        if (pm10 == null || co == null || no2 == null) {
            throw new IllegalArgumentException("indicator values must be non-null");
        }
        if (pm10.signum() < 0 || co.signum() < 0 || no2.signum() < 0) {
            throw new IllegalArgumentException("indicator values must be non-negative");
        }
    }
}
