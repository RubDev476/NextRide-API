package com.rubdev476.next_ride.catalog;

import com.rubdev476.next_ride.catalog.brand.Brand;
import com.rubdev476.next_ride.catalog.brand.BrandService;
import com.rubdev476.next_ride.catalog.color.Color;
import com.rubdev476.next_ride.catalog.color.ColorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/catalogs")
public class CatalogAdminController {

    private final BrandService brandService;
    private final ColorService colorService;

    public CatalogAdminController(BrandService brandService, ColorService colorService) {
        this.brandService = brandService;
        this.colorService = colorService;
    }

    @GetMapping
    public String listCatalogs(Model model) {
        model.addAttribute("brands", brandService.getBrandSummaries());
        model.addAttribute("colors", colorService.getColorSummaries());
        return "admin/catalogs/list";
    }

    @PostMapping("/brands")
    public String createBrand(@RequestParam String name, RedirectAttributes redirectAttributes) {
        try {
            Brand created = brandService.createBrand(name);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Marca '" + created.getName() + "' agregada correctamente.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/catalogs";
    }

    @PostMapping("/brands/{id}/edit")
    public String updateBrand(
            @PathVariable Integer id,
            @RequestParam String name,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Brand updated = brandService.updateBrand(id, name);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Marca actualizada a '" + updated.getName() + "'. Todos los autos asociados ya reflejan este nombre.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/catalogs";
    }

    @PostMapping("/brands/{id}/delete")
    public String deleteBrand(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            brandService.deleteBrand(id);
            redirectAttributes.addFlashAttribute("successMessage", "Marca eliminada correctamente.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/catalogs";
    }

    @PostMapping("/colors")
    public String createColor(@RequestParam String name, RedirectAttributes redirectAttributes) {
        try {
            Color created = colorService.createColor(name);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Color '" + created.getName() + "' agregado correctamente.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/catalogs";
    }

    @PostMapping("/colors/{id}/edit")
    public String updateColor(
            @PathVariable Integer id,
            @RequestParam String name,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Color updated = colorService.updateColor(id, name);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Color actualizado a '" + updated.getName() + "'. Todos los autos asociados ya reflejan este nombre.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/catalogs";
    }

    @PostMapping("/colors/{id}/delete")
    public String deleteColor(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            colorService.deleteColor(id);
            redirectAttributes.addFlashAttribute("successMessage", "Color eliminado correctamente.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/catalogs";
    }
}
