package pl.app.measurement.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.test.context.jdbc.Sql;
import pl.app.measurement.adapter.in.rest.generated.dto.RegionStats5MDto;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RegionTrend5MIntegrationTest extends AbstractPostgresIntegrationTest {

    private static final UUID RISING_REGION = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");
    private static final UUID PARTIAL_REGION = UUID.fromString("88888888-8888-8888-8888-888888888888");

    @Autowired
    private TestRestTemplate rest;

    @Test
    @Sql("/sql/region-trend-5m-rising.sql")
    void detectsStrictRisingTrendForCoOnly() {
        var resp = rest.getForEntity(
                "/api/region/{r}/stats/5M", RegionStats5MDto.class, RISING_REGION);

        assertThat(resp.getBody().getRisingCO5MCities()).contains("Gliwice");
        assertThat(resp.getBody().getRisingPM105MCities()).doesNotContain("Gliwice");
    }

    @Test
    @Sql("/sql/region-trend-5m-partial.sql")
    void excludesCityMissingFirstOrLastDay() {
        var resp = rest.getForEntity(
                "/api/region/{r}/stats/5M", RegionStats5MDto.class, PARTIAL_REGION);
        assertThat(resp.getBody().getRisingCO5MCities()).doesNotContain("Katowice");
    }
}
