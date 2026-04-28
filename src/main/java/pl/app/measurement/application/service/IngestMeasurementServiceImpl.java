package pl.app.measurement.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.app.measurement.domain.command.IngestMeasurementCommand;
import pl.app.measurement.domain.model.Measurement;
import pl.app.measurement.domain.model.MeasurementValues;
import pl.app.measurement.domain.model.exception.DuplicateMeasurementException;
import pl.app.measurement.domain.model.exception.MeasurementInFutureException;
import pl.app.measurement.domain.port.in.IngestMeasurementUseCase;
import pl.app.measurement.domain.port.out.CityEnrichmentQueueRepository;
import pl.app.measurement.domain.port.out.CityRepository;
import pl.app.measurement.domain.port.out.ClockProvider;
import pl.app.measurement.domain.port.out.MeasurementRepository;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IngestMeasurementServiceImpl implements IngestMeasurementUseCase {

    private final MeasurementRepository measurements;
    private final CityRepository cities;
    private final CityEnrichmentQueueRepository enrichmentQueue;
    private final ClockProvider clock;

    @Override
    @Transactional
    public void ingest(IngestMeasurementCommand command) {
        Instant now = clock.now();
        if (command.measuredAt().isAfter(now)) {
            throw new MeasurementInFutureException(command.measuredAt(), now);
        }
        if (measurements.existsBySensorAndMeasuredAt(command.sensorId(), command.measuredAt())) {
            throw new DuplicateMeasurementException(command.sensorId(), command.measuredAt());
        }
        Measurement measurement = new Measurement(
                command.sensorId(), command.cityId(),
                new MeasurementValues(command.pm10(), command.co(), command.no2()),
                command.measuredAt());
        measurements.save(measurement);
        if (!cities.existsById(command.cityId())) {
            enrichmentQueue.enqueueIfAbsent(command.cityId(), now);
        }
    }
}
