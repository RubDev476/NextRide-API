package com.rubdev476.next_ride.common.storage;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas unitarias para {@link PlaceholderImageStorageService}.
 * Comprueban la validación de tipos MIME permitidos (JPG, PNG, WEBP), el rechazo de archivos inválidos
 * y el retorno consistente de la URL placeholder de Unsplash cuando Cloudinary no está activo.
 */
class PlaceholderImageStorageServiceTest {

    /** Instancia directa del servicio de almacenamiento simulado bajo prueba. */
    private final PlaceholderImageStorageService storageService = new PlaceholderImageStorageService();

    /**
     * Verifica que una imagen JPG válida es aceptada, devuelve el placeholder de Unsplash
     * y reporta {@code isCloudinaryActive() == false}.
     */
    @Test
    void uploadCarImage_acceptsValidImageTypesAndReturnsPlaceholderUrl() {
        MockMultipartFile jpg = new MockMultipartFile("imageFile", "audi.jpg", "image/jpeg", "bytes".getBytes());

        String url = storageService.uploadCarImage(jpg);

        assertThat(url).isEqualTo(ImageStorageService.UNSPLASH_CAR_PLACEHOLDER);
        assertThat(storageService.isCloudinaryActive()).isFalse();
    }

    /**
     * Verifica que un archivo con tipo MIME no soportado (por ejemplo PDF) lanza {@link IllegalArgumentException}.
     */
    @Test
    void uploadCarImage_rejectsUnsupportedMimeTypes() {
        MockMultipartFile pdf = new MockMultipartFile("imageFile", "doc.pdf", "application/pdf", "bytes".getBytes());

        assertThatThrownBy(() -> storageService.uploadCarImage(pdf))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("JPG, PNG o WEBP");
    }

    /**
     * Verifica que un archivo vacío (0 bytes) no arroja error y retorna directamente la URL placeholder por defecto.
     */
    @Test
    void uploadCarImage_returnsDefaultUrl_whenFileIsEmpty() {
        MockMultipartFile empty = new MockMultipartFile("imageFile", "", "image/png", new byte[0]);

        assertThat(storageService.uploadCarImage(empty))
                .isEqualTo(ImageStorageService.UNSPLASH_CAR_PLACEHOLDER);
    }
}
