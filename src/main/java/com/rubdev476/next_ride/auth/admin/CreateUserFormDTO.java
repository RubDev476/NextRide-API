package com.rubdev476.next_ride.auth.admin;

import com.rubdev476.next_ride.auth.user.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateUserFormDTO {

    @NotBlank(message = "El usuario es obligatorio")
    @Size(min = 3, max = 50, message = "Debe tener entre 3 y 50 caracteres")
    private String username;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingresa un correo electrónico válido")
    @Size(max = 120, message = "Máximo 120 caracteres")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 72, message = "Debe tener al menos 6 caracteres")
    private String password;

    @NotNull(message = "Selecciona un rol")
    private Role role = Role.ROLE_EMPLOYEE;
}
