package pl.app.measurement.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.app.measurement.domain.port.out.MeasurementRepository;
import pl.app.measurement.domain.port.out.ReportFileWriter;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MonthlyReportServiceTest {

    @Mock
    private MeasurementRepository measurements;

    @Mock
    private ReportFileWriter writer;

    @InjectMocks
    private MonthlyReportServiceImpl service;

    @Test
    void producesReportForGivenMonth() {
        YearMonth month = YearMonth.of(2026, 3);
        List<ReportFileWriter.WorstCityRow> rows = List.of(
                new ReportFileWriter.WorstCityRow("Warszawa", "Mazowieckie", new BigDecimal("23.2")));
        when(measurements.worstCitiesPm10ForMonth(month)).thenReturn(rows);
        when(writer.writeWorstCitiesPm10(eq(month), eq(rows))).thenReturn(Path.of("/tmp/r.csv"));

        Path path = service.generate(month);

        assertThat(path).isEqualTo(Path.of("/tmp/r.csv"));
    }
}
