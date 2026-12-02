package com.rubdev476.next_ride.auth.admin;

import com.rubdev476.next_ride.auth.user.Role;
import com.rubdev476.next_ride.auth.user.User;
import com.rubdev476.next_ride.auth.user.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Inicializador de arranque ({@link ApplicationRunner}) encargado de crear automáticamente
 * una cuenta inicial con rol {@link Role#ROLE_SUPER_ADMIN} cuando la aplicación inicia por primera vez.
 * Solo se registra como bean cuando {@code app.admin.bootstrap-enabled} es {@code true} (o no está definida).
 */
@Component
@ConditionalOnProperty(name = "app.admin.bootstrap-enabled", havingValue = "true", matchIfMissing = true)
public class AdminUserInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminUserInitializer.class);

    /** Repositorio JPA para verificar existencia y persistir el usuario administrador. */
    private final UserRepository userRepository;
    /** Codificador BCrypt para encriptar la contraseña antes de guardarla en base de datos. */
    private final PasswordEncoder passwordEncoder;
    /** Bandera que habilita o deshabilita la creación automática del Super Admin. */
    private final boolean bootstrapEnabled;
    /** Nombre de usuario del Super Admin inicial (propiedad {@code app.admin.username}). */
    private final String defaultUsername;
    /** Correo electrónico del Super Admin inicial (propiedad {@code app.admin.email}). */
    private final String defaultEmail;
    /** Contraseña en texto plano del Super Admin inicial (propiedad {@code app.admin.password}). */
    private final String defaultPassword;

    /**
     * Construye el inicializador inyectando el repositorio, el codificador de contraseñas
     * y las propiedades de configuración del usuario administrador inicial.
     *
     * @param userRepository   repositorio de usuarios.
     * @param passwordEncoder  codificador BCrypt.
     * @param bootstrapEnabled indica si debe ejecutarse el bootstrap.
     * @param defaultUsername  nombre de usuario por defecto.
     * @param defaultEmail     correo electrónico por defecto.
     * @param defaultPassword  contraseña inicial sin cifrar.
     */
    public AdminUserInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.bootstrap-enabled:true}") boolean bootstrapEnabled,
            @Value("${app.admin.username}") String defaultUsername,
            @Value("${app.admin.email}") String defaultEmail,
            @Value("${app.admin.password}") String defaultPassword
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.bootstrapEnabled = bootstrapEnabled;
        this.defaultUsername = defaultUsername;
        this.defaultEmail = defaultEmail;
        this.defaultPassword = defaultPassword;
    }

    /**
     * Se ejecuta automáticamente justo después de que Spring Boot termina de levantar el contexto.
     * Si el bootstrap está habilitado y el usuario por defecto aún no existe en la BD,
     * lo crea con rol {@link Role#ROLE_SUPER_ADMIN}, habilitado y con contraseña cifrada en BCrypt.
     *
     * @param args argumentos de línea de comandos con los que arrancó la aplicación.
     */
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // Evita duplicar la cuenta si el bootstrap está desactivado o el usuario ya fue creado antes.
        if (!bootstrapEnabled || userRepository.existsByUsername(defaultUsername)) {
            return;
        }

        User admin = new User();
        admin.setUsername(defaultUsername);
        admin.setEmail(defaultEmail);
        admin.setPassword(passwordEncoder.encode(defaultPassword));
        admin.setRole(Role.ROLE_SUPER_ADMIN);
        admin.setEnabled(true);

        userRepository.save(admin);
        log.info("Default super admin user '{}' created with BCrypt password", defaultUsername);
    }
}
