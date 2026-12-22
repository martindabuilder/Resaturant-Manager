package bg.tu_varna.ii.restaurantmanager.controller.rest;

import bg.tu_varna.ii.restaurantmanager.model.dto.request.CategoryRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.CategoryResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.Category;
import bg.tu_varna.ii.restaurantmanager.serviceTests.CategoryService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/restaurant/categories")
public class CategoryController {


    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public CategoryResponseDto createCategory(@Valid @RequestBody CategoryRequestDto request) {

        Category category = categoryService.createCategory(request.getName(), request.getDescription());
        return new CategoryResponseDto(category);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public List<CategoryResponseDto> getAllCategories() {
        return categoryService.getAllCategories().stream().map(CategoryResponseDto::new).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public CategoryResponseDto getCategoryById(@PathVariable Long id) {
        return new CategoryResponseDto(categoryService.getCategoryById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public CategoryResponseDto updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequestDto request) {

        Category category = categoryService.updateCategory(id, request.getName(), request.getDescription());
        return new CategoryResponseDto(category);
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public CategoryResponseDto activateCategory(@PathVariable Long id) {
        return new CategoryResponseDto(categoryService.activateCategory(id));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public CategoryResponseDto deactivateCategory(@PathVariable Long id) {
        return new CategoryResponseDto(categoryService.deactivateCategory(id));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public List<CategoryResponseDto> searchCategories(
            @RequestParam String name) {
        return categoryService.searchCategories(name).stream().map(CategoryResponseDto::new).toList();
    }

    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<CategoryResponseDto> getCategoriesByStatus(
            @RequestParam boolean active) {

        return categoryService.getCategoriesByStatus(active).stream().map(CategoryResponseDto::new).toList();
    }
}
