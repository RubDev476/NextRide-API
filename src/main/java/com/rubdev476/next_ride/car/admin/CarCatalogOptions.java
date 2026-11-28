package com.rubdev476.next_ride.car.admin;

import com.rubdev476.next_ride.catalog.body.BodyType;
import com.rubdev476.next_ride.catalog.brand.Brand;
import com.rubdev476.next_ride.catalog.color.Color;
import com.rubdev476.next_ride.catalog.finish.ColorFinish;
import com.rubdev476.next_ride.catalog.fuel.Fuel;
import com.rubdev476.next_ride.catalog.transmission.Transmission;

import java.util.List;

public record CarCatalogOptions(
        List<Brand> brands,
        List<Color> colors,
        List<Transmission> transmissions,
        List<BodyType> bodyTypes,
        List<Fuel> fuels,
        List<ColorFinish> finishes
) {
}
