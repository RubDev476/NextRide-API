package com.rubdev476.next_ride.common.util;

import com.rubdev476.next_ride.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Componente utilitario encargado de escribir respuestas HTTP de error en formato JSON
 * directamente sobre el {@link HttpServletResponse}.
 * Es necesario dentro de filtros de Servlet/Spring Security (como {@code ApiKeyFilter} y
 * {@code GlobalRateLimitFilter}), los cuales se ejecutan antes de Spring MVC y no son alcanzados
 * por {@code @RestControllerAdvice}.
 */
@Component
public class ErrorResponseWriter {

    /** Serializador Jackson inyectado por Spring para convertir {@link ApiResponse} a texto JSON. */
    private final ObjectMapper objectMapper;

    /**
     * Crea el escritor inyectando el {@link ObjectMapper} configurado en la aplicación.
     *
     * @param objectMapper instancia de Jackson para serialización JSON.
     */
    public ErrorResponseWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Construye un {@link ApiResponse} de error y lo escribe en el cuerpo de la respuesta HTTP
     * con el código de estado indicado, cabecera {@code application/json} y codificación UTF-8.
     *
     * @param response respuesta HTTP sobre la que se escribirá el JSON.
     * @param message  mensaje descriptivo del error.
     * @param path     URI de la petición que originó el error.
     * @param status   código HTTP a devolver (por ejemplo 401 o 429).
     * @throws IOException si ocurre un error de entrada/salida al escribir en el stream de respuesta.
     */
    public void write(
            HttpServletResponse response,
            String message,
            String path,
            int status
    ) throws IOException {
        ApiResponse<Object> payload = ApiResponse.error(message, path, status);

        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(payload));
    }
}
