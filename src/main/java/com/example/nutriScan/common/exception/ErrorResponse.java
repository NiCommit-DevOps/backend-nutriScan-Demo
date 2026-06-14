package com.example.nutriScan.common.exception;

import java.time.LocalDateTime;
import java.util.Map;

import lombok.Builder;

/** Cuerpo de error uniforme para todas las respuestas de la API. */
@Builder
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> validationErrors) {
}
