package pl.app.measurement.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.app.measurement.domain.command.GetRegionStats5MCommand;
import pl.app.measurement.domain.model.RisingTrendCities;
import pl.app.measurement.domain.port.in.GetRegionStats5MUseCase;
import pl.app.measurement.domain.port.out.CityRepository;
import pl.app.measurement.domain.port.out.ClockProvider;

@Service
@RequiredArgsConstructor
public class RegionTrendServiceImpl implements GetRegionStats5MUseCase {

    private final CityRepository cities;
    private final ClockProvider clock;

    @Override
    @Transactional(readOnly = true)
    public RisingTrendCities getStats(GetRegionStats5MCommand command) {
        return cities.risingTrendForRegion(command.regionId(), clock.now());
    }
}
