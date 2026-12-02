package com.rubdev476.next_ride.car.domain;

import com.rubdev476.next_ride.catalog.body.BodyType;
import com.rubdev476.next_ride.catalog.brand.Brand;
import com.rubdev476.next_ride.catalog.color.Color;
import com.rubdev476.next_ride.catalog.finish.ColorFinish;
import com.rubdev476.next_ride.catalog.fuel.Fuel;
import com.rubdev476.next_ride.catalog.transmission.Transmission;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Entidad JPA principal del dominio que mapea la tabla {@code cars} en MySQL.
 * Modela un vehículo seminuevo junto con sus relaciones muchos-a-uno ({@code @ManyToOne} con carga perezosa LAZY)
 * hacia los seis catálogos normalizados (transmisión, acabado, carrocería, combustible, color y marca).
 */
@Entity
@Table(name = "cars")
@Getter
@Setter
@NoArgsConstructor
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer carId;

    @Column(name = "year", columnDefinition = "YEAR")
    private Integer year;

    private Integer doors;

    private Integer mileage;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    private String imgUrl;

    @Column(name = "model", length = 50)
    private String model;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transmission_id", referencedColumnName = "transmissionId")
    private Transmission transmission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "finish_id", referencedColumnName = "finishId")
    private ColorFinish colorFinish;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "body_id", referencedColumnName = "bodyId")
    private BodyType bodyType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fuel_id", referencedColumnName = "fuelId")
    private Fuel fuel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "color_id", referencedColumnName = "colorId")
    private Color color;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id", referencedColumnName = "brandId")
    private Brand brand;

    /**
     * Compara dos entidades {@link Car} por su clave primaria {@code carId} (dos autos sin persistir nunca son iguales).
     *
     * @param o objeto con el que se compara.
     * @return {@code true} si es la misma instancia o comparte el mismo {@code carId} no nulo.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Car other)) return false;
        return carId != null && Objects.equals(carId, other.carId);
    }

    /**
     * Retorna el hash de la clase para preservar estabilidad en estructuras basadas en hash
     * antes y después de la asignación de identidad por parte de Hibernate.
     *
     * @return código hash constante de la clase {@link Car}.
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
