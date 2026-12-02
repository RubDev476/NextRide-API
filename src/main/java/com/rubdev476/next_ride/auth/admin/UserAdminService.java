package com.rubdev476.next_ride.auth.admin;

import com.rubdev476.next_ride.auth.user.Role;
import com.rubdev476.next_ride.auth.user.User;
import com.rubdev476.next_ride.auth.user.UserRepository;

import com.rubdev476.next_ride.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de negocio encargado de la administración de cuentas de usuario del panel administrativo.
 * Implementa reglas estrictas de jerarquía de roles:
 * <ul>
 *   <li>Nadie puede crear ni modificar cuentas {@link Role#ROLE_SUPER_ADMIN} desde el panel.</li>
 *   <li>Solo {@link Role#ROLE_SUPER_ADMIN} puede crear, activar/desactivar o cambiar el rol de {@link Role#ROLE_ADMIN}.</li>
 *   <li>Un usuario nunca puede desactivar su propia cuenta.</li>
 * </ul>
 */
@Service
public class UserAdminService {

    /** Repositorio JPA para operaciones CRUD sobre la tabla {@code users}. */
    private final UserRepository userRepository;
    /** Codificador BCrypt para almacenar contraseñas de forma segura. */
    private final PasswordEncoder passwordEncoder;

    /**
     * Crea el servicio inyectando el repositorio de usuarios y el codificador de contraseñas.
     *
     * @param userRepository  repositorio de usuarios.
     * @param passwordEncoder codificador BCrypt.
     */
    public UserAdminService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Recupera todos los usuarios registrados ordenados de forma ascendente por su identificador {@code userId}.
     *
     * @return lista completa de entidades {@link User}.
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll(Sort.by("userId"));
    }

    /**
     * Determina qué roles puede seleccionar el usuario actor al dar de alta una nueva cuenta.
     * Un {@code ROLE_SUPER_ADMIN} puede crear Empleados y Administradores; un {@code ROLE_ADMIN} solo Empleados.
     *
     * @param actorRole rol del usuario autenticado que está operando el panel.
     * @return lista inmutable de roles asignables.
     */
    public List<Role> getAssignableRoles(Role actorRole) {
        if (actorRole == Role.ROLE_SUPER_ADMIN) {
            return List.of(Role.ROLE_EMPLOYEE, Role.ROLE_ADMIN);
        }
        return List.of(Role.ROLE_EMPLOYEE);
    }

    /**
     * Crea una nueva cuenta de usuario aplicando validaciones de jerarquía, normalización
     * (minúsculas y sin espacios en usuario y correo), unicidad y cifrado BCrypt de la contraseña.
     *
     * @param form      datos del nuevo usuario provenientes del formulario.
     * @param actorRole rol del administrador que solicita la creación.
     * @throws IllegalArgumentException si el rol no está permitido para el actor o si el usuario/correo ya existen.
     */
    @Transactional
    public void createUser(CreateUserFormDTO form, Role actorRole) {
        Role requestedRole = form.getRole();
        // Protege la jerarquía: jamás se crean cuentas SUPER_ADMIN desde la interfaz web.
        if (requestedRole == Role.ROLE_SUPER_ADMIN) {
            throw new IllegalArgumentException("No se pueden crear cuentas de Super Admin desde el panel.");
        }
        // Solo un SUPER_ADMIN puede dar de alta nuevos administradores.
        if (requestedRole == Role.ROLE_ADMIN && actorRole != Role.ROLE_SUPER_ADMIN) {
            throw new IllegalArgumentException("Solo un Super Admin puede crear cuentas de Administrador.");
        }

        // Normaliza usuario y correo para evitar duplicados por diferencias de mayúsculas o espacios.
        String normalizedUsername = form.getUsername().trim().toLowerCase();
        String normalizedEmail = form.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new IllegalArgumentException("El nombre de usuario ya está registrado.");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("El correo electrónico ya está registrado.");
        }

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(requestedRole);
        user.setEnabled(true);

        userRepository.save(user);
    }

    /**
     * Invierte el estado {@code enabled} (activo/inactivo) de un usuario objetivo,
     * protegiendo la cuenta propia, las cuentas Super Admin y las cuentas Admin frente a no Super Admins.
     *
     * @param userId        ID del usuario a activar o desactivar.
     * @param actorUsername nombre de usuario de quien ejecuta la acción.
     * @param actorRole     rol de quien ejecuta la acción.
     * @return nuevo estado {@code enabled} del usuario tras el cambio ({@code true} activo, {@code false} inactivo).
     * @throws ResourceNotFoundException si no existe ningún usuario con ese {@code userId}.
     * @throws IllegalArgumentException  si se viola alguna regla de protección o jerarquía.
     */
    @Transactional
    public boolean toggleUserEnabled(Integer userId, String actorUsername, Role actorRole) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));

        if (target.getUsername().equalsIgnoreCase(actorUsername)) {
            throw new IllegalArgumentException("No puedes desactivar tu propia cuenta.");
        }
        if (target.getRole() == Role.ROLE_SUPER_ADMIN) {
            throw new IllegalArgumentException("La cuenta de Super Admin está protegida y no puede desactivarse.");
        }
        if (target.getRole() == Role.ROLE_ADMIN && actorRole != Role.ROLE_SUPER_ADMIN) {
            throw new IllegalArgumentException("Solo un Super Admin puede activar o desactivar cuentas de Administrador.");
        }

        target.setEnabled(!target.isEnabled());
        userRepository.save(target);
        return target.isEnabled();
    }

    /**
     * Alterna el rol de un usuario entre {@link Role#ROLE_ADMIN} y {@link Role#ROLE_EMPLOYEE}.
     * Operación restringida exclusivamente a {@link Role#ROLE_SUPER_ADMIN} y prohibida sobre cuentas Super Admin.
     *
     * @param userId        ID del usuario cuyo rol se va a alternar.
     * @param actorUsername nombre de usuario del Super Admin que realiza la acción.
     * @param actorRole     rol del actor (debe ser {@code ROLE_SUPER_ADMIN}).
     * @return nuevo {@link Role} asignado al usuario.
     * @throws ResourceNotFoundException si el usuario objetivo no existe.
     * @throws IllegalArgumentException  si el actor no es Super Admin o intenta modificar un Super Admin.
     */
    @Transactional
    public Role toggleUserRole(Integer userId, String actorUsername, Role actorRole) {
        if (actorRole != Role.ROLE_SUPER_ADMIN) {
            throw new IllegalArgumentException("Solo un Super Admin puede cambiar roles.");
        }

        User target = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));

        if (target.getUsername().equalsIgnoreCase(actorUsername) || target.getRole() == Role.ROLE_SUPER_ADMIN) {
            throw new IllegalArgumentException("No se puede modificar el rol de un Super Admin.");
        }

        Role nextRole = target.getRole() == Role.ROLE_ADMIN ? Role.ROLE_EMPLOYEE : Role.ROLE_ADMIN;
        target.setRole(nextRole);
        userRepository.save(target);
        return nextRole;
    }
}
