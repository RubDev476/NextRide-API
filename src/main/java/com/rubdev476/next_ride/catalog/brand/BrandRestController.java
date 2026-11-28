package com.rubdev476.next_ride.catalog.brand;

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
@RequestMapping("/api/brands")
@Tag(name = "Brands (Marcas)")
public class BrandRestController {

    private final BrandService brandService;

    public BrandRestController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping
    @Operation(
            summary = "Listado de todas las marcas de auto",
            description = "Devuelve todas las marcas registradas en la base de datos junto con su ID"
    )
    public ResponseEntity<ApiResponse<List<BrandDTO>>> getAllBrands(HttpServletRequest request) {
        List<BrandDTO> brands = brandService.getAllBrands();
        return ResponseEntity.ok(
                ApiResponse.ok("Brands retrieved successfully", request.getRequestURI(), brands)
        );
    }

    @GetMapping("/in-use")
    @Operation(
            summary = "Listado de todas las marcas de auto en uso",
            description = "Devuelve las marcas que tienen al menos un auto registrado en inventario"
    )
    public ResponseEntity<ApiResponse<List<String>>> getBrandsInUse(HttpServletRequest request) {
        List<String> brands = brandService.getBrandsInUse();
        return ResponseEntity.ok(
                ApiResponse.ok("Brands in use retrieved successfully", request.getRequestURI(), brands)
        );
    }
}
