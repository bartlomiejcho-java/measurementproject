package pl.app.measurement.domain.model;

import java.time.Instant;
import java.util.UUID;

public record City(
        UUID cityId,
        UUID regionId,
        String cityName,
        String regionName,
        String country,
        Instant enrichedAt
) {}
