package bg.tu_varna.ii.restaurantmanager.serviceTests;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.Shift;
import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.repository.ShiftRepository;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import bg.tu_varna.ii.restaurantmanager.service.ShiftService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShiftServiceTest {

    @Mock
    ShiftRepository shiftRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    ShiftService service;

    @Test void createShiftSuccessfully() {
        User waiter = mock(User.class);
        when(waiter.getRole()).thenReturn(Role.WAITER);
        when(waiter.isEnabled()).thenReturn(true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(waiter));
        when(shiftRepository.findByWaiters_Id(2L)).thenReturn(List.of());
        when(shiftRepository.save(any(Shift.class))).thenAnswer(i -> i.getArgument(0));
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        Shift result = service.createShift(List.of(2L), start, start.plusHours(8));
        assertNotNull(result);
        verify(shiftRepository).save(any(Shift.class));
    }

    @Test void createShiftRejectsMissingTimes() {
        assertThrows(BusinessRuleException.class, () -> service.createShift(List.of(2L), null, LocalDateTime.now()));
    }

    @Test void createShiftRejectsEndBeforeStart() {
        LocalDateTime now = LocalDateTime.now();
        assertThrows(BusinessRuleException.class, () -> service.createShift(List.of(2L), now.plusHours(2), now));
    }

    @Test void createShiftRequiresAtLeastOneWaiter() {
        assertThrows(BusinessRuleException.class, () -> service.createShift(List.of(), LocalDateTime.now(), LocalDateTime.now().plusHours(2)));
    }

    @Test void createShiftRejectsUnknownWaiter() {
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        when(userRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.createShift(List.of(2L), start, start.plusHours(2)));
    }

    @Test void createShiftRejectsNonWaiterRole() {
        User user = mock(User.class);
        when(user.getRole()).thenReturn(Role.CHEF);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        assertThrows(BusinessRuleException.class, () -> service.createShift(List.of(2L), start, start.plusHours(2)));
    }

    @Test void deleteShiftThrowsWhenMissing() {
        when(shiftRepository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.deleteShift(5L));
    }
}
