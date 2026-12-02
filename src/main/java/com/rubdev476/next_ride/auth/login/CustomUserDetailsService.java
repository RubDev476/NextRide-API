package com.rubdev476.next_ride.auth.login;

import com.rubdev476.next_ride.auth.user.User;
import com.rubdev476.next_ride.auth.user.UserRepository;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación personalizada de {@link UserDetailsService} que conecta Spring Security
 * con nuestra tabla {@code users} en MySQL mediante {@link UserRepository}.
 * Spring Security invoca esta clase automáticamente cada vez que un usuario intenta iniciar sesión en {@code /login}.
 */
@Service
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {

    /** Repositorio JPA para consultar los datos del usuario por su {@code username}. */
    private final UserRepository userRepository;

    /**
     * Construye el servicio inyectando el repositorio de usuarios.
     *
     * @param userRepository repositorio JPA de usuarios.
     */
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Busca el usuario por su nombre de usuario en la base de datos y lo adapta al contrato
     * {@link UserDetails} de Spring Security, incluyendo su contraseña cifrada con BCrypt,
     * su rol como autoridad y si la cuenta se encuentra deshabilitada.
     *
     * @param username nombre de usuario ingresado en el formulario de login.
     * @return instancia de {@link UserDetails} usada por Spring Security para validar credenciales y permisos.
     * @throws UsernameNotFoundException si no existe un usuario registrado con ese nombre.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority(user.getRole().name())))
                // Si user.isEnabled() es false, Spring Security rechaza el login indicando cuenta deshabilitada.
                .disabled(!user.isEnabled())
                .build();
    }
}
