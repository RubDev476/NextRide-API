package com.rubdev476.next_ride.auth;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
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
    public String listUsers(Model model) {
        model.addAttribute("users", userAdminService.getAllUsers());
        model.addAttribute("roles", Role.values());
        if (!model.containsAttribute("userForm")) {
            model.addAttribute("userForm", new CreateUserFormDTO());
        }
        return "admin/users/list";
    }

    @PostMapping
    public String createUser(
            @Valid @ModelAttribute("userForm") CreateUserFormDTO userForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("users", userAdminService.getAllUsers());
            model.addAttribute("roles", Role.values());
            return "admin/users/list";
        }

        try {
            userAdminService.createUser(userForm);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Empleado '" + userForm.getUsername().trim().toLowerCase() + "' creado correctamente.");
        } catch (IllegalArgumentException ex) {
            model.addAttribute("users", userAdminService.getAllUsers());
            model.addAttribute("roles", Role.values());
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
        try {
            boolean enabled = userAdminService.toggleUserEnabled(id, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    enabled ? "Cuenta activada correctamente." : "Cuenta desactivada correctamente.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}
