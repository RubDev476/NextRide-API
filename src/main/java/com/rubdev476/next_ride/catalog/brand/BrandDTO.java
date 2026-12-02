package com.rubdev476.next_ride.catalog.brand;

/**
 * DTO inmutable (Java {@code record}) para exponer una marca de vehículo en la API REST ({@code /api/brands}).
 *
 * @param brandId identificador único de la marca.
 * @param name    nombre de la marca.
 */
public record BrandDTO(Integer brandId, String name) {

    /**
     * Método de fábrica que convierte una entidad JPA {@link Brand} en su representación {@link BrandDTO}.
     *
     * @param brand entidad JPA de origen.
     * @return instancia de {@link BrandDTO}.
     */
    public static BrandDTO from(Brand brand) {
        return new BrandDTO(brand.getBrandId(), brand.getName());
    }
}
