package com.rubdev476.next_ride.common.web;

import com.rubdev476.next_ride.common.storage.ImageStorageService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Asesor global para todos los controladores web MVC anotados con {@link Controller} (vistas Thymeleaf).
 * Inyecta automáticamente en el modelo de todas las plantillas HTML atributos comunes de sesión,
 * permisos del usuario autenticado y estado de Cloudinary, evitando duplicar este código en cada controlador.
 */
@ControllerAdvice(annotations = Controller.class)
public class AdminModelAdvice {

    /** Servicio de almacenamiento de imágenes consultado para saber si Cloudinary está habilitado. */
    private final ImageStorageService imageStorageService;

    /**
     * Crea el asesor inyectando el servicio activo de almacenamiento de imágenes.
     *
     * @param imageStorageService bean activo de almacenamiento (Cloudinary o Placeholder).
     */
    public AdminModelAdvice(ImageStorageService imageStorageService) {
        this.imageStorageService = imageStorageService;
    }

    /**
     * Expone el atributo {@code cloudinaryEnabled} en las vistas para mostrar avisos o indicadores
     * sobre si las imágenes se suben a Cloudinary o se simulan con placeholder.
     *
     * @return {@code true} si Cloudinary está activo; {@code false} si usa placeholder.
     */
    @ModelAttribute("cloudinaryEnabled")
    public boolean cloudinaryEnabled() {
        return imageStorageService.isCloudinaryActive();
    }

    /**
     * Expone el nombre de usuario actualmente autenticado ({@code currentUsername}) para la barra de navegación.
     *
     * @param authentication objeto de autenticación actual proporcionado por Spring Security.
     * @return nombre de usuario autenticado, o {@code null} si no hay sesión iniciada.
     */
    @ModelAttribute("currentUsername")
    public String currentUsername(Authentication authentication) {
        return authentication != null ? authentication.getName() : null;
    }

    /**
     * Expone {@code isSuperAdmin} indicando si el usuario posee el rol {@code ROLE_SUPER_ADMIN}.
     * Se usa en Thymeleaf para habilitar acciones exclusivas como cambio de roles.
     *
     * @param authentication autenticación actual del usuario.
     * @return {@code true} si es Super Admin; {@code false} en caso contrario.
     */
    @ModelAttribute("isSuperAdmin")
    public boolean isSuperAdmin(Authentication authentication) {
        return hasAuthority(authentication, "ROLE_SUPER_ADMIN");
    }

    /**
     * Expone {@code isAdmin} indicando si el usuario es {@code ROLE_SUPER_ADMIN} o {@code ROLE_ADMIN}.
     * Se usa en Thymeleaf para mostrar botones de administración (usuarios, borrar autos, editar/borrar catálogos).
     *
     * @param authentication autenticación actual del usuario.
     * @return {@code true} si tiene privilegios administrativos; {@code false} si es empleado o anónimo.
     */
    @ModelAttribute("isAdmin")
    public boolean isAdmin(Authentication authentication) {
        return hasAuthority(authentication, "ROLE_SUPER_ADMIN")
                || hasAuthority(authentication, "ROLE_ADMIN");
    }

    /**
     * Expone una etiqueta legible en español ({@code currentRoleLabel}) del rol del usuario autenticado
     * para mostrarla en la interfaz del panel administrativo.
     *
     * @param authentication autenticación actual del usuario.
     * @return {@code "Super Admin"}, {@code "Admin"}, {@code "Empleado"} o cadena vacía si no aplica.
     */
    @ModelAttribute("currentRoleLabel")
    public String currentRoleLabel(Authentication authentication) {
        if (hasAuthority(authentication, "ROLE_SUPER_ADMIN")) {
            return "Super Admin";
        }
        if (hasAuthority(authentication, "ROLE_ADMIN")) {
            return "Admin";
        }
        if (hasAuthority(authentication, "ROLE_EMPLOYEE")) {
            return "Empleado";
        }
        return "";
    }

    /**
     * Método auxiliar que comprueba si la autenticación actual contiene una autoridad específica.
     *
     * @param authentication autenticación actual de Spring Security (puede ser nula).
     * @param authority      nombre exacto de la autoridad a buscar (ej. {@code ROLE_ADMIN}).
     * @return {@code true} si el usuario posee dicha autoridad; {@code false} en caso contrario.
     */
    private boolean hasAuthority(Authentication authentication, String authority) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority::equals);
    }
}
