package bg.tu_varna.ii.restaurantmanager.serviceTests;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.Bill;
import bg.tu_varna.ii.restaurantmanager.model.entity.Payment;
import bg.tu_varna.ii.restaurantmanager.model.entity.RestaurantOrder;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.PaymentMethod;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.PaymentStatus;
import bg.tu_varna.ii.restaurantmanager.repository.PaymentRepository;
import bg.tu_varna.ii.restaurantmanager.service.BillService;
import bg.tu_varna.ii.restaurantmanager.service.OrderService;
import bg.tu_varna.ii.restaurantmanager.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    PaymentRepository paymentRepository;

    @Mock
    BillService billService;

    @Mock
    OrderService orderService;

    @InjectMocks
    PaymentService service;

    @Test void createPaymentSuccessfully() {
        Bill bill = mock(Bill.class);
        when(bill.getTotalAmount()).thenReturn(new BigDecimal("25.50"));
        when(billService.getBillById(1L)).thenReturn(bill);
        when(paymentRepository.findByBill_Id(1L)).thenReturn(List.of());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));
        Payment payment = service.createPayment(1L, PaymentMethod.CARD);
        assertEquals(PaymentStatus.PENDING, payment.getPaymentStatus());
        assertEquals(new BigDecimal("25.50"), payment.getAmount());
    }

    @Test void createPaymentRejectsNullMethod() {
        Bill bill = mock(Bill.class);
        when(billService.getBillById(1L)).thenReturn(bill);
        assertThrows(BusinessRuleException.class, () -> service.createPayment(1L, null));
    }

    @Test void createPaymentRejectsZeroBillAmount() {
        Bill bill = mock(Bill.class);
        when(bill.getTotalAmount()).thenReturn(BigDecimal.ZERO);
        when(billService.getBillById(1L)).thenReturn(bill);
        assertThrows(BusinessRuleException.class, () -> service.createPayment(1L, PaymentMethod.CASH));
    }

    @Test void createPaymentRejectsExistingPendingPayment() {
        Bill bill = mock(Bill.class);
        when(bill.getTotalAmount()).thenReturn(BigDecimal.TEN);
        when(billService.getBillById(1L)).thenReturn(bill);
        Payment existing = mock(Payment.class);
        when(existing.getPaymentStatus()).thenReturn(PaymentStatus.PENDING);
        when(paymentRepository.findByBill_Id(1L)).thenReturn(List.of(existing));
        assertThrows(BusinessRuleException.class, () -> service.createPayment(1L, PaymentMethod.CASH));
    }

    @Test void getPaymentByIdThrowsWhenMissing() {
        when(paymentRepository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getPaymentById(9L));
    }

    @Test void markPaymentAsPaidCompletesOrder() {
        Payment payment = mock(Payment.class);
        Bill bill = mock(Bill.class);
        RestaurantOrder order = mock(RestaurantOrder.class);
        when(paymentRepository.findById(3L)).thenReturn(Optional.of(payment));
        when(payment.getPaymentStatus()).thenReturn(PaymentStatus.PENDING);
        when(payment.getBill()).thenReturn(bill);
        when(bill.getOrder()).thenReturn(order);
        when(order.getId()).thenReturn(11L);
        when(paymentRepository.save(payment)).thenReturn(payment);
        assertSame(payment, service.markPaymentAsPaid(3L));
        verify(orderService).completeOrder(11L);
        verify(payment).setPaymentStatus(PaymentStatus.PAID);
        verify(payment).setPaidAt(any());
    }
}
