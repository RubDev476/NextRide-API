package com.rubdev476.next_ride.car.admin;

import com.rubdev476.next_ride.car.api.CarDTO;
import com.rubdev476.next_ride.car.domain.Car;
import com.rubdev476.next_ride.car.domain.CarService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/cars")
public class CarAdminController {

    private static final int DEFAULT_PAGE_SIZE = 10;

    private final CarService carService;

    public CarAdminController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping
    public String listCars(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        int safeSize = size > 0 ? Math.min(size, 50) : DEFAULT_PAGE_SIZE;
        Page<CarDTO> carsPage = carService.getCarsPage(page, safeSize);

        if (carsPage.getTotalPages() > 0 && page >= carsPage.getTotalPages()) {
            return "redirect:/admin/cars?page=" + (carsPage.getTotalPages() - 1) + "&size=" + safeSize;
        }

        InventoryStats stats = carService.getInventoryStats();
        long startItem = carsPage.isEmpty() ? 0 : (long) carsPage.getNumber() * carsPage.getSize() + 1;
        long endItem = carsPage.isEmpty() ? 0 : startItem + carsPage.getNumberOfElements() - 1;

        model.addAttribute("carsPage", carsPage);
        model.addAttribute("cars", carsPage.getContent());
        model.addAttribute("currentPage", carsPage.getNumber());
        model.addAttribute("totalPages", carsPage.getTotalPages());
        model.addAttribute("pageSize", carsPage.getSize());
        model.addAttribute("startItem", startItem);
        model.addAttribute("endItem", endItem);
        model.addAttribute("totalCars", stats.totalCars());
        model.addAttribute("uniqueBrands", stats.uniqueBrands());
        model.addAttribute("averagePrice", stats.averagePrice());
        return "admin/cars/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("carForm", new CarFormDTO());
        model.addAttribute("catalogs", carService.getCatalogOptions());
        model.addAttribute("isEdit", false);
        return "admin/cars/form";
    }

    @PostMapping
    public String createCar(
            @Valid @ModelAttribute("carForm") CarFormDTO carForm,
            BindingResult bindingResult,
            @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("catalogs", carService.getCatalogOptions());
            model.addAttribute("isEdit", false);
            return "admin/cars/form";
        }

        try {
            Car saved = carService.createCar(carForm, imageFile);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Auto '" + saved.getModel() + " (" + saved.getYear() + ")' registrado en el inventario.");
            return "redirect:/admin/cars";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("catalogs", carService.getCatalogOptions());
            model.addAttribute("isEdit", false);
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/cars/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            model.addAttribute("carForm", carService.getCarForEdit(id));
            model.addAttribute("catalogs", carService.getCatalogOptions());
            model.addAttribute("isEdit", true);
            return "admin/cars/form";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/cars";
        }
    }

    @PostMapping("/{id}")
    public String updateCar(
            @PathVariable Integer id,
            @Valid @ModelAttribute("carForm") CarFormDTO carForm,
            BindingResult bindingResult,
            @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        carForm.setCarId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("catalogs", carService.getCatalogOptions());
            model.addAttribute("isEdit", true);
            return "admin/cars/form";
        }

        try {
            Car updated = carService.updateCar(id, carForm, imageFile);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Auto '" + updated.getModel() + " (" + updated.getYear() + ")' actualizado correctamente.");
            return "redirect:/admin/cars";
        } catch (RuntimeException ex) {
            model.addAttribute("catalogs", carService.getCatalogOptions());
            model.addAttribute("isEdit", true);
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/cars/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteCar(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            carService.deleteCar(id);
            redirectAttributes.addFlashAttribute("successMessage", "Auto #" + id + " eliminado del inventario.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/cars";
    }
}
