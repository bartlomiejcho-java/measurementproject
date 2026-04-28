package pl.app.measurement.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.app.measurement.domain.command.GetCityStats1HCommand;
import pl.app.measurement.domain.model.City;
import pl.app.measurement.domain.model.CityStats1H;
import pl.app.measurement.domain.model.exception.CityNotFoundException;
import pl.app.measurement.domain.port.in.GetCityStats1HUseCase;
import pl.app.measurement.domain.port.out.CityRepository;
import pl.app.measurement.domain.port.out.ClockProvider;
import pl.app.measurement.domain.port.out.MeasurementRepository;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CityStatsServiceImpl implements GetCityStats1HUseCase {

    private final MeasurementRepository measurements;
    private final CityRepository cities;
    private final ClockProvider clock;

    @Override
    @Transactional(readOnly = true)
    public CityStats1H getStats(GetCityStats1HCommand command) {
        Optional<City> enriched = cities.findById(command.cityId());
        if (enriched.isPresent() && !enriched.get().regionId().equals(command.regionId())) {
            throw new CityNotFoundException(command.regionId(), command.cityId());
        }
        if (enriched.isEmpty() && !measurements.hasAnyMeasurementForCity(command.cityId())) {
            throw new CityNotFoundException(command.regionId(), command.cityId());
        }
        return measurements.aggregateLastHour(command.cityId(), clock.now())
                .orElseGet(CityStatsServiceImpl::emptyStats);
    }

    private static CityStats1H emptyStats() {
        return new CityStats1H(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
