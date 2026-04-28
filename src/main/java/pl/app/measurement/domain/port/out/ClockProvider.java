package pl.app.measurement.domain.port.out;

import java.time.Instant;

public interface ClockProvider {
    Instant now();
}
