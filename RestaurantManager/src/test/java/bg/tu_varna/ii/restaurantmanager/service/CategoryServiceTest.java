package bg.tu_varna.ii.restaurantmanager.service;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.exception.DuplicateResourceException;
import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.Category;
import bg.tu_varna.ii.restaurantmanager.repository.BillRepository;
import bg.tu_varna.ii.restaurantmanager.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    CategoryRepository repository;

    @InjectMocks
    CategoryService service;

    @Test void createCategory_savesValidCategory() {
        when(repository.existsByName("Main")).thenReturn(false);
        when(repository.save(any(Category.class))).thenAnswer(i -> i.getArgument(0));
        Category result = service.createCategory(" Main ", "Description");

        assertEquals("Main", result.getName());
        verify(repository).save(any(Category.class));
    }

    @Test void createCategory_rejectsBlankName() {
        assertThrows(BusinessRuleException.class, () -> service.createCategory("  ", "x"));
        verifyNoInteractions(repository);
    }

    @Test void createCategory_rejectsDuplicateName() {
        when(repository.existsByName("Main")).thenReturn(true);
        assertThrows(BusinessRuleException.class, () -> service.createCategory("Main", "x"));
        verify(repository, never()).save(any());
    }

    @Test void getCategoryById_returnsCategory() {
        Category category = new Category("Main", "x");
        when(repository.findById(1L)).thenReturn(Optional.of(category));

        assertSame(category, service.getCategoryById(1L));
    }

    @Test void getCategoryById_throwsWhenMissing() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getCategoryById(1L));
    }

    @Test void updateCategory_updatesFields() {
        Category category = new Category("Main", "old");

        when(repository.findById(1L)).thenReturn(Optional.of(category));
        when(repository.save(category)).thenReturn(category);

        Category result = service.updateCategory(1L, "Updated", "new");

        assertEquals("Updated", result.getName());
        assertEquals("new", result.getDescription());
    }

    @Test void deactivateCategory_setsInactive() {
        Category category = new Category("Main", "x");

        when(repository.findById(1L)).thenReturn(Optional.of(category));
        when(repository.save(category)).thenReturn(category);

        assertFalse(service.deactivateCategory(1L).isActive());
    }

    @Test void activateCategory_setsActive() {
        Category category = new Category("Main", "x"); category.setActive(false);

        when(repository.findById(1L)).thenReturn(Optional.of(category));
        when(repository.save(category)).thenReturn(category);

        assertTrue(service.activateCategory(1L).isActive());
    }
}
