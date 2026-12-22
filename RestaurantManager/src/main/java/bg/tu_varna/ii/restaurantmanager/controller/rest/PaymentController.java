package bg.tu_varna.ii.restaurantmanager.controller.rest;
import bg.tu_varna.ii.restaurantmanager.model.dto.request.PaymentRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.PaymentResponseDto;
import bg.tu_varna.ii.restaurantmanager.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = " payment")
@RestController
@RequestMapping("/restaurant/payments")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // create payment for a bill
    @Operation(summary = "Create payment", description = "Roles: WAITER")
    @PostMapping("/bill/{billId}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('WAITER')")
    public PaymentResponseDto createPayment(
            @PathVariable Long billId,
            @Valid @RequestBody PaymentRequestDto request) {
        return new PaymentResponseDto(paymentService.createPayment(billId, request.getMethod()));
    }

    // marks a payment as paid
    @Operation(summary = "Mark payment as paid", description = "Roles: WAITER")
    @PutMapping("/{paymentId}/pay")
    @PreAuthorize("hasRole('WAITER')")
    public PaymentResponseDto markPaymentAsPaid(@PathVariable Long paymentId) {
        return new PaymentResponseDto((paymentService.markPaymentAsPaid(paymentId)));
    }

    // get payment by its id
    @Operation(summary = "Get payment by id", description = "Roles: WAITER, MANAGER, ADMIN")
    @GetMapping("/{paymentId}")
    @PreAuthorize("hasAnyRole('WAITER', 'MANAGER', 'ADMIN')")
    public PaymentResponseDto getPaymentById(@PathVariable Long paymentId) {
        return new PaymentResponseDto(paymentService.getPaymentById(paymentId));
    }
}
