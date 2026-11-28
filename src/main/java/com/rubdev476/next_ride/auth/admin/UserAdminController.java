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

@Controller
@RequestMapping("/admin/users")
public class UserAdminController {

    private final UserAdminService userAdminService;

    public UserAdminController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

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

    @PostMapping
    public String createUser(
            @Valid @ModelAttribute("userForm") CreateUserFormDTO userForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Role actorRole = resolveActorRole(authentication);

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
            model.addAttribute("users", userAdminService.getAllUsers());
            model.addAttribute("roles", userAdminService.getAssignableRoles(actorRole));
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/users/list";
        }

        return "redirect:/admin/users";
    }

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

    private Role resolveActorRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth.startsWith("ROLE_"))
                .map(Role::valueOf)
                .findFirst()
                .orElse(Role.ROLE_EMPLOYEE);
    }
}
