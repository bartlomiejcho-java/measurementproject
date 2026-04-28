package pl.app.measurement.domain.model;

import java.util.List;

public record RisingTrendCities(List<String> risingCo5MCities, List<String> risingPm105MCities) {
    public RisingTrendCities {
        risingCo5MCities    = List.copyOf(risingCo5MCities);
        risingPm105MCities  = List.copyOf(risingPm105MCities);
    }
}
