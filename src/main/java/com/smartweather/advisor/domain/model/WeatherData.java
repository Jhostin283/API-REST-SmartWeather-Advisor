package com.smartweather.advisor.domain.model;

public record WeatherData(
        String cityName,
        String country,
        double latitude,
        double longitude,
        double temperatureCelsius,
        double feelsLikeCelsius,
        int humidityPercentage,
        double windSpeedMetersPerSecond,
        String condition,
        String description,
        Integer rainProbabilityPercentage
) {
    public boolean isRainy() {
        return condition != null && condition.equalsIgnoreCase("Rain");
    }

    public boolean isStormy() {
        return condition != null && condition.equalsIgnoreCase("Thunderstorm");
    }
}
