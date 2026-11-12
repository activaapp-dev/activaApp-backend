package com.activaapp.common.api;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
        String code,
        String message,
        List<ErrorDetail> details,
        Instant timestamp,
        String path
) {

    public static ErrorResponse of(String code, String message, List<ErrorDetail> details, String path) {
        return new ErrorResponse(code, message, details == null ? List.of() : details, Instant.now(), path);
    }

    public record ErrorDetail(String field, String message) {
    }
}
