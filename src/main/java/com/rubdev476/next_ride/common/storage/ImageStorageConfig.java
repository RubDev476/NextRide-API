package com.rubdev476.next_ride.common.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ImageStorageConfig {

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

    @Bean
    @ConditionalOnMissingBean(ImageStorageService.class)
    public ImageStorageService placeholderImageStorageService() {
        return new PlaceholderImageStorageService();
    }
}
