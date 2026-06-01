package com.smartweather.advisor.domain.model;

public record WeatherAlert(
        String type,
        String severity,
        String message
) {
}
