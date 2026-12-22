package bg.tu_varna.ii.restaurantmanager.controller.page;
import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.model.dto.request.PaymentRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.PaymentMethod;
import bg.tu_varna.ii.restaurantmanager.serviceTests.BillService;
import bg.tu_varna.ii.restaurantmanager.serviceTests.OrderService;
import bg.tu_varna.ii.restaurantmanager.serviceTests.PaymentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CustomerPaymentPageController {

    private final BillService billService;
    private final PaymentService paymentService;
    private final OrderService orderService;

    public CustomerPaymentPageController(BillService billService, PaymentService paymentService, OrderService orderService) {
        this.billService = billService;
        this.paymentService = paymentService;
        this.orderService = orderService;
    }

    @GetMapping("/payment")
    public String paymentPage(@RequestParam Long orderId, HttpSession session, Model model) {

        validateCustomerOrder(orderId, session);

        var order = orderService.getOrderById(orderId);

        if (!"SERVED".equals(order.getStatus().name())) {
            throw new BusinessRuleException("Payment is possible after all dishes have been served.");
        }

        var bill = billService.getOrCreateBill(orderId);

        model.addAttribute("orderId", orderId);
        model.addAttribute("bill", bill);
        model.addAttribute("paymentMethods", PaymentMethod.values());

        return "payment";
    }

    @PostMapping("/payment/submit")
    public String submitPayment(@RequestParam Long orderId, @Valid @ModelAttribute PaymentRequestDto request, HttpSession session) {

        validateCustomerOrder(orderId, session);

        var order = orderService.getOrderById(orderId);

        if (!"SERVED".equals(order.getStatus().name())) {
            throw new BusinessRuleException("Payment is possible after all dishes have been served.");
        }

        var bill = billService.getOrCreateBill(orderId);

        var payment = paymentService.createPayment(bill.getId(), request.getMethod());
        paymentService.markPaymentAsPaid(payment.getId());

        session.setAttribute("paidCustomerOrderId", orderId);
        session.removeAttribute("customerOrderId");

        return "redirect:/payment-success?orderId=" + orderId;
    }
    @GetMapping("/payment-success")
    public String paymentSuccess(@RequestParam Long orderId, HttpSession session, Model model) {

        Object paidOrderId = session.getAttribute("paidCustomerOrderId");

        if (!(paidOrderId instanceof Long id) || !id.equals(orderId)) {
            throw new BusinessRuleException("You do not have access to this payment information.");
        }

        model.addAttribute("orderId", orderId);
        return "payment-success";
    }

    private void validateCustomerOrder(Long orderId, HttpSession session) {
        Object customerOrderId = session.getAttribute("customerOrderId");

        if (!(customerOrderId instanceof Long id) || !id.equals(orderId)) {
            throw new BusinessRuleException("You do not have access to this order.");
        }
    }
}

