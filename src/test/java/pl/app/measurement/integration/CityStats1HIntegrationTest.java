package pl.app.measurement.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;
import pl.app.measurement.adapter.in.rest.generated.dto.CityStats1HDto;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CityStats1HIntegrationTest extends AbstractPostgresIntegrationTest {

    private static final UUID MIN_AVG_MAX_CITY = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID MIN_AVG_MAX_REGION = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    private static final UUID MISMATCH_CITY = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");

    @Autowired
    private TestRestTemplate rest;

    @Test
    @Sql("/sql/city-stats-1h-min-avg-max.sql")
    void returnsMinAvgMaxForLastHour() {
        var resp = rest.getForEntity(
                "/api/region/{r}/city/{c}/stats/1H", CityStats1HDto.class, MIN_AVG_MAX_REGION, MIN_AVG_MAX_CITY);

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(new BigDecimal(resp.getBody().getMinNO2LastHour())).isEqualByComparingTo("21.24");
        assertThat(new BigDecimal(resp.getBody().getMaxNO2LastHour())).isEqualByComparingTo("23.24");
    }

    @Test
    void unknownCityReturns404() {
        var resp = rest.getForEntity(
                "/api/region/{r}/city/{c}/stats/1H", String.class, UUID.randomUUID(), UUID.randomUUID());
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @Sql("/sql/city-stats-1h-mismatched-region.sql")
    void mismatchedRegionReturns404() {
        var resp = rest.getForEntity(
                "/api/region/{r}/city/{c}/stats/1H", String.class, UUID.randomUUID(), MISMATCH_CITY);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
