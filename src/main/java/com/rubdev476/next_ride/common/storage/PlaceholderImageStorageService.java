package com.rubdev476.next_ride.common.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

/**
 * Fallback storage used automatically when Cloudinary credentials are not configured.
 * Validates uploaded images and returns a curated Unsplash vehicle photo so the admin panel
 * works out of the box without requiring external cloud accounts.
 */
public class PlaceholderImageStorageService implements ImageStorageService {

    private static final Logger log = LoggerFactory.getLogger(PlaceholderImageStorageService.class);

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    public PlaceholderImageStorageService() {
        log.info("Cloudinary credentials not configured -> using Unsplash placeholder image storage");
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

        log.info("Simulated image upload for '{}' ({} bytes, {}) -> returning Unsplash placeholder URL",
                file.getOriginalFilename(), file.getSize(), contentType);

        return defaultPlaceholderUrl();
    }

    @Override
    public boolean isCloudinaryActive() {
        return false;
    }
}
