package com.rubdev476.next_ride.catalog.transmission;

public record TransmissionDTO(Integer transmissionId, String type) {
    public static TransmissionDTO from(Transmission transmission) {
        return new TransmissionDTO(transmission.getTransmissionId(), transmission.getType());
    }
}
