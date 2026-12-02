package com.rubdev476.next_ride.common.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

/**
 * Implementación de respaldo (fallback) de {@link ImageStorageService} usada automáticamente
 * cuando no están configuradas las credenciales de Cloudinary.
 * Valida igualmente el formato de las imágenes subidas, pero devuelve una fotografía de vehículo
 * de Unsplash para que el panel administrativo funcione de inmediato sin cuentas externas.
 */
public class PlaceholderImageStorageService implements ImageStorageService {

    private static final Logger log = LoggerFactory.getLogger(PlaceholderImageStorageService.class);

    /** Tipos MIME permitidos para mantener la misma validación que en producción con Cloudinary. */
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    /**
     * Constructor por defecto que registra en los logs que se está utilizando el modo placeholder.
     */
    public PlaceholderImageStorageService() {
        log.info("Cloudinary credentials not configured -> using Unsplash placeholder image storage");
    }

    /**
     * Simula la subida de una imagen validando su tipo MIME (JPG, PNG o WEBP)
     * y retornando siempre la URL placeholder de Unsplash.
     *
     * @param file archivo recibido desde el formulario; si es nulo o vacío retorna el placeholder sin error.
     * @return URL de imagen placeholder de Unsplash.
     * @throws IllegalArgumentException si el archivo no corresponde a JPG, PNG ni WEBP.
     */
    @Override
    public String uploadCarImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return defaultPlaceholderUrl();
        }

        // Mantiene la validación de tipo MIME incluso en modo simulado.
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Solo se permiten imágenes JPG, PNG o WEBP.");
        }

        log.info("Simulated image upload for '{}' ({} bytes, {}) -> returning Unsplash placeholder URL",
                file.getOriginalFilename(), file.getSize(), contentType);

        return defaultPlaceholderUrl();
    }

    /**
     * Indica que Cloudinary no está activo (modo placeholder).
     *
     * @return siempre {@code false} en esta implementación.
     */
    @Override
    public boolean isCloudinaryActive() {
        return false;
    }
}
