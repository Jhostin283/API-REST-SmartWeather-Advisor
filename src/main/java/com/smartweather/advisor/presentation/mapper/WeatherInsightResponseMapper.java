package com.smartweather.advisor.presentation.mapper;

import com.smartweather.advisor.application.usecase.GetWeatherInsightsUseCase.WeatherInsightResult;
import com.smartweather.advisor.domain.model.WeatherAlert;
import com.smartweather.advisor.domain.model.WeatherData;
import com.smartweather.advisor.domain.model.WeatherInsights;
import com.smartweather.advisor.presentation.dto.WeatherInsightResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class WeatherInsightResponseMapper {

    public WeatherInsightResponse toResponse(WeatherInsightResult result) {
        WeatherData weather = result.weather();
        WeatherInsights insights = result.insights();

        return new WeatherInsightResponse(new WeatherInsightResponse.Data(
                new WeatherInsightResponse.City(
                        weather.cityName(),
                        weather.country(),
                        new WeatherInsightResponse.Coordinates(weather.latitude(), weather.longitude())
                ),
                result.profile().apiValue(),
                new WeatherInsightResponse.Weather(
                        weather.temperatureCelsius(),
                        weather.feelsLikeCelsius(),
                        weather.humidityPercentage(),
                        weather.windSpeedMetersPerSecond(),
                        weather.condition(),
                        weather.description(),
                        weather.rainProbabilityPercentage()
                ),
                new WeatherInsightResponse.Insights(
                        insights.comfortLevel().name().toLowerCase(),
                        insights.riskLevel().name().toLowerCase(),
                        insights.recommendedActivities(),
                        insights.notRecommendedActivities(),
                        insights.clothingRecommendations(),
                        insights.weatherAlerts().stream().map(this::toAlert).toList(),
                        insights.personalizedAdvice()
                ),
                new WeatherInsightResponse.Metadata("OpenWeatherMap", Instant.now(), "v1")
        ));
    }

    private WeatherInsightResponse.Alert toAlert(WeatherAlert alert) {
        return new WeatherInsightResponse.Alert(alert.type(), alert.severity(), alert.message());
    }
}
