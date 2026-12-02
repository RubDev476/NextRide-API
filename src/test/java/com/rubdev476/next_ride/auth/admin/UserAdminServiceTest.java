package com.rubdev476.next_ride.auth.admin;

import com.rubdev476.next_ride.auth.user.Role;
import com.rubdev476.next_ride.auth.user.User;
import com.rubdev476.next_ride.auth.user.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias con JUnit 5 y Mockito para {@link UserAdminService}.
 * Verifican la normalización de datos, cifrado BCrypt y todas las reglas de jerarquía de roles
 * (SUPER_ADMIN, ADMIN y EMPLOYEE) al crear, activar/desactivar y cambiar roles de usuarios.
 */
@ExtendWith(MockitoExtension.class)
class UserAdminServiceTest {

    /** Doble de prueba del repositorio de usuarios. */
    @Mock private UserRepository userRepository;
    /** Doble de prueba del codificador de contraseñas. */
    @Mock private PasswordEncoder passwordEncoder;

    /** Instancia bajo prueba con los mocks inyectados automáticamente. */
    @InjectMocks
    private UserAdminService userAdminService;

    /**
     * Verifica que cuando un Super Admin crea un Administrador, el servicio recorta espacios,
     * convierte usuario y correo a minúsculas, codifica la contraseña y guarda la entidad con el rol solicitado.
     */
    @Test
    void createUser_encodesPasswordAndNormalizesFields_whenSuperAdminCreatesAdmin() {
        CreateUserFormDTO form = buildForm("  Alice ", " ALICE@NextRide.local ", "secret123", Role.ROLE_ADMIN);
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@nextride.local")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$10$encoded");

        userAdminService.createUser(form, Role.ROLE_SUPER_ADMIN);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo("alice");
        assertThat(captor.getValue().getEmail()).isEqualTo("alice@nextride.local");
        assertThat(captor.getValue().getPassword()).isEqualTo("$2a$10$encoded");
        assertThat(captor.getValue().getRole()).isEqualTo(Role.ROLE_ADMIN);
    }

    /**
     * Verifica que un Administrador regular no puede crear otra cuenta con rol Administrador
     * y que jamás se invoca {@code save}.
     */
    @Test
    void createUser_blocksRegularAdminFromCreatingAnotherAdmin() {
        CreateUserFormDTO form = buildForm("bob", "bob@nextride.local", "secret123", Role.ROLE_ADMIN);

        assertThatThrownBy(() -> userAdminService.createUser(form, Role.ROLE_ADMIN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Solo un Super Admin");
        verify(userRepository, never()).save(any());
    }

    /**
     * Verifica que ni siquiera un Super Admin puede dar de alta nuevas cuentas Super Admin desde el panel web.
     */
    @Test
    void createUser_blocksCreatingSuperAdminFromPanel() {
        CreateUserFormDTO form = buildForm("root2", "root2@nextride.local", "secret123", Role.ROLE_SUPER_ADMIN);

        assertThatThrownBy(() -> userAdminService.createUser(form, Role.ROLE_SUPER_ADMIN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Super Admin");
    }

    /**
     * Verifica que la cuenta Super Admin está protegida y no puede desactivarse.
     */
    @Test
    void toggleUserEnabled_blocksDisablingSuperAdmin() {
        User superAdmin = buildUser(1, "admin", Role.ROLE_SUPER_ADMIN, true);
        when(userRepository.findById(1)).thenReturn(Optional.of(superAdmin));

        assertThatThrownBy(() -> userAdminService.toggleUserEnabled(1, "manager", Role.ROLE_ADMIN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("protegida");
    }

    /**
     * Verifica que un Administrador no puede desactivar a otro Administrador.
     */
    @Test
    void toggleUserEnabled_blocksAdminFromDisablingAnotherAdmin() {
        User otherAdmin = buildUser(2, "manager2", Role.ROLE_ADMIN, true);
        when(userRepository.findById(2)).thenReturn(Optional.of(otherAdmin));

        assertThatThrownBy(() -> userAdminService.toggleUserEnabled(2, "manager1", Role.ROLE_ADMIN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Solo un Super Admin");
    }

    /**
     * Verifica que un Super Admin sí puede desactivar a un Administrador y persiste el cambio.
     */
    @Test
    void toggleUserEnabled_allowsSuperAdminToDisableAdmin() {
        User manager = buildUser(2, "manager", Role.ROLE_ADMIN, true);
        when(userRepository.findById(2)).thenReturn(Optional.of(manager));

        boolean enabled = userAdminService.toggleUserEnabled(2, "admin", Role.ROLE_SUPER_ADMIN);

        assertThat(enabled).isFalse();
        verify(userRepository).save(manager);
    }

    /**
     * Verifica que un Super Admin puede promover un Empleado a Administrador.
     */
    @Test
    void toggleUserRole_allowsSuperAdminToPromoteEmployeeToAdmin() {
        User employee = buildUser(3, "matt", Role.ROLE_EMPLOYEE, true);
        when(userRepository.findById(3)).thenReturn(Optional.of(employee));

        Role nextRole = userAdminService.toggleUserRole(3, "admin", Role.ROLE_SUPER_ADMIN);

        assertThat(nextRole).isEqualTo(Role.ROLE_ADMIN);
        verify(userRepository).save(employee);
    }

    /**
     * Verifica que un Administrador normal recibe una excepción si intenta cambiar roles.
     */
    @Test
    void toggleUserRole_blocksRegularAdminFromChangingRoles() {
        assertThatThrownBy(() -> userAdminService.toggleUserRole(3, "manager", Role.ROLE_ADMIN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Solo un Super Admin");
    }

    /**
     * Método auxiliar de fábrica para construir un {@link CreateUserFormDTO} de prueba.
     */
    private CreateUserFormDTO buildForm(String username, String email, String password, Role role) {
        CreateUserFormDTO form = new CreateUserFormDTO();
        form.setUsername(username);
        form.setEmail(email);
        form.setPassword(password);
        form.setRole(role);
        return form;
    }

    /**
     * Método auxiliar de fábrica para construir una entidad {@link User} de prueba.
     */
    private User buildUser(Integer id, String username, Role role, boolean enabled) {
        User user = new User();
        user.setUserId(id);
        user.setUsername(username);
        user.setEmail(username + "@nextride.local");
        user.setRole(role);
        user.setEnabled(enabled);
        return user;
    }
}
