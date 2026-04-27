package by.bsuir.fleet.infrastructure.integration;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class OpenMeteoClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public OpenMeteoClient(RestTemplate restTemplate, @Value("${app.integrations.open-meteo-base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public Optional<WeatherSnapshot> current(BigDecimal latitude, BigDecimal longitude) {
        String url = "%s/v1/forecast?latitude=%s&longitude=%s&current=temperature_2m,wind_speed_10m,precipitation"
                .formatted(baseUrl, latitude, longitude);
        try {
            WeatherResponse response = restTemplate.getForObject(url, WeatherResponse.class);
            if (response == null || response.current() == null) {
                return Optional.empty();
            }
            Current current = response.current();
            return Optional.of(new WeatherSnapshot(current.temperatureC(), current.windKmh(), current.precipitationMm()));
        } catch (RestClientException ex) {
            return Optional.empty();
        }
    }

    public record WeatherResponse(Current current) {}
    public record Current(
            @JsonProperty("temperature_2m") Double temperatureC,
            @JsonProperty("wind_speed_10m") Double windKmh,
            @JsonProperty("precipitation") Double precipitationMm
    ) {}
}
