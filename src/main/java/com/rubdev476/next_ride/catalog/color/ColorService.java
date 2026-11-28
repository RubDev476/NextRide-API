package com.rubdev476.next_ride.catalog.color;

import com.rubdev476.next_ride.car.domain.CarRepository;
import com.rubdev476.next_ride.catalog.CatalogItemSummary;
import com.rubdev476.next_ride.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ColorService {

    private final ColorRepository colorRepository;
    private final CarRepository carRepository;

    public ColorService(ColorRepository colorRepository, CarRepository carRepository) {
        this.colorRepository = colorRepository;
        this.carRepository = carRepository;
    }

    @Transactional(readOnly = true)
    public List<ColorDTO> getAllColors() {
        return colorRepository.findAll(Sort.by("colorId"))
                .stream()
                .map(ColorDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getColorsInUse() {
        return colorRepository.getColorsInUse();
    }

    @Transactional(readOnly = true)
    public List<CatalogItemSummary> getColorSummaries() {
        return colorRepository.getColorSummaries();
    }

    @Transactional
    public Color createColor(String rawName) {
        String name = validateName(rawName);
        if (colorRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("El color '" + name + "' ya existe en el catálogo.");
        }
        Color color = new Color();
        color.setName(name);
        return colorRepository.save(color);
    }

    @Transactional
    public Color updateColor(Integer id, String rawName) {
        String name = validateName(rawName);
        Color color = colorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Color no encontrado."));

        if (colorRepository.existsByNameIgnoreCaseAndColorIdNot(name, id)) {
            throw new IllegalArgumentException("Ya existe otro color llamado '" + name + "'.");
        }
        color.setName(name);
        return colorRepository.save(color);
    }

    @Transactional
    public void deleteColor(Integer id) {
        Color color = colorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Color no encontrado."));

        long carsCount = carRepository.countByColorColorId(id);
        if (carsCount > 0) {
            throw new IllegalStateException(
                    "No se puede eliminar el color '" + color.getName() + "' porque tiene " +
                            carsCount + " auto(s) asociado(s) en el inventario."
            );
        }
        colorRepository.delete(color);
    }

    private String validateName(String rawName) {
        String trimmed = rawName == null ? "" : rawName.trim();
        if (trimmed.length() < 2 || trimmed.length() > 50) {
            throw new IllegalArgumentException("El nombre del color debe tener entre 2 y 50 caracteres.");
        }
        return trimmed;
    }
}
