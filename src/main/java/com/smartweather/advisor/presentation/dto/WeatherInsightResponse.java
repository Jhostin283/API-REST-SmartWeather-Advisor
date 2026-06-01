package com.smartweather.advisor.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Respuesta principal con clima normalizado e insights personalizados.")
public record WeatherInsightResponse(Data data) {

    @Schema(description = "Contenedor principal de la respuesta.")
    public record Data(
            @Schema(description = "Ciudad consultada.")
            City city,
            @Schema(description = "Perfil usado para personalizar la recomendacion.", example = "turista")
            String profile,
            @Schema(description = "Datos climaticos normalizados desde OpenWeatherMap.")
            Weather weather,
            @Schema(description = "Interpretacion propia generada por SmartWeather Advisor.")
            Insights insights,
            @Schema(description = "Metadatos de generacion de la respuesta.")
            Metadata metadata
    ) {
    }

    @Schema(description = "Informacion basica de la ciudad.")
    public record City(
            @Schema(description = "Nombre de la ciudad.", example = "Lima")
            String name,
            @Schema(description = "Codigo de pais.", example = "PE")
            String country,
            @Schema(description = "Coordenadas geograficas.")
            Coordinates coordinates
    ) {
    }

    @Schema(description = "Coordenadas de la ciudad.")
    public record Coordinates(
            @Schema(description = "Latitud.", example = "-12.0432")
            double latitude,
            @Schema(description = "Longitud.", example = "-77.0282")
            double longitude
    ) {
    }

    @Schema(description = "Datos climaticos usados para generar recomendaciones.")
    public record Weather(
            @Schema(description = "Temperatura actual en grados Celsius.", example = "22.4")
            double temperatureCelsius,
            @Schema(description = "Sensacion termica en grados Celsius.", example = "23.1")
            double feelsLikeCelsius,
            @Schema(description = "Humedad relativa en porcentaje.", example = "78")
            int humidityPercentage,
            @Schema(description = "Velocidad del viento en metros por segundo.", example = "4.2")
            double windSpeedMetersPerSecond,
            @Schema(description = "Condicion climatica general.", example = "Clouds")
            String condition,
            @Schema(description = "Descripcion localizada del clima.", example = "nubes dispersas")
            String description,
            @Schema(description = "Probabilidad estimada de lluvia si esta disponible.", example = "30")
            Integer rainProbabilityPercentage
    ) {
    }

    @Schema(description = "Recomendaciones, alertas y consejos personalizados.")
    public record Insights(
            @Schema(description = "Nivel de comodidad: high, moderate o low.", example = "moderate")
            String comfortLevel,
            @Schema(description = "Nivel de riesgo: low, medium, high o severe.", example = "low")
            String riskLevel,
            @Schema(description = "Actividades recomendadas segun clima y perfil.")
            List<String> recommendedActivities,
            @Schema(description = "Actividades que conviene evitar.")
            List<String> notRecommendedActivities,
            @Schema(description = "Sugerencias de vestimenta.")
            List<String> clothingRecommendations,
            @Schema(description = "Alertas climaticas relevantes.")
            List<Alert> weatherAlerts,
            @Schema(description = "Consejos especificos para el perfil solicitado.")
            List<String> personalizedAdvice
    ) {
    }

    @Schema(description = "Alerta climatica generada por reglas de negocio.")
    public record Alert(
            @Schema(description = "Tipo de alerta. Ejemplos: general, clouds, rain, wind, temperature, humidity, storm.", example = "clouds")
            String type,
            @Schema(description = "Severidad: info, warning o danger.", example = "warning")
            String severity,
            @Schema(description = "Mensaje de alerta en lenguaje natural.", example = "Alta probabilidad de lluvia; considera rutas y actividades bajo techo.")
            String message
    ) {
    }

    @Schema(description = "Informacion de trazabilidad de la respuesta.")
    public record Metadata(
            @Schema(description = "Fuente externa de datos climaticos.", example = "OpenWeatherMap")
            String source,
            @Schema(description = "Fecha y hora de generacion.")
            Instant generatedAt,
            @Schema(description = "Version de la API.", example = "v1")
            String apiVersion
    ) {
    }
}
