package pl.app.measurement.adapter.out.persistence;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pl.app.measurement.adapter.out.persistence.entity.CityEntity;
import pl.app.measurement.adapter.out.persistence.entity.MeasurementEntity;
import pl.app.measurement.domain.model.City;
import pl.app.measurement.domain.model.Measurement;

@Mapper
interface PersistenceMapper {

    @Mapping(target = "id",         ignore = true)
    @Mapping(target = "receivedAt", ignore = true)
    @Mapping(target = "pm10",       source = "values.pm10")
    @Mapping(target = "co",         source = "values.co")
    @Mapping(target = "no2",        source = "values.no2")
    MeasurementEntity toEntity(Measurement measurement);

    @Mapping(target = "id", source = "cityId")
    CityEntity toEntity(City city);

    @Mapping(target = "cityId", source = "id")
    City toDomain(CityEntity entity);
}
