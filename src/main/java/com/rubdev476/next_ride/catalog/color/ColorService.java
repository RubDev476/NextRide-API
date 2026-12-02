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

    /**
     * Devuelve el resumen de todos los colores junto con el número de autos asociados a cada uno.
     *
     * @return lista de {@link CatalogItemSummary} para el panel administrativo.
     */
    @Transactional(readOnly = true)
    public List<CatalogItemSummary> getColorSummaries() {
        return colorRepository.getColorSummaries();
    }

    /**
     * Registra un nuevo color tras validar su longitud (2 a 50 caracteres) y unicidad.
     *
     * @param rawName nombre ingresado por el usuario.
     * @return entidad {@link Color} persistida.
     * @throws IllegalArgumentException si el nombre es inválido o ya existe.
     */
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

    /**
     * Actualiza el nombre de un color existente verificando que exista y que no colisione con otro color.
     *
     * @param id      identificador del color a editar.
     * @param rawName nuevo nombre propuesto.
     * @return entidad {@link Color} actualizada.
     * @throws ResourceNotFoundException si el color no existe.
     * @throws IllegalArgumentException  si el nombre es inválido o duplicado.
     */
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

    /**
     * Elimina un color únicamente si no está asociado a ningún vehículo en la tabla {@code cars}.
     *
     * @param id identificador del color a eliminar.
     * @throws ResourceNotFoundException si el color no existe.
     * @throws IllegalStateException     si uno o más vehículos utilizan ese color.
     */
    @Transactional
    public void deleteColor(Integer id) {
        Color color = colorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Color no encontrado."));

        // Impide romper la integridad referencial en base de datos y devuelve un error legible.
        long carsCount = carRepository.countByColorColorId(id);
        if (carsCount > 0) {
            throw new IllegalStateException(
                    "No se puede eliminar el color '" + color.getName() + "' porque tiene " +
                            carsCount + " auto(s) asociado(s) en el inventario."
            );
        }
        colorRepository.delete(color);
    }

    /**
     * Recorta espacios en los extremos y valida que el nombre del color tenga entre 2 y 50 caracteres.
     *
     * @param rawName nombre sin procesar.
     * @return nombre limpio y validado.
     * @throws IllegalArgumentException si la longitud no es válida.
     */
    private String validateName(String rawName) {
        String trimmed = rawName == null ? "" : rawName.trim();
        if (trimmed.length() < 2 || trimmed.length() > 50) {
            throw new IllegalArgumentException("El nombre del color debe tener entre 2 y 50 caracteres.");
        }
        return trimmed;
    }
}
