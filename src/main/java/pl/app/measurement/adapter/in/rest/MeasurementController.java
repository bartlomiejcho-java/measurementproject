package pl.app.measurement.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import pl.app.measurement.adapter.in.rest.generated.api.MeasurementApi;
import pl.app.measurement.adapter.in.rest.generated.dto.IngestMeasurementRequest;
import pl.app.measurement.domain.port.in.IngestMeasurementUseCase;

@RestController
@RequiredArgsConstructor
class MeasurementController implements MeasurementApi {

    private final IngestMeasurementUseCase useCase;
    private final RestMapper mapper;

    @Override
    public void ingestMeasurement(IngestMeasurementRequest request) {
        useCase.ingest(mapper.toCommand(request));
    }
}
