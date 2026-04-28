package pl.app.measurement.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pl.app.measurement.adapter.out.persistence.jpa.CityJpaRepository;
import pl.app.measurement.domain.model.City;
import pl.app.measurement.domain.model.RisingTrendCities;
import pl.app.measurement.domain.port.out.CityRepository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class CityRepositoryAdapter implements CityRepository {

    private final CityJpaRepository jpa;
    private final JdbcTemplate jdbc;
    private final PersistenceMapper mapper;

    @Override
    public Optional<City> findById(UUID cityId) {
        return jpa.findById(cityId).map(mapper::toDomain);
    }

    @Override
    public boolean existsById(UUID cityId) {
        return jpa.existsById(cityId);
    }

    @Override
    public void upsert(City city) {
        jpa.save(mapper.toEntity(city));
    }

    @Override
    public RisingTrendCities risingTrendForRegion(UUID regionId, Instant referenceDate) {
        List<String> co = new ArrayList<>();
        List<String> pm10 = new ArrayList<>();
        jdbc.query(
                "SELECT out_city_name, out_indicator FROM region_rising_trend_5m(?, ?)",
                rs -> {
                    String name = rs.getString(1);
                    String indicator = rs.getString(2);
                    if ("CO".equals(indicator)) {
                        co.add(name);
                    } else if ("PM10".equals(indicator)) {
                        pm10.add(name);
                    }
                },
                regionId, Timestamp.from(referenceDate));
        return new RisingTrendCities(co, pm10);
    }
}
