package bg.tu_varna.ii.restaurantmanager.model.dto.request;

import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.DiscountType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DiscountRequestDto {
    @NotBlank(message = "Discount name is required.")
    @Size(max = 100, message = "Discount name must be at most 100 characters.")
    private String name;

    @Size(max = 500, message = "Description must be at most 500 characters.")
    private String description;

    @NotNull(message = "Discount type is required.")
    private DiscountType type;

    @NotNull(message = "Discount value is required.")
    @Positive(message = "Discount value must be greater than 0.")
    @Digits(integer = 8, fraction = 2, message = "Discount value must have up to 8 integer and 2 decimal digits.")
    private BigDecimal value;

    @NotNull(message = "Start date is required.")
    private LocalDateTime startDate;

    @NotNull(message = "End date is required.")
    private LocalDateTime endDate;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DiscountType getType() {
        return type;
    }

    public void setType(DiscountType type) {
        this.type = type;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }
}