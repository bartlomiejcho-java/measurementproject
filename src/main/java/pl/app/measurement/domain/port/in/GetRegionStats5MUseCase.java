package pl.app.measurement.domain.port.in;

import pl.app.measurement.domain.command.GetRegionStats5MCommand;
import pl.app.measurement.domain.model.RisingTrendCities;

public interface GetRegionStats5MUseCase {
    RisingTrendCities getStats(GetRegionStats5MCommand command);
}
