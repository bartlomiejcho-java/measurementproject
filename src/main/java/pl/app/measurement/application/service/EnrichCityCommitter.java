package pl.app.measurement.application.service;

import pl.app.measurement.domain.model.City;

import java.time.Instant;
import java.util.UUID;

public interface EnrichCityCommitter {

    void commitSuccess(City city);

    void commitFailure(UUID cityId, String error, Instant attemptedAt);
}
