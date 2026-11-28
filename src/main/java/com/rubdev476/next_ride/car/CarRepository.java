package com.rubdev476.next_ride.car;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CarRepository extends JpaRepository<Car, Integer> {

    @Query("SELECT DISTINCT c.year FROM Car c ORDER BY c.year DESC")
    List<Integer> getYearsInUse();

    @Query("SELECT DISTINCT c.doors FROM Car c ORDER BY c.doors DESC")
    List<Integer> getDoorsInUse();

    @Query("""
            SELECT new com.rubdev476.next_ride.car.CarDTO(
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

    @Query("""
            SELECT new com.rubdev476.next_ride.car.CarDTO(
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

    long countByBrandBrandId(Integer brandId);

    long countByColorColorId(Integer colorId);
}
