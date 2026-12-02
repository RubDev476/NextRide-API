package com.rubdev476.next_ride.common.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * Contrato (interfaz) que abstrae el almacenamiento de imágenes de los vehículos.
 * Permite desacoplar la lógica de negocio de los controladores respecto del proveedor real
 * (Cloudinary en la nube o imágenes placeholder de Unsplash en desarrollo/demo).
 */
public interface ImageStorageService {

    /** URL por defecto de una fotografía de vehículo en Unsplash usada cuando no hay imagen subida o sin Cloudinary. */
    String UNSPLASH_CAR_PLACEHOLDER =
            "https://images.unsplash.com/photo-1599406682452-12614fce9f55?auto=format&fit=crop&w=1200&q=85";

    /**
     * Procesa y almacena la imagen de un vehículo y devuelve la URL pública resultante.
     *
     * @param file archivo de imagen enviado por el usuario.
     * @return URL pública accesible de la imagen almacenada.
     */
    String uploadCarImage(MultipartFile file);

    /**
     * Devuelve la URL de imagen por defecto utilizada cuando un vehículo se crea sin fotografía
     * o cuando el almacenamiento en la nube no está configurado.
     *
     * @return URL del placeholder de Unsplash.
     */
    default String defaultPlaceholderUrl() {
        return UNSPLASH_CAR_PLACEHOLDER;
    }

    /**
     * Indica si el almacenamiento activo está conectado a Cloudinary ({@code true})
     * o operando en modo simulado/placeholder ({@code false}).
     *
     * @return {@code true} si Cloudinary está activo; {@code false} en modo placeholder.
     */
    boolean isCloudinaryActive();
}
