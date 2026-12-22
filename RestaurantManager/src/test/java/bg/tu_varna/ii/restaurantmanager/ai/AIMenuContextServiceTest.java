package bg.tu_varna.ii.restaurantmanager.ai;

import bg.tu_varna.ii.restaurantmanager.model.entity.Category;
import bg.tu_varna.ii.restaurantmanager.model.entity.Dish;
import bg.tu_varna.ii.restaurantmanager.repository.BillRepository;
import bg.tu_varna.ii.restaurantmanager.repository.CategoryRepository;
import bg.tu_varna.ii.restaurantmanager.repository.DishRepository;
import bg.tu_varna.ii.restaurantmanager.service.BillService;
import bg.tu_varna.ii.restaurantmanager.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AIMenuContextServiceTest {

    @Mock
    DishRepository dishRepository;

    @Mock
    CategoryRepository categoryRepository;

    @InjectMocks
    AIMenuContextService service;

    @Test void buildMenuContext_includesActiveCategory() {
        when(categoryRepository.findByActive(true)).thenReturn(List.of(new Category("Main", "Main courses")));
        when(dishRepository.findAllActiveDishesWithActiveCategory()).thenReturn(List.of());

        String context = service.buildMenuContext();

        assertTrue(context.contains("ACTIVE CATEGORIES:"));
        assertTrue(context.contains("Main: Main courses"));
        assertTrue(context.contains("There are currently no active dishes."));
    }

    @Test void buildMenuContext_includesStockDisclaimer() {
        when(categoryRepository.findByActive(true)).thenReturn(List.of());
        when(dishRepository.findAllActiveDishesWithActiveCategory()).thenReturn(List.of());

        String context = service.buildMenuContext();

        assertTrue(context.contains("Quantity represents current stock, not sales."));
        assertTrue(context.contains("Do not make claims about popularity or sales performance."));
    }
}
