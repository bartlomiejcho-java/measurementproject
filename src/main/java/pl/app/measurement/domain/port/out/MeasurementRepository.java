package pl.app.measurement.domain.port.out;

import pl.app.measurement.domain.model.CityStats1H;
import pl.app.measurement.domain.model.Measurement;

import java.time.Instant;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MeasurementRepository {
    void save(Measurement measurement);
    boolean existsBySensorAndMeasuredAt(UUID sensorId, Instant measuredAt);
    Optional<CityStats1H> aggregateLastHour(UUID cityId, Instant now);
    boolean hasAnyMeasurementForCity(UUID cityId);
    List<ReportFileWriter.WorstCityRow> worstCitiesPm10ForMonth(YearMonth month);
}
