package com.smartweather.advisor.presentation.controller;

import com.smartweather.advisor.application.usecase.GetWeatherInsightsUseCase;
import com.smartweather.advisor.domain.model.UserProfile;
import com.smartweather.advisor.presentation.dto.ErrorResponse;
import com.smartweather.advisor.presentation.dto.WeatherInsightResponse;
import com.smartweather.advisor.presentation.mapper.WeatherInsightResponseMapper;
import com.smartweather.advisor.shared.error.UnsupportedProfileException;
import com.smartweather.advisor.shared.error.ValidationException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/weather-insights")
@Tag(
        name = "Recomendaciones climaticas",
        description = "Interpreta el clima de una ciudad y genera consejos personalizados por perfil de usuario."
)
public class WeatherInsightsController {

    private final GetWeatherInsightsUseCase useCase;
    private final WeatherInsightResponseMapper mapper;

    public WeatherInsightsController(GetWeatherInsightsUseCase useCase, WeatherInsightResponseMapper mapper) {
        this.useCase = useCase;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(
            summary = "Obtener recomendaciones climaticas personalizadas",
            description = """
                    Consulta datos actuales de OpenWeatherMap y devuelve una interpretacion propia:
                    actividades recomendadas, actividades no recomendadas, vestimenta, alertas y consejos segun perfil.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Recomendaciones generadas correctamente.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = WeatherInsightResponse.class),
                            examples = @ExampleObject(
                                    name = "Respuesta para turista",
                                    value = """
                                            {
                                              "data": {
                                                "city": {
                                                  "name": "Lima",
                                                  "country": "PE",
                                                  "coordinates": {
                                                    "latitude": -12.0432,
                                                    "longitude": -77.0282
                                                  }
                                                },
                                                "profile": "turista",
                                                "weather": {
                                                  "temperatureCelsius": 22.4,
                                                  "feelsLikeCelsius": 23.1,
                                                  "humidityPercentage": 78,
                                                  "windSpeedMetersPerSecond": 4.2,
                                                  "condition": "Clouds",
                                                  "description": "nubes dispersas",
                                                  "rainProbabilityPercentage": 30
                                                },
                                                "insights": {
                                                  "comfortLevel": "moderate",
                                                  "riskLevel": "low",
                                                  "recommendedActivities": [
                                                    "Realizar caminatas urbanas y visitas a plazas o miradores."
                                                  ],
                                                  "notRecommendedActivities": [],
                                                  "clothingRecommendations": [
                                                    "Usar ropa comoda y ligera."
                                                  ],
                                                  "weatherAlerts": [],
                                                  "personalizedAdvice": [
                                                    "Lleva agua, una prenda adicional y una ruta alternativa bajo techo."
                                                  ]
                                                },
                                                "metadata": {
                                                  "source": "OpenWeatherMap",
                                                  "generatedAt": "2026-06-01T14:30:00Z",
                                                  "apiVersion": "v1"
                                                }
                                              }
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parametro requerido faltante o vacio.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Ciudad no encontrada por el proveedor meteorologico.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = "Perfil no soportado.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "OpenWeatherMap no disponible o API key no configurada.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<WeatherInsightResponse> getWeatherInsights(
            @Parameter(
                    name = "city",
                    description = "Nombre de la ciudad a consultar.",
                    example = "Lima",
                    required = true,
                    in = ParameterIn.QUERY
            )
            @RequestParam(required = false) String city,
            @Parameter(
                    name = "profile",
                    description = "Perfil del usuario. Valores permitidos: turista, atleta, estudiante, trabajador.",
                    example = "turista",
                    required = true,
                    in = ParameterIn.QUERY
            )
            @RequestParam(required = false) String profile
    ) {
        validate(city, profile);
        UserProfile userProfile = parseProfile(profile);
        return ResponseEntity.ok(mapper.toResponse(useCase.execute(city.trim(), userProfile)));
    }

    private void validate(String city, String profile) {
        if (!StringUtils.hasText(city)) {
            throw new ValidationException("El parametro 'city' es obligatorio.");
        }
        if (!StringUtils.hasText(profile)) {
            throw new ValidationException("El parametro 'profile' es obligatorio.");
        }
    }

    private UserProfile parseProfile(String profile) {
        try {
            return UserProfile.from(profile.trim());
        } catch (IllegalArgumentException exception) {
            throw new UnsupportedProfileException(profile);
        }
    }
}
