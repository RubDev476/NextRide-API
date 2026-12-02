package com.rubdev476.next_ride.catalog.color;

import com.rubdev476.next_ride.catalog.CatalogItemSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ColorRepository extends JpaRepository<Color, Integer> {

    @Query("SELECT DISTINCT co.name FROM Car c JOIN c.color co ORDER BY co.name ASC")
    List<String> getColorsInUse();

    /**
     * Obtiene todos los colores junto con la cantidad de vehículos que los referencian (incluyendo los de 0 autos
     * mediante {@code LEFT JOIN}), proyectados a {@link CatalogItemSummary} y ordenados por nombre.
     *
     * @return lista de resúmenes de colores para el panel administrativo.
     */
    @Query("""
            SELECT new com.rubdev476.next_ride.catalog.CatalogItemSummary(co.colorId, co.name, COUNT(c.carId))
            FROM Color co
            LEFT JOIN Car c ON c.color = co
            GROUP BY co.colorId, co.name
            ORDER BY co.name ASC
            """)
    List<CatalogItemSummary> getColorSummaries();

    /**
     * Verifica si ya existe un color con el nombre indicado sin distinguir mayúsculas ni minúsculas.
     *
     * @param name nombre de color a comprobar.
     * @return {@code true} si ya existe en el catálogo.
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Verifica si existe otro color distinto a {@code colorId} con el mismo nombre (ignorando mayúsculas/minúsculas).
     *
     * @param name    nuevo nombre propuesto.
     * @param colorId ID del color que se está editando (excluido de la verificación).
     * @return {@code true} si otro color ya posee ese nombre.
     */
    boolean existsByNameIgnoreCaseAndColorIdNot(String name, Integer colorId);
}
