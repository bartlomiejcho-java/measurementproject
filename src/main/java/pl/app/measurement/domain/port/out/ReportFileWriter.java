package pl.app.measurement.domain.port.out;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;

public interface ReportFileWriter {
    record WorstCityRow(String cityName, String regionName, BigDecimal avgPm10) {}
    Path writeWorstCitiesPm10(YearMonth month, List<WorstCityRow> rows);
}
