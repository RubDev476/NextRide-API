package com.rubdev476.next_ride.catalog.color;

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
    public ResponseEntity<ApiResponse<List<ColorDTO>>> getAllColors(HttpServletRequest request) {
        List<ColorDTO> colors = colorService.getAllColors();
        return ResponseEntity.ok(
                ApiResponse.ok("Colors retrieved successfully", request.getRequestURI(), colors)
        );
    }

    @GetMapping("/in-use")
    @Operation(
            summary = "Listado de todos los colores en uso",
            description = "Devuelve los colores que tienen al menos un auto registrado en inventario"
    )
    public ResponseEntity<ApiResponse<List<String>>> getColorsInUse(HttpServletRequest request) {
        List<String> colors = colorService.getColorsInUse();
        return ResponseEntity.ok(
                ApiResponse.ok("Colors in use retrieved successfully", request.getRequestURI(), colors)
        );
    }
}
