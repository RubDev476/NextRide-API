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

/**
 * Servicio central de negocio para la gestión de vehículos ({@link Car}).
 * Atiende tanto los endpoints públicos de solo lectura de la API REST como las operaciones
 * completas de administración (paginación, estadísticas, alta, edición, eliminación y gestión de imágenes).
 */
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

    /**
     * Construye el servicio inyectando el repositorio de vehículos, los seis repositorios de catálogos
     * y el servicio de almacenamiento de imágenes.
     */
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

    /**
     * Devuelve el listado completo de vehículos como {@link CarDTO} para la API REST.
     *
     * @return lista completa de vehículos ordenados por ID ascendente.
     */
    @Transactional(readOnly = true)
    public List<CarDTO> getAllCars() {
        return carRepository.getAllCars();
    }

    /**
     * Obtiene una página acotada de vehículos para la tabla del panel administrativo,
     * asegurando que {@code page >= 0} y {@code 1 <= size <= 50}.
     *
     * @param page número de página base 0.
     * @param size cantidad de registros por página.
     * @return página de resultados {@link CarDTO}.
     */
    @Transactional(readOnly = true)
    public Page<CarDTO> getCarsPage(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        return carRepository.getCarsPage(PageRequest.of(safePage, safeSize));
    }

    /**
     * Calcula las estadísticas globales del inventario (total de autos, marcas únicas y precio promedio entero).
     *
     * @return objeto {@link InventoryStats} con las métricas calculadas.
     */
    @Transactional(readOnly = true)
    public InventoryStats getInventoryStats() {
        long totalCars = carRepository.count();
        long uniqueBrands = carRepository.countDistinctBrandsInUse();
        BigDecimal avgPrice = carRepository.getAveragePrice()
                .setScale(0, RoundingMode.HALF_UP);
        return new InventoryStats(totalCars, uniqueBrands, avgPrice);
    }

    /**
     * Consulta un vehículo por su ID devolviendo su proyección {@link CarDTO}.
     *
     * @param id identificador del vehículo.
     * @return {@link CarDTO} encontrado.
     * @throws ResourceNotFoundException si no existe un vehículo con ese ID.
     */
    @Transactional(readOnly = true)
    public CarDTO getCarById(Integer id) {
        return carRepository.findCarDtoById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car with id " + id + " not found"));
    }

    /**
     * Devuelve la lista de años únicos presentes en el inventario.
     *
     * @return lista de años ordenados descendentemente.
     */
    @Transactional(readOnly = true)
    public List<Integer> getYearsInUse() {
        return carRepository.getYearsInUse();
    }

    /**
     * Devuelve la lista de cantidades de puertas únicas presentes en el inventario.
     *
     * @return lista de números de puertas ordenados descendentemente.
     */
    @Transactional(readOnly = true)
    public List<Integer> getDoorsInUse() {
        return carRepository.getDoorsInUse();
    }

    /**
     * Recupera los seis catálogos ordenados alfabéticamente para llenar los selectores del formulario de autos.
     *
     * @return registro {@link CarCatalogOptions} con todas las opciones disponibles.
     */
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

    /**
     * Busca un vehículo existente por ID y mapea todos sus atributos e IDs de catálogos
     * a un {@link CarFormDTO} listo para precargar el formulario de edición.
     *
     * @param id identificador del vehículo a editar.
     * @return DTO con los valores actuales del vehículo.
     * @throws ResourceNotFoundException si el vehículo no existe.
     */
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

    /**
     * Crea y persiste un nuevo vehículo a partir del formulario y una imagen opcional.
     *
     * @param form      datos validados del vehículo.
     * @param imageFile archivo de imagen opcional (tiene prioridad sobre URL manual y placeholder).
     * @return entidad {@link Car} persistida con su ID generado.
     */
    @Transactional
    public Car createCar(CarFormDTO form, MultipartFile imageFile) {
        Car car = new Car();
        applyFormToEntity(car, form);
        car.setImgUrl(resolveImageUrl(form.getImgUrl(), null, imageFile));
        return carRepository.save(car);
    }

    /**
     * Actualiza un vehículo existente aplicando los campos del formulario y resolviendo su imagen
     * (nueva subida, URL manual editada, imagen previa conservada o placeholder por defecto).
     *
     * @param id        identificador del vehículo a actualizar.
     * @param form      datos actualizados del formulario.
     * @param imageFile nuevo archivo de imagen opcional.
     * @return entidad {@link Car} actualizada y persistida.
     * @throws ResourceNotFoundException si el vehículo no existe.
     */
    @Transactional
    public Car updateCar(Integer id, CarFormDTO form, MultipartFile imageFile) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Auto con ID " + id + " no encontrado"));

        String previousImgUrl = car.getImgUrl();
        applyFormToEntity(car, form);
        car.setImgUrl(resolveImageUrl(form.getImgUrl(), previousImgUrl, imageFile));
        return carRepository.save(car);
    }

    /**
     * Elimina un vehículo por su identificador previa verificación de que exista en base de datos.
     *
     * @param id identificador del vehículo a eliminar.
     * @throws ResourceNotFoundException si no existe un vehículo con ese ID.
     */
    @Transactional
    public void deleteCar(Integer id) {
        if (!carRepository.existsById(id)) {
            throw new ResourceNotFoundException("Auto con ID " + id + " no encontrado");
        }
        carRepository.deleteById(id);
    }

    /**
     * Copia los atributos escalares del {@link CarFormDTO} hacia la entidad {@link Car} y resuelve
     * las seis referencias de catálogos validando que cada ID exista en su tabla correspondiente.
     *
     * @param car  entidad destino a poblar.
     * @param form formulario origen con los datos e IDs de catálogo.
     * @throws IllegalArgumentException si alguno de los IDs de catálogo no existe en la BD.
     */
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

    /**
     * Resuelve la URL final de la fotografía del vehículo siguiendo un orden estricto de prioridad:
     * <ol>
     *   <li>Si se subió un archivo {@code imageFile}, lo delega a {@link ImageStorageService#uploadCarImage}.</li>
     *   <li>Si se escribió una URL manual ({@code manualUrl}), usa esa URL recortada.</li>
     *   <li>En edición, si ya existía una imagen previa ({@code existingUrl}), la conserva.</li>
     *   <li>Como último recurso, asigna la URL placeholder por defecto.</li>
     * </ol>
     *
     * @param manualUrl   URL escrita manualmente en el campo del formulario.
     * @param existingUrl URL que tenía el vehículo antes de editarse (nula en creación).
     * @param imageFile   archivo multipart subido (puede ser nulo o vacío).
     * @return URL final que se guardará en {@code car.imgUrl}.
     */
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
