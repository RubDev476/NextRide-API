package com.rubdev476.next_ride.catalog.brand;

public record BrandDTO(Integer brandId, String name) {
    public static BrandDTO from(Brand brand) {
        return new BrandDTO(brand.getBrandId(), brand.getName());
    }
}
