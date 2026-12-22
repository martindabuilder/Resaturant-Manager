
package bg.tu_varna.ii.restaurantmanager.serviceTests;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.model.entity.*;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.TableStatus;
import bg.tu_varna.ii.restaurantmanager.repository.*;
import bg.tu_varna.ii.restaurantmanager.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    OrderRepository orderRepository;

    @Mock
    TableRepository tableRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    ReservationRepository reservationRepository;

    @InjectMocks
    OrderService orderService;

    private RestaurantTable availableTable() {
        return mock(RestaurantTable.class);
    }

    private User waiter(Role role) {
        User user = mock(User.class);
        when(user.getRole()).thenReturn(role);
        return user;
    }

    @Test
    void createOrderCreatesOrderAndOccupiesTable() {
        RestaurantTable table = availableTable();
        User waiter = waiter(Role.WAITER);

        when(table.getId()).thenReturn(3L);
        when(table.isActive()).thenReturn(true);
        when(table.getStatus()).thenReturn(TableStatus.AVAILABLE);
        when(waiter.isEnabled()).thenReturn(true);

        when(tableRepository.findById(3L)).thenReturn(Optional.of(table));
        when(userRepository.findByUsername("waiter")).thenReturn(Optional.of(waiter));
        when(reservationRepository.existsBlockingReservation(eq(3L), any(), anyList())).thenReturn(false);
        when(orderRepository.save(any(RestaurantOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RestaurantOrder result = orderService.createOrder(3L, "waiter");

        assertSame(table, result.getTable());
        assertSame(waiter, result.getWaiter());

        verify(table).setStatus(TableStatus.OCCUPIED);
        verify(tableRepository).save(table);
        verify(orderRepository).save(any(RestaurantOrder.class));
    }

    @Test
    void createOrderRejectsNonWaiter() {
        RestaurantTable table = availableTable();
        User manager = waiter(Role.MANAGER);

        when(tableRepository.findById(3L)).thenReturn(Optional.of(table));
        when(userRepository.findByUsername("manager")).thenReturn(Optional.of(manager));

        assertThrows(BusinessRuleException.class, () -> orderService.createOrder(3L, "manager"));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrderRejectsInactiveWaiter() {
        RestaurantTable table = availableTable();
        User waiter = waiter(Role.WAITER);

        when(waiter.isEnabled()).thenReturn(false);
        when(tableRepository.findById(3L)).thenReturn(Optional.of(table));
        when(userRepository.findByUsername("waiter")).thenReturn(Optional.of(waiter));

        assertThrows(BusinessRuleException.class, () -> orderService.createOrder(3L, "waiter"));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrderRejectsTableWithBlockingReservation() {
        RestaurantTable table = availableTable();
        User waiter = waiter(Role.WAITER);

        when(table.getId()).thenReturn(3L);
        when(table.isActive()).thenReturn(true);
        when(table.getStatus()).thenReturn(TableStatus.AVAILABLE);
        when(waiter.isEnabled()).thenReturn(true);
        when(tableRepository.findById(3L)).thenReturn(Optional.of(table));
        when(userRepository.findByUsername("waiter")).thenReturn(Optional.of(waiter));
        when(reservationRepository.existsBlockingReservation(eq(3L), any(), anyList())).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> orderService.createOrder(3L, "waiter"));
        verify(orderRepository, never()).save(any());
    }
}
