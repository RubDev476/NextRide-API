package com.rubdev476.next_ride.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.rubdev476.next_ride.common.util.ErrorResponseWriter;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

/**
 * Filtro de limitación de peticiones (Rate Limiting) aplicado a los endpoints de la API REST.
 * Utiliza el algoritmo Token Bucket (Bucket4j) almacenando un cubo por dirección IP en una caché
 * Caffeine con expiración automática para evitar fugas de memoria y proteger el servidor contra abusos.
 */
public class GlobalRateLimitFilter extends OncePerRequestFilter {

    /** Caché en memoria que asocia cada IP cliente con su cubo (Bucket) de tokens disponible. */
    private final Cache<String, Bucket> buckets;
    /** Cantidad máxima de tokens (peticiones en ráfaga) que puede acumular cada IP. */
    private final long capacity;
    /** Cantidad de tokens que se recargan por cada periodo definido. */
    private final long refillTokens;
    /** Duración en minutos de cada intervalo de recarga de tokens. */
    private final long refillMinutes;
    /** Escritor de respuestas de error JSON estandarizadas. */
    private final ErrorResponseWriter errorResponseWriter;

    /**
     * Inicializa el filtro con los parámetros de límite de velocidad y configura la caché Caffeine
     * (máximo 10,000 IPs simultáneas, expirando entradas inactivas tras 15 minutos).
     *
     * @param errorResponseWriter utilidad para responder JSON 429 Too Many Requests.
     * @param capacity capacidad máxima de tokens del bucket por IP.
     * @param refillTokens tokens recargados por intervalo.
     * @param refillMinutes intervalo de recarga en minutos.
     */
    public GlobalRateLimitFilter(
            ErrorResponseWriter errorResponseWriter,
            @Value("${api.rate-limit.capacity:30}") long capacity,
            @Value("${api.rate-limit.refill-tokens:10}") long refillTokens,
            @Value("${api.rate-limit.refill-minutes:1}") long refillMinutes
    ) {
        this.errorResponseWriter = errorResponseWriter;
        this.capacity = capacity;
        this.refillTokens = refillTokens;
        this.refillMinutes = refillMinutes;
        this.buckets = Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterAccess(Duration.ofMinutes(15))
                .build();
    }

    /**
     * Crea un nuevo cubo (Bucket) de Bucket4j con recarga progresiva (greedy) según los límites configurados.
     *
     * @return instancia recién creada de {@link Bucket} lista para consumir tokens.
     */
    private Bucket createNewBucket() {
        return Bucket.builder()
                .addLimit(limit -> limit
                        .capacity(capacity)
                        .refillGreedy(refillTokens, Duration.ofMinutes(refillMinutes)))
                .build();
    }

    /**
     * Evalúa si la dirección IP de la petición aún dispone de tokens en su bucket.
     * Si logra consumir 1 token, permite continuar la petición; de lo contrario, responde con HTTP 429.
     *
     * @param request petición HTTP entrante.
     * @param response respuesta HTTP saliente.
     * @param filterChain cadena de filtros a continuar si no se excede el límite.
     * @throws ServletException si ocurre un error al continuar la cadena de filtros.
     * @throws IOException si ocurre un error al escribir la respuesta de error.
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        // Permite solicitudes CORS preflight (OPTIONS) sin consumir tokens del límite.
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        // Obtiene o crea el bucket asociado a la IP real del cliente.
        String clientIp = resolveClientIp(request);
        Bucket bucket = buckets.get(clientIp, key -> createNewBucket());

        // Intenta consumir 1 token; si hay disponibilidad, deja pasar la solicitud.
        if (bucket != null && bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Si se agotaron los tokens, corta la petición y devuelve 429 Too Many Requests en JSON.
        errorResponseWriter.write(
                response,
                "Rate limit exceeded",
                request.getRequestURI(),
                HttpStatus.TOO_MANY_REQUESTS.value()
        );
    }

    /**
     * Determina la IP del cliente revisando primero el encabezado {@code X-Forwarded-For}
     * (cuando la API está detrás de un proxy inverso o balanceador) y tomando la primera IP de la lista;
     * si no existe, usa la dirección remota directa de la conexión.
     *
     * @param request petición HTTP entrante.
     * @return dirección IP resuelta del cliente.
     */
    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
