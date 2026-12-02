package com.rubdev476.next_ride.common.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Clase de configuración condicional de Spring que selecciona automáticamente qué implementación
 * de {@link ImageStorageService} registrar en el contenedor:
 * <ul>
 *   <li>Si las tres credenciales de Cloudinary están presentes y no vacías, crea {@link CloudinaryImageStorageService}.</li>
 *   <li>En caso contrario, crea {@link PlaceholderImageStorageService} como respaldo sin requerir cuentas externas.</li>
 * </ul>
 */
@Configuration
public class ImageStorageConfig {

    /**
     * Registra el servicio real de Cloudinary solo cuando {@code cloudinary.cloud-name},
     * {@code cloudinary.api-key} y {@code cloudinary.api-secret} contienen valores no en blanco.
     *
     * @param cloudName nombre de la cuenta de Cloudinary.
     * @param apiKey    clave API de Cloudinary.
     * @param apiSecret secreto API de Cloudinary.
     * @param folder    carpeta destino (por defecto {@code next-ride/cars}).
     * @return bean de {@link CloudinaryImageStorageService}.
     */
    @Bean
    @ConditionalOnExpression(
            "!'${cloudinary.cloud-name:}'.isBlank() && " +
            "!'${cloudinary.api-key:}'.isBlank() && " +
            "!'${cloudinary.api-secret:}'.isBlank()"
    )
    public ImageStorageService cloudinaryImageStorageService(
            @Value("${cloudinary.cloud-name}") String cloudName,
            @Value("${cloudinary.api-key}") String apiKey,
            @Value("${cloudinary.api-secret}") String apiSecret,
            @Value("${cloudinary.folder:next-ride/cars}") String folder
    ) {
        return new CloudinaryImageStorageService(cloudName, apiKey, apiSecret, folder);
    }

    /**
     * Registra el servicio simulado (placeholder de Unsplash) únicamente si no se registró
     * ningún otro bean de tipo {@link ImageStorageService} (por ejemplo, cuando faltan credenciales de Cloudinary).
     *
     * @return bean de {@link PlaceholderImageStorageService}.
     */
    @Bean
    @ConditionalOnMissingBean(ImageStorageService.class)
    public ImageStorageService placeholderImageStorageService() {
        return new PlaceholderImageStorageService();
    }
}
