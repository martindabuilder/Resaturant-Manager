package bg.tu_varna.ii.restaurantmanager.ai;

import bg.tu_varna.ii.restaurantmanager.model.entity.Category;
import bg.tu_varna.ii.restaurantmanager.model.entity.Dish;
import bg.tu_varna.ii.restaurantmanager.repository.CategoryRepository;
import bg.tu_varna.ii.restaurantmanager.repository.DishRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AIMenuContextService {

    private final DishRepository dishRepository;
    private final CategoryRepository categoryRepository;

    public AIMenuContextService(DishRepository dishRepository, CategoryRepository categoryRepository) {
        this.dishRepository = dishRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public String buildMenuContext() {

        List<Category> categories = categoryRepository.findByActive(true);
        List<Dish> dishes = dishRepository.findAllActiveDishesWithActiveCategory();
        StringBuilder context = new StringBuilder();

        context.append("RESTAURANT MENU INFORMATION\n\n");
        context.append("ACTIVE CATEGORIES:\n");

        for (Category category : categories) {
            context.append("- ")
                    .append(category.getName());

            if (category.getDescription() != null
                    && !category.getDescription().isBlank()) {
                context.append(": ")
                        .append(category.getDescription());
            }

            context.append("\n");
        }

        context.append("\nACTIVE DISHES:\n");

        if (dishes.isEmpty()) {
            context.append("There are currently no active dishes.\n");
        }

        for (Dish dish : dishes) {
            context.append("\nDish: ").append(dish.getName());
            context.append("\nCategory: ").append(dish.getCategory().getName());
            context.append("\nDescription: ").append(dish.getDescription() != null ? dish.getDescription() : "No description");
            context.append("\nWeight: ").append(dish.getWeight()).append(" g");
            context.append("\nPrice: ").append(dish.getPrice()).append(" BGN");
            context.append("\nAvailable: ").append(dish.isAvailable() ? "Yes" : "No");
            context.append("\nQuantity: ").append(dish.getQuantity());
            context.append("\n");
        }

        context.append("\nIMPORTANT:\n");
        context.append("- Quantity represents current stock, not sales.\n");
        context.append("- Do not make claims about popularity or sales performance.\n");
        context.append("- Only use the provided restaurant data for factual menu information.\n");

        return context.toString();
    }
}
