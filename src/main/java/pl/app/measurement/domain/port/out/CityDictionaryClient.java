package pl.app.measurement.domain.port.out;

import pl.app.measurement.domain.model.City;

import java.util.UUID;

public interface CityDictionaryClient {
    City fetch(UUID cityId);
}
