package com.activaapp.common.api;

import org.springframework.http.HttpStatus;

import java.util.List;

public class TooManyRequestsException extends ApiException {

    public TooManyRequestsException(String code, String message,
                                    List<ErrorResponse.ErrorDetail> details) {
        super(HttpStatus.TOO_MANY_REQUESTS, code, message, details);
    }
}
