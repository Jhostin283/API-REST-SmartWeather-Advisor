package com.smartweather.advisor.domain.model;

import java.util.List;

public record WeatherInsights(
        ComfortLevel comfortLevel,
        RiskLevel riskLevel,
        List<String> recommendedActivities,
        List<String> notRecommendedActivities,
        List<String> clothingRecommendations,
        List<WeatherAlert> weatherAlerts,
        List<String> personalizedAdvice
) {
}
