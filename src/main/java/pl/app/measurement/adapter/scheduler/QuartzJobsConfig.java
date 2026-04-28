package pl.app.measurement.adapter.scheduler;

import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class QuartzJobsConfig {

    @Bean
    JobDetail enrichCityJobDetail() {
        return JobBuilder.newJob(EnrichCityJob.class)
                .withIdentity("enrichCityJob")
                .storeDurably()
                .build();
    }

    @Bean
    Trigger enrichCityTrigger(JobDetail enrichCityJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(enrichCityJobDetail)
                .withIdentity("enrichCityTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 */1 * * * ?")
                        .withMisfireHandlingInstructionDoNothing())
                .build();
    }

    @Bean
    JobDetail monthlyReportJobDetail() {
        return JobBuilder.newJob(MonthlyReportJob.class)
                .withIdentity("monthlyReportJob")
                .storeDurably()
                .build();
    }

    @Bean
    Trigger monthlyReportTrigger(JobDetail monthlyReportJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(monthlyReportJobDetail)
                .withIdentity("monthlyReportTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 0 1 * ?")
                        .withMisfireHandlingInstructionFireAndProceed())
                .build();
    }
}
