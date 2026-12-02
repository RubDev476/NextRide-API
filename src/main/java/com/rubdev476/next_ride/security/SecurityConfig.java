package com.rubdev476.next_ride.security;

import com.rubdev476.next_ride.common.util.ErrorResponseWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuración central de Spring Security para toda la aplicación.
 * Define una arquitectura de seguridad dual con dos cadenas de filtros separadas:
 * <ol>
 *   <li>Cadena 1 ({@code /api/**}): API REST sin estado (stateless), protegida con CORS, Rate Limiting y API Key.</li>
 *   <li>Cadena 2 (resto de rutas): Panel administrativo web con sesiones, formulario de login, CSRF y control por roles.</li>
 * </ol>
 */
@Configuration
public class SecurityConfig {

    /**
     * Provee el codificador de contraseñas basado en BCrypt para encriptar y verificar
     * las contraseñas de los usuarios del panel administrativo.
     *
     * @return instancia de {@link BCryptPasswordEncoder}.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configura las reglas CORS (Cross-Origin Resource Sharing) aplicadas exclusivamente a {@code /api/**},
     * permitiendo peticiones desde los orígenes frontend declarados en {@code api.cors.allowed-origins}.
     *
     * @param allowedOrigins cadena con los orígenes permitidos separados por comas.
     * @return fuente de configuración CORS registrada por patrón de URL.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${api.cors.allowed-origins}") String allowedOrigins
    ) {
        // Divide la lista separada por comas, limpia espacios y descarta valores vacíos.
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();

        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(origins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Content-Type", "Authorization", "x-api-key"));
        // Cachea la respuesta preflight CORS en el navegador durante 1 hora (3600 segundos).
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }

    /**
     * Cadena de seguridad 1 (prioridad {@code @Order(1)}): protege todos los endpoints REST bajo {@code /api/**}.
     * Opera sin sesiones HTTP (stateless), deshabilita CSRF/login por formulario, aplica CORS,
     * ejecuta primero el filtro de Rate Limiting y después el filtro de validación de API Key.
     *
     * @param http constructor de seguridad HTTP de Spring Security.
     * @param errorResponseWriter escritor de errores JSON para los filtros personalizados.
     * @param apiKey clave secreta esperada en el header {@code x-api-key}.
     * @param capacity capacidad máxima del bucket de rate limit por IP.
     * @param refillTokens tokens recargados por intervalo en el rate limit.
     * @param refillMinutes intervalo de recarga en minutos.
     * @return cadena de filtros construida para la API REST.
     * @throws Exception si falla la construcción de la configuración HTTP.
     */
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(
            HttpSecurity http,
            ErrorResponseWriter errorResponseWriter,
            @Value("${api.key}") String apiKey,
            @Value("${api.rate-limit.capacity:30}") long capacity,
            @Value("${api.rate-limit.refill-tokens:10}") long refillTokens,
            @Value("${api.rate-limit.refill-minutes:1}") long refillMinutes
    ) throws Exception {
        GlobalRateLimitFilter rateLimitFilter = new GlobalRateLimitFilter(
                errorResponseWriter, capacity, refillTokens, refillMinutes
        );
        ApiKeyFilter apiKeyFilter = new ApiKeyFilter(apiKey, errorResponseWriter);

        return http
                // Limita esta cadena únicamente a las rutas /api/**.
                .securityMatcher("/api/**")
                // En APIs stateless con API Key no se usan cookies de sesión, por lo que se desactiva CSRF.
                .csrf(AbstractHttpConfigurer::disable)
                // Activa CORS utilizando el bean corsConfigurationSource definido arriba.
                .cors(Customizer.withDefaults())
                // No crea ni usa sesiones HTTP (HttpSession) para la API REST.
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Desactiva autenticación HTTP Basic y formulario de login para respuestas puras de API.
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // Permite solicitudes preflight OPTIONS sin autenticación.
                        .requestMatchers(HttpMethod.OPTIONS, "/api/**").permitAll()
                        // Exige el rol ROLE_API_CLIENT (asignado por ApiKeyFilter) para cualquier endpoint /api/**.
                        .anyRequest().hasRole("API_CLIENT")
                )
                // Inserta primero el limitador de peticiones y justo después el validador de API Key.
                .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(apiKeyFilter, GlobalRateLimitFilter.class)
                .build();
    }

    /**
     * Cadena de seguridad 2 (prioridad {@code @Order(2)}): protege el panel web de administración
     * ({@code /admin/**}, {@code /login}, {@code /logout}) con sesiones stateful, protección CSRF activa,
     * login personalizado con Thymeleaf y control granular basado en roles (RBAC).
     *
     * @param http constructor de seguridad HTTP de Spring Security.
     * @return cadena de filtros construida para el panel web.
     * @throws Exception si falla la construcción de la configuración HTTP.
     */
    @Bean
    @Order(2)
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        // Recursos públicos: documentación Swagger (deshabilitada en prod), login, errores y estáticos.
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/login",
                                "/error",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()
                        // Solo SUPER_ADMIN puede cambiar roles de otros usuarios.
                        .requestMatchers(HttpMethod.POST, "/admin/users/*/role").hasRole("SUPER_ADMIN")
                        // Gestión de usuarios accesible para SUPER_ADMIN y ADMIN.
                        .requestMatchers("/admin/users/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        // Solo SUPER_ADMIN y ADMIN pueden eliminar vehículos.
                        .requestMatchers(HttpMethod.POST, "/admin/cars/*/delete").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        // Solo SUPER_ADMIN y ADMIN pueden editar o eliminar elementos de catálogos.
                        .requestMatchers(HttpMethod.POST, "/admin/catalogs/*/*/edit", "/admin/catalogs/*/*/delete").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        // El resto del panel /admin/** (consultar, crear y editar autos/catálogos) está abierto también a EMPLOYEE.
                        .requestMatchers("/admin/**").hasAnyRole("SUPER_ADMIN", "ADMIN", "EMPLOYEE")
                        // Cualquier otra ruta requiere autenticación previa.
                        .anyRequest().authenticated()
                )
                // Configura el formulario personalizado de inicio de sesión y redirige al inventario tras entrar.
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/admin/cars", true)
                        .permitAll()
                )
                // Configura el cierre de sesión y redirige a /login?logout para mostrar el aviso de salida.
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .build();
    }
}
