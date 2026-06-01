package com.smartweather.advisor.infrastructure.openweathermap;

import com.smartweather.advisor.domain.model.WeatherData;
import org.springframework.stereotype.Component;

@Component
public class OpenWeatherMapMapper {

    public WeatherData toDomain(OpenWeatherMapResponse response) {
        OpenWeatherMapResponse.Weather weather = response.weather() == null || response.weather().isEmpty()
                ? new OpenWeatherMapResponse.Weather("Unknown", "No description available")
                : response.weather().getFirst();

        return new WeatherData(
                response.name(),
                response.sys() == null ? null : response.sys().country(),
                response.coord() == null ? 0 : response.coord().lat(),
                response.coord() == null ? 0 : response.coord().lon(),
                response.main().temp(),
                response.main().feelsLike(),
                response.main().humidity(),
                response.wind() == null ? 0 : response.wind().speed(),
                weather.main(),
                weather.description(),
                estimateRainProbability(response)
        );
    }

    private Integer estimateRainProbability(OpenWeatherMapResponse response) {
        if (response.rain() != null) {
            double rainVolume = response.rain().oneHour() != null
                    ? response.rain().oneHour()
                    : response.rain().threeHours() == null ? 0 : response.rain().threeHours();

            if (rainVolume >= 5) {
                return 90;
            }
            if (rainVolume >= 2) {
                return 75;
            }
            if (rainVolume > 0) {
                return 60;
            }
        }

        if (response.weather() != null && !response.weather().isEmpty()) {
            String condition = response.weather().getFirst().main();
            if ("Thunderstorm".equalsIgnoreCase(condition)) {
                return 95;
            }
            if ("Rain".equalsIgnoreCase(condition) || "Drizzle".equalsIgnoreCase(condition)) {
                return 70;
            }
        }

        if (response.clouds() != null && response.clouds().all() > 85) {
            return 30;
        }

        return 0;
    }
}
