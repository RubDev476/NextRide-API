package com.rubdev476.next_ride.catalog.brand;

import com.rubdev476.next_ride.catalog.CatalogItemSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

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

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndBrandIdNot(String name, Integer brandId);
}
