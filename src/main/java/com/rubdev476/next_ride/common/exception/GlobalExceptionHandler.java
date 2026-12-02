package com.rubdev476.next_ride.common.exception;

import com.rubdev476.next_ride.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejador global de excepciones exclusivo para controladores anotados con {@link RestController}.
 * Intercepta errores ocurridos en la API REST y los transforma en respuestas JSON consistentes
 * con la estructura {@link ApiResponse}, evitando exponer trazas internas al cliente y sin interferir
 * con las vistas HTML de error del panel web administrativo.
 */
@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Maneja {@link ResourceNotFoundException} cuando una entidad consultada por ID no existe en la BD.
     *
     * @param ex      excepción lanzada por la capa de servicio.
     * @param request petición HTTP original.
     * @return respuesta HTTP 404 Not Found con el mensaje de la excepción.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    /**
     * Maneja {@link NoResourceFoundException} cuando se solicita una ruta inexistente dentro de la API.
     *
     * @param ex      excepción de Spring MVC por recurso no encontrado.
     * @param request petición HTTP original.
     * @return respuesta HTTP 404 Not Found con mensaje genérico.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNoResourceFound(
            NoResourceFoundException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.NOT_FOUND, "Resource not found", request);
    }

    /**
     * Maneja {@link MethodArgumentTypeMismatchException} cuando un parámetro de ruta o query
     * no puede convertirse al tipo esperado (por ejemplo, enviar texto donde se espera un ID numérico).
     *
     * @param ex      excepción de desajuste de tipo de argumento.
     * @param request petición HTTP original.
     * @return respuesta HTTP 400 Bad Request indicando qué parámetro es inválido.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Object>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request
    ) {
        String message = "Invalid parameter '" + ex.getName() + "'";
        return build(HttpStatus.BAD_REQUEST, message, request);
    }

    /**
     * Maneja {@link MethodArgumentNotValidException} cuando fallan las validaciones Bean Validation ({@code @Valid}).
     * Recolecta cada campo inválido y su mensaje en un mapa ordenado y lo devuelve en el campo {@code data}.
     *
     * @param ex      excepción con los resultados de validación fallidos.
     * @param request petición HTTP original.
     * @return respuesta HTTP 400 Bad Request con el mapa campo -> mensaje de error.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> fieldErrors.put(err.getField(), err.getDefaultMessage()));

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(
                        "Validation failed",
                        request.getRequestURI(),
                        HttpStatus.BAD_REQUEST.value(),
                        fieldErrors
                ));
    }

    /**
     * Maneja {@link HttpRequestMethodNotSupportedException} cuando se invoca un endpoint
     * con un verbo HTTP no soportado (por ejemplo POST en un endpoint solo GET).
     *
     * @param ex      excepción de método HTTP no permitido.
     * @param request petición HTTP original.
     * @return respuesta HTTP 405 Method Not Allowed.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage(), request);
    }

    /**
     * Red de seguridad para cualquier excepción no controlada explícitamente por los métodos anteriores.
     * Registra el error completo en los logs del servidor y devuelve un mensaje genérico 500 al cliente.
     *
     * @param ex      excepción inesperada capturada.
     * @param request petición HTTP original.
     * @return respuesta HTTP 500 Internal Server Error sin filtrar detalles sensibles.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleUnexpected(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Unhandled exception at {}", request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request);
    }

    /**
     * Método auxiliar que ensambla un {@link ResponseEntity} de error con el formato {@link ApiResponse}.
     *
     * @param status  código HTTP de estado.
     * @param message mensaje de error para el cliente.
     * @param request petición HTTP para incluir su URI en la respuesta.
     * @return {@link ResponseEntity} listo para ser devuelto por el manejador.
     */
    private ResponseEntity<ApiResponse<Object>> build(
            HttpStatus status,
            String message,
            HttpServletRequest request
    ) {
        return ResponseEntity
                .status(status)
                .body(ApiResponse.error(message, request.getRequestURI(), status.value()));
    }
}
