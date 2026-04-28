package pl.app.measurement.adapter.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;
import pl.app.measurement.config.EnrichmentProperties;
import pl.app.measurement.domain.port.in.EnrichCityUseCase;

@Slf4j
@Component
@RequiredArgsConstructor
public class EnrichCityJob extends QuartzJobBean {

    private final EnrichCityUseCase useCase;
    private final EnrichmentProperties properties;

    @Override
    protected void executeInternal(JobExecutionContext context) {
        int processed = useCase.processBatch(properties.batchSize());
        if (processed > 0) {
            log.info("enriched {} cities", processed);
        }
    }
}
