package com.rubdev476.next_ride.car.admin;

import com.rubdev476.next_ride.catalog.body.BodyType;
import com.rubdev476.next_ride.catalog.brand.Brand;
import com.rubdev476.next_ride.catalog.color.Color;
import com.rubdev476.next_ride.catalog.finish.ColorFinish;
import com.rubdev476.next_ride.catalog.fuel.Fuel;
import com.rubdev476.next_ride.catalog.transmission.Transmission;

import java.util.List;

/**
 * Contenedor inmutable (Java {@code record}) que agrupa todas las listas de catálogos ordenadas
 * necesarias para poblar los menús desplegables ({@code <select>}) del formulario de alta/edición de autos.
 *
 * @param brands        lista de marcas disponibles.
 * @param colors        lista de colores disponibles.
 * @param transmissions lista de tipos de transmisión disponibles.
 * @param bodyTypes     lista de tipos de carrocería disponibles.
 * @param fuels         lista de tipos de combustible disponibles.
 * @param finishes      lista de acabados de pintura disponibles.
 */
public record CarCatalogOptions(
        List<Brand> brands,
        List<Color> colors,
        List<Transmission> transmissions,
        List<BodyType> bodyTypes,
        List<Fuel> fuels,
        List<ColorFinish> finishes
) {
}
