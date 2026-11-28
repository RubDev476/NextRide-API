package com.rubdev476.next_ride.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ColorRepository extends JpaRepository<Color, Integer> {
    @Query("SELECT DISTINCT co.name FROM Car c JOIN c.color co ORDER BY co.name ASC")
    List<String> getColorsInUse();
}
