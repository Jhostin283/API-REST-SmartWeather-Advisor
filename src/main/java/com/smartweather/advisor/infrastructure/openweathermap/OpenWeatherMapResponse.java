package com.smartweather.advisor.infrastructure.openweathermap;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record OpenWeatherMapResponse(
        String name,
        Sys sys,
        Coord coord,
        Main main,
        Wind wind,
        List<Weather> weather,
        Rain rain,
        Clouds clouds
) {
    public record Sys(String country) {
    }

    public record Coord(double lat, double lon) {
    }

    public record Main(
            double temp,
            @JsonProperty("feels_like") double feelsLike,
            int humidity
    ) {
    }

    public record Wind(double speed) {
    }

    public record Weather(String main, String description) {
    }

    public record Rain(@JsonProperty("1h") Double oneHour, @JsonProperty("3h") Double threeHours) {
    }

    public record Clouds(int all) {
    }
}
