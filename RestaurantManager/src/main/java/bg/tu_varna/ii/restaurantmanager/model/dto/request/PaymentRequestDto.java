package bg.tu_varna.ii.restaurantmanager.model.dto.request;

import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public class PaymentRequestDto {
    @NotNull(message = "Payment method is required.")
    private PaymentMethod method;

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }
}
