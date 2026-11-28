package com.rubdev476.next_ride.common.dto;

import java.util.Collections;

public record ApiErrorResponse<T>(
        boolean error,
        String message,
        String path,
        int status,
        T data
) {
    public static ApiErrorResponse<Object> of(String message, String path, int status) {
        return new ApiErrorResponse<>(true, message, path, status, Collections.emptyList());
    }

    public static <T> ApiErrorResponse<T> of(String message, String path, int status, T data) {
        return new ApiErrorResponse<>(true, message, path, status, data);
    }
}
