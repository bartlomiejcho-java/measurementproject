package pl.app.measurement.adapter.out.file;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pl.app.measurement.domain.port.out.ReportFileWriter;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class CsvReportFileWriter implements ReportFileWriter {

    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyyMM");

    private final Path outputDir;

    public CsvReportFileWriter(@Value("${app.report.output-dir}") String outputDir) {
        this.outputDir = Paths.get(outputDir);
    }

    @Override
    public Path writeWorstCitiesPm10(YearMonth month, List<WorstCityRow> rows) {
        try {
            Files.createDirectories(outputDir);
            Path file = outputDir.resolve("WORST_CITIES_PM10_" + month.format(MONTH_FMT) + ".csv");
            CSVFormat format = CSVFormat.RFC4180.builder().setHeader("CITY", "REGION", "PM10").build();
            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8);
                 CSVPrinter printer = new CSVPrinter(writer, format)) {
                for (WorstCityRow row : rows) {
                    printer.printRecord(row.cityName(), row.regionName(), row.avgPm10());
                }
            }
            return file;
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
