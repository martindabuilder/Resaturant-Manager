package bg.tu_varna.ii.restaurantmanager.service;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.exception.DuplicateResourceException;
import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.RestaurantTable;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.TableStatus;
import bg.tu_varna.ii.restaurantmanager.repository.TableRepository;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TableServiceTest {

    @Mock
    TableRepository repository;

    @InjectMocks
    TableService service;

    @Test void createTable_savesValidTable() {
        when(repository.existsByTableNumber(4)).thenReturn(false);
        when(repository.save(any(RestaurantTable.class))).thenAnswer(i -> i.getArgument(0));

        RestaurantTable result = service.createTable(4, 6);

        assertEquals(4, result.getTableNumber()); assertEquals(6, result.getCapacity());
        assertEquals(TableStatus.AVAILABLE, result.getStatus());
    }

    @Test void createTable_rejectsInvalidNumber() {
        assertThrows(BusinessRuleException.class, () -> service.createTable(0, 4));
        verifyNoInteractions(repository);
    }

    @Test void createTable_rejectsInvalidCapacity() {
        assertThrows(BusinessRuleException.class, () -> service.createTable(1, 0));
    }

    @Test void createTable_rejectsDuplicateNumber() {
        when(repository.existsByTableNumber(1)).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> service.createTable(1, 4));
        verify(repository, never()).save(any());
    }

    @Test void getTableById_throwsWhenMissing() {
        when(repository.findById(10L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getTableById(10L));
    }

    @Test void updateTable_changesCapacityAndNumber() {
        RestaurantTable table = new RestaurantTable(1, 2);

        when(repository.findById(1L)).thenReturn(Optional.of(table));
        when(repository.save(table)).thenReturn(table);

        RestaurantTable result = service.updateTable(1L, 2, 5);

        assertEquals(2, result.getTableNumber()); assertEquals(5, result.getCapacity());
    }

    @Test void deactivateTable_rejectsOccupiedTable() {
        RestaurantTable table = new RestaurantTable(1, 2);
        table.setStatus(TableStatus.OCCUPIED);

        when(repository.findById(1L)).thenReturn(Optional.of(table));

        assertThrows(BusinessRuleException.class, () -> service.deactivateTable(1L));
        verify(repository, never()).save(any());
    }

    @Test void deactivateTable_deactivatesAvailableTable() {
        RestaurantTable table = new RestaurantTable(1, 2);

        when(repository.findById(1L)).thenReturn(Optional.of(table));
        when(repository.save(table)).thenReturn(table);

        assertFalse(service.deactivateTable(1L).isActive());
    }
}
