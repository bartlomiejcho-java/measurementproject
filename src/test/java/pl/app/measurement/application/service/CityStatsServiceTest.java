package pl.app.measurement.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.app.measurement.domain.command.GetCityStats1HCommand;
import pl.app.measurement.domain.model.City;
import pl.app.measurement.domain.model.CityStats1H;
import pl.app.measurement.domain.model.exception.CityNotFoundException;
import pl.app.measurement.domain.port.out.CityRepository;
import pl.app.measurement.domain.port.out.ClockProvider;
import pl.app.measurement.domain.port.out.MeasurementRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CityStatsServiceTest {

    private static final Instant NOW = Instant.parse("2026-04-27T10:00:00Z");

    @Mock
    private MeasurementRepository measurements;

    @Mock
    private CityRepository cities;

    @Mock
    private ClockProvider clock;

    @InjectMocks
    private CityStatsServiceImpl service;

    @Test
    void returnsStatsWhenCityEnrichedAndRegionMatches() {
        UUID region = UUID.randomUUID();
        UUID city = UUID.randomUUID();
        CityStats1H stats = new CityStats1H(
                new BigDecimal("23.1"), new BigDecimal("22.31"), new BigDecimal("21.24"),
                new BigDecimal("12.43"), new BigDecimal("12.46"), new BigDecimal("12.39"),
                new BigDecimal("0.29"), new BigDecimal("0.3"), new BigDecimal("0.27"));
        when(clock.now()).thenReturn(NOW);
        when(cities.findById(city)).thenReturn(Optional.of(new City(city, region, "X", "Y", "PL", NOW)));
        when(measurements.aggregateLastHour(city, NOW)).thenReturn(Optional.of(stats));

        CityStats1H result = service.getStats(new GetCityStats1HCommand(region, city));

        assertThat(result).isEqualTo(stats);
    }

    @Test
    void throwsWhenRegionDoesNotMatchEnrichedCity() {
        UUID region = UUID.randomUUID();
        UUID otherRegion = UUID.randomUUID();
        UUID city = UUID.randomUUID();
        when(cities.findById(city)).thenReturn(Optional.of(new City(city, otherRegion, "X", "Y", "PL", NOW)));

        assertThatThrownBy(() -> service.getStats(new GetCityStats1HCommand(region, city)))
                .isInstanceOf(CityNotFoundException.class);
    }

    @Test
    void returnsStatsWhenCityNotYetEnrichedButHasMeasurements() {
        UUID region = UUID.randomUUID();
        UUID city = UUID.randomUUID();
        CityStats1H stats = new CityStats1H(
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        when(clock.now()).thenReturn(NOW);
        when(cities.findById(city)).thenReturn(Optional.empty());
        when(measurements.hasAnyMeasurementForCity(city)).thenReturn(true);
        when(measurements.aggregateLastHour(city, NOW)).thenReturn(Optional.of(stats));

        CityStats1H result = service.getStats(new GetCityStats1HCommand(region, city));

        assertThat(result).isEqualTo(stats);
    }

    @Test
    void throwsWhenCityCompletelyUnknown() {
        UUID region = UUID.randomUUID();
        UUID city = UUID.randomUUID();
        when(cities.findById(city)).thenReturn(Optional.empty());
        when(measurements.hasAnyMeasurementForCity(city)).thenReturn(false);

        assertThatThrownBy(() -> service.getStats(new GetCityStats1HCommand(region, city)))
                .isInstanceOf(CityNotFoundException.class);
    }
}
