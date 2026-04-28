package pl.app.measurement.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import pl.app.measurement.adapter.out.persistence.jpa.MeasurementJpaRepository;
import pl.app.measurement.domain.model.CityStats1H;
import pl.app.measurement.domain.model.Measurement;
import pl.app.measurement.domain.port.out.MeasurementRepository;
import pl.app.measurement.domain.port.out.ReportFileWriter;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class MeasurementRepositoryAdapter implements MeasurementRepository {

    private static final Duration ONE_HOUR = Duration.ofHours(1);

    private static final String AGGREGATE_LAST_HOUR_SQL = """
            SELECT AVG(no2),  MAX(no2),  MIN(no2),
                   AVG(co),   MAX(co),   MIN(co),
                   AVG(pm10), MAX(pm10), MIN(pm10)
              FROM measurement
             WHERE city_id = ?
               AND measured_at >= ?
               AND measured_at <= ?
            """;

    private final MeasurementJpaRepository jpa;
    private final JdbcTemplate jdbc;
    private final PersistenceMapper mapper;

    @Override
    public void save(Measurement measurement) {
        jpa.save(mapper.toEntity(measurement));
    }

    @Override
    public boolean existsBySensorAndMeasuredAt(UUID sensorId, Instant measuredAt) {
        return jpa.existsBySensorIdAndMeasuredAt(sensorId, measuredAt);
    }

    @Override
    public Optional<CityStats1H> aggregateLastHour(UUID cityId, Instant now) {
        return jdbc.query(
                AGGREGATE_LAST_HOUR_SQL,
                rs -> {
                    if (!rs.next()) {
                        return Optional.empty();
                    }
                    BigDecimal avgNo2 = rs.getBigDecimal(1);
                    if (avgNo2 == null) {
                        return Optional.empty();
                    }
                    return Optional.of(new CityStats1H(
                            avgNo2,             rs.getBigDecimal(2), rs.getBigDecimal(3),
                            rs.getBigDecimal(4), rs.getBigDecimal(5), rs.getBigDecimal(6),
                            rs.getBigDecimal(7), rs.getBigDecimal(8), rs.getBigDecimal(9)));
                },
                cityId, Timestamp.from(now.minus(ONE_HOUR)), Timestamp.from(now));
    }

    @Override
    public boolean hasAnyMeasurementForCity(UUID cityId) {
        return jpa.existsByCityId(cityId);
    }

    @Override
    public List<ReportFileWriter.WorstCityRow> worstCitiesPm10ForMonth(YearMonth month) {
        Instant start = month.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant end   = month.plusMonths(1).atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return jdbc.query(
                "SELECT out_city_name, out_region_name, out_avg_pm10 FROM report_worst_cities_pm10(?, ?)",
                (rs, i) -> new ReportFileWriter.WorstCityRow(
                        rs.getString(1), rs.getString(2), rs.getBigDecimal(3)),
                Timestamp.from(start), Timestamp.from(end));
    }
}
