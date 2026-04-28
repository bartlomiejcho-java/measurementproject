package pl.app.measurement.adapter.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;
import pl.app.measurement.domain.port.in.GenerateMonthlyReportUseCase;
import pl.app.measurement.domain.port.out.ClockProvider;

import java.nio.file.Path;
import java.time.YearMonth;
import java.time.ZoneOffset;

@Slf4j
@Component
@RequiredArgsConstructor
public class MonthlyReportJob extends QuartzJobBean {

    private final GenerateMonthlyReportUseCase useCase;
    private final ClockProvider clock;

    @Override
    protected void executeInternal(JobExecutionContext context) {
        YearMonth previous = YearMonth.from(clock.now().atOffset(ZoneOffset.UTC)).minusMonths(1);
        Path path = useCase.generate(previous);
        log.info("monthly report generated at {}", path);
    }
}
