package pl.app.measurement.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.app.measurement.domain.command.GetRegionStats5MCommand;
import pl.app.measurement.domain.model.RisingTrendCities;
import pl.app.measurement.domain.port.out.CityRepository;
import pl.app.measurement.domain.port.out.ClockProvider;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegionTrendServiceTest {

    @Mock
    private CityRepository cities;

    @Mock
    private ClockProvider clock;

    @InjectMocks
    private RegionTrendServiceImpl service;

    @Test
    void delegatesToRepositoryWithCurrentTime() {
        UUID region = UUID.randomUUID();
        Instant now = Instant.parse("2026-04-27T10:00:00Z");
        RisingTrendCities expected = new RisingTrendCities(List.of("Gliwice"), List.of("Katowice"));
        when(clock.now()).thenReturn(now);
        when(cities.risingTrendForRegion(region, now)).thenReturn(expected);

        RisingTrendCities result = service.getStats(new GetRegionStats5MCommand(region));

        assertThat(result).isEqualTo(expected);
    }
}
