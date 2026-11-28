package com.rubdev476.next_ride.catalog.color;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/colors")
@Tag(name = "Colors (Colores)")
public class ColorRestController {

    private final ColorService colorService;

    public ColorRestController(ColorService colorService) {
        this.colorService = colorService;
    }

    @GetMapping
    @Operation(
            summary = "Listado de todos los colores",
            description = "Devuelve todos los colores registrados en la base de datos junto con su ID"
    )
    public List<ColorDTO> getAllColors() {
        return colorService.getAllColors();
    }

    @GetMapping("/in-use")
    @Operation(
            summary = "Listado de todos los colores en uso",
            description = "Devuelve los colores que tienen al menos un auto registrado en inventario"
    )
    public List<String> getColorsInUse() {
        return colorService.getColorsInUse();
    }
}
