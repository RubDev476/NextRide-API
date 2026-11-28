package com.rubdev476.next_ride.common.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Set;

public class CloudinaryImageStorageService implements ImageStorageService {

    private static final Logger log = LoggerFactory.getLogger(CloudinaryImageStorageService.class);

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private final Cloudinary cloudinary;
    private final String folder;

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

    @Override
    public String uploadCarImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return defaultPlaceholderUrl();
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Solo se permiten imágenes JPG, PNG o WEBP.");
        }

        try {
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

    @Override
    public boolean isCloudinaryActive() {
        return true;
    }
}
