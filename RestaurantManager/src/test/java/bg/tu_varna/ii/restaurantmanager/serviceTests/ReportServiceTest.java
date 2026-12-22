package bg.tu_varna.ii.restaurantmanager.serviceTests;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.repository.ReportRepository;
import bg.tu_varna.ii.restaurantmanager.service.ReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    ReportRepository repository;

    @InjectMocks
    ReportService service;

    private final LocalDateTime from = LocalDateTime.of(2026, 1, 1, 0, 0);
    private final LocalDateTime to = LocalDateTime.of(2026, 1, 31, 23, 59);

    @Test void getTableOccupancy_returnsRepositoryData() {
        when(repository.findActiveTables()).thenReturn(List.of());
        assertTrue(service.getTableOccupancy().isEmpty());
        verify(repository).findActiveTables();
    }

    @Test void getSalesByDish_rejectsNullStart() {
        assertThrows(BusinessRuleException.class, () -> service.getSalesByDish(null, to));
        verifyNoInteractions(repository);
    }

    @Test void getSalesByCategory_rejectsNullEnd() {
        assertThrows(BusinessRuleException.class, () -> service.getSalesByCategory(from, null));
        verifyNoInteractions(repository);
    }

    @Test void getRevenueByPaymentMethod_rejectsReversedPeriod() {
        assertThrows(BusinessRuleException.class, () -> service.getRevenueByPaymentMethod(to, from));
        verifyNoInteractions(repository);
    }

    @Test void getAppliedDiscounts_acceptsValidPeriod() {
        when(repository.getAppliedDiscounts(from, to)).thenReturn(List.of());
        assertTrue(service.getAppliedDiscounts(from, to).isEmpty());
        verify(repository).getAppliedDiscounts(from, to);
    }
}
