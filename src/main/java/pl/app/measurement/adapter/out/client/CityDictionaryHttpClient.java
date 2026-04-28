package pl.app.measurement.adapter.out.client;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import pl.app.measurement.adapter.out.client.generated.api.DefaultApi;
import pl.app.measurement.adapter.out.client.generated.dto.CityResponse;
import pl.app.measurement.domain.model.City;
import pl.app.measurement.domain.model.exception.CityDictionaryUnavailableException;
import pl.app.measurement.domain.port.out.CityDictionaryClient;
import pl.app.measurement.domain.port.out.ClockProvider;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CityDictionaryHttpClient implements CityDictionaryClient {

    private static final String CB = "cityDictionary";

    private final DefaultApi api;
    private final ClockProvider clock;

    @Override
    @CircuitBreaker(name = CB, fallbackMethod = "fallback")
    @Retry(name = CB)
    public City fetch(UUID cityId) {
        try {
            CityResponse dto = api.getCityById(cityId);
            return new City(cityId, dto.getRegionId(), dto.getCity(), dto.getRegion(), dto.getCountry(), clock.now());
        } catch (HttpClientErrorException.NotFound nf) {
            throw new CityDictionaryUnavailableException(cityId, nf);
        } catch (RestClientException ex) {
            throw new CityDictionaryUnavailableException(cityId, ex);
        }
    }

    @SuppressWarnings("unused")
    private City fallback(UUID cityId, CallNotPermittedException ex) {
        log.warn("circuit breaker open for cityDictionary, cityId={}", cityId);
        throw new CityDictionaryUnavailableException(cityId, ex);
    }

    @SuppressWarnings("unused")
    private City fallback(UUID cityId, Throwable ex) {
        throw new CityDictionaryUnavailableException(cityId, ex);
    }
}
