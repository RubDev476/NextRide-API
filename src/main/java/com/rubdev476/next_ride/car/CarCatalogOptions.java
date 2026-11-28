package com.rubdev476.next_ride.car;

import com.rubdev476.next_ride.catalog.BodyType;
import com.rubdev476.next_ride.catalog.Brand;
import com.rubdev476.next_ride.catalog.Color;
import com.rubdev476.next_ride.catalog.ColorFinish;
import com.rubdev476.next_ride.catalog.Fuel;
import com.rubdev476.next_ride.catalog.Transmission;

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
