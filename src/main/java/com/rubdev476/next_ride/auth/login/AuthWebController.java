package com.rubdev476.next_ride.auth.login;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador web encargado de la ruta raíz ({@code /}) y de mostrar la página de inicio de sesión ({@code /login})
 * del panel administrativo de Next Ride.
 */
@Controller
public class AuthWebController {

    /**
     * Redirige cualquier acceso a la ruta raíz ({@code /}) directamente hacia el listado de vehículos del panel.
     * Si el usuario no ha iniciado sesión, Spring Security lo enviará automáticamente a {@code /login}.
     *
     * @return redirección a {@code /admin/cars}.
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/admin/cars";
    }

    /**
     * Muestra la vista de inicio de sesión ({@code admin/login.html}).
     * Si el usuario ya posee una sesión autenticada, lo redirige directamente al inventario de autos.
     *
     * @param authentication objeto de autenticación actual (puede ser {@code null} si el usuario es anónimo).
     * @return redirección a {@code /admin/cars} si ya inició sesión, o el nombre de vista {@code admin/login}.
     */
    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/admin/cars";
        }
        return "admin/login";
    }
}
