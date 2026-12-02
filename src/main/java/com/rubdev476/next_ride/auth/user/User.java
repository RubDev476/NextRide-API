package com.rubdev476.next_ride.auth.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.Objects;

/**
 * Entidad JPA que representa una cuenta de usuario del panel administrativo en la tabla {@code users}.
 * Almacena credenciales cifradas, correo, rol RBAC, estado de activación y marca temporal de creación.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    /** Clave primaria autoincremental del usuario en base de datos. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer userId;

    /** Nombre de usuario único utilizado para iniciar sesión (máximo 50 caracteres). */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** Correo electrónico único del usuario (máximo 120 caracteres). */
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    /** Hash BCrypt de la contraseña del usuario (nunca se guarda en texto plano). */
    @Column(nullable = false, length = 255)
    private String password;

    /** Rol del usuario almacenado como texto (ej. {@code ROLE_ADMIN}) en la columna {@code role}. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    /** Indica si la cuenta está activa ({@code true}) o suspendida ({@code false}). */
    @Column(nullable = false)
    private boolean enabled = true;

    /** Instante UTC de creación del registro; no se modifica en actualizaciones posteriores. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    /**
     * Compara dos entidades {@link User} por su identificador de base de datos ({@code userId}),
     * siguiendo la buena práctica de JPA de no considerar iguales dos entidades aún no persistidas ({@code userId == null}).
     *
     * @param o objeto a comparar.
     * @return {@code true} si son la misma instancia o tienen el mismo {@code userId} no nulo.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return userId != null && Objects.equals(userId, other.userId);
    }

    /**
     * Devuelve un código hash constante basado en la clase para mantener consistencia en colecciones (Sets/Maps)
     * antes y después de que JPA asigne el {@code userId} generado por la base de datos.
     *
     * @return código hash estable de la clase {@link User}.
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
