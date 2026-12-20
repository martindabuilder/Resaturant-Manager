package bg.tu_varna.ii.restaurantmanager.controller.page_controllers;
import bg.tu_varna.ii.restaurantmanager.service.CategoryService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CategoryPageController {

    private final CategoryService categoryService;

    public CategoryPageController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/categories")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public String categoriesPage(@RequestParam(required = false) String name, @RequestParam(required = false) Boolean activeFilter, Model model) {

        var categories = categoryService.getAllCategories();

        if (name != null && !name.isBlank()) {
            categories = categories.stream().filter(category -> category.getName().toLowerCase().contains(name.toLowerCase())).toList();
        }

        if (activeFilter != null) {
            categories = categories.stream().filter(category -> category.isActive() == activeFilter).toList();
        }

        model.addAttribute("categories", categories);
        model.addAttribute("name", name);
        model.addAttribute("activeFilter", activeFilter);

        return "categories";
    }

    @PostMapping("/categories/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String createCategory(@RequestParam String name, @RequestParam(required = false) String description) {

        categoryService.createCategory(name, description);
        return "redirect:/categories";
    }

    @PostMapping("/categories/{id}/update")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String updateCategory(@PathVariable Long id, @RequestParam String name, @RequestParam(required = false) String description) {

        categoryService.updateCategory(id, name, description);
        return "redirect:/categories";
    }

    @PostMapping("/categories/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String activateCategory(@PathVariable Long id) {
        categoryService.activateCategory(id);
        return "redirect:/categories";
    }

    @PostMapping("/categories/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String deactivateCategory(@PathVariable Long id) {
        categoryService.deactivateCategory(id);
        return "redirect:/categories";
    }

}
