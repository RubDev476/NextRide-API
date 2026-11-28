package com.rubdev476.next_ride.car.api;

import java.math.BigDecimal;

public record CarDTO(
        Integer carId,
        Integer year,
        Integer doors,
        Integer mileage,
        BigDecimal price,
        String imgUrl,
        String model,
        String transmission,
        String color,
        String brand
) {
}
