package com.rubdev476.next_ride.car;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
    public List<CarDTO> getCars() {
        return carService.getAllCars();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un carro por su ID")
    public CarDTO getCarById(@PathVariable Integer id) {
        return carService.getCarById(id);
    }

    @GetMapping("/years")
    @Operation(summary = "Listado de años de los carros (datos únicos)")
    public List<Integer> getYearsInUse() {
        return carService.getYearsInUse();
    }

    @GetMapping("/doors")
    @Operation(summary = "Listado de número de puertas de los carros (datos únicos)")
    public List<Integer> getDoorsInUse() {
        return carService.getDoorsInUse();
    }
}
