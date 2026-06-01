package com.smartweather.advisor.infrastructure.openweathermap;

import com.smartweather.advisor.application.port.WeatherProviderPort;
import com.smartweather.advisor.domain.model.WeatherData;
import com.smartweather.advisor.infrastructure.config.OpenWeatherMapProperties;
import com.smartweather.advisor.shared.error.CityNotFoundException;
import com.smartweather.advisor.shared.error.WeatherProviderException;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OpenWeatherMapClient implements WeatherProviderPort {

    private final RestClient restClient;
    private final OpenWeatherMapProperties properties;
    private final OpenWeatherMapMapper mapper;

    public OpenWeatherMapClient(
            RestClient openWeatherMapRestClient,
            OpenWeatherMapProperties properties,
            OpenWeatherMapMapper mapper
    ) {
        this.restClient = openWeatherMapRestClient;
        this.properties = properties;
        this.mapper = mapper;
    }

    @Override
    public WeatherData getCurrentWeather(String city) {
        if (!StringUtils.hasText(properties.apiKey())) {
            throw new WeatherProviderException("La API key de OpenWeatherMap no esta configurada.");
        }

        try {
            OpenWeatherMapResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/weather")
                            .queryParam("q", city)
                            .queryParam("appid", properties.apiKey())
                            .queryParam("units", properties.units())
                            .queryParam("lang", properties.language())
                            .build())
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, clientResponse) -> {
                        if (clientResponse.getStatusCode().value() == 404) {
                            throw new CityNotFoundException(city);
                        }
                        throw new WeatherProviderException("El proveedor meteorologico rechazo la solicitud.");
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (request, clientResponse) -> {
                        throw new WeatherProviderException("El proveedor meteorologico no esta disponible temporalmente.");
                    })
                    .body(OpenWeatherMapResponse.class);

            if (response == null || response.main() == null) {
                throw new WeatherProviderException("El proveedor meteorologico devolvio datos incompletos.");
            }

            return mapper.toDomain(response);
        } catch (CityNotFoundException | WeatherProviderException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new WeatherProviderException("No fue posible conectar con el proveedor meteorologico.", exception);
        }
    }
}
