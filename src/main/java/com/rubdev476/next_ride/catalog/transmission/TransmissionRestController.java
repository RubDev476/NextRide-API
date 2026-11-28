package com.rubdev476.next_ride.catalog.transmission;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transmissions")
@Tag(name = "Transmissions (Transmisión)")
public class TransmissionRestController {

    private final TransmissionService transmissionService;

    public TransmissionRestController(TransmissionService transmissionService) {
        this.transmissionService = transmissionService;
    }

    @GetMapping
    @Operation(summary = "Listado de todas las transmisiones de auto")
    public List<TransmissionDTO> getAllTransmissions() {
        return transmissionService.getAllTransmissions();
    }

    @GetMapping("/in-use")
    @Operation(
            summary = "Listado de todas las transmisiones de auto en uso",
            description = "Devuelve las transmisiones que tienen al menos un auto registrado en inventario"
    )
    public List<String> getTransmissionsInUse() {
        return transmissionService.getTransmissionsInUse();
    }
}
