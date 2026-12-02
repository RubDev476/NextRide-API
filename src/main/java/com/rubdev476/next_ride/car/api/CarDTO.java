package com.rubdev476.next_ride.car.api;

import java.math.BigDecimal;

/**
 * Proyección inmutable (Java {@code record}) que representa la vista plana de un vehículo
 * expuesta por la API REST ({@code /api/cars}) y utilizada en la tabla del panel administrativo.
 * Evita exponer entidades JPA directamente y resuelve los nombres de transmisión, color y marca en una sola consulta.
 *
 * @param carId        identificador único del vehículo.
 * @param year         año de fabricación.
 * @param doors        número de puertas.
 * @param mileage      kilometraje recorrido.
 * @param price        precio de venta.
 * @param imgUrl       URL de la fotografía del vehículo.
 * @param model        nombre del modelo.
 * @param transmission nombre del tipo de transmisión (ej. Automática, Manual).
 * @param color        nombre del color exterior.
 * @param brand        nombre de la marca fabricante.
 */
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
