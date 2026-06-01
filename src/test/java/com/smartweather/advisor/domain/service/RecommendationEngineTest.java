package com.smartweather.advisor.domain.service;

import com.smartweather.advisor.domain.model.RiskLevel;
import com.smartweather.advisor.domain.model.UserProfile;
import com.smartweather.advisor.domain.model.WeatherData;
import com.smartweather.advisor.domain.model.WeatherInsights;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RecommendationEngineTest {

    private final RecommendationEngine recommendationEngine = new RecommendationEngine();

    @Test
    void athleteReceivesIndoorRecommendationsWhenRainRiskIsHigh() {
        WeatherData weather = new WeatherData(
                "Bogota", "CO", 4.7, -74.0,
                13.0, 12.0, 88, 6.5,
                "Rain", "light rain", 75
        );

        WeatherInsights insights = recommendationEngine.generate(weather, UserProfile.ATHLETE);

        assertThat(insights.riskLevel()).isEqualTo(RiskLevel.MEDIUM);
        assertThat(insights.recommendedActivities()).contains("Entrenamiento indoor.");
        assertThat(insights.notRecommendedActivities()).contains("Running, ciclismo o entrenamiento intenso al aire libre.");
    }

    @Test
    void touristReceivesOutdoorRecommendationsWhenWeatherIsComfortable() {
        WeatherData weather = new WeatherData(
                "Lima", "PE", -12.0, -77.0,
                22.0, 23.0, 65, 3.0,
                "Clouds", "few clouds", 10
        );

        WeatherInsights insights = recommendationEngine.generate(weather, UserProfile.TOURIST);

        assertThat(insights.recommendedActivities()).contains("Realizar caminatas urbanas y visitas a plazas o miradores.");
        assertThat(insights.personalizedAdvice()).contains("Lleva agua, una prenda adicional y una ruta alternativa bajo techo.");
    }
}
