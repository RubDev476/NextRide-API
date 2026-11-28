package com.rubdev476.next_ride.catalog.transmission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TransmissionRepository extends JpaRepository<Transmission, Integer> {
    @Query("SELECT DISTINCT t.type FROM Car c JOIN c.transmission t ORDER BY t.type ASC")
    List<String> getTransmissionsInUse();
}
