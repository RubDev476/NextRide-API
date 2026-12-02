package com.rubdev476.next_ride.common.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Set;

/**
 * Implementación real de {@link ImageStorageService} respaldada por el servicio en la nube Cloudinary.
 * Se activa automáticamente mediante {@link ImageStorageConfig} cuando están configuradas las
 * credenciales {@code cloudinary.cloud-name}, {@code cloudinary.api-key} y {@code cloudinary.api-secret}.
 */
public class CloudinaryImageStorageService implements ImageStorageService {

    private static final Logger log = LoggerFactory.getLogger(CloudinaryImageStorageService.class);

    /** Tipos MIME permitidos para garantizar que únicamente se suban imágenes válidas. */
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    /** Cliente oficial del SDK de Cloudinary configurado con credenciales seguras (HTTPS). */
    private final Cloudinary cloudinary;
    /** Carpeta destino dentro de la cuenta de Cloudinary donde se organizarán las fotos de autos. */
    private final String folder;

    /**
     * Inicializa el cliente de Cloudinary con las credenciales proporcionadas y la carpeta de destino.
     *
     * @param cloudName nombre de la nube en Cloudinary.
     * @param apiKey    clave API de Cloudinary.
     * @param apiSecret secreto API de Cloudinary.
     * @param folder    carpeta destino para almacenar las imágenes subidas.
     */
    public CloudinaryImageStorageService(String cloudName, String apiKey, String apiSecret, String folder) {
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
        this.folder = folder;
        log.info("Cloudinary image storage ACTIVE (cloud='{}', folder='{}')", cloudName, folder);
    }

    /**
     * Valida el tipo MIME del archivo recibido y lo sube a Cloudinary dentro de la carpeta configurada.
     * Si el archivo es nulo o está vacío, devuelve la URL de imagen por defecto (placeholder).
     *
     * @param file archivo multipart subido desde el formulario administrativo.
     * @return URL segura HTTPS ({@code secure_url}) generada por Cloudinary o la URL placeholder si no hay archivo.
     * @throws IllegalArgumentException si el tipo MIME del archivo no es JPG, PNG ni WEBP.
     * @throws IllegalStateException    si Cloudinary no devuelve una URL válida o falla la comunicación.
     */
    @Override
    public String uploadCarImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return defaultPlaceholderUrl();
        }

        // Verifica que el archivo sea una imagen en uno de los formatos admitidos.
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Solo se permiten imágenes JPG, PNG o WEBP.");
        }

        try {
            // Sube los bytes del archivo a Cloudinary dentro de la carpeta configurada.
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", folder,
                            "resource_type", "image"
                    )
            );
            Object secureUrl = result.get("secure_url");
            if (secureUrl == null || secureUrl.toString().isBlank()) {
                throw new IllegalStateException("Cloudinary no devolvió una URL válida.");
            }
            String url = secureUrl.toString();
            log.info("Uploaded '{}' to Cloudinary -> {}", file.getOriginalFilename(), url);
            return url;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Failed to upload '{}' to Cloudinary: {}", file.getOriginalFilename(), ex.getMessage(), ex);
            throw new IllegalStateException(
                    "No se pudo subir la imagen a Cloudinary. Verifica tus credenciales o intenta nuevamente."
            );
        }
    }

    /**
     * Indica que el almacenamiento real en Cloudinary se encuentra activo.
     *
     * @return siempre {@code true} en esta implementación.
     */
    @Override
    public boolean isCloudinaryActive() {
        return true;
    }
}
