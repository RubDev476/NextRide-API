package com.rubdev476.next_ride.security;

import com.rubdev476.next_ride.auth.admin.UserAdminController;
import com.rubdev476.next_ride.auth.admin.UserAdminService;
import com.rubdev476.next_ride.auth.user.Role;
import com.rubdev476.next_ride.car.admin.CarAdminController;
import com.rubdev476.next_ride.car.admin.InventoryStats;
import com.rubdev476.next_ride.car.api.CarDTO;
import com.rubdev476.next_ride.car.api.CarRestController;
import com.rubdev476.next_ride.car.domain.CarService;
import com.rubdev476.next_ride.common.exception.GlobalExceptionHandler;
import com.rubdev476.next_ride.common.exception.ResourceNotFoundException;
import com.rubdev476.next_ride.common.storage.ImageStorageService;
import com.rubdev476.next_ride.common.util.ErrorResponseWriter;
import com.rubdev476.next_ride.common.web.AdminModelAdvice;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        CarRestController.class,
        CarAdminController.class,
        UserAdminController.class
})
@Import({
        SecurityConfig.class,
        ErrorResponseWriter.class,
        GlobalExceptionHandler.class,
        AdminModelAdvice.class
})
@TestPropertySource(properties = {
        "api.key=test-secret-key",
        "api.cors.allowed-origins=http://localhost:3000"
})
class ApiAndWebSecurityMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private CarService carService;
    @MockitoBean private UserAdminService userAdminService;
    @MockitoBean private ImageStorageService imageStorageService;

    private final CarDTO sampleCar = new CarDTO(
            1, 2023, 4, 10000, new BigDecimal("42000.00"),
            "https://img.example/bmw.jpg", "Serie 3", "Automatic", "White", "BMW"
    );

    @Test
    void apiCars_returns401Json_whenApiKeyMissing() throws Exception {
        mockMvc.perform(get("/api/cars"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value(true))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid API Key"));
    }

    @Test
    void apiCars_returnsUnifiedApiResponse_whenApiKeyValid() throws Exception {
        when(carService.getAllCars()).thenReturn(List.of(sampleCar));

        mockMvc.perform(get("/api/cars").header("x-api-key", "test-secret-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.error").value(false))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.path").value("/api/cars"))
                .andExpect(jsonPath("$.data[0].brand").value("BMW"))
                .andExpect(jsonPath("$.data[0].model").value("Serie 3"));
    }

    @Test
    void apiCarById_returns404Json_whenNotFound() throws Exception {
        when(carService.getCarById(999)).thenThrow(new ResourceNotFoundException("Car with id 999 not found"));

        mockMvc.perform(get("/api/cars/999").header("x-api-key", "test-secret-key"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value(true))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Car with id 999 not found"));
    }

    @Test
    void apiCorsPreflight_succeedsWithoutApiKey() throws Exception {
        mockMvc.perform(options("/api/cars")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    }

    @Test
    void adminCars_redirectsToLogin_whenUnauthenticated() throws Exception {
        mockMvc.perform(get("/admin/cars"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "emp1", roles = "EMPLOYEE")
    void employee_canViewInventory_butIsForbiddenFromUsersAndDeletingCars() throws Exception {
        when(carService.getCarsPage(0, 10))
                .thenReturn(new PageImpl<>(List.of(sampleCar), PageRequest.of(0, 10), 1));
        when(carService.getInventoryStats())
                .thenReturn(new InventoryStats(1, 1, new BigDecimal("42000")));

        mockMvc.perform(get("/admin/cars"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/cars/1/delete").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "manager", roles = "ADMIN")
    void admin_canDeleteCarsWithCsrf_butCannotChangeRoles() throws Exception {
        mockMvc.perform(post("/admin/cars/1/delete"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/cars/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/cars"));

        mockMvc.perform(post("/admin/users/2/role").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "SUPER_ADMIN")
    void superAdmin_canAccessUsersAndToggleRoles() throws Exception {
        when(userAdminService.getAllUsers()).thenReturn(List.of());
        when(userAdminService.getAssignableRoles(Role.ROLE_SUPER_ADMIN))
                .thenReturn(List.of(Role.ROLE_EMPLOYEE, Role.ROLE_ADMIN));
        when(userAdminService.toggleUserRole(2, "admin", Role.ROLE_SUPER_ADMIN))
                .thenReturn(Role.ROLE_ADMIN);

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/admin/users/2/role").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));
    }
}
