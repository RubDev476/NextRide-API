package com.rubdev476.next_ride.catalog.brand;

import com.rubdev476.next_ride.catalog.CatalogItemSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Repositorio Spring Data JPA para el catálogo de marcas ({@link Brand}).
 * Incluye consultas JPQL personalizadas para obtener marcas en uso, resúmenes con conteo de vehículos
 * y validaciones de unicidad sin distinguir mayúsculas/minúsculas.
 */
public interface BrandRepository extends JpaRepository<Brand, Integer> {
    @Query("SELECT DISTINCT b.name FROM Car c JOIN c.brand b ORDER BY b.name ASC")
    List<String> getBrandsInUse();

    @Query("""
            SELECT new com.rubdev476.next_ride.catalog.CatalogItemSummary(b.brandId, b.name, COUNT(c.carId))
            FROM Brand b
            LEFT JOIN Car c ON c.brand = b
            GROUP BY b.brandId, b.name
            ORDER BY b.name ASC
            """)
    List<CatalogItemSummary> getBrandSummaries();

    /**
     * Verifica si ya existe una marca con el mismo nombre ignorando mayúsculas y minúsculas (usado al crear).
     *
     * @param name nombre de marca a comprobar.
     * @return {@code true} si ya existe una marca con ese nombre.
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Verifica si existe otra marca distinta a {@code brandId} con el mismo nombre ignorando mayúsculas/minúsculas
     * (usado al renombrar una marca existente para evitar colisiones con otras marcas).
     *
     * @param name    nuevo nombre propuesto.
     * @param brandId ID de la marca que se está editando (excluida de la búsqueda).
     * @return {@code true} si otra marca ya utiliza ese nombre.
     */
    boolean existsByNameIgnoreCaseAndBrandIdNot(String name, Integer brandId);
}
