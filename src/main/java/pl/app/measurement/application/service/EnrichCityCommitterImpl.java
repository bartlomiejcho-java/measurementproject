package pl.app.measurement.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.app.measurement.domain.model.City;
import pl.app.measurement.domain.port.out.CityEnrichmentQueueRepository;
import pl.app.measurement.domain.port.out.CityRepository;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EnrichCityCommitterImpl implements EnrichCityCommitter {

    private final CityRepository cities;
    private final CityEnrichmentQueueRepository queue;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void commitSuccess(City city) {
        cities.upsert(city);
        queue.markSuccess(city.cityId());
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void commitFailure(UUID cityId, String error, Instant attemptedAt) {
        queue.markFailure(cityId, error, attemptedAt);
    }
}
