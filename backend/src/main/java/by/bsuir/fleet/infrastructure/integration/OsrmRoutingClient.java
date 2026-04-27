package by.bsuir.fleet.infrastructure.integration;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class OsrmRoutingClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public OsrmRoutingClient(RestTemplate restTemplate, @Value("${app.integrations.osrm-base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public Optional<RouteEstimate> estimate(BigDecimal originLat, BigDecimal originLon, BigDecimal destLat, BigDecimal destLon) {
        String url = "%s/route/v1/driving/%s,%s;%s,%s?overview=false"
                .formatted(baseUrl, originLon, originLat, destLon, destLat);
        try {
            OsrmResponse response = restTemplate.getForObject(url, OsrmResponse.class);
            if (response == null || response.routes() == null || response.routes().isEmpty()) {
                return Optional.empty();
            }
            OsrmRoute route = response.routes().getFirst();
            BigDecimal km = BigDecimal.valueOf(route.distance() / 1000).setScale(2, RoundingMode.HALF_UP);
            int minutes = (int) Math.ceil(route.duration() / 60);
            return Optional.of(new RouteEstimate(km, minutes));
        } catch (RestClientException ex) {
            return Optional.empty();
        }
    }

    public record OsrmResponse(List<OsrmRoute> routes) {}
    public record OsrmRoute(double distance, double duration) {}
}
