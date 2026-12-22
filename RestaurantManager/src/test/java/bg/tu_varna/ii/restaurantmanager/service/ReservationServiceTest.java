package bg.tu_varna.ii.restaurantmanager.service;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.Reservation;
import bg.tu_varna.ii.restaurantmanager.model.entity.RestaurantTable;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ReservationStatus;
import bg.tu_varna.ii.restaurantmanager.repository.OrderRepository;
import bg.tu_varna.ii.restaurantmanager.repository.ReservationRepository;
import bg.tu_varna.ii.restaurantmanager.repository.TableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    TableRepository tableRepository;

    @Mock
    ReservationRepository reservationRepository;

    @InjectMocks
    ReservationService service;

    RestaurantTable table;
    LocalDateTime start;
    LocalDateTime end;

    @BeforeEach void setUp() { table = new RestaurantTable(4, 4); start = LocalDateTime.now().plusDays(1); end = start.plusHours(2); }

    @Test void createReservationSuccessfully() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.existsOverlappingReservation(eq(1L), any(), any(), anyList())).thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));
        Reservation result = service.createReservation(1L, "Alex", "0888123456", 3, start, end);
        assertEquals("Alex", result.getCustomerName());
        assertEquals(3, result.getGuestCount());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test void createReservationRejectsBlankCustomerName() {
        assertThrows(BusinessRuleException.class, () -> service.createReservation(1L, " ", "0888", 2, start, end));
        verifyNoInteractions(tableRepository, reservationRepository);
    }

    @Test void createReservationRejectsInvalidGuestCount() {
        assertThrows(BusinessRuleException.class, () -> service.createReservation(1L, "Alex", "0888", 0, start, end));
    }

    @Test void createReservationRejectsInvalidTimeRange() {
        assertThrows(BusinessRuleException.class, () -> service.createReservation(1L, "Alex", "0888", 2, end, start));
    }

    @Test void createReservationThrowsWhenTableDoesNotExist() {
        when(tableRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.createReservation(1L, "Alex", "0888", 2, start, end));
    }

    @Test void createReservationRejectsGuestCountAboveCapacity() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        assertThrows(BusinessRuleException.class, () -> service.createReservation(1L, "Alex", "0888", 5, start, end));
    }

    @Test void createReservationRejectsOverlappingReservation() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.existsOverlappingReservation(eq(1L), any(), any(), anyList())).thenReturn(true);
        assertThrows(BusinessRuleException.class, () -> service.createReservation(1L, "Alex", "0888", 2, start, end));
        verify(reservationRepository, never()).save(any());
    }

    @Test void getReservationByIdThrowsWhenMissing() {
        when(reservationRepository.findWithTableById(8L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getReservationById(8L));
    }

    @Test void updateStatusRejectsNullStatus() {
        assertThrows(BusinessRuleException.class, () -> service.updateReservationStatus(1L, null));
    }
}
