package com.smartbank.web;

import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {
    public final HttpStatus status;
    public ApiException(HttpStatus status, String message) { super(message); this.status = status; }
    public static ApiException bad(String m) { return new ApiException(HttpStatus.BAD_REQUEST, m); }
}
