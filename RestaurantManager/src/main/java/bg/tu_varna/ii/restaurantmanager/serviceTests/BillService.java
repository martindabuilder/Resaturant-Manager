package bg.tu_varna.ii.restaurantmanager.serviceTests;
import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.Bill;
import bg.tu_varna.ii.restaurantmanager.model.entity.Discount;
import bg.tu_varna.ii.restaurantmanager.model.entity.OrderItem;
import bg.tu_varna.ii.restaurantmanager.model.entity.RestaurantOrder;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.DiscountType;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.OrderItemStatus;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.OrderStatus;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.PaymentStatus;
import bg.tu_varna.ii.restaurantmanager.repository.BillRepository;
import bg.tu_varna.ii.restaurantmanager.repository.DiscountRepository;
import bg.tu_varna.ii.restaurantmanager.repository.PaymentRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class BillService {

    private final BillRepository billRepository;
    private final OrderService orderService;
    private final DiscountRepository discountRepository;
    private final PaymentRepository paymentRepository;

    public BillService(
            BillRepository billRepository,
            OrderService orderService,
            DiscountRepository discountRepository,
            PaymentRepository paymentRepository) {

        this.billRepository = billRepository;
        this.orderService = orderService;
        this.discountRepository = discountRepository;
        this.paymentRepository = paymentRepository;
    }

    // Creates a bill for an order
    public Bill createBill(Long orderId) {

        RestaurantOrder order = orderService.getOrderById(orderId);

        if (billRepository.existsByOrder_Id(orderId)) {
            throw new BusinessRuleException(
                    "This order already has an existing bill."
            );
        }

        if (order.getStatus() == null ||
                order.getStatus() == OrderStatus.CANCELLED ||
                order.getStatus() == OrderStatus.COMPLETED) {

            throw new BusinessRuleException(
                    "A bill cannot be created for a cancelled/completed order."
            );
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItem item : order.getItems()) {

            if (item.getStatus() != OrderItemStatus.CANCELLED) {

                BigDecimal itemTotal = item.getUnitPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()));

                totalAmount = totalAmount.add(itemTotal);
            }
        }

        if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException(
                    "Cannot create a bill with zero amount to pay."
            );
        }

        Bill bill = new Bill(order, totalAmount);

        return billRepository.save(bill);
    }

    // Applies a discount to a bill
    public Bill applyDiscount(Long billId, Long discountId) {

        Bill bill = getBillById(billId);

        // A discount can only be applied to a served order
        if (bill.getOrder().getStatus() != OrderStatus.SERVED) {
            throw new BusinessRuleException(
                    "A discount can only be applied to a served order."
            );
        }

        // Check whether payment has already started
        boolean paymentStarted = paymentRepository.findByBill_Id(billId)
                .stream()
                .anyMatch(payment ->
                        payment.getPaymentStatus() == PaymentStatus.PENDING ||
                                payment.getPaymentStatus() == PaymentStatus.PAID
                );

        if (paymentStarted) {
            throw new BusinessRuleException(
                    "A discount cannot be changed after payment has started."
            );
        }

        Discount discount = discountRepository.findById(discountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Discount not found.")
                );

        if (bill.getDiscountId() != null) {
            throw new BusinessRuleException(
                    "A discount has already been applied to this bill."
            );
        }

        if (!discount.isActive()) {
            throw new BusinessRuleException(
                    "This discount is not active."
            );
        }

        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(discount.getStartDate()) ||
                now.isAfter(discount.getEndDate())) {

            throw new BusinessRuleException(
                    "This discount is outside its valid period."
            );
        }

        BigDecimal discountAmount;

        if (discount.getType() == DiscountType.PERCENTAGE) {

            discountAmount = bill.getSubtotalAmount()
                    .multiply(discount.getValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        } else {

            discountAmount = discount.getValue();
        }

        // Discount cannot exceed the bill amount
        if (discountAmount.compareTo(bill.getSubtotalAmount()) > 0) {
            throw new BusinessRuleException(
                    "Discount cannot exceed the bill amount."
            );
        }

        BigDecimal finalAmount = bill.getSubtotalAmount()
                .subtract(discountAmount)
                .setScale(2, RoundingMode.HALF_UP);

        bill.setDiscountId(discount.getId());
        bill.setDiscountName(discount.getName());
        bill.setDiscountType(discount.getType());
        bill.setDiscountValue(discount.getValue());
        bill.setDiscountAmount(discountAmount);
        bill.setTotalAmount(finalAmount);

        return billRepository.save(bill);
    }

    // Gets a bill by its ID
    public Bill getBillById(Long billId) {

        return billRepository.findById(billId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Bill not found.")
                );
    }

    // Gets a bill by order ID
    public Bill getBillByOrder(Long orderId) {

        return billRepository.findByOrder_Id(orderId)
                .orElseThrow(() ->
                        new BusinessRuleException(
                                "Bill not found for this order."
                        )
                );
    }

    // Gets an existing bill or creates a new one
    public Bill getOrCreateBill(Long orderId) {
        return billRepository.findByOrder_Id(orderId)
                .orElseGet(() -> createBill(orderId));
    }

    public List<Bill> getAllBills() {

        for (var order : orderService.getAllOrders()) {

            if (order.getStatus() == OrderStatus.SERVED) {
                getOrCreateBill(order.getId());
            }
        }

        return billRepository.findAllWithOrderAndTable();
    }
}
