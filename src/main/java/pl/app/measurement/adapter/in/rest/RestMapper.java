package pl.app.measurement.adapter.in.rest;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import pl.app.measurement.adapter.in.rest.generated.dto.CityStats1HDto;
import pl.app.measurement.adapter.in.rest.generated.dto.IngestMeasurementRequest;
import pl.app.measurement.adapter.in.rest.generated.dto.RegionStats5MDto;
import pl.app.measurement.domain.command.IngestMeasurementCommand;
import pl.app.measurement.domain.model.CityStats1H;
import pl.app.measurement.domain.model.RisingTrendCities;

import java.math.BigDecimal;
import java.time.Instant;

@Mapper
public interface RestMapper {

    @Mapping(target = "sensorId",   source = "sensorId")
    @Mapping(target = "cityId",     source = "cityId")
    @Mapping(target = "pm10",       source = "PM10",      qualifiedByName = "stringToBigDecimal")
    @Mapping(target = "co",         source = "CO",        qualifiedByName = "stringToBigDecimal")
    @Mapping(target = "no2",        source = "NO2",       qualifiedByName = "stringToBigDecimal")
    @Mapping(target = "measuredAt", source = "timestamp", qualifiedByName = "epochSecondToInstant")
    IngestMeasurementCommand toCommand(IngestMeasurementRequest request);

    @Mapping(target = "avgNO2LastHour",  source = "avgNo2",  qualifiedByName = "bigDecimalToString")
    @Mapping(target = "maxNO2LastHour",  source = "maxNo2",  qualifiedByName = "bigDecimalToString")
    @Mapping(target = "minNO2LastHour",  source = "minNo2",  qualifiedByName = "bigDecimalToString")
    @Mapping(target = "avgCOLastHour",   source = "avgCo",   qualifiedByName = "bigDecimalToString")
    @Mapping(target = "maxCOLastHour",   source = "maxCo",   qualifiedByName = "bigDecimalToString")
    @Mapping(target = "minCOLastHour",   source = "minCo",   qualifiedByName = "bigDecimalToString")
    @Mapping(target = "avgPM10LastHour", source = "avgPm10", qualifiedByName = "bigDecimalToString")
    @Mapping(target = "maxPM10LastHour", source = "maxPm10", qualifiedByName = "bigDecimalToString")
    @Mapping(target = "minPM10LastHour", source = "minPm10", qualifiedByName = "bigDecimalToString")
    CityStats1HDto toDto(CityStats1H stats);

    @Mapping(target = "risingCO5MCities",   source = "risingCo5MCities")
    @Mapping(target = "risingPM105MCities", source = "risingPm105MCities")
    RegionStats5MDto toDto(RisingTrendCities trend);

    @Named("stringToBigDecimal")
    default BigDecimal stringToBigDecimal(String value) {
        return new BigDecimal(value);
    }

    @Named("bigDecimalToString")
    default String bigDecimalToString(BigDecimal value) {
        return value.toPlainString();
    }

    @Named("epochSecondToInstant")
    default Instant epochSecondToInstant(Long epochSecond) {
        return Instant.ofEpochSecond(epochSecond);
    }
}
