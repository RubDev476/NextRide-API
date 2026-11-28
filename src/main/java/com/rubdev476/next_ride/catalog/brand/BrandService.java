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

    @Transactional(readOnly = true)
    public List<BrandDTO> getAllBrands() {
        return brandRepository.findAll(Sort.by("brandId"))
                .stream()
                .map(BrandDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getBrandsInUse() {
        return brandRepository.getBrandsInUse();
    }

    @Transactional(readOnly = true)
    public List<CatalogItemSummary> getBrandSummaries() {
        return brandRepository.getBrandSummaries();
    }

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

    @Transactional
    public void deleteBrand(Integer id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marca no encontrada."));

        long carsCount = carRepository.countByBrandBrandId(id);
        if (carsCount > 0) {
            throw new IllegalStateException(
                    "No se puede eliminar la marca '" + brand.getName() + "' porque tiene " +
                            carsCount + " auto(s) asociado(s) en el inventario."
            );
        }
        brandRepository.delete(brand);
    }

    private String validateName(String rawName, String label) {
        String trimmed = rawName == null ? "" : rawName.trim();
        if (trimmed.length() < 2 || trimmed.length() > 50) {
            throw new IllegalArgumentException("El nombre de la " + label + " debe tener entre 2 y 50 caracteres.");
        }
        return trimmed;
    }
}
