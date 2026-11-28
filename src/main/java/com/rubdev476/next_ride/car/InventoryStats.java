package com.rubdev476.next_ride.car;

import java.math.BigDecimal;

public record InventoryStats(
        long totalCars,
        long uniqueBrands,
        BigDecimal averagePrice
) {
}
