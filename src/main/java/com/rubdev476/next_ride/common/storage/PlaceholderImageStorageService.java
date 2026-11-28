package com.rubdev476.next_ride.common.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

/**
 * Temporary image storage implementation that validates uploaded image files
 * and returns a curated Unsplash vehicle photo.
 * Ready to be swapped for a Cloudinary implementation without changing controllers or services.
 */
@Service
public class PlaceholderImageStorageService implements ImageStorageService {

    private static final Logger log = LoggerFactory.getLogger(PlaceholderImageStorageService.class);

    private static final String UNSPLASH_CAR_PLACEHOLDER =
            "https://images.unsplash.com/photo-1599406682452-12614fce9f55?auto=format&fit=crop&w=1200&q=85";

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    @Override
    public String uploadCarImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return UNSPLASH_CAR_PLACEHOLDER;
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Solo se permiten imágenes JPG, PNG o WEBP.");
        }

        log.info("Simulated image upload for '{}' ({} bytes, {}) -> returning Unsplash placeholder URL",
                file.getOriginalFilename(), file.getSize(), contentType);

        return UNSPLASH_CAR_PLACEHOLDER;
    }

    @Override
    public String defaultPlaceholderUrl() {
        return UNSPLASH_CAR_PLACEHOLDER;
    }
}
