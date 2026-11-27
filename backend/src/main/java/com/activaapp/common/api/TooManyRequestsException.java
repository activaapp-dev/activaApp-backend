package com.activaapp.common.api;

import org.springframework.http.HttpStatus;

import java.util.List;

public class TooManyRequestsException extends ApiException {

    private final Long retryAfterSeconds;

    public TooManyRequestsException(String code, String message,
                                    List<ErrorResponse.ErrorDetail> details) {
        this(code, message, details, null);
    }

    public TooManyRequestsException(String code, String message,
                                    List<ErrorResponse.ErrorDetail> details,
                                    Long retryAfterSeconds) {
        super(HttpStatus.TOO_MANY_REQUESTS, code, message, details);
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public Long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
