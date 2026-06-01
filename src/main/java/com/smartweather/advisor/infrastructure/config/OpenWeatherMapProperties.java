package com.smartweather.advisor.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "openweathermap")
public record OpenWeatherMapProperties(
        String baseUrl,
        String apiKey,
        String units,
        String language,
        int timeoutSeconds
) {
}
