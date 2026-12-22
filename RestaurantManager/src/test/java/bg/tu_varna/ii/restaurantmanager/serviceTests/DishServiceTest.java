package bg.tu_varna.ii.restaurantmanager.serviceTests;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.Category;
import bg.tu_varna.ii.restaurantmanager.model.entity.Dish;
import bg.tu_varna.ii.restaurantmanager.repository.CategoryRepository;
import bg.tu_varna.ii.restaurantmanager.repository.DishRepository;
import bg.tu_varna.ii.restaurantmanager.service.DishService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DishServiceTest {

    @Mock
    DishRepository dishRepository;

    @Mock
    CategoryRepository categoryRepository;

    @InjectMocks
    DishService dishService;

    Category category;

    @BeforeEach void setUp() { category = new Category("Main", "Main dishes"); }

    @Test void createDishSavesTrimmedName() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(dishRepository.existsByNameIgnoreCaseAndCategory_Id("Pasta", 1L)).thenReturn(false);
        when(dishRepository.save(any(Dish.class))).thenAnswer(i -> i.getArgument(0));

        var result = dishService.createDish(" Pasta ", "Desc", 300, new BigDecimal("12.50"), 1L, 5);

        assertEquals("Pasta", result.getName());
        verify(dishRepository).save(any(Dish.class));
    }

    @Test void createDishRejectsBlankName() {
        assertThrows(BusinessRuleException.class, () -> dishService.createDish(" ", "", 300, BigDecimal.TEN, 1L, 1));
        verifyNoInteractions(categoryRepository, dishRepository);
    }

    @Test void createDishRejectsInvalidWeight() {
        assertThrows(BusinessRuleException.class, () -> dishService.createDish("Pasta", "", 0, BigDecimal.TEN, 1L, 1));
    }

    @Test void createDishRejectsNegativePrice() {
        assertThrows(BusinessRuleException.class, () -> dishService.createDish("Pasta", "", 300, new BigDecimal("-1"), 1L, 1));
    }

    @Test void createDishRejectsNegativeQuantity() {
        assertThrows(BusinessRuleException.class, () -> dishService.createDish("Pasta", "", 300, BigDecimal.TEN, 1L, -1));
    }

    @Test void createDishRejectsMissingCategory() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> dishService.createDish("Pasta", "", 300, BigDecimal.TEN, 99L, 1));
    }

    @Test void createDishRejectsInactiveCategory() {
        category.setActive(false);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        assertThrows(BusinessRuleException.class, () -> dishService.createDish("Pasta", "", 300, BigDecimal.TEN, 1L, 1));
    }

    @Test void createDishRejectsDuplicateInCategory() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(dishRepository.existsByNameIgnoreCaseAndCategory_Id("Pasta", 1L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> dishService.createDish("Pasta", "", 300, BigDecimal.TEN, 1L, 1));
    }

    @Test void getDishByIdReturnsDish() {
        Dish dish = new Dish("Pasta", "", 300, BigDecimal.TEN, category, 2);
        when(dishRepository.findById(1L)).thenReturn(Optional.of(dish));

        assertEquals("Pasta", dishService.getDishById(1L).getName());
    }

    @Test void getDishByIdThrowsWhenMissing() {
        when(dishRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> dishService.getDishById(1L));
    }

    @Test void restockIncreasesQuantityAndAvailability() {
        Dish dish = new Dish("Pasta", "", 300, BigDecimal.TEN, category, 2);

        when(dishRepository.findById(1L)).thenReturn(Optional.of(dish));
        when(dishRepository.save(dish)).thenReturn(dish);

        dishService.restockDish(1L, 3);

        assertEquals(5, dish.getQuantity());
        assertTrue(dish.isAvailable());
    }

    @Test void restockRejectsZeroQuantity() {
        assertThrows(BusinessRuleException.class, () -> dishService.restockDish(1L, 0));
    }

    @Test void deactivateDishAlsoMakesItUnavailable() {
        Dish dish = new Dish("Pasta", "", 300, BigDecimal.TEN, category, 4);

        when(dishRepository.findById(1L)).thenReturn(Optional.of(dish));
        when(dishRepository.save(dish)).thenReturn(dish);

        dishService.updateDishAvailability(1L, false);
        assertFalse(dish.isActive());
        assertFalse(dish.isAvailable());
    }

    @Test void cannotMakeInactiveDishAvailable() {
        Dish dish = new Dish("Pasta", "", 300, BigDecimal.TEN, category, 4);
        dish.setActive(false);

        when(dishRepository.findById(1L)).thenReturn(Optional.of(dish));

        assertThrows(BusinessRuleException.class, () -> dishService.setDishAvailability(1L, true));
    }

    @Test void listMethodsDelegateToRepository() {
        when(dishRepository.findAll()).thenReturn(List.of());
        when(dishRepository.findByCategory_Id(1L)).thenReturn(List.of());
        when(dishRepository.findByAvailable(true)).thenReturn(List.of());
        when(dishRepository.findByNameContainingIgnoreCase("pas")).thenReturn(List.of());

        assertTrue(dishService.getAllDishes().isEmpty());
        assertTrue(dishService.getDishesByCategory(1L).isEmpty());
        assertTrue(dishService.getDishesByAvailability(true).isEmpty());
        assertTrue(dishService.searchDishes("pas").isEmpty());
    }
}
