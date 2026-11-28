package com.rubdev476.next_ride.catalog.color;

public record ColorDTO(Integer colorId, String name) {
    public static ColorDTO from(Color color) {
        return new ColorDTO(color.getColorId(), color.getName());
    }
}
