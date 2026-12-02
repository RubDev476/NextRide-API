package com.rubdev476.next_ride.car.admin;

import java.math.BigDecimal;

/**
 * Registro inmutable (Java {@code record}) con las métricas resumidas del inventario mostradas
 * en las tarjetas superiores del panel de administración de vehículos.
 *
 * @param totalCars    cantidad total de vehículos registrados en la base de datos.
 * @param uniqueBrands cantidad de marcas distintas actualmente presentes en el inventario.
 * @param averagePrice precio promedio redondeado de todos los vehículos del inventario.
 */
public record InventoryStats(
        long totalCars,
        long uniqueBrands,
        BigDecimal averagePrice
) {
}
