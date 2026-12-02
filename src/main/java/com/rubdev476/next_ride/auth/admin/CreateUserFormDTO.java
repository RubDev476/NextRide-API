package com.rubdev476.next_ride.auth.admin;

import com.rubdev476.next_ride.auth.user.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Objeto de transferencia de datos (DTO) utilizado para capturar y validar los campos del
 * formulario web de creación de nuevos usuarios en el panel de administración ({@code /admin/users}).
 * Usa Lombok ({@code @Getter}, {@code @Setter}, {@code @NoArgsConstructor}) para generar accesores y constructor vacío.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateUserFormDTO {

    /** Nombre de usuario único para iniciar sesión (obligatorio, entre 3 y 50 caracteres). */
    @NotBlank(message = "El usuario es obligatorio")
    @Size(min = 3, max = 50, message = "Debe tener entre 3 y 50 caracteres")
    private String username;

    /** Correo electrónico único del usuario (obligatorio, formato válido, máximo 120 caracteres). */
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingresa un correo electrónico válido")
    @Size(max = 120, message = "Máximo 120 caracteres")
    private String email;

    /** Contraseña en texto plano enviada desde el formulario (entre 6 y 72 caracteres, límite estándar de BCrypt). */
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 72, message = "Debe tener al menos 6 caracteres")
    private String password;

    /** Rol asignado al nuevo usuario; por defecto se preselecciona {@link Role#ROLE_EMPLOYEE}. */
    @NotNull(message = "Selecciona un rol")
    private Role role = Role.ROLE_EMPLOYEE;
}
