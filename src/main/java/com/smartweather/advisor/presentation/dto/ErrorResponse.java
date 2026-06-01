package com.smartweather.advisor.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Respuesta estandar para errores de la API.")
public record ErrorResponse(ErrorBody error) {

    @Schema(description = "Detalle principal del error.")
    public record ErrorBody(
            @Schema(description = "Codigo interno del error.", example = "UNSUPPORTED_PROFILE")
            String code,
            @Schema(description = "Mensaje legible para el consumidor.", example = "El perfil indicado no esta soportado.")
            String message,
            @Schema(description = "Detalles opcionales por campo.")
            List<ErrorDetail> details,
            @Schema(description = "Fecha y hora del error.")
            Instant timestamp
    ) {
    }

    @Schema(description = "Detalle especifico de validacion o negocio.")
    public record ErrorDetail(
            @Schema(description = "Campo relacionado con el error.", example = "profile")
            String field,
            @Schema(description = "Valor recibido.")
            Object value,
            @Schema(description = "Descripcion tecnica breve.", example = "perfil no permitido")
            String issue,
            @Schema(description = "Valores permitidos cuando aplica.")
            List<String> allowedValues
    ) {
    }
}
