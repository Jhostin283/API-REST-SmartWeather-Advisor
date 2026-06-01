package com.smartweather.advisor.application.usecase;

import com.smartweather.advisor.application.port.WeatherProviderPort;
import com.smartweather.advisor.domain.model.UserProfile;
import com.smartweather.advisor.domain.model.WeatherData;
import com.smartweather.advisor.domain.model.WeatherInsights;
import com.smartweather.advisor.domain.service.RecommendationEngine;
import org.springframework.stereotype.Service;

@Service
public class GetWeatherInsightsUseCase {

    private final WeatherProviderPort weatherProvider;
    private final RecommendationEngine recommendationEngine;

    public GetWeatherInsightsUseCase(
            WeatherProviderPort weatherProvider,
            RecommendationEngine recommendationEngine
    ) {
        this.weatherProvider = weatherProvider;
        this.recommendationEngine = recommendationEngine;
    }

    public WeatherInsightResult execute(String city, UserProfile profile) {
        WeatherData weather = weatherProvider.getCurrentWeather(city);
        WeatherInsights insights = recommendationEngine.generate(weather, profile);
        return new WeatherInsightResult(weather, profile, insights);
    }

    public record WeatherInsightResult(
            WeatherData weather,
            UserProfile profile,
            WeatherInsights insights
    ) {
    }
}
