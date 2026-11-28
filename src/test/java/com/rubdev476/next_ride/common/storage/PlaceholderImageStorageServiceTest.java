package com.rubdev476.next_ride.common.storage;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlaceholderImageStorageServiceTest {

    private final PlaceholderImageStorageService storageService = new PlaceholderImageStorageService();

    @Test
    void uploadCarImage_acceptsValidImageTypesAndReturnsPlaceholderUrl() {
        MockMultipartFile jpg = new MockMultipartFile("imageFile", "audi.jpg", "image/jpeg", "bytes".getBytes());

        String url = storageService.uploadCarImage(jpg);

        assertThat(url).isEqualTo(ImageStorageService.UNSPLASH_CAR_PLACEHOLDER);
        assertThat(storageService.isCloudinaryActive()).isFalse();
    }

    @Test
    void uploadCarImage_rejectsUnsupportedMimeTypes() {
        MockMultipartFile pdf = new MockMultipartFile("imageFile", "doc.pdf", "application/pdf", "bytes".getBytes());

        assertThatThrownBy(() -> storageService.uploadCarImage(pdf))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("JPG, PNG o WEBP");
    }

    @Test
    void uploadCarImage_returnsDefaultUrl_whenFileIsEmpty() {
        MockMultipartFile empty = new MockMultipartFile("imageFile", "", "image/png", new byte[0]);

        assertThat(storageService.uploadCarImage(empty))
                .isEqualTo(ImageStorageService.UNSPLASH_CAR_PLACEHOLDER);
    }
}
