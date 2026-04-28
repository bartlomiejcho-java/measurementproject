package pl.app.measurement.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import pl.app.measurement.adapter.in.rest.generated.api.RegionStatsApi;
import pl.app.measurement.adapter.in.rest.generated.dto.RegionStats5MDto;
import pl.app.measurement.domain.command.GetRegionStats5MCommand;
import pl.app.measurement.domain.port.in.GetRegionStats5MUseCase;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
class RegionStatsController implements RegionStatsApi {

    private final GetRegionStats5MUseCase useCase;
    private final RestMapper mapper;

    @Override
    public RegionStats5MDto getRegionStats5M(UUID regionId) {
        return mapper.toDto(useCase.getStats(new GetRegionStats5MCommand(regionId)));
    }
}
