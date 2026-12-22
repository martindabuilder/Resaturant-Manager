package bg.tu_varna.ii.restaurantmanager.service;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.model.entity.*;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.OrderItemStatus;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.OrderStatus;
import bg.tu_varna.ii.restaurantmanager.repository.BillRepository;
import bg.tu_varna.ii.restaurantmanager.repository.DiscountRepository;
import bg.tu_varna.ii.restaurantmanager.repository.PaymentRepository;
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
class BillServiceTest {

    @Mock
    BillRepository billRepository;

    @Mock
    OrderService orderService;

    @InjectMocks
    BillService billService;

    @Test void createBillCalculatesTotalFromNonCancelledItems() {
        RestaurantOrder order = mock(RestaurantOrder.class);
        OrderItem pasta = mock(OrderItem.class);
        OrderItem cancelled = mock(OrderItem.class);

        when(orderService.getOrderById(10L)).thenReturn(order);
        when(order.getStatus()).thenReturn(OrderStatus.SERVED);
        when(order.getItems()).thenReturn(List.of(pasta, cancelled));
        when(pasta.getStatus()).thenReturn(OrderItemStatus.SERVED);
        when(pasta.getUnitPrice()).thenReturn(new BigDecimal("12.50"));
        when(pasta.getQuantity()).thenReturn(2);
        when(cancelled.getStatus()).thenReturn(OrderItemStatus.CANCELLED);
        when(billRepository.existsByOrder_Id(10L)).thenReturn(false);
        when(billRepository.save(any(Bill.class))).thenAnswer(i -> i.getArgument(0));

        Bill bill = billService.createBill(10L);

        assertEquals(new BigDecimal("25.00"), bill.getSubtotalAmount());
        assertEquals(new BigDecimal("25.00"), bill.getTotalAmount());
        assertEquals(BigDecimal.ZERO, bill.getDiscountAmount());
    }

    @Test void createBillRejectsDuplicateBill() {
        RestaurantOrder order = mock(RestaurantOrder.class);

        when(orderService.getOrderById(10L)).thenReturn(order);
        when(billRepository.existsByOrder_Id(10L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> billService.createBill(10L));
        verify(billRepository, never()).save(any());
    }

    @Test void createBillRejectsCancelledOrder() {
        RestaurantOrder order = mock(RestaurantOrder.class);

        when(orderService.getOrderById(10L)).thenReturn(order);
        when(billRepository.existsByOrder_Id(10L)).thenReturn(false);
        when(order.getStatus()).thenReturn(OrderStatus.CANCELLED);

        assertThrows(BusinessRuleException.class, () -> billService.createBill(10L));
    }

    @Test void createBillRejectsZeroTotal() {
        RestaurantOrder order = mock(RestaurantOrder.class);

        when(orderService.getOrderById(10L)).thenReturn(order);
        when(billRepository.existsByOrder_Id(10L)).thenReturn(false);
        when(order.getStatus()).thenReturn(OrderStatus.SERVED);
        when(order.getItems()).thenReturn(List.of());

        assertThrows(BusinessRuleException.class, () -> billService.createBill(10L));
    }

    @Test void getBillByIdReturnsBill() {
        Bill bill = mock(Bill.class);

        when(billRepository.findById(1L)).thenReturn(Optional.of(bill));

        assertSame(bill, billService.getBillById(1L));
    }

    @Test void getBillByOrderThrowsWhenMissing() {
        when(billRepository.findByOrder_Id(10L)).thenReturn(Optional.empty());
        assertThrows(BusinessRuleException.class, () -> billService.getBillByOrder(10L));
    }
}
