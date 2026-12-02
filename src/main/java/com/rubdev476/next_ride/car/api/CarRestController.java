package com.rubdev476.next_ride.car.api;

import com.rubdev476.next_ride.car.domain.CarService;

import com.rubdev476.next_ride.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST que expone los endpoints de solo lectura de vehículos bajo {@code /api/cars}.
 * Todas las rutas requieren la cabecera válida {@code x-api-key} y envuelven el resultado en {@link ApiResponse}.
 */
@RestController
@RequestMapping("/api/cars")
@Tag(name = "Cars (Carros)")
public class CarRestController {

    private final CarService carService;

    public CarRestController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping
    @Operation(summary = "Listado de todos los carros y sus características")
    public ResponseEntity<ApiResponse<List<CarDTO>>> getCars(HttpServletRequest request) {
        List<CarDTO> cars = carService.getAllCars();
        return ResponseEntity.ok(
                ApiResponse.ok("Cars retrieved successfully", request.getRequestURI(), cars)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un carro por su ID")
    public ResponseEntity<ApiResponse<CarDTO>> getCarById(
            @PathVariable Integer id,
            HttpServletRequest request
    ) {
        CarDTO car = carService.getCarById(id);
        return ResponseEntity.ok(
                ApiResponse.ok("Car retrieved successfully", request.getRequestURI(), car)
        );
    }

    @GetMapping("/years")
    @Operation(summary = "Listado de años de los carros (datos únicos)")
    public ResponseEntity<ApiResponse<List<Integer>>> getYearsInUse(HttpServletRequest request) {
        List<Integer> years = carService.getYearsInUse();
        return ResponseEntity.ok(
                ApiResponse.ok("Years retrieved successfully", request.getRequestURI(), years)
        );
    }

    @GetMapping("/doors")
    @Operation(summary = "Listado de número de puertas de los carros (datos únicos)")
    public ResponseEntity<ApiResponse<List<Integer>>> getDoorsInUse(HttpServletRequest request) {
        List<Integer> doors = carService.getDoorsInUse();
        return ResponseEntity.ok(
                ApiResponse.ok("Doors retrieved successfully", request.getRequestURI(), doors)
        );
    }
}
