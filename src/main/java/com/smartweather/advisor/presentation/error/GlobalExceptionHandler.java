package com.smartweather.advisor.presentation.error;

import com.smartweather.advisor.domain.model.UserProfile;
import com.smartweather.advisor.presentation.dto.ErrorResponse;
import com.smartweather.advisor.shared.error.CityNotFoundException;
import com.smartweather.advisor.shared.error.UnsupportedProfileException;
import com.smartweather.advisor.shared.error.ValidationException;
import com.smartweather.advisor.shared.error.WeatherProviderException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    ResponseEntity<ErrorResponse> handleValidation(ValidationException exception) {
        String field = exception.getMessage().contains("'city'") ? "city" : "profile";
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", exception.getMessage(),
                List.of(new ErrorResponse.ErrorDetail(field, null, "no debe estar vacio", null)));
    }

    @ExceptionHandler(UnsupportedProfileException.class)
    ResponseEntity<ErrorResponse> handleUnsupportedProfile(UnsupportedProfileException exception) {
        return build(HttpStatus.UNPROCESSABLE_ENTITY, "UNSUPPORTED_PROFILE",
                "El perfil indicado no esta soportado.",
                List.of(new ErrorResponse.ErrorDetail(
                        "profile",
                        exception.profile(),
                        exception.getMessage(),
                        Arrays.stream(UserProfile.values()).map(UserProfile::apiValue).toList()
                )));
    }

    @ExceptionHandler(CityNotFoundException.class)
    ResponseEntity<ErrorResponse> handleCityNotFound(CityNotFoundException exception) {
        return build(HttpStatus.NOT_FOUND, "CITY_NOT_FOUND",
                "No se encontro informacion climatica para la ciudad solicitada.",
                List.of(new ErrorResponse.ErrorDetail("city", exception.city(), "ciudad no encontrada", null)));
    }

    @ExceptionHandler(WeatherProviderException.class)
    ResponseEntity<ErrorResponse> handleProvider(WeatherProviderException exception) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "WEATHER_PROVIDER_UNAVAILABLE",
                exception.getMessage(), List.of());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> handleUnexpected(Exception exception) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR",
                "Ocurrio un error inesperado.", List.of());
    }

    private ResponseEntity<ErrorResponse> build(
            HttpStatus status,
            String code,
            String message,
            List<ErrorResponse.ErrorDetail> details
    ) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(new ErrorResponse.ErrorBody(code, message, details, Instant.now())));
    }
}
