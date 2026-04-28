package pl.app.measurement.domain.model.exception;

import java.util.UUID;

public final class CityNotFoundException extends DomainException {
    public CityNotFoundException(UUID regionId, UUID cityId) {
        super("city %s not found in region %s".formatted(cityId, regionId));
    }
}
