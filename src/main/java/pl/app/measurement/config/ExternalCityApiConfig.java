package pl.app.measurement.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.app.measurement.adapter.out.client.generated.ApiClient;
import pl.app.measurement.adapter.out.client.generated.api.DefaultApi;

@Configuration
public class ExternalCityApiConfig {

    @Bean
    public DefaultApi citiesDictionaryApi(@Value("${app.external.cities-dictionary.base-url}") String baseUrl) {
        ApiClient client = new ApiClient();
        client.setBasePath(baseUrl);
        return new DefaultApi(client);
    }
}
