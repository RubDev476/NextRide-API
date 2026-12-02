package com.rubdev476.next_ride.catalog.brand;

import com.rubdev476.next_ride.car.domain.CarRepository;
import com.rubdev476.next_ride.catalog.CatalogItemSummary;
import com.rubdev476.next_ride.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BrandService {

    private final BrandRepository brandRepository;
    private final CarRepository carRepository;

    public BrandService(BrandRepository brandRepository, CarRepository carRepository) {
        this.brandRepository = brandRepository;
        this.carRepository = carRepository;
    }

    /**
     * Recupera todas las marcas ordenadas por {@code brandId} y las transforma a {@link BrandDTO}.
     *
     * @return lista completa de marcas en formato DTO.
     */
    @Transactional(readOnly = true)
    public List<BrandDTO> getAllBrands() {
        return brandRepository.findAll(Sort.by("brandId"))
                .stream()
                .map(BrandDTO::from)
                .toList();
    }

    /**
     * Devuelve los nombres de marcas que tienen al menos un vehículo registrado en inventario.
     *
     * @return lista de nombres de marcas en uso ordenados alfabéticamente.
     */
    @Transactional(readOnly = true)
    public List<String> getBrandsInUse() {
        return brandRepository.getBrandsInUse();
    }

    /**
     * Devuelve todas las marcas junto con la cantidad de vehículos que las utilizan, para la vista administrativa.
     *
     * @return lista de resúmenes {@link CatalogItemSummary}.
     */
    @Transactional(readOnly = true)
    public List<CatalogItemSummary> getBrandSummaries() {
        return brandRepository.getBrandSummaries();
    }

    /**
     * Crea una nueva marca tras validar su longitud (2 a 50 caracteres) y verificar que no exista duplicado.
     *
     * @param rawName nombre ingresado por el usuario.
     * @return entidad {@link Brand} persistida.
     * @throws IllegalArgumentException si el nombre es inválido o ya existe en el catálogo.
     */
    @Transactional
    public Brand createBrand(String rawName) {
        String name = validateName(rawName, "marca");
        if (brandRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("La marca '" + name + "' ya existe en el catálogo.");
        }
        Brand brand = new Brand();
        brand.setName(name);
        return brandRepository.save(brand);
    }

    /**
     * Renombra una marca existente validando longitud, existencia del registro y ausencia de duplicados con otras marcas.
     *
     * @param id      identificador de la marca a actualizar.
     * @param rawName nuevo nombre propuesto.
     * @return entidad {@link Brand} actualizada.
     * @throws ResourceNotFoundException si no existe una marca con ese ID.
     * @throws IllegalArgumentException  si el nombre es inválido o coincide con otra marca existente.
     */
    @Transactional
    public Brand updateBrand(Integer id, String rawName) {
        String name = validateName(rawName, "marca");
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marca no encontrada."));

        if (brandRepository.existsByNameIgnoreCaseAndBrandIdNot(name, id)) {
            throw new IllegalArgumentException("Ya existe otra marca llamada '" + name + "'.");
        }
        brand.setName(name);
        return brandRepository.save(brand);
    }

    /**
     * Elimina una marca del catálogo únicamente si no tiene ningún vehículo asociado en la tabla {@code cars}.
     *
     * @param id identificador de la marca a eliminar.
     * @throws ResourceNotFoundException si la marca no existe.
     * @throws IllegalStateException     si existen uno o más vehículos asociados a esa marca.
     */
    @Transactional
    public void deleteBrand(Integer id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marca no encontrada."));

        // Comprobación de integridad referencial antes de borrar para ofrecer un mensaje claro al usuario.
        long carsCount = carRepository.countByBrandBrandId(id);
        if (carsCount > 0) {
            throw new IllegalStateException(
                    "No se puede eliminar la marca '" + brand.getName() + "' porque tiene " +
                            carsCount + " auto(s) asociado(s) en el inventario."
            );
        }
        brandRepository.delete(brand);
    }

    /**
     * Limpia espacios al inicio/final y valida que el nombre tenga entre 2 y 50 caracteres.
     *
     * @param rawName texto sin limpiar (puede ser nulo).
     * @param label   etiqueta usada en el mensaje de error (ej. {@code "marca"}).
     * @return nombre limpio y validado.
     * @throws IllegalArgumentException si la longitud está fuera del rango permitido.
     */
    private String validateName(String rawName, String label) {
        String trimmed = rawName == null ? "" : rawName.trim();
        if (trimmed.length() < 2 || trimmed.length() > 50) {
            throw new IllegalArgumentException("El nombre de la " + label + " debe tener entre 2 y 50 caracteres.");
        }
        return trimmed;
    }
}
