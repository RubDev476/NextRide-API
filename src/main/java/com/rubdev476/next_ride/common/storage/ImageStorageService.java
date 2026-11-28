package com.rubdev476.next_ride.common.storage;

import org.springframework.web.multipart.MultipartFile;

public interface ImageStorageService {

    String UNSPLASH_CAR_PLACEHOLDER =
            "https://images.unsplash.com/photo-1599406682452-12614fce9f55?auto=format&fit=crop&w=1200&q=85";

    String uploadCarImage(MultipartFile file);

    default String defaultPlaceholderUrl() {
        return UNSPLASH_CAR_PLACEHOLDER;
    }

    boolean isCloudinaryActive();
}
