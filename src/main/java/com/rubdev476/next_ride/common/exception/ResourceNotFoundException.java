package com.rubdev476.next_ride.common.exception;

/**
 * Excepción de dominio no verificada (unchecked) que se lanza cuando un recurso solicitado
 * (como un vehículo, marca o catálogo) no se encuentra registrado en la base de datos.
 * Es interceptada por {@link GlobalExceptionHandler} para responder con HTTP 404 Not Found.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Crea la excepción con un mensaje descriptivo del recurso faltante.
     *
     * @param message detalle del recurso no encontrado (por ejemplo, el ID buscado).
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
