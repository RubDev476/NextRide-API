package com.rubdev476.next_ride.auth.admin;

import com.rubdev476.next_ride.auth.user.Role;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador web MVC (Thymeleaf) para la administración de usuarios internos bajo {@code /admin/users}.
 * Permite listar cuentas, crear nuevos usuarios, activar/desactivar cuentas y (solo para SUPER_ADMIN)
 * alternar el rol entre Administrador y Empleado.
 */
@Controller
@RequestMapping("/admin/users")
public class UserAdminController {

    /** Servicio con la lógica de negocio y reglas jerárquicas de administración de usuarios. */
    private final UserAdminService userAdminService;

    /**
     * Construye el controlador inyectando el servicio de gestión de usuarios.
     *
     * @param userAdminService servicio de administración de usuarios.
     */
    public UserAdminController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    /**
     * Atiende {@code GET /admin/users}: carga la lista completa de usuarios, los roles que el
     * usuario autenticado tiene permiso para asignar y un formulario vacío si aún no existe en el modelo.
     *
     * @param model          modelo de Spring MVC hacia la vista Thymeleaf.
     * @param authentication sesión del usuario administrador autenticado.
     * @return nombre de la plantilla Thymeleaf {@code admin/users/list}.
     */
    @GetMapping
    public String listUsers(Model model, Authentication authentication) {
        Role actorRole = resolveActorRole(authentication);
        model.addAttribute("users", userAdminService.getAllUsers());
        model.addAttribute("roles", userAdminService.getAssignableRoles(actorRole));
        if (!model.containsAttribute("userForm")) {
            model.addAttribute("userForm", new CreateUserFormDTO());
        }
        return "admin/users/list";
    }

    /**
     * Atiende {@code POST /admin/users}: valida el formulario de alta y delega la creación de la cuenta
     * al servicio respetando las restricciones de jerarquía de roles.
     *
     * @param userForm           datos del formulario validados con Bean Validation.
     * @param bindingResult      resultado de las validaciones de campos.
     * @param authentication     usuario que ejecuta la creación.
     * @param model              modelo para re-renderizar la vista en caso de error.
     * @param redirectAttributes atributos flash para mostrar notificaciones tras redireccionar.
     * @return redirección a {@code /admin/users} si tiene éxito, o la vista {@code admin/users/list} si hay errores.
     */
    @PostMapping
    public String createUser(
            @Valid @ModelAttribute("userForm") CreateUserFormDTO userForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Role actorRole = resolveActorRole(authentication);

        // Si hay errores de validación en los campos, vuelve a mostrar la lista con los mensajes en el formulario.
        if (bindingResult.hasErrors()) {
            model.addAttribute("users", userAdminService.getAllUsers());
            model.addAttribute("roles", userAdminService.getAssignableRoles(actorRole));
            return "admin/users/list";
        }

        try {
            userAdminService.createUser(userForm, actorRole);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Cuenta '" + userForm.getUsername().trim().toLowerCase() + "' creada correctamente.");
        } catch (IllegalArgumentException ex) {
            // Captura errores de negocio (usuario/correo duplicado o permisos insuficientes) y los muestra en pantalla.
            model.addAttribute("users", userAdminService.getAllUsers());
            model.addAttribute("roles", userAdminService.getAssignableRoles(actorRole));
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/users/list";
        }

        return "redirect:/admin/users";
    }

    /**
     * Atiende {@code POST /admin/users/{id}/toggle}: activa o desactiva la cuenta de un usuario existente.
     *
     * @param id                 identificador del usuario objetivo.
     * @param authentication     administrador que ejecuta la acción.
     * @param redirectAttributes mensajes flash de éxito o error tras la redirección.
     * @return redirección hacia {@code /admin/users}.
     */
    @PostMapping("/{id}/toggle")
    public String toggleUser(
            @PathVariable Integer id,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        Role actorRole = resolveActorRole(authentication);
        try {
            boolean enabled = userAdminService.toggleUserEnabled(id, authentication.getName(), actorRole);
            redirectAttributes.addFlashAttribute("successMessage",
                    enabled ? "Cuenta activada correctamente." : "Cuenta desactivada correctamente.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    /**
     * Atiende {@code POST /admin/users/{id}/role}: alterna el rol de un usuario entre Administrador y Empleado.
     * Protegido tanto en {@code SecurityConfig} como en {@link UserAdminService} solo para {@code ROLE_SUPER_ADMIN}.
     *
     * @param id                 identificador del usuario cuyo rol se va a cambiar.
     * @param authentication     Super Admin que realiza el cambio.
     * @param redirectAttributes mensajes flash con el resultado de la operación.
     * @return redirección hacia {@code /admin/users}.
     */
    @PostMapping("/{id}/role")
    public String toggleRole(
            @PathVariable Integer id,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        Role actorRole = resolveActorRole(authentication);
        try {
            Role nextRole = userAdminService.toggleUserRole(id, authentication.getName(), actorRole);
            String roleLabel = nextRole == Role.ROLE_ADMIN ? "Administrador" : "Empleado";
            redirectAttributes.addFlashAttribute("successMessage",
                    "Rol actualizado a " + roleLabel + " (se reflejará en el próximo inicio de sesión del usuario).");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    /**
     * Extrae el enum {@link Role} correspondiente al usuario autenticado a partir de sus autoridades
     * de Spring Security (prefijo {@code ROLE_}). Si no encuentra ninguno, devuelve {@link Role#ROLE_EMPLOYEE} por seguridad.
     *
     * @param authentication objeto de autenticación de Spring Security.
     * @return rol del usuario actor.
     */
    private Role resolveActorRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth.startsWith("ROLE_"))
                .map(Role::valueOf)
                .findFirst()
                .orElse(Role.ROLE_EMPLOYEE);
    }
}
