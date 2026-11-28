package com.rubdev476.next_ride.common.storage;

import org.springframework.web.multipart.MultipartFile;

public interface ImageStorageService {
    String uploadCarImage(MultipartFile file);
    String defaultPlaceholderUrl();
}
