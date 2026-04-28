package pl.app.measurement.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.jdbc.Sql;
import pl.app.measurement.domain.port.in.GenerateMonthlyReportUseCase;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MonthlyReportIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private GenerateMonthlyReportUseCase useCase;

    @Value("${app.report.output-dir}")
    private String outputDir;

    @Test
    @Sql("/sql/monthly-report-top-cities.sql")
    void writesCsvWithTopCities() throws Exception {
        YearMonth month = YearMonth.now().minusMonths(1);

        Path file = useCase.generate(month);

        assertThat(Files.exists(file)).isTrue();
        List<String> lines = Files.readAllLines(file);
        assertThat(lines.get(0)).isEqualTo("CITY,REGION,PM10");
        assertThat(lines.get(1)).startsWith("Warszawa,Mazowieckie,");
    }
}
