package com.rubdev476.next_ride.common.dto;

import org.springframework.http.HttpStatus;

import java.util.Collections;

/**
 * Envoltorio genérico e inmutable (Java {@code record}) para estandarizar todas las respuestas JSON
 * devueltas por los endpoints REST de Next Ride API, tanto en casos de éxito como de error.
 *
 * @param <T>     tipo del contenido devuelto en el campo {@code data}.
 * @param error   indica {@code true} si la petición falló o {@code false} si fue exitosa.
 * @param message mensaje descriptivo legible del resultado de la operación.
 * @param path    ruta URI de la petición que generó esta respuesta.
 * @param status  código de estado HTTP numérico (ej. 200, 400, 401, 404, 429, 500).
 * @param data    carga útil de la respuesta (lista, objeto, mapa de errores o lista vacía).
 */
public record ApiResponse<T>(
        boolean error,
        String message,
        String path,
        int status,
        T data
) {
    /**
     * Crea una respuesta exitosa con código HTTP 200 OK.
     *
     * @param message mensaje descriptivo del éxito.
     * @param path    URI solicitada.
     * @param data    datos a devolver en la respuesta.
     * @param <T>     tipo de los datos.
     * @return instancia de {@link ApiResponse} con {@code error = false} y {@code status = 200}.
     */
    public static <T> ApiResponse<T> ok(String message, String path, T data) {
        return new ApiResponse<>(false, message, path, HttpStatus.OK.value(), data);
    }

    /**
     * Crea una respuesta exitosa permitiendo indicar un código HTTP personalizado (por ejemplo 201 Created).
     *
     * @param message mensaje descriptivo del éxito.
     * @param path    URI solicitada.
     * @param status  código de estado HTTP.
     * @param data    datos a devolver en la respuesta.
     * @param <T>     tipo de los datos.
     * @return instancia de {@link ApiResponse} con {@code error = false}.
     */
    public static <T> ApiResponse<T> success(String message, String path, int status, T data) {
        return new ApiResponse<>(false, message, path, status, data);
    }

    /**
     * Crea una respuesta de error sin detalle adicional (envía una lista vacía en {@code data}).
     *
     * @param message mensaje explicativo del error.
     * @param path    URI donde ocurrió el error.
     * @param status  código de estado HTTP de error.
     * @return instancia de {@link ApiResponse} con {@code error = true} y {@code data = []}.
     */
    public static ApiResponse<Object> error(String message, String path, int status) {
        return new ApiResponse<>(true, message, path, status, Collections.emptyList());
    }

    /**
     * Crea una respuesta de error incluyendo información estructurada adicional (por ejemplo errores por campo).
     *
     * @param message mensaje explicativo del error.
     * @param path    URI donde ocurrió el error.
     * @param status  código de estado HTTP de error.
     * @param data    detalle adicional del error.
     * @param <T>     tipo del detalle de error.
     * @return instancia de {@link ApiResponse} con {@code error = true}.
     */
    public static <T> ApiResponse<T> error(String message, String path, int status, T data) {
        return new ApiResponse<>(true, message, path, status, data);
    }
}
