package com.rubdev476.next_ride.car.domain;

import com.rubdev476.next_ride.car.api.CarDTO;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio Spring Data JPA para la entidad {@link Car}.
 * Define consultas JPQL optimizadas mediante proyecciones directas hacia {@link CarDTO} (evitando problemas N+1),
 * consultas de agregación para estadísticas y conteos de integridad referencial para catálogos.
 */
public interface CarRepository extends JpaRepository<Car, Integer> {

    @Query("SELECT DISTINCT c.year FROM Car c ORDER BY c.year DESC")
    List<Integer> getYearsInUse();

    @Query("SELECT DISTINCT c.doors FROM Car c ORDER BY c.doors DESC")
    List<Integer> getDoorsInUse();

    @Query("""
            SELECT new com.rubdev476.next_ride.car.api.CarDTO(
                c.carId, c.year, c.doors, c.mileage, c.price, c.imgUrl, c.model,
                t.type, co.name, b.name
            )
            FROM Car c
            JOIN c.transmission t
            JOIN c.color co
            JOIN c.brand b
            ORDER BY c.carId ASC
            """)
    List<CarDTO> getAllCars();

    /**
     * Recupera una página de vehículos proyectados a {@link CarDTO} ordenados del más reciente al más antiguo
     * ({@code carId DESC}), con una {@code countQuery} ligera separada para calcular el total de páginas.
     *
     * @param pageable configuración de página y tamaño solicitada.
     * @return página de resultados {@link Page} con {@link CarDTO}.
     */
    @Query(
            value = """
                    SELECT new com.rubdev476.next_ride.car.api.CarDTO(
                        c.carId, c.year, c.doors, c.mileage, c.price, c.imgUrl, c.model,
                        t.type, co.name, b.name
                    )
                    FROM Car c
                    JOIN c.transmission t
                    JOIN c.color co
                    JOIN c.brand b
                    ORDER BY c.carId DESC
                    """,
            countQuery = "SELECT COUNT(c.carId) FROM Car c"
    )
    Page<CarDTO> getCarsPage(Pageable pageable);

    @Query("""
            SELECT new com.rubdev476.next_ride.car.api.CarDTO(
                c.carId, c.year, c.doors, c.mileage, c.price, c.imgUrl, c.model,
                t.type, co.name, b.name
            )
            FROM Car c
            JOIN c.transmission t
            JOIN c.color co
            JOIN c.brand b
            WHERE c.carId = :id
            """)
    Optional<CarDTO> findCarDtoById(@Param("id") Integer id);

    /**
     * Calcula el precio promedio de todos los vehículos en inventario (devuelve 0 si la tabla está vacía gracias a {@code COALESCE}).
     *
     * @return precio promedio como {@link BigDecimal}.
     */
    @Query("SELECT COALESCE(AVG(c.price), 0) FROM Car c")
    BigDecimal getAveragePrice();

    /**
     * Cuenta cuántas marcas distintas están asociadas al menos a un vehículo del inventario.
     *
     * @return número de marcas únicas en uso.
     */
    @Query("SELECT COUNT(DISTINCT c.brand.brandId) FROM Car c")
    long countDistinctBrandsInUse();

    /**
     * Cuenta cuántos vehículos utilizan una marca determinada (usado antes de permitir eliminar una marca).
     *
     * @param brandId identificador de la marca.
     * @return cantidad de vehículos que referencian esa marca.
     */
    long countByBrandBrandId(Integer brandId);

    /**
     * Cuenta cuántos vehículos utilizan un color determinado (usado antes de permitir eliminar un color).
     *
     * @param colorId identificador del color.
     * @return cantidad de vehículos que referencian ese color.
     */
    long countByColorColorId(Integer colorId);
}
