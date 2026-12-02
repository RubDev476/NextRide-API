package com.rubdev476.next_ride.security;

import com.rubdev476.next_ride.common.util.ErrorResponseWriter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/**
 * Filtro de seguridad HTTP que valida la clave API (header {@code x-api-key}) en todas las
 * peticiones entrantes hacia la API REST ({@code /api/**}).
 * Extiende {@link OncePerRequestFilter} para garantizar que se ejecute exactamente una vez por petición.
 */
public class ApiKeyFilter extends OncePerRequestFilter {

    /** Bytes UTF-8 de la clave API esperada, precalculados para comparación en tiempo constante. */
    private final byte[] expectedApiKeyBytes;
    /** Utilidad encargada de escribir respuestas de error JSON con el formato estándar ApiResponse. */
    private final ErrorResponseWriter errorResponseWriter;

    /**
     * Construye el filtro con la clave API configurada y el escritor de respuestas de error.
     *
     * @param apiKey clave secreta configurada en {@code api.key}.
     * @param errorResponseWriter componente que serializa errores JSON al cliente HTTP.
     */
    public ApiKeyFilter(String apiKey, ErrorResponseWriter errorResponseWriter) {
        this.expectedApiKeyBytes = apiKey.getBytes(StandardCharsets.UTF_8);
        this.errorResponseWriter = errorResponseWriter;
    }

    /**
     * Intercepta cada petición HTTP dirigida a la cadena de seguridad de la API:
     * permite pasar solicitudes preflight CORS (OPTIONS), valida el encabezado {@code x-api-key}
     * y, si es válido, registra al cliente con el rol {@code ROLE_API_CLIENT} en el contexto de seguridad.
     *
     * @param request petición HTTP entrante.
     * @param response respuesta HTTP saliente.
     * @param filterChain cadena de filtros de Spring Security a continuar si la validación pasa.
     * @throws ServletException si ocurre un error en la cadena de filtros.
     * @throws IOException si ocurre un error de entrada/salida al escribir la respuesta.
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        // Las peticiones OPTIONS son consultas preflight de CORS enviadas por el navegador; se dejan pasar sin API Key.
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        // Lee el encabezado x-api-key y rechaza con 401 Unauthorized si falta o no coincide.
        String header = request.getHeader("x-api-key");
        if (header == null || !isValidApiKey(header)) {
            errorResponseWriter.write(
                    response,
                    "Invalid API Key",
                    request.getRequestURI(),
                    HttpStatus.UNAUTHORIZED.value()
            );
            return;
        }

        // Autentica la petición en el SecurityContext con la autoridad ROLE_API_CLIENT para que pase la autorización.
        var authentication = new UsernamePasswordAuthenticationToken(
                "api-client",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_API_CLIENT"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Continúa hacia el siguiente filtro o controlador REST.
        filterChain.doFilter(request, response);
    }

    /**
     * Compara la clave enviada por el cliente contra la clave esperada usando {@link MessageDigest#isEqual},
     * lo que realiza una comparación en tiempo constante para prevenir ataques de temporización (timing attacks).
     *
     * @param provided valor recibido en el encabezado {@code x-api-key}.
     * @return {@code true} si ambas claves coinciden exactamente; {@code false} en caso contrario.
     */
    private boolean isValidApiKey(String provided) {
        return MessageDigest.isEqual(
                provided.getBytes(StandardCharsets.UTF_8),
                expectedApiKeyBytes
        );
    }
}
