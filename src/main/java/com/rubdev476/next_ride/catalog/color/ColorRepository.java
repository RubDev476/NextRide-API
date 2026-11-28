package com.rubdev476.next_ride.catalog.color;

import com.rubdev476.next_ride.catalog.CatalogItemSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ColorRepository extends JpaRepository<Color, Integer> {

    @Query("SELECT DISTINCT co.name FROM Car c JOIN c.color co ORDER BY co.name ASC")
    List<String> getColorsInUse();

    @Query("""
            SELECT new com.rubdev476.next_ride.catalog.CatalogItemSummary(co.colorId, co.name, COUNT(c.carId))
            FROM Color co
            LEFT JOIN Car c ON c.color = co
            GROUP BY co.colorId, co.name
            ORDER BY co.name ASC
            """)
    List<CatalogItemSummary> getColorSummaries();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndColorIdNot(String name, Integer colorId);
}
