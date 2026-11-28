package com.rubdev476.next_ride.car.domain;

import com.rubdev476.next_ride.car.admin.CarCatalogOptions;
import com.rubdev476.next_ride.car.admin.CarFormDTO;
import com.rubdev476.next_ride.car.admin.InventoryStats;
import com.rubdev476.next_ride.car.api.CarDTO;

import com.rubdev476.next_ride.catalog.body.BodyTypeRepository;
import com.rubdev476.next_ride.catalog.brand.BrandRepository;
import com.rubdev476.next_ride.catalog.color.ColorRepository;
import com.rubdev476.next_ride.catalog.finish.ColorFinishRepository;
import com.rubdev476.next_ride.catalog.fuel.FuelRepository;
import com.rubdev476.next_ride.catalog.transmission.TransmissionRepository;
import com.rubdev476.next_ride.common.exception.ResourceNotFoundException;
import com.rubdev476.next_ride.common.storage.ImageStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final BrandRepository brandRepository;
    private final ColorRepository colorRepository;
    private final TransmissionRepository transmissionRepository;
    private final BodyTypeRepository bodyTypeRepository;
    private final FuelRepository fuelRepository;
    private final ColorFinishRepository colorFinishRepository;
    private final ImageStorageService imageStorageService;

    public CarService(
            CarRepository carRepository,
            BrandRepository brandRepository,
            ColorRepository colorRepository,
            TransmissionRepository transmissionRepository,
            BodyTypeRepository bodyTypeRepository,
            FuelRepository fuelRepository,
            ColorFinishRepository colorFinishRepository,
            ImageStorageService imageStorageService
    ) {
        this.carRepository = carRepository;
        this.brandRepository = brandRepository;
        this.colorRepository = colorRepository;
        this.transmissionRepository = transmissionRepository;
        this.bodyTypeRepository = bodyTypeRepository;
        this.fuelRepository = fuelRepository;
        this.colorFinishRepository = colorFinishRepository;
        this.imageStorageService = imageStorageService;
    }

    @Transactional(readOnly = true)
    public List<CarDTO> getAllCars() {
        return carRepository.getAllCars();
    }

    @Transactional(readOnly = true)
    public Page<CarDTO> getCarsPage(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        return carRepository.getCarsPage(PageRequest.of(safePage, safeSize));
    }

    @Transactional(readOnly = true)
    public InventoryStats getInventoryStats() {
        long totalCars = carRepository.count();
        long uniqueBrands = carRepository.countDistinctBrandsInUse();
        BigDecimal avgPrice = carRepository.getAveragePrice()
                .setScale(0, RoundingMode.HALF_UP);
        return new InventoryStats(totalCars, uniqueBrands, avgPrice);
    }

    @Transactional(readOnly = true)
    public CarDTO getCarById(Integer id) {
        return carRepository.findCarDtoById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car with id " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<Integer> getYearsInUse() {
        return carRepository.getYearsInUse();
    }

    @Transactional(readOnly = true)
    public List<Integer> getDoorsInUse() {
        return carRepository.getDoorsInUse();
    }

    @Transactional(readOnly = true)
    public CarCatalogOptions getCatalogOptions() {
        return new CarCatalogOptions(
                brandRepository.findAll(Sort.by("name")),
                colorRepository.findAll(Sort.by("name")),
                transmissionRepository.findAll(Sort.by("type")),
                bodyTypeRepository.findAll(Sort.by("type")),
                fuelRepository.findAll(Sort.by("type")),
                colorFinishRepository.findAll(Sort.by("description"))
        );
    }

    @Transactional(readOnly = true)
    public CarFormDTO getCarForEdit(Integer id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Auto con ID " + id + " no encontrado"));

        CarFormDTO form = new CarFormDTO();
        form.setCarId(car.getCarId());
        form.setModel(car.getModel());
        form.setYear(car.getYear());
        form.setDoors(car.getDoors());
        form.setMileage(car.getMileage());
        form.setPrice(car.getPrice());
        form.setImgUrl(car.getImgUrl());
        form.setBrandId(car.getBrand() != null ? car.getBrand().getBrandId() : null);
        form.setColorId(car.getColor() != null ? car.getColor().getColorId() : null);
        form.setTransmissionId(car.getTransmission() != null ? car.getTransmission().getTransmissionId() : null);
        form.setBodyId(car.getBodyType() != null ? car.getBodyType().getBodyId() : null);
        form.setFuelId(car.getFuel() != null ? car.getFuel().getFuelId() : null);
        form.setFinishId(car.getColorFinish() != null ? car.getColorFinish().getFinishId() : null);
        return form;
    }

    @Transactional
    public Car createCar(CarFormDTO form, MultipartFile imageFile) {
        Car car = new Car();
        applyFormToEntity(car, form);
        car.setImgUrl(resolveImageUrl(form.getImgUrl(), null, imageFile));
        return carRepository.save(car);
    }

    @Transactional
    public Car updateCar(Integer id, CarFormDTO form, MultipartFile imageFile) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Auto con ID " + id + " no encontrado"));

        String previousImgUrl = car.getImgUrl();
        applyFormToEntity(car, form);
        car.setImgUrl(resolveImageUrl(form.getImgUrl(), previousImgUrl, imageFile));
        return carRepository.save(car);
    }

    @Transactional
    public void deleteCar(Integer id) {
        if (!carRepository.existsById(id)) {
            throw new ResourceNotFoundException("Auto con ID " + id + " no encontrado");
        }
        carRepository.deleteById(id);
    }

    private void applyFormToEntity(Car car, CarFormDTO form) {
        car.setModel(form.getModel().trim());
        car.setYear(form.getYear());
        car.setDoors(form.getDoors());
        car.setMileage(form.getMileage());
        car.setPrice(form.getPrice());

        car.setBrand(brandRepository.findById(form.getBrandId())
                .orElseThrow(() -> new IllegalArgumentException("Marca inválida")));
        car.setColor(colorRepository.findById(form.getColorId())
                .orElseThrow(() -> new IllegalArgumentException("Color inválido")));
        car.setTransmission(transmissionRepository.findById(form.getTransmissionId())
                .orElseThrow(() -> new IllegalArgumentException("Transmisión inválida")));
        car.setBodyType(bodyTypeRepository.findById(form.getBodyId())
                .orElseThrow(() -> new IllegalArgumentException("Carrocería inválida")));
        car.setFuel(fuelRepository.findById(form.getFuelId())
                .orElseThrow(() -> new IllegalArgumentException("Combustible inválido")));
        car.setColorFinish(colorFinishRepository.findById(form.getFinishId())
                .orElseThrow(() -> new IllegalArgumentException("Acabado inválido")));
    }

    private String resolveImageUrl(String manualUrl, String existingUrl, MultipartFile imageFile) {
        if (imageFile != null && !imageFile.isEmpty()) {
            return imageStorageService.uploadCarImage(imageFile);
        }
        if (manualUrl != null && !manualUrl.isBlank()) {
            return manualUrl.trim();
        }
        if (existingUrl != null && !existingUrl.isBlank()) {
            return existingUrl;
        }
        return imageStorageService.defaultPlaceholderUrl();
    }
}
