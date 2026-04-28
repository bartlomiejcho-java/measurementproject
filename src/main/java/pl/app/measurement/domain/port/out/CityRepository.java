package pl.app.measurement.domain.port.out;

import pl.app.measurement.domain.model.City;
import pl.app.measurement.domain.model.RisingTrendCities;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface CityRepository {
    Optional<City> findById(UUID cityId);
    boolean existsById(UUID cityId);
    void upsert(City city);
    RisingTrendCities risingTrendForRegion(UUID regionId, Instant referenceDate);
}
