package com.rubdev476.next_ride.auth.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio Spring Data JPA para la entidad {@link User}.
 * Proporciona automáticamente operaciones CRUD estándar y consultas derivadas por nombre de método.
 */
public interface UserRepository extends JpaRepository<User, Integer> {

    /**
     * Busca un usuario por su nombre de usuario exacto (usado durante el proceso de autenticación).
     *
     * @param username nombre de usuario a buscar.
     * @return {@link Optional} con el usuario encontrado o vacío si no existe.
     */
    Optional<User> findByUsername(String username);

    /**
     * Comprueba si ya existe un usuario registrado con el nombre de usuario dado.
     *
     * @param username nombre de usuario a verificar.
     * @return {@code true} si ya está en uso; {@code false} en caso contrario.
     */
    boolean existsByUsername(String username);

    /**
     * Comprueba si ya existe un usuario registrado con el correo electrónico dado.
     *
     * @param email correo electrónico a verificar.
     * @return {@code true} si ya está en uso; {@code false} en caso contrario.
     */
    boolean existsByEmail(String email);
}
