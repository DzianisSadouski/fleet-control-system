package by.bsuir.fleet.infrastructure.integration;

public record WeatherSnapshot(Double temperatureC, Double windKmh, Double precipitationMm) {
    public String summary() {
        String temperature = temperatureC == null ? "н/д" : String.format("%.1f °C", temperatureC);
        String wind = windKmh == null ? "н/д" : String.format("%.1f км/ч", windKmh);
        String rain = precipitationMm == null ? "0" : String.format("%.1f мм", precipitationMm);
        return "Погода: " + temperature + ", ветер " + wind + ", осадки " + rain;
    }
}
