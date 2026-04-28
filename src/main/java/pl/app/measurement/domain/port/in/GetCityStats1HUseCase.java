package pl.app.measurement.domain.port.in;

import pl.app.measurement.domain.command.GetCityStats1HCommand;
import pl.app.measurement.domain.model.CityStats1H;

public interface GetCityStats1HUseCase {
    CityStats1H getStats(GetCityStats1HCommand command);
}
