package pl.app.measurement.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import pl.app.measurement.adapter.in.rest.generated.api.CityStatsApi;
import pl.app.measurement.adapter.in.rest.generated.dto.CityStats1HDto;
import pl.app.measurement.domain.command.GetCityStats1HCommand;
import pl.app.measurement.domain.port.in.GetCityStats1HUseCase;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
class CityStatsController implements CityStatsApi {

    private final GetCityStats1HUseCase useCase;
    private final RestMapper mapper;

    @Override
    public CityStats1HDto getCityStats1H(UUID regionId, UUID cityId) {
        return mapper.toDto(useCase.getStats(new GetCityStats1HCommand(regionId, cityId)));
    }
}
