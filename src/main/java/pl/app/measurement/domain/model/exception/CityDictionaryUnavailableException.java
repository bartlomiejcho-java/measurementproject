package pl.app.measurement.domain.model.exception;

import java.util.UUID;

public final class CityDictionaryUnavailableException extends DomainException {
    public CityDictionaryUnavailableException(UUID cityId, Throwable cause) {
        super("cities dictionary unavailable for cityId %s".formatted(cityId), cause);
    }
}
