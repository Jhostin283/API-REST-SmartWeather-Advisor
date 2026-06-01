# SmartWeather Advisor

API REST en Spring Boot que consulta OpenWeatherMap y genera recomendaciones meteorologicas personalizadas.

## Endpoint principal

```http
GET /api/v1/weather-insights?city=Lima&profile=turista
```

Perfiles soportados:

- `turista`
- `atleta`
- `estudiante`
- `trabajador`

## Configuracion

Define tu API key de OpenWeatherMap:

```powershell
$env:OPENWEATHERMAP_API_KEY="tu_api_key"
```

Luego ejecuta:

```powershell
mvn spring-boot:run
```

Tambien puedes usar el perfil local incluido en esta maquina:

```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

La aplicacion usa el puerto `9005` para evitar conflictos con servicios comunes y rangos reservados por Windows.

Prueba rapida:

```powershell
curl "http://localhost:9005/api/v1/weather-insights?city=Lima&profile=turista"
```

## Documentacion Swagger/OpenAPI

Al levantar la aplicacion, la documentacion interactiva queda disponible en:

```text
http://localhost:9005/swagger-ui.html
```

El contrato OpenAPI en JSON queda disponible en:

```text
http://localhost:9005/v3/api-docs
```

Desde Swagger UI puedes probar el endpoint, ver parametros, codigos HTTP, DTOs y ejemplos de respuesta.

## Coleccion Postman

Importa este archivo en Postman:

```text
postman/SmartWeather-Advisor.postman_collection.json
```

La coleccion usa la variable `baseUrl` con el valor `http://localhost:9005` e incluye pruebas para los perfiles `turista`, `atleta`, `estudiante`, `trabajador` y errores comunes.

## Ejemplo de respuesta

```json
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
      "notRecommendedActivities": [
        "No hay actividades especialmente restringidas para estas condiciones."
      ],
      "clothingRecommendations": [
        "Usar ropa comoda y ligera."
      ],
      "weatherAlerts": [
        {
          "type": "general",
          "severity": "info",
          "message": "No hay alertas climaticas relevantes en este momento."
        }
      ],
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
```

## Arquitectura

```text
src/main/java/com/smartweather/advisor
  application/
    port/
    usecase/
  domain/
    model/
    service/
  infrastructure/
    config/
    openweathermap/
  presentation/
    controller/
    dto/
    error/
    mapper/
  shared/
    error/
```

## Flujo del proceso

```mermaid
flowchart TD
    A["Cliente llama GET /api/v1/weather-insights"] --> B["WeatherInsightsController"]
    B --> C{"Parametros validos?"}
    C -- "No" --> D["GlobalExceptionHandler responde 400 o 422"]
    C -- "Si" --> E["GetWeatherInsightsUseCase"]
    E --> F["WeatherProviderPort"]
    F --> G["OpenWeatherMapClient"]
    G --> H{"OpenWeatherMap responde OK?"}
    H -- "No" --> I["Mapear error externo a 404 o 503"]
    H -- "Si" --> J["OpenWeatherMapMapper normaliza datos"]
    J --> K["RecommendationEngine"]
    K --> L["Reglas generales"]
    L --> M["Reglas por perfil"]
    M --> N["Calculo de comfortLevel y riskLevel"]
    N --> O["WeatherInsightResponseMapper"]
    O --> P["Respuesta 200 con insights personalizados"]
```

## Reglas de negocio

El sistema transforma datos climaticos en recomendaciones propias:

- Temperatura y sensacion termica definen prendas concretas como abrigo, manga larga, ropa transpirable, bermuda, gorra o calzado cerrado.
- Humedad alta incrementa riesgo de fatiga e incomodidad.
- Viento fuerte limita actividades en zonas abiertas y agrega recomendacion de cortaviento.
- Lluvia o tormenta prioriza actividades bajo techo.
- Si OpenWeatherMap no entrega probabilidad de lluvia, la API devuelve `0` cuando no hay evidencia de lluvia en el clima actual.
- Cada perfil modifica el enfoque:
  - `turista`: movilidad, turismo urbano, alternativas bajo techo.
  - `atleta`: intensidad, hidratacion, seguridad fisica.
  - `estudiante`: traslado, puntualidad, proteccion de materiales.
  - `trabajador`: traslado laboral, presentacion, productividad y trabajo exterior.

## Errores

La API responde con una estructura estable:

```json
{
  "error": {
    "code": "UNSUPPORTED_PROFILE",
    "message": "El perfil indicado no esta soportado.",
    "details": [
      {
        "field": "profile",
        "value": "desarrollador",
        "issue": "Perfil no soportado: desarrollador",
        "allowedValues": ["turista", "atleta", "estudiante", "trabajador"]
      }
    ],
    "timestamp": "2026-06-01T14:30:00Z"
  }
}
```

Codigos principales:

- `400 Bad Request`: parametros requeridos faltantes.
- `404 Not Found`: ciudad no encontrada por OpenWeatherMap.
- `422 Unprocessable Entity`: perfil no soportado.
- `503 Service Unavailable`: API key ausente, proveedor caido o error de conexion.
- `500 Internal Server Error`: error inesperado.

## Casos de uso

- Turista: decide si conviene caminar, visitar espacios abiertos o preferir actividades bajo techo.
- Atleta: evalua si debe entrenar afuera, reducir intensidad o moverse a entrenamiento indoor.
- Estudiante: planifica ropa, mochila, paraguas y tiempo extra de traslado.
- Trabajador: organiza commute, reuniones y precauciones si trabaja en exteriores.
