package pl.app.measurement.domain.port.in;

import java.nio.file.Path;
import java.time.YearMonth;

public interface GenerateMonthlyReportUseCase {
    Path generate(YearMonth month);
}
