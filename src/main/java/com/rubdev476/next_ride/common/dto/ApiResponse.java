package com.rubdev476.next_ride.common.dto;

import org.springframework.http.HttpStatus;

import java.util.Collections;

public record ApiResponse<T>(
        boolean error,
        String message,
        String path,
        int status,
        T data
) {
    public static <T> ApiResponse<T> ok(String message, String path, T data) {
        return new ApiResponse<>(false, message, path, HttpStatus.OK.value(), data);
    }

    public static <T> ApiResponse<T> success(String message, String path, int status, T data) {
        return new ApiResponse<>(false, message, path, status, data);
    }

    public static ApiResponse<Object> error(String message, String path, int status) {
        return new ApiResponse<>(true, message, path, status, Collections.emptyList());
    }

    public static <T> ApiResponse<T> error(String message, String path, int status, T data) {
        return new ApiResponse<>(true, message, path, status, data);
    }
}
