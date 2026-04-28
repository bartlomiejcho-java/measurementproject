package pl.app.measurement.domain.command;

import java.util.UUID;

public record GetCityStats1HCommand(UUID regionId, UUID cityId) {}
