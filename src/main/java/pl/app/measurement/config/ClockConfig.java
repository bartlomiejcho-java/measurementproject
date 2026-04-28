package pl.app.measurement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.app.measurement.domain.port.out.ClockProvider;

import java.time.Clock;
import java.time.Instant;

@Configuration
class ClockConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    ClockProvider clockProvider(Clock clock) {
        return () -> Instant.now(clock);
    }
}
