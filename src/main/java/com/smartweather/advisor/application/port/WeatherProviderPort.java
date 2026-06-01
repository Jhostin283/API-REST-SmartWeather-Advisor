package com.smartweather.advisor.application.port;

import com.smartweather.advisor.domain.model.WeatherData;

public interface WeatherProviderPort {
    WeatherData getCurrentWeather(String city);
}
