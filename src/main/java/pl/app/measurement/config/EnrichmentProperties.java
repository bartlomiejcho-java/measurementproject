package pl.app.measurement.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.enrichment")
public record EnrichmentProperties(int batchSize, Duration retryInterval, int maxAttempts) {}
