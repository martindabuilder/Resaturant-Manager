package bg.tu_varna.ii.restaurantmanager.serviceTests;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.exception.DuplicateResourceException;
import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.Discount;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.DiscountType;
import bg.tu_varna.ii.restaurantmanager.repository.DiscountRepository;
import bg.tu_varna.ii.restaurantmanager.service.DiscountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DiscountServiceTest {
    @Mock
    DiscountRepository repository;

    @InjectMocks
    DiscountService service;

    LocalDateTime start;
    LocalDateTime end;

    @BeforeEach void setUp() { start = LocalDateTime.now().plusDays(1); end = start.plusDays(5); }

    @Test void createDiscountSuccessfully() {
        when(repository.existsByName("Summer")).thenReturn(false);
        when(repository.save(any(Discount.class))).thenAnswer(i -> i.getArgument(0));

        Discount result = service.createDiscount(" Summer ", "Sale", DiscountType.PERCENTAGE, new BigDecimal("15"), start, end);

        assertEquals("Summer", result.getName());
        assertEquals(new BigDecimal("15"), result.getValue());
        verify(repository).save(any(Discount.class));
    }

    @Test void createDiscountRejectsBlankName() {
        assertThrows(BusinessRuleException.class, () -> service.createDiscount(" ", "x", DiscountType.PERCENTAGE, BigDecimal.TEN, start, end));
        verifyNoInteractions(repository);
    }

    @Test void createDiscountRejectsNullType() {
        assertThrows(BusinessRuleException.class, () -> service.createDiscount("Sale", "x", null, BigDecimal.TEN, start, end));
    }

    @Test void createDiscountRejectsNonPositiveValue() {
        assertThrows(BusinessRuleException.class, () -> service.createDiscount("Sale", "x", DiscountType.FIXED_AMOUNT, BigDecimal.ZERO, start, end));
    }

    @Test void createDiscountRejectsPercentageOver100() {
        assertThrows(BusinessRuleException.class, () -> service.createDiscount("Sale", "x", DiscountType.PERCENTAGE, new BigDecimal("101"), start, end));
    }

    @Test void createDiscountRejectsInvalidPeriod() {
        assertThrows(BusinessRuleException.class, () -> service.createDiscount("Sale", "x", DiscountType.FIXED_AMOUNT, BigDecimal.TEN, end, start));
    }

    @Test void createDiscountRejectsDuplicateName() {
        when(repository.existsByName("Sale")).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> service.createDiscount("Sale", "x", DiscountType.FIXED_AMOUNT, BigDecimal.TEN, start, end));
    }

    @Test void getDiscountByIdThrowsWhenMissing() {
        when(repository.findById(7L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getDiscountById(7L));
    }

    @Test void deactivateDiscountChangesActiveFlag() {
        Discount discount = mock(Discount.class);

        when(repository.findById(3L)).thenReturn(Optional.of(discount));
        when(repository.save(discount)).thenReturn(discount);

        assertSame(discount, service.deactivateDiscount(3L));
        verify(discount).setActive(false);
    }
}
