package bg.tu_varna.ii.restaurantmanager.controller.rest;

import bg.tu_varna.ii.restaurantmanager.model.dto.request.DishCreateRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.request.DishUpdateRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.DishResponseDto;
import bg.tu_varna.ii.restaurantmanager.service.DishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = " dish")
@RestController
@RequestMapping("/restaurant/dishes")
public class DishController {

    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    @Operation(summary = "Create dish", description = "Roles: ADMIN, MANAGER")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public DishResponseDto createDish(@Valid @RequestBody DishCreateRequestDto request) {

        return dishService.createDish(request.getName(), request.getDescription(), request.getWeight(), request.getPrice(), request.getCategoryId(), request.getQuantity());
    }

    @Operation(summary = "Get all dishes", description = "Roles: ADMIN, MANAGER, WAITER, CHEF")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public List<DishResponseDto> getAllDishes() {
        return dishService.getAllDishes();
    }

    @Operation(summary = "Get dish by id", description = "Roles: ADMIN, MANAGER, WAITER, CHEF")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public DishResponseDto getDishById(@PathVariable Long id) {
        return dishService.getDishById(id);
    }

    @Operation(summary = "Get dishes by category", description = "Roles: ADMIN, MANAGER, WAITER, CHEF")
    @GetMapping("/category/{categoryId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public List<DishResponseDto> getDishesByCategory(@PathVariable Long categoryId) {
        return dishService.getDishesByCategory(categoryId);
    }

    @Operation(summary = "Get dishes by availability", description = "Roles: ADMIN, MANAGER, WAITER, CHEF")
    @GetMapping("/availability")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public List<DishResponseDto> getDishesByAvailability(@RequestParam boolean available) {
        return dishService.getDishesByAvailability(available);
    }

    @Operation(summary = "Search dishes", description = "Roles: ADMIN, MANAGER, WAITER, CHEF")
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public List<DishResponseDto> searchDishes(@RequestParam String name) {
        return dishService.searchDishes(name);
    }

    @Operation(summary = "Update dish", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public DishResponseDto updateDish(
            @PathVariable Long id,
            @Valid @RequestBody DishUpdateRequestDto request) {
        return dishService.updateDish(id, request.getName(), request.getDescription(), request.getWeight(), request.getPrice(), request.getCategoryId());
    }

    @Operation(summary = "Update dish active", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public DishResponseDto updateDishActive(@PathVariable Long id, @RequestParam boolean active) {
        return dishService.updateDishAvailability(id, active);
    }

    @Operation(summary = "Set dish availability", description = "Roles: CHEF")
    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('CHEF')")
    public DishResponseDto setDishAvailability(@PathVariable Long id, @RequestParam boolean available) {

        return dishService.setDishAvailability(id, available);
    }

    @Operation(summary = "Restock dish", description = "Roles: ADMIN, MANAGER")
    @PatchMapping("/{id}/restock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public DishResponseDto restockDish(@PathVariable Long id, @RequestParam Integer quantity) {

        return dishService.restockDish(id, quantity);
    }
}
