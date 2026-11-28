package com.rubdev476.next_ride.catalog;

public record BrandDTO(Integer brandId, String name) {
    public static BrandDTO from(Brand brand) {
        return new BrandDTO(brand.getBrandId(), brand.getName());
    }
}
