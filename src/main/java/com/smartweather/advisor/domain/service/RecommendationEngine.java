package com.smartweather.advisor.domain.service;

import com.smartweather.advisor.domain.model.ComfortLevel;
import com.smartweather.advisor.domain.model.RiskLevel;
import com.smartweather.advisor.domain.model.UserProfile;
import com.smartweather.advisor.domain.model.WeatherAlert;
import com.smartweather.advisor.domain.model.WeatherData;
import com.smartweather.advisor.domain.model.WeatherInsights;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RecommendationEngine {

    public WeatherInsights generate(WeatherData weather, UserProfile profile) {
        RecommendationDraft draft = new RecommendationDraft();

        applyGeneralRules(weather, draft);
        applyProfileRules(weather, profile, draft);
        applyDefaultMessages(draft);

        return new WeatherInsights(
                calculateComfortLevel(weather),
                calculateRiskLevel(weather),
                draft.recommendedActivities,
                draft.notRecommendedActivities,
                draft.clothingRecommendations,
                draft.weatherAlerts,
                draft.personalizedAdvice
        );
    }

    private void applyDefaultMessages(RecommendationDraft draft) {
        if (draft.recommendedActivities.isEmpty()) {
            draft.recommendedActivities.add("Realizar actividades habituales con precauciones basicas segun el clima.");
        }

        if (draft.notRecommendedActivities.isEmpty()) {
            draft.notRecommendedActivities.add("No hay actividades especialmente restringidas para estas condiciones.");
        }

        if (draft.clothingRecommendations.isEmpty()) {
            draft.clothingRecommendations.add("Usar vestimenta comoda acorde a la temperatura actual.");
        }

        if (draft.weatherAlerts.isEmpty()) {
            draft.weatherAlerts.add(new WeatherAlert("general", "info", "No hay alertas climaticas relevantes en este momento."));
        }

        if (draft.personalizedAdvice.isEmpty()) {
            draft.personalizedAdvice.add("Mantente atento a cambios del clima durante el dia.");
        }
    }

    private void applyGeneralRules(WeatherData weather, RecommendationDraft draft) {
        double temperature = weather.temperatureCelsius();
        double feelsLike = weather.feelsLikeCelsius();
        int rainProbability = rainProbability(weather);

        if (feelsLike < 10) {
            draft.clothingRecommendations.add("Usar abrigo grueso, pantalon largo y calzado cerrado.");
            draft.weatherAlerts.add(new WeatherAlert("temperature", "warning", "La sensacion termica es baja; evita exposicion prolongada sin abrigo."));
        } else if (feelsLike < 18) {
            draft.clothingRecommendations.add("Usar polo o camisa de manga larga con casaca ligera.");
        } else if (feelsLike <= 27) {
            draft.clothingRecommendations.add("Usar polo transpirable, pantalon ligero o bermuda y calzado comodo.");
        } else if (feelsLike <= 34) {
            draft.clothingRecommendations.add("Usar ropa fresca de tela transpirable, gorra o sombrero y protector solar.");
            draft.personalizedAdvice.add("Aumenta la hidratacion durante el dia.");
        } else {
            draft.clothingRecommendations.add("Usar ropa muy ligera, colores claros, gorra o sombrero y proteccion solar alta.");
            draft.weatherAlerts.add(new WeatherAlert("temperature", "danger", "Calor extremo; evita exposicion prolongada al sol."));
        }

        if (Math.abs(temperature - feelsLike) >= 4) {
            draft.personalizedAdvice.add("Planifica tu ropa usando la sensacion termica, no solo la temperatura real.");
        }

        if (weather.humidityPercentage() > 80) {
            draft.weatherAlerts.add(new WeatherAlert("humidity", "info", "La humedad es elevada; puede aumentar la fatiga y la incomodidad."));
            draft.clothingRecommendations.add("Preferir telas transpirables y evitar prendas gruesas o ajustadas.");
        }

        if (isCloudy(weather)) {
            draft.weatherAlerts.add(new WeatherAlert("clouds", "info", "El cielo esta nublado; puede sentirse menos soleado, pero la humedad puede mantener la sensacion de calor."));
            draft.clothingRecommendations.add("Llevar una capa ligera cortaviento si estaras en zonas abiertas o cerca del mar.");
            draft.personalizedAdvice.add("Aunque este nublado, usa proteccion solar si estaras varias horas al aire libre.");
        }

        if (weather.windSpeedMetersPerSecond() > 8) {
            draft.weatherAlerts.add(new WeatherAlert("wind", "warning", "Viento fuerte; ten precaucion en zonas abiertas."));
            draft.clothingRecommendations.add("Usar una chaqueta ligera cortaviento y evitar sombreros o accesorios faciles de volar.");
            draft.notRecommendedActivities.add("Actividades en zonas expuestas al viento.");
        }

        if (rainProbability > 60 || weather.isRainy()) {
            draft.clothingRecommendations.add("Llevar paraguas o impermeable ligero.");
            draft.weatherAlerts.add(new WeatherAlert("rain", "warning", "Alta probabilidad de lluvia; considera rutas y actividades bajo techo."));
        }

        if (weather.isStormy()) {
            draft.weatherAlerts.add(new WeatherAlert("storm", "danger", "Tormenta detectada; evita actividades al aire libre."));
            draft.notRecommendedActivities.add("Cualquier actividad exterior no esencial.");
        }
    }

    private void applyProfileRules(WeatherData weather, UserProfile profile, RecommendationDraft draft) {
        switch (profile) {
            case TOURIST -> applyTouristRules(weather, draft);
            case ATHLETE -> applyAthleteRules(weather, draft);
            case STUDENT -> applyStudentRules(weather, draft);
            case WORKER -> applyWorkerRules(weather, draft);
        }
    }

    private void applyTouristRules(WeatherData weather, RecommendationDraft draft) {
        draft.clothingRecommendations.add("Para turismo, usar zapatillas comodas para caminar y una mochila ligera.");

        if (weather.windSpeedMetersPerSecond() > 8) {
            draft.clothingRecommendations.add("Si visitas playas, miradores o zonas costeras, lleva cortaviento en vez de paraguas.");
        }

        if (isPleasantOutdoorWeather(weather)) {
            draft.recommendedActivities.addAll(List.of(
                    "Realizar caminatas urbanas y visitas a plazas o miradores.",
                    "Tomar tours gastronomicos o recorridos culturales al aire libre."
            ));
        }

        if (rainProbability(weather) > 60 || weather.isRainy()) {
            draft.recommendedActivities.addAll(List.of("Visitar museos, galerias o restaurantes locales.", "Elegir rutas turisticas flexibles bajo techo."));
            draft.notRecommendedActivities.add("Excursiones largas sin proteccion contra lluvia.");
        }

        if (weather.temperatureCelsius() > 30) {
            draft.personalizedAdvice.add("Programa recorridos exteriores temprano o al final de la tarde.");
        }

        draft.personalizedAdvice.add("Lleva agua, una prenda adicional y una ruta alternativa bajo techo.");
    }

    private void applyAthleteRules(WeatherData weather, RecommendationDraft draft) {
        if (weather.isStormy() || rainProbability(weather) > 60) {
            draft.recommendedActivities.addAll(List.of("Entrenamiento indoor.", "Sesion de movilidad, fuerza o tecnica bajo techo."));
            draft.notRecommendedActivities.add("Running, ciclismo o entrenamiento intenso al aire libre.");
        } else if (weather.temperatureCelsius() > 32 || weather.humidityPercentage() > 80) {
            draft.recommendedActivities.add("Entrenamiento ligero en horarios de menor calor.");
            draft.notRecommendedActivities.add("Entrenamiento de alta intensidad al mediodia.");
        } else {
            draft.recommendedActivities.add("Entrenamiento exterior moderado con hidratacion planificada.");
        }

        if (weather.windSpeedMetersPerSecond() > 8) {
            draft.notRecommendedActivities.add("Ciclismo en rutas abiertas.");
        }

        if (weather.feelsLikeCelsius() < 18) {
            draft.personalizedAdvice.add("Realiza un calentamiento mas largo antes de subir la intensidad.");
        }

        draft.personalizedAdvice.add("Monitorea hidratacion, respiracion y fatiga segun la sensacion termica.");
    }

    private void applyStudentRules(WeatherData weather, RecommendationDraft draft) {
        draft.recommendedActivities.add("Planificar traslados con margen suficiente.");

        if (rainProbability(weather) > 50 || weather.isRainy()) {
            draft.clothingRecommendations.add("Usar mochila impermeable o proteger cuadernos y laptop.");
            draft.personalizedAdvice.add("Sal antes de lo habitual para evitar retrasos por lluvia o trafico.");
        }

        if (weather.temperatureCelsius() > 30) {
            draft.personalizedAdvice.add("Lleva agua y evita cargar peso innecesario.");
        }

        if (weather.windSpeedMetersPerSecond() > 8) {
            draft.personalizedAdvice.add("Evita llevar hojas o materiales sueltos durante el traslado.");
        }
    }

    private void applyWorkerRules(WeatherData weather, RecommendationDraft draft) {
        draft.recommendedActivities.add("Organizar traslados y reuniones considerando el estado del clima.");

        if (rainProbability(weather) > 60 || weather.isRainy()) {
            draft.clothingRecommendations.add("Usar calzado resistente al agua y una prenda exterior impermeable.");
            draft.personalizedAdvice.add("Considera salir con anticipacion y revisar rutas alternativas.");
        }

        if (weather.temperatureCelsius() > 32) {
            draft.personalizedAdvice.add("Si trabajas en exteriores, programa pausas e hidratacion frecuente.");
            draft.notRecommendedActivities.add("Trabajo fisico prolongado bajo sol directo sin pausas.");
        }

        if (weather.windSpeedMetersPerSecond() > 8) {
            draft.weatherAlerts.add(new WeatherAlert("wind", "warning", "El viento puede afectar labores de campo, construccion o desplazamientos."));
        }
    }

    private ComfortLevel calculateComfortLevel(WeatherData weather) {
        int rainProbability = rainProbability(weather);
        boolean idealTemperature = weather.feelsLikeCelsius() >= 18 && weather.feelsLikeCelsius() <= 26;
        boolean calm = weather.windSpeedMetersPerSecond() < 6;
        boolean dryEnough = weather.humidityPercentage() < 70;
        boolean lowRain = rainProbability < 30 && !weather.isRainy();

        if (idealTemperature && calm && dryEnough && lowRain) {
            return ComfortLevel.HIGH;
        }

        if (weather.isStormy()
                || weather.feelsLikeCelsius() > 34
                || weather.feelsLikeCelsius() < 8
                || rainProbability > 70
                || weather.windSpeedMetersPerSecond() > 10) {
            return ComfortLevel.LOW;
        }

        return ComfortLevel.MODERATE;
    }

    private RiskLevel calculateRiskLevel(WeatherData weather) {
        if (weather.isStormy()) {
            return RiskLevel.SEVERE;
        }

        if (weather.feelsLikeCelsius() > 35
                || weather.feelsLikeCelsius() < 5
                || weather.windSpeedMetersPerSecond() > 12
                || rainProbability(weather) > 80) {
            return RiskLevel.HIGH;
        }

        if (weather.humidityPercentage() > 80
                || weather.windSpeedMetersPerSecond() > 8
                || rainProbability(weather) > 50
                || weather.isRainy()) {
            return RiskLevel.MEDIUM;
        }

        return RiskLevel.LOW;
    }

    private boolean isPleasantOutdoorWeather(WeatherData weather) {
        return weather.feelsLikeCelsius() >= 18
                && weather.feelsLikeCelsius() <= 28
                && weather.windSpeedMetersPerSecond() <= 8
                && rainProbability(weather) <= 50
                && !weather.isStormy();
    }

    private boolean isCloudy(WeatherData weather) {
        return weather.condition() != null && weather.condition().equalsIgnoreCase("Clouds");
    }

    private int rainProbability(WeatherData weather) {
        return weather.rainProbabilityPercentage() == null ? 0 : weather.rainProbabilityPercentage();
    }

    private static final class RecommendationDraft {
        private final List<String> recommendedActivities = new ArrayList<>();
        private final List<String> notRecommendedActivities = new ArrayList<>();
        private final List<String> clothingRecommendations = new ArrayList<>();
        private final List<WeatherAlert> weatherAlerts = new ArrayList<>();
        private final List<String> personalizedAdvice = new ArrayList<>();
    }
}
