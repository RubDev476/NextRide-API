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

/**
 * Controlador web MVC (Thymeleaf) para administrar los catálogos dinámicos del panel ({@code /admin/catalogs}):
 * actualmente gestiona marcas ({@link Brand}) y colores ({@link Color}).
 * Cualquier usuario autenticado puede listar y crear; editar y eliminar están restringidos a ADMIN y SUPER_ADMIN
 * en {@code SecurityConfig}.
 */
@Controller
@RequestMapping("/admin/catalogs")
public class CatalogAdminController {

    private final BrandService brandService;
    private final ColorService colorService;

    public CatalogAdminController(BrandService brandService, ColorService colorService) {
        this.brandService = brandService;
        this.colorService = colorService;
    }

    /**
     * Atiende {@code GET /admin/catalogs}: carga los resúmenes de marcas y colores (incluyendo cuántos autos
     * usan cada elemento) y renderiza la vista administrativa de catálogos.
     *
     * @param model modelo hacia la plantilla Thymeleaf.
     * @return nombre de la vista {@code admin/catalogs/list}.
     */
    @GetMapping
    public String listCatalogs(Model model) {
        model.addAttribute("brands", brandService.getBrandSummaries());
        model.addAttribute("colors", colorService.getColorSummaries());
        return "admin/catalogs/list";
    }

    /**
     * Atiende {@code POST /admin/catalogs/brands}: da de alta una nueva marca en el catálogo.
     *
     * @param name               nombre de la marca enviado desde el formulario.
     * @param redirectAttributes mensajes flash de éxito o error tras redireccionar.
     * @return redirección hacia {@code /admin/catalogs}.
     */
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

    /**
     * Atiende {@code POST /admin/catalogs/brands/{id}/edit}: renombra una marca existente.
     * Como los autos referencian el ID de marca, todos los vehículos asociados reflejan el cambio de inmediato.
     *
     * @param id                 identificador de la marca a modificar.
     * @param name               nuevo nombre para la marca.
     * @param redirectAttributes mensajes flash con el resultado.
     * @return redirección hacia {@code /admin/catalogs}.
     */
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

    /**
     * Atiende {@code POST /admin/catalogs/brands/{id}/delete}: elimina una marca únicamente si no tiene autos asociados.
     *
     * @param id                 identificador de la marca a eliminar.
     * @param redirectAttributes mensajes flash con el resultado o motivo del rechazo.
     * @return redirección hacia {@code /admin/catalogs}.
     */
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

    /**
     * Atiende {@code POST /admin/catalogs/colors}: agrega un nuevo color al catálogo.
     *
     * @param name               nombre del color enviado desde el formulario.
     * @param redirectAttributes mensajes flash de confirmación o error.
     * @return redirección hacia {@code /admin/catalogs}.
     */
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

    /**
     * Atiende {@code POST /admin/catalogs/colors/{id}/edit}: renombra un color existente.
     *
     * @param id                 identificador del color a modificar.
     * @param name               nuevo nombre del color.
     * @param redirectAttributes mensajes flash con el resultado.
     * @return redirección hacia {@code /admin/catalogs}.
     */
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

    /**
     * Atiende {@code POST /admin/catalogs/colors/{id}/delete}: elimina un color solo si ningún vehículo lo utiliza.
     *
     * @param id                 identificador del color a eliminar.
     * @param redirectAttributes mensajes flash con el resultado o motivo del rechazo.
     * @return redirección hacia {@code /admin/catalogs}.
     */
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
