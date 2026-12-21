package bg.tu_varna.ii.restaurantmanager.model.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class DishCreateRequestDto {
    @NotBlank(message = "Dish name is required.")
    @Size(max = 100, message = "Dish name must be at most 100 characters.")
    private String name;

    @Size(max = 500, message = "Description must be at most 500 characters.")
    private String description;

    @NotNull(message = "Weight is required.")
    @Positive(message = "Weight must be greater than 0.")
    private Integer weight;

    @NotNull(message = "Price is required.")
    @PositiveOrZero(message = "Price cannot be negative.")
    @Digits(integer = 8, fraction = 2, message = "Price must have up to 8 integer and 2 decimal digits.")
    private BigDecimal price;

    @NotNull(message = "Category ID is required.")
    private Long categoryId;

    @NotNull(message = "Quantity is required.")
    @PositiveOrZero(message = "Quantity cannot be negative.")
    private Integer quantity;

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

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}