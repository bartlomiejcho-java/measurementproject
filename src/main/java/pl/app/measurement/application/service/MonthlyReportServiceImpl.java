package pl.app.measurement.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.app.measurement.domain.port.in.GenerateMonthlyReportUseCase;
import pl.app.measurement.domain.port.out.MeasurementRepository;
import pl.app.measurement.domain.port.out.ReportFileWriter;

import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MonthlyReportServiceImpl implements GenerateMonthlyReportUseCase {

    private final MeasurementRepository measurements;
    private final ReportFileWriter writer;

    @Override
    @Transactional(readOnly = true)
    public Path generate(YearMonth month) {
        List<ReportFileWriter.WorstCityRow> rows = measurements.worstCitiesPm10ForMonth(month);
        return writer.writeWorstCitiesPm10(month, rows);
    }
}
