package bg.tu_varna.ii.restaurantmanager.controller.rest;

import bg.tu_varna.ii.restaurantmanager.model.dto.request.CategoryRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.CategoryResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.Category;
import bg.tu_varna.ii.restaurantmanager.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = " category")
@RestController
@RequestMapping("/restaurant/categories")
public class CategoryController {


    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Operation(summary = "Create category", description = "Roles: ADMIN, MANAGER")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public CategoryResponseDto createCategory(@Valid @RequestBody CategoryRequestDto request) {

        Category category = categoryService.createCategory(request.getName(), request.getDescription());
        return new CategoryResponseDto(category);
    }

    @Operation(summary = "Get all categories", description = "Roles: ADMIN, MANAGER, WAITER, CHEF")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public List<CategoryResponseDto> getAllCategories() {
        return categoryService.getAllCategories().stream().map(CategoryResponseDto::new).toList();
    }

    @Operation(summary = "Get category by id", description = "Roles: ADMIN, MANAGER, WAITER, CHEF")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public CategoryResponseDto getCategoryById(@PathVariable Long id) {
        return new CategoryResponseDto(categoryService.getCategoryById(id));
    }

    @Operation(summary = "Update category", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public CategoryResponseDto updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequestDto request) {

        Category category = categoryService.updateCategory(id, request.getName(), request.getDescription());
        return new CategoryResponseDto(category);
    }

    @Operation(summary = "Activate category", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public CategoryResponseDto activateCategory(@PathVariable Long id) {
        return new CategoryResponseDto(categoryService.activateCategory(id));
    }

    @Operation(summary = "Deactivate category", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public CategoryResponseDto deactivateCategory(@PathVariable Long id) {
        return new CategoryResponseDto(categoryService.deactivateCategory(id));
    }

    @Operation(summary = "Search categories", description = "Roles: ADMIN, MANAGER, WAITER, CHEF")
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public List<CategoryResponseDto> searchCategories(
            @RequestParam String name) {
        return categoryService.searchCategories(name).stream().map(CategoryResponseDto::new).toList();
    }

    @Operation(summary = "Get categories by status", description = "Roles: ADMIN, MANAGER")
    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<CategoryResponseDto> getCategoriesByStatus(
            @RequestParam boolean active) {

        return categoryService.getCategoriesByStatus(active).stream().map(CategoryResponseDto::new).toList();
    }
}
