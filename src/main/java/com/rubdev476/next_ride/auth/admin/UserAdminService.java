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

@Service
public class UserAdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAdminService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll(Sort.by("userId"));
    }

    public List<Role> getAssignableRoles(Role actorRole) {
        if (actorRole == Role.ROLE_SUPER_ADMIN) {
            return List.of(Role.ROLE_EMPLOYEE, Role.ROLE_ADMIN);
        }
        return List.of(Role.ROLE_EMPLOYEE);
    }

    @Transactional
    public void createUser(CreateUserFormDTO form, Role actorRole) {
        Role requestedRole = form.getRole();
        if (requestedRole == Role.ROLE_SUPER_ADMIN) {
            throw new IllegalArgumentException("No se pueden crear cuentas de Super Admin desde el panel.");
        }
        if (requestedRole == Role.ROLE_ADMIN && actorRole != Role.ROLE_SUPER_ADMIN) {
            throw new IllegalArgumentException("Solo un Super Admin puede crear cuentas de Administrador.");
        }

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
