package pl.app.measurement.domain.port.in;

import pl.app.measurement.domain.command.IngestMeasurementCommand;

public interface IngestMeasurementUseCase {
    void ingest(IngestMeasurementCommand command);
}
