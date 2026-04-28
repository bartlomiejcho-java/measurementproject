package pl.app.measurement.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;
import pl.app.measurement.adapter.out.persistence.jpa.CityEnrichmentQueueJpaRepository;
import pl.app.measurement.adapter.out.persistence.jpa.CityJpaRepository;
import pl.app.measurement.domain.port.in.EnrichCityUseCase;
import pl.app.measurement.support.PostgresContainer;

import java.time.Instant;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

class CityEnrichmentIntegrationTest extends AbstractPostgresIntegrationTest {

    private static WireMockServer wireMock;

    @BeforeAll
    static void startWireMock() {
        wireMock = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        wireMock.start();
    }

    @AfterAll
    static void stopWireMock() { wireMock.stop(); }

    @DynamicPropertySource
    static void wireMockUrl(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",      PostgresContainer.INSTANCE::getJdbcUrl);
        registry.add("spring.datasource.username", PostgresContainer.INSTANCE::getUsername);
        registry.add("spring.datasource.password", PostgresContainer.INSTANCE::getPassword);
        registry.add("app.external.cities-dictionary.base-url", () -> wireMock.baseUrl());
    }

    @Autowired
    private EnrichCityUseCase enrichUseCase;

    @Autowired
    private CityEnrichmentQueueJpaRepository queueRepo;

    @Autowired
    private CityJpaRepository cityRepo;

    @Autowired
    private TransactionTemplate tx;

    @BeforeEach
    void resetMock() { wireMock.resetAll(); }

    @Test
    void enrichesCityWhenExternalApiReturns200() {
        UUID id = UUID.randomUUID();
        UUID region = UUID.randomUUID();
        wireMock.stubFor(get(urlEqualTo("/cities/" + id))
                .willReturn(okJson("""
                        {"country":"Poland","city":"Ruda","region":"Śląskie","regionId":"%s"}
                        """.formatted(region))));
        tx.executeWithoutResult(s -> queueRepo.enqueueIfAbsent(id, Instant.now().minusSeconds(120)));

        enrichUseCase.processBatch(10);

        assertThat(cityRepo.existsById(id)).isTrue();
        assertThat(queueRepo.existsById(id)).isFalse();
    }

    @Test
    void leavesInQueueWhenExternalApiFails() {
        UUID id = UUID.randomUUID();
        wireMock.stubFor(get(urlEqualTo("/cities/" + id)).willReturn(serverError()));
        tx.executeWithoutResult(s -> queueRepo.enqueueIfAbsent(id, Instant.now().minusSeconds(120)));

        enrichUseCase.processBatch(10);

        assertThat(queueRepo.existsById(id)).isTrue();
        assertThat(cityRepo.existsById(id)).isFalse();
    }
}
