package com.rubdev476.next_ride.car.domain;

import com.rubdev476.next_ride.car.admin.CarFormDTO;
import com.rubdev476.next_ride.car.admin.InventoryStats;
import com.rubdev476.next_ride.car.api.CarDTO;

import com.rubdev476.next_ride.catalog.body.BodyType;
import com.rubdev476.next_ride.catalog.body.BodyTypeRepository;
import com.rubdev476.next_ride.catalog.brand.Brand;
import com.rubdev476.next_ride.catalog.brand.BrandRepository;
import com.rubdev476.next_ride.catalog.color.Color;
import com.rubdev476.next_ride.catalog.color.ColorRepository;
import com.rubdev476.next_ride.catalog.finish.ColorFinish;
import com.rubdev476.next_ride.catalog.finish.ColorFinishRepository;
import com.rubdev476.next_ride.catalog.fuel.Fuel;
import com.rubdev476.next_ride.catalog.fuel.FuelRepository;
import com.rubdev476.next_ride.catalog.transmission.Transmission;
import com.rubdev476.next_ride.catalog.transmission.TransmissionRepository;
import com.rubdev476.next_ride.common.exception.ResourceNotFoundException;
import com.rubdev476.next_ride.common.storage.ImageStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarServiceTest {

    @Mock private CarRepository carRepository;
    @Mock private BrandRepository brandRepository;
    @Mock private ColorRepository colorRepository;
    @Mock private TransmissionRepository transmissionRepository;
    @Mock private BodyTypeRepository bodyTypeRepository;
    @Mock private FuelRepository fuelRepository;
    @Mock private ColorFinishRepository colorFinishRepository;
    @Mock private ImageStorageService imageStorageService;

    @InjectMocks
    private CarService carService;

    private CarDTO sampleDto;

    @BeforeEach
    void setUp() {
        sampleDto = new CarDTO(
                1, 2023, 4, 15000, new BigDecimal("45000.00"),
                "https://img.example/car.jpg", "Serie 3", "Automatic", "White", "BMW"
        );
    }

    @Test
    void getCarById_returnsDto_whenCarExists() {
        when(carRepository.findCarDtoById(1)).thenReturn(Optional.of(sampleDto));

        CarDTO result = carService.getCarById(1);

        assertThat(result).isEqualTo(sampleDto);
    }

    @Test
    void getCarById_throwsNotFound_whenCarDoesNotExist() {
        when(carRepository.findCarDtoById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carService.getCarById(999))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void getCarsPage_clampsNegativePageAndOversizedSize() {
        when(carRepository.getCarsPage(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(sampleDto)));

        Page<CarDTO> result = carService.getCarsPage(-3, 500);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(carRepository).getCarsPage(captor.capture());
        assertThat(captor.getValue().getPageNumber()).isZero();
        assertThat(captor.getValue().getPageSize()).isEqualTo(50);
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void getInventoryStats_returnsAggregatedMetricsWithRoundedAverage() {
        when(carRepository.count()).thenReturn(29L);
        when(carRepository.countDistinctBrandsInUse()).thenReturn(10L);
        when(carRepository.getAveragePrice()).thenReturn(new BigDecimal("65432.67"));

        InventoryStats stats = carService.getInventoryStats();

        assertThat(stats.totalCars()).isEqualTo(29L);
        assertThat(stats.uniqueBrands()).isEqualTo(10L);
        assertThat(stats.averagePrice()).isEqualByComparingTo(new BigDecimal("65433"));
    }

    @Test
    void createCar_uploadsImageFile_whenMultipartProvided() {
        stubCatalogLookups();
        MockMultipartFile file = new MockMultipartFile("imageFile", "car.jpg", "image/jpeg", "img".getBytes());
        when(imageStorageService.uploadCarImage(file)).thenReturn("https://res.cloudinary.com/demo/car.jpg");
        when(carRepository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        Car saved = carService.createCar(buildValidForm(null), file);

        assertThat(saved.getModel()).isEqualTo("M340i");
        assertThat(saved.getImgUrl()).isEqualTo("https://res.cloudinary.com/demo/car.jpg");
        verify(imageStorageService).uploadCarImage(file);
    }

    @Test
    void createCar_usesDefaultPlaceholder_whenNoFileAndNoManualUrl() {
        stubCatalogLookups();
        when(imageStorageService.defaultPlaceholderUrl()).thenReturn(ImageStorageService.UNSPLASH_CAR_PLACEHOLDER);
        when(carRepository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        Car saved = carService.createCar(buildValidForm("   "), null);

        assertThat(saved.getImgUrl()).isEqualTo(ImageStorageService.UNSPLASH_CAR_PLACEHOLDER);
        verify(imageStorageService, never()).uploadCarImage(any());
    }

    @Test
    void updateCar_preservesExistingImage_whenNoNewFileOrManualUrlProvided() {
        stubCatalogLookups();
        Car existing = new Car();
        existing.setCarId(1);
        existing.setImgUrl("https://existing.example/original.jpg");

        when(carRepository.findById(1)).thenReturn(Optional.of(existing));
        when(carRepository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        Car updated = carService.updateCar(1, buildValidForm(""), null);

        assertThat(updated.getImgUrl()).isEqualTo("https://existing.example/original.jpg");
    }

    @Test
    void deleteCar_throwsNotFound_whenCarDoesNotExist() {
        when(carRepository.existsById(77)).thenReturn(false);

        assertThatThrownBy(() -> carService.deleteCar(77))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(carRepository, never()).deleteById(any());
    }

    private void stubCatalogLookups() {
        Brand brand = new Brand(); brand.setBrandId(1); brand.setName("BMW");
        Color color = new Color(); color.setColorId(1); color.setName("White");
        Transmission tr = new Transmission(); tr.setTransmissionId(2); tr.setType("Automatic");
        BodyType bt = new BodyType(); bt.setBodyId(1); bt.setType("Sedan");
        Fuel fuel = new Fuel(); fuel.setFuelId(1); fuel.setType("Gasoline");
        ColorFinish finish = new ColorFinish(); finish.setFinishId(3); finish.setDescription("Metallic");

        when(brandRepository.findById(1)).thenReturn(Optional.of(brand));
        when(colorRepository.findById(1)).thenReturn(Optional.of(color));
        when(transmissionRepository.findById(2)).thenReturn(Optional.of(tr));
        when(bodyTypeRepository.findById(1)).thenReturn(Optional.of(bt));
        when(fuelRepository.findById(1)).thenReturn(Optional.of(fuel));
        when(colorFinishRepository.findById(3)).thenReturn(Optional.of(finish));
    }

    private CarFormDTO buildValidForm(String imgUrl) {
        CarFormDTO form = new CarFormDTO();
        form.setModel("  M340i  ");
        form.setYear(2024);
        form.setDoors(4);
        form.setMileage(12000);
        form.setPrice(new BigDecimal("68000.00"));
        form.setImgUrl(imgUrl);
        form.setBrandId(1);
        form.setColorId(1);
        form.setTransmissionId(2);
        form.setBodyId(1);
        form.setFuelId(1);
        form.setFinishId(3);
        return form;
    }
}
