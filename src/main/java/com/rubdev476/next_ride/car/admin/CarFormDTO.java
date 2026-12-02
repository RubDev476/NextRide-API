package com.rubdev476.next_ride.car.admin;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO de formulario web utilizado por Thymeleaf y Bean Validation para crear o editar un vehículo
 * desde el panel de administración ({@code /admin/cars/new} y {@code /admin/cars/{id}/edit}).
 */
@Getter
@Setter
@NoArgsConstructor
public class CarFormDTO {

    private Integer carId;

    @NotBlank(message = "El modelo es obligatorio")
    @Size(max = 50, message = "Máximo 50 caracteres")
    private String model;

    @NotNull(message = "El año es obligatorio")
    @Min(value = 1990, message = "Año mínimo: 1990")
    @Max(value = 2030, message = "Año máximo: 2030")
    private Integer year;

    @NotNull(message = "El número de puertas es obligatorio")
    @Min(value = 2, message = "Mínimo 2 puertas")
    @Max(value = 6, message = "Máximo 6 puertas")
    private Integer doors = 4;

    @NotNull(message = "El kilometraje es obligatorio")
    @Min(value = 0, message = "No puede ser negativo")
    private Integer mileage = 0;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "1000.00", message = "Precio mínimo: $1,000.00")
    private BigDecimal price;

    @Size(max = 255, message = "La URL no puede exceder 255 caracteres")
    private String imgUrl;

    @NotNull(message = "Selecciona una marca")
    private Integer brandId;

    @NotNull(message = "Selecciona un color")
    private Integer colorId;

    @NotNull(message = "Selecciona una transmisión")
    private Integer transmissionId;

    @NotNull(message = "Selecciona una carrocería")
    private Integer bodyId;

    @NotNull(message = "Selecciona un tipo de combustible")
    private Integer fuelId;

    @NotNull(message = "Selecciona un acabado de pintura")
    private Integer finishId;
}
