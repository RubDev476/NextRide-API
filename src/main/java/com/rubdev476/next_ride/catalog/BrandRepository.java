package com.rubdev476.next_ride.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BrandRepository extends JpaRepository<Brand, Integer> {
    @Query("SELECT DISTINCT b.name FROM Car c JOIN c.brand b ORDER BY b.name ASC")
    List<String> getBrandsInUse();
}
