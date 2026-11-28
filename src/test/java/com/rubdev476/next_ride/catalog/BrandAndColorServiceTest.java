package com.rubdev476.next_ride.catalog;

import com.rubdev476.next_ride.car.domain.CarRepository;
import com.rubdev476.next_ride.catalog.brand.Brand;
import com.rubdev476.next_ride.catalog.brand.BrandRepository;
import com.rubdev476.next_ride.catalog.brand.BrandService;
import com.rubdev476.next_ride.catalog.color.Color;
import com.rubdev476.next_ride.catalog.color.ColorRepository;
import com.rubdev476.next_ride.catalog.color.ColorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BrandAndColorServiceTest {

    @Mock private BrandRepository brandRepository;
    @Mock private ColorRepository colorRepository;
    @Mock private CarRepository carRepository;

    @InjectMocks private BrandService brandService;
    @InjectMocks private ColorService colorService;

    @Test
    void createBrand_trimsAndSaves_whenNameIsUnique() {
        when(brandRepository.existsByNameIgnoreCase("Porsche")).thenReturn(false);
        when(brandRepository.save(any(Brand.class))).thenAnswer(inv -> inv.getArgument(0));

        Brand created = brandService.createBrand("  Porsche  ");

        assertThat(created.getName()).isEqualTo("Porsche");
    }

    @Test
    void createBrand_rejectsCaseInsensitiveDuplicate() {
        when(brandRepository.existsByNameIgnoreCase("bmw")).thenReturn(true);

        assertThatThrownBy(() -> brandService.createBrand("bmw"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ya existe");
        verify(brandRepository, never()).save(any());
    }

    @Test
    void deleteBrand_blocksDeletion_whenCarsAreAssociated() {
        Brand bmw = new Brand();
        bmw.setBrandId(1);
        bmw.setName("BMW");
        when(brandRepository.findById(1)).thenReturn(Optional.of(bmw));
        when(carRepository.countByBrandBrandId(1)).thenReturn(5L);

        assertThatThrownBy(() -> brandService.deleteBrand(1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("5 auto(s)");
        verify(brandRepository, never()).delete(any());
    }

    @Test
    void deleteBrand_deletesCleanly_whenNoCarsAssociated() {
        Brand porsche = new Brand();
        porsche.setBrandId(11);
        porsche.setName("Porsche");
        when(brandRepository.findById(11)).thenReturn(Optional.of(porsche));
        when(carRepository.countByBrandBrandId(11)).thenReturn(0L);

        brandService.deleteBrand(11);

        verify(brandRepository).delete(porsche);
    }

    @Test
    void updateColor_rejectsDuplicateOnAnotherId() {
        Color existing = new Color();
        existing.setColorId(2);
        existing.setName("Black");
        when(colorRepository.findById(2)).thenReturn(Optional.of(existing));
        when(colorRepository.existsByNameIgnoreCaseAndColorIdNot("White", 2)).thenReturn(true);

        assertThatThrownBy(() -> colorService.updateColor(2, "White"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Ya existe otro color");
    }

    @Test
    void deleteColor_blocksDeletion_whenCarsAreAssociated() {
        Color red = new Color();
        red.setColorId(3);
        red.setName("Red");
        when(colorRepository.findById(3)).thenReturn(Optional.of(red));
        when(carRepository.countByColorColorId(3)).thenReturn(4L);

        assertThatThrownBy(() -> colorService.deleteColor(3))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("4 auto(s)");
        verify(colorRepository, never()).delete(any());
    }
}
