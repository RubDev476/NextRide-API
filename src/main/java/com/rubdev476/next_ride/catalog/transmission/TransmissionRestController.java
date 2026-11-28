package com.rubdev476.next_ride.catalog.transmission;

import com.rubdev476.next_ride.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<ApiResponse<List<TransmissionDTO>>> getAllTransmissions(HttpServletRequest request) {
        List<TransmissionDTO> transmissions = transmissionService.getAllTransmissions();
        return ResponseEntity.ok(
                ApiResponse.ok("Transmissions retrieved successfully", request.getRequestURI(), transmissions)
        );
    }

    @GetMapping("/in-use")
    @Operation(
            summary = "Listado de todas las transmisiones de auto en uso",
            description = "Devuelve las transmisiones que tienen al menos un auto registrado en inventario"
    )
    public ResponseEntity<ApiResponse<List<String>>> getTransmissionsInUse(HttpServletRequest request) {
        List<String> transmissions = transmissionService.getTransmissionsInUse();
        return ResponseEntity.ok(
                ApiResponse.ok("Transmissions in use retrieved successfully", request.getRequestURI(), transmissions)
        );
    }
}
