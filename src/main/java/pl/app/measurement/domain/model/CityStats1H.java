package pl.app.measurement.domain.model;

import java.math.BigDecimal;

public record CityStats1H(
        BigDecimal avgNo2, BigDecimal maxNo2, BigDecimal minNo2,
        BigDecimal avgCo,  BigDecimal maxCo,  BigDecimal minCo,
        BigDecimal avgPm10, BigDecimal maxPm10, BigDecimal minPm10
) {}
