package pl.app.measurement.adapter.in.rest;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.app.measurement.domain.model.exception.CityDictionaryUnavailableException;
import pl.app.measurement.domain.model.exception.CityNotFoundException;
import pl.app.measurement.domain.model.exception.DuplicateMeasurementException;
import pl.app.measurement.domain.model.exception.MeasurementInFutureException;

import java.net.URI;

@Slf4j
@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(MeasurementInFutureException.class)
    ProblemDetail handleFutureMeasurement(MeasurementInFutureException ex) {
        return problem(HttpStatus.UNPROCESSABLE_ENTITY, "measurement-in-future", ex.getMessage());
    }

    @ExceptionHandler(DuplicateMeasurementException.class)
    ProblemDetail handleDuplicate(DuplicateMeasurementException ex) {
        return problem(HttpStatus.CONFLICT, "duplicate-measurement", ex.getMessage());
    }

    @ExceptionHandler(CityNotFoundException.class)
    ProblemDetail handleCityNotFound(CityNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "city-not-found", ex.getMessage());
    }

    @ExceptionHandler(CityDictionaryUnavailableException.class)
    ProblemDetail handleCityDictionaryUnavailable(CityDictionaryUnavailableException ex) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "city-dictionary-unavailable", ex.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class, IllegalArgumentException.class})
    ProblemDetail handleBadRequest(Exception ex) {
        return problem(HttpStatus.BAD_REQUEST, "validation-error", ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        Throwable root = ex.getMostSpecificCause();
        String msg = root == null ? "" : String.valueOf(root.getMessage());
        if (msg.contains("uq_sensor_measured")) {
            return problem(HttpStatus.CONFLICT, "duplicate-measurement", "duplicate (sensor_id, measured_at)");
        }
        log.error("data integrity violation", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", "data integrity violation");
    }

    private static ProblemDetail problem(HttpStatus status, String slug, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setType(URI.create("urn:problem:" + slug));
        pd.setTitle(slug);
        return pd;
    }
}
