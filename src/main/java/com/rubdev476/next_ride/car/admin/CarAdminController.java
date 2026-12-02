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

/**
 * Controlador web MVC (Thymeleaf) para la gestión completa (CRUD) del inventario de vehículos
 * en el panel administrativo bajo {@code /admin/cars}.
 * Soporta listado paginado con métricas de inventario, alta con carga de imagen, edición y eliminación.
 */
@Controller
@RequestMapping("/admin/cars")
public class CarAdminController {

    private static final int DEFAULT_PAGE_SIZE = 10;

    private final CarService carService;

    public CarAdminController(CarService carService) {
        this.carService = carService;
    }

    /**
     * Atiende {@code GET /admin/cars}: muestra el inventario paginado junto con métricas generales
     * (total de autos, marcas únicas y precio promedio) y rangos de paginación.
     * Si se pide un número de página mayor al último existente, redirige automáticamente a la última página válida.
     *
     * @param page  número de página base 0 (por defecto 0).
     * @param size  cantidad de registros por página (por defecto 10, acotado a un máximo de 50).
     * @param model modelo enviado a la plantilla Thymeleaf {@code admin/cars/list}.
     * @return nombre de la vista {@code admin/cars/list} o redirección a la última página válida.
     */
    @GetMapping
    public String listCars(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        // Garantiza un tamaño de página seguro entre 1 y 50 elementos.
        int safeSize = size > 0 ? Math.min(size, 50) : DEFAULT_PAGE_SIZE;
        Page<CarDTO> carsPage = carService.getCarsPage(page, safeSize);

        // Si se eliminó el último registro de una página y el índice quedó fuera de rango, corrige la URL.
        if (carsPage.getTotalPages() > 0 && page >= carsPage.getTotalPages()) {
            return "redirect:/admin/cars?page=" + (carsPage.getTotalPages() - 1) + "&size=" + safeSize;
        }

        // Calcula estadísticas agregadas e índices legibles ("mostrando del X al Y") para la vista.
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

    /**
     * Atiende {@code GET /admin/cars/new}: prepara el formulario vacío para registrar un vehículo nuevo
     * y carga las listas de los seis catálogos (marcas, colores, transmisiones, carrocerías, combustibles y acabados).
     *
     * @param model modelo de vista.
     * @return plantilla {@code admin/cars/form} en modo creación ({@code isEdit = false}).
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("carForm", new CarFormDTO());
        model.addAttribute("catalogs", carService.getCatalogOptions());
        model.addAttribute("isEdit", false);
        return "admin/cars/form";
    }

    /**
     * Atiende {@code POST /admin/cars}: valida el formulario de creación de vehículo, procesa la imagen opcional
     * y guarda el nuevo auto en la base de datos.
     *
     * @param carForm            datos validados del formulario del vehículo.
     * @param bindingResult      errores de validación de Bean Validation.
     * @param imageFile          archivo de imagen opcional enviado mediante {@code multipart/form-data}.
     * @param model              modelo para re-renderizar el formulario si ocurre un error.
     * @param redirectAttributes mensajes flash de confirmación tras redireccionar.
     * @return redirección a {@code /admin/cars} si tuvo éxito, o {@code admin/cars/form} si hubo errores.
     */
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
            // Muestra errores de formato de imagen, falla de Cloudinary o catálogos inválidos sin perder el formulario.
            model.addAttribute("catalogs", carService.getCatalogOptions());
            model.addAttribute("isEdit", false);
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/cars/form";
        }
    }

    /**
     * Atiende {@code GET /admin/cars/{id}/edit}: carga los datos actuales de un vehículo existente
     * en el formulario de edición junto con las opciones de catálogos.
     *
     * @param id                 identificador del vehículo a editar.
     * @param model              modelo de vista.
     * @param redirectAttributes mensajes flash en caso de que el vehículo no exista.
     * @return plantilla {@code admin/cars/form} en modo edición ({@code isEdit = true}), o redirección si no existe.
     */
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

    /**
     * Atiende {@code POST /admin/cars/{id}}: valida y actualiza un vehículo existente,
     * reemplazando o conservando su imagen según lo enviado en el formulario.
     *
     * @param id                 identificador del vehículo a actualizar.
     * @param carForm            datos actualizados del formulario.
     * @param bindingResult      errores de validación de campos.
     * @param imageFile          nueva imagen opcional para reemplazar la anterior.
     * @param model              modelo en caso de re-renderizado por error.
     * @param redirectAttributes mensaje flash tras guardar con éxito.
     * @return redirección a {@code /admin/cars} o la plantilla {@code admin/cars/form} si hubo errores.
     */
    @PostMapping("/{id}")
    public String updateCar(
            @PathVariable Integer id,
            @Valid @ModelAttribute("carForm") CarFormDTO carForm,
            BindingResult bindingResult,
            @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        // Asegura que el DTO conserve el ID de la ruta por si falla la validación y debe re-renderizarse el formulario.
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

    /**
     * Atiende {@code POST /admin/cars/{id}/delete}: elimina permanentemente un vehículo del inventario.
     * El acceso a este endpoint está restringido a {@code ROLE_SUPER_ADMIN} y {@code ROLE_ADMIN} en {@code SecurityConfig}.
     *
     * @param id                 identificador del vehículo a eliminar.
     * @param redirectAttributes mensaje flash con el resultado de la operación.
     * @return redirección hacia {@code /admin/cars}.
     */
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
