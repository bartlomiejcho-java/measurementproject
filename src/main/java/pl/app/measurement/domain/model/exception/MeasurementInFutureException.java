package pl.app.measurement.domain.model.exception;

import java.time.Instant;

public final class MeasurementInFutureException extends DomainException {
    public MeasurementInFutureException(Instant measuredAt, Instant now) {
        super("measuredAt %s is in the future (now=%s)".formatted(measuredAt, now));
    }
}
